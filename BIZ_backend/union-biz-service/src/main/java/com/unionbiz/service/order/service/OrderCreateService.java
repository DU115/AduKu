package com.unionbiz.service.order.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.common.cache.CacheConstants;
import com.unionbiz.common.cache.CacheService;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.cart.entity.Cart;
import com.unionbiz.service.cart.service.CartService;
import com.unionbiz.service.order.entity.OrderInfo;
import com.unionbiz.service.order.entity.OrderProduct;
import com.unionbiz.service.order.mapper.OrderInfoMapper;
import com.unionbiz.service.order.mapper.OrderProductMapper;
import com.unionbiz.service.product.entity.Product;
import com.unionbiz.service.product.mapper.ProductMapper;
import com.unionbiz.service.user.entity.User;
import com.unionbiz.service.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 前台订单创建服务层
 * <p>购物车选中商品生成订单、库存校验与扣减（Redis Lua脚本原子操作）</p>
 * <p>优惠券抵扣计算、积分抵扣计算、运费计算、订单金额计算</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderCreateService {

    private final OrderInfoMapper orderInfoMapper;
    private final OrderProductMapper orderProductMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;
    private final CartService cartService;
    private final CacheService cacheService;
    private final RedisTemplate<String, Object> redisTemplate;
    private final com.unionbiz.service.marketing.mapper.IntegralLogMapper integralLogMapper;
    private final com.unionbiz.service.marketing.service.CouponValidationService couponValidationService;

    /**
     * 库存扣减Lua脚本
     * KEYS[1] = stock:{productId}
     * ARGV[1] = 扣减数量
     * 返回: 扣减后剩余库存，-1=库存未初始化，0=库存不足
     */
    private static final String STOCK_DEDUCT_LUA = """
            local stock = tonumber(redis.call('get', KEYS[1]))
            if stock == nil then return -1 end
            if stock < tonumber(ARGV[1]) then return 0 end
            redis.call('decrby', KEYS[1], ARGV[1])
            return stock - tonumber(ARGV[1])
            """;

    /**
     * 从购物车选中商品创建订单
     *
     * @param userId         用户ID
     * @param addressId      收货地址ID（由Controller预处理地址信息）
     * @param receiverName   收货人姓名
     * @param receiverPhone  收货人电话
     * @param receiverAddress 收货地址完整信息
     * @param couponId       优惠券ID（可选）
     * @param couponDiscount 优惠券抵扣金额（可选）
     * @param useIntegral    使用积分数（可选）
     * @param remark         订单备注（可选）
     * @return 订单信息
     */
    @Transactional(rollbackFor = Exception.class)
    public OrderInfo createOrder(Long userId, Long addressId,
                                  String receiverName, String receiverPhone, String receiverAddress,
                                  Long couponId, BigDecimal couponDiscount,
                                  Integer useIntegral, String remark) {

        // 1. 获取购物车中已勾选的商品
        List<Cart> checkedCarts = cartService.getCheckedCartList(userId);
        if (checkedCarts.isEmpty()) {
            throw new BusinessException("请选择要购买的商品");
        }

        // 2. 查询用户信息
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 3. 校验商品信息并计算商品总价
        BigDecimal totalPrice = BigDecimal.ZERO;
        List<OrderProduct> orderProducts = new ArrayList<>();

        for (Cart cart : checkedCarts) {
            Product product = productMapper.selectById(cart.getProductId());
            if (product == null || product.getDelFlag() == 1) {
                throw new BusinessException("商品[" + cart.getProductName() + "]不存在");
            }
            if (product.getIsShow() != 1) {
                throw new BusinessException("商品[" + product.getName() + "]已下架");
            }

            // Redis Lua脚本原子扣减库存
            boolean deducted = deductStock(product.getId(), cart.getNum());
            if (!deducted) {
                throw new BusinessException("商品[" + product.getName() + "]库存不足");
            }

            // 扣减数据库库存
            int updated = productMapper.update(null,
                    new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Product>()
                            .eq(Product::getId, product.getId())
                            .ge(Product::getStock, cart.getNum())
                            .setSql("stock = stock - " + cart.getNum())
                            .setSql("sales = sales + " + cart.getNum()));
            if (updated == 0) {
                throw new BusinessException("商品[" + product.getName() + "]库存扣减失败");
            }

            // 构建订单商品
            BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(cart.getNum()));
            totalPrice = totalPrice.add(itemTotal);

            OrderProduct orderProduct = new OrderProduct();
            orderProduct.setProductId(product.getId());
            orderProduct.setProductName(product.getName());
            orderProduct.setProductImage(product.getImage());
            orderProduct.setPrice(product.getPrice());
            orderProduct.setPayPrice(product.getPrice());
            orderProduct.setQuantity(cart.getNum());
            orderProduct.setSkuId(cart.getProductSkuId());
            orderProduct.setSkuInfo(cart.getSkuInfo());
            orderProduct.setCreateTime(LocalDateTime.now());
            orderProducts.add(orderProduct);
        }

        // 4. 优惠券抵扣计算（使用CouponValidationService校验）
        BigDecimal finalCouponDiscount = BigDecimal.ZERO;
        Long finalCouponRecordId = null;
        if (couponId != null) {
            // couponId在此处实际是couponRecordId
            finalCouponDiscount = couponValidationService.validateCoupon(userId, couponId, totalPrice);
            finalCouponRecordId = couponId;
            if (finalCouponDiscount.compareTo(totalPrice) > 0) {
                finalCouponDiscount = totalPrice;
            }
        }

        // 5. 积分抵扣计算
        BigDecimal integralDiscount = BigDecimal.ZERO;
        if (useIntegral != null && useIntegral > 0) {
            if (user.getIntegral() < useIntegral) {
                throw new BusinessException("积分不足");
            }
            // 100积分 = 1元
            integralDiscount = BigDecimal.valueOf(useIntegral)
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            BigDecimal afterCoupon = totalPrice.subtract(finalCouponDiscount);
            if (integralDiscount.compareTo(afterCoupon) > 0) {
                integralDiscount = afterCoupon;
            }
        }

        // 6. 运费计算（满99包邮，否则10元）
        BigDecimal freightPrice = BigDecimal.ZERO;
        BigDecimal afterDiscount = totalPrice.subtract(finalCouponDiscount).subtract(integralDiscount);
        if (afterDiscount.compareTo(new BigDecimal("99")) < 0) {
            freightPrice = new BigDecimal("10.00");
        }

        // 7. 计算实付金额
        BigDecimal payPrice = totalPrice
                .subtract(finalCouponDiscount)
                .subtract(integralDiscount)
                .add(freightPrice);
        if (payPrice.compareTo(BigDecimal.ZERO) < 0) {
            payPrice = BigDecimal.ZERO;
        }

        // 8. 生成订单号
        String orderNo = generateOrderNo();

        // 9. 创建订单
        OrderInfo order = new OrderInfo();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setTotalPrice(totalPrice);
        order.setPayPrice(payPrice);
        order.setFreightPrice(freightPrice);
        order.setCouponId(finalCouponRecordId);
        order.setCouponPrice(finalCouponDiscount);
        order.setIntegralPrice(integralDiscount);
        order.setStatus(0); // 待付款
        order.setRemark(remark);
        order.setReceiverName(receiverName);
        order.setReceiverPhone(receiverPhone);
        order.setReceiverAddress(receiverAddress);
        orderInfoMapper.insert(order);

        // 10. 创建订单商品
        for (OrderProduct op : orderProducts) {
            op.setOrderId(order.getId());
            orderProductMapper.insert(op);
        }

        // 11. 扣减积分
        if (useIntegral != null && useIntegral > 0) {
            user.setIntegral(user.getIntegral() - useIntegral);
            userMapper.updateById(user);
        }

        // 12. 标记优惠券为已使用
        if (finalCouponRecordId != null) {
            try {
                couponValidationService.markCouponUsed(finalCouponRecordId, order.getId());
            } catch (Exception e) {
                log.error("标记优惠券使用失败，couponRecordId: {}, orderId: {}", finalCouponRecordId, order.getId(), e);
            }
        }

        // 13. 清理购物车已下单项
        List<Long> cartIds = checkedCarts.stream().map(Cart::getId).toList();
        cartService.clearCheckedCarts(userId, cartIds);

        log.info("订单创建成功，orderNo: {}, userId: {}, payPrice: {}", orderNo, userId, payPrice);
        return order;
    }

    /**
     * 订单支付（模拟支付）
     *
     * @param userId  用户ID
     * @param orderId 订单ID
     * @param payType 支付方式
     */
    @Transactional(rollbackFor = Exception.class)
    public void payOrder(Long userId, Long orderId, String payType) {
        OrderInfo order = getOrderForUser(orderId, userId);
        if (order.getStatus() != 0) {
            throw new BusinessException("订单状态不允许支付");
        }

        OrderInfo update = new OrderInfo();
        update.setId(orderId);
        update.setStatus(1); // 待发货
        update.setPayType(payType);
        update.setPayTime(LocalDateTime.now());
        orderInfoMapper.updateById(update);

        // TODO: 如果使用余额支付，需要扣减用户余额并记录余额日志
        log.info("订单支付成功，orderId: {}, payType: {}", orderId, payType);
    }

    /**
     * 订单列表（按状态筛选）
     *
     * @param userId    用户ID
     * @param pageParam 分页参数
     * @param status    订单状态（可选）
     * @return 订单列表
     */
    public Page<OrderInfo> getOrderList(Long userId, PageParam pageParam, Integer status) {
        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderInfo::getUserId, userId);
        if (status != null) {
            wrapper.eq(OrderInfo::getStatus, status);
        }
        wrapper.orderByDesc(OrderInfo::getCreateTime);
        return orderInfoMapper.selectPage(
                new Page<>(pageParam.getPageNum(), pageParam.getPageSize()), wrapper);
    }

    /**
     * 订单详情（含订单商品）
     *
     * @param userId  用户ID
     * @param orderId 订单ID
     * @return 订单详情
     */
    public Map<String, Object> getOrderDetail(Long userId, Long orderId) {
        OrderInfo order = getOrderForUser(orderId, userId);
        List<OrderProduct> products = orderProductMapper.selectList(
                new LambdaQueryWrapper<OrderProduct>()
                        .eq(OrderProduct::getOrderId, orderId));

        Map<String, Object> result = new java.util.LinkedHashMap<>();
        result.put("order", order);
        result.put("products", products);
        return result;
    }

    /**
     * 取消订单（仅待付款状态）
     *
     * @param userId  用户ID
     * @param orderId 订单ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long userId, Long orderId) {
        OrderInfo order = getOrderForUser(orderId, userId);
        if (order.getStatus() != 0) {
            throw new BusinessException("只有待付款的订单才能取消");
        }

        // 恢复库存
        restoreOrderStock(orderId);

        // 退回优惠券
        try {
            couponValidationService.returnCoupon(orderId);
        } catch (Exception e) {
            log.error("退回优惠券失败，orderId: {}", orderId, e);
        }

        // 恢复积分
        if (order.getIntegralPrice() != null && order.getIntegralPrice().compareTo(BigDecimal.ZERO) > 0) {
            int integral = order.getIntegralPrice().multiply(BigDecimal.valueOf(100)).intValue();
            User user = userMapper.selectById(userId);
            if (user != null) {
                user.setIntegral(user.getIntegral() + integral);
                userMapper.updateById(user);

                // 记录积分日志
                com.unionbiz.service.marketing.entity.IntegralLog integralLogEntity =
                        new com.unionbiz.service.marketing.entity.IntegralLog();
                integralLogEntity.setUserId(userId);
                integralLogEntity.setTitle("订单取消退回积分");
                integralLogEntity.setIntegral(integral);
                integralLogEntity.setBalance(user.getIntegral());
                integralLogEntity.setType("order_refund");
                integralLogEntity.setRemark("订单号: " + order.getOrderNo() + " 取消退回积分");
                integralLogEntity.setCreateTime(LocalDateTime.now());
                integralLogMapper.insert(integralLogEntity);
            }
        }

        // 更新订单状态
        OrderInfo update = new OrderInfo();
        update.setId(orderId);
        update.setStatus(5); // 已取消
        orderInfoMapper.updateById(update);

        log.info("订单取消成功，orderId: {}", orderId);
    }

    /**
     * 确认收货（仅待收货状态）
     * <p>确认收货后自动赠送积分（订单实付金额 * 积分比例，默认1元=1积分）</p>
     *
     * @param userId  用户ID
     * @param orderId 订单ID
     */
    public void confirmReceive(Long userId, Long orderId) {
        OrderInfo order = getOrderForUser(orderId, userId);
        if (order.getStatus() != 2) {
            throw new BusinessException("只有待收货的订单才能确认收货");
        }

        OrderInfo update = new OrderInfo();
        update.setId(orderId);
        update.setStatus(3); // 待评价
        update.setReceiveTime(LocalDateTime.now());
        orderInfoMapper.updateById(update);

        // 确认收货后自动赠送积分（1元=1积分）
        try {
            grantOrderIntegral(userId, order);
        } catch (Exception e) {
            log.error("确认收货积分赠送失败，orderId: {}", orderId, e);
        }

        log.info("确认收货成功，orderId: {}", orderId);
    }

    /**
     * 确认收货后赠送积分
     *
     * @param userId 用户ID
     * @param order  订单信息
     */
    private void grantOrderIntegral(Long userId, OrderInfo order) {
        if (order.getPayPrice() == null || order.getPayPrice().compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        // 1元=1积分
        int grantIntegral = order.getPayPrice().intValue();
        if (grantIntegral <= 0) {
            return;
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            return;
        }

        // 增加用户积分
        user.setIntegral(user.getIntegral() + grantIntegral);
        userMapper.updateById(user);

        // 记录积分日志
        com.unionbiz.service.marketing.entity.IntegralLog logEntity =
                new com.unionbiz.service.marketing.entity.IntegralLog();
        logEntity.setUserId(userId);
        logEntity.setTitle("订单完成积分赠送");
        logEntity.setIntegral(grantIntegral);
        logEntity.setBalance(user.getIntegral());
        logEntity.setType("order_pay");
        logEntity.setRemark("订单号: " + order.getOrderNo() + " 完成赠送积分");
        logEntity.setCreateTime(LocalDateTime.now());
        integralLogMapper.insert(logEntity);

        log.info("订单完成赠送积分成功，userId: {}, orderId: {}, integral: {}", userId, order.getId(), grantIntegral);
    }

    /**
     * 申请退款（仅待发货/待收货状态）
     *
     * @param userId  用户ID
     * @param orderId 订单ID
     * @param reason  退款原因
     */
    public void applyRefund(Long userId, Long orderId, String reason) {
        OrderInfo order = getOrderForUser(orderId, userId);
        if (order.getStatus() != 1 && order.getStatus() != 2) {
            throw new BusinessException("当前订单状态不允许申请退款");
        }

        OrderInfo update = new OrderInfo();
        update.setId(orderId);
        update.setStatus(6); // 退款中
        update.setRemark("退款原因: " + reason);
        orderInfoMapper.updateById(update);

        log.info("申请退款成功，orderId: {}, reason: {}", orderId, reason);
    }

    /**
     * Redis Lua脚本原子扣减库存
     */
    private boolean deductStock(Long productId, int quantity) {
        try {
            String key = CacheConstants.STOCK_PREFIX + productId;
            DefaultRedisScript<Long> script = new DefaultRedisScript<>(STOCK_DEDUCT_LUA, Long.class);
            Long result = redisTemplate.execute(script, List.of(key), quantity);
            if (result == null || result < 0) {
                log.warn("库存未初始化或扣减失败，productId: {}", productId);
                // 降级：直接校验数据库库存
                Product product = productMapper.selectById(productId);
                return product != null && product.getStock() >= quantity;
            }
            return result >= 0;
        } catch (Exception e) {
            log.warn("Redis库存扣减异常，降级使用数据库，productId: {}", productId, e);
            Product product = productMapper.selectById(productId);
            return product != null && product.getStock() >= quantity;
        }
    }

    /**
     * 恢复订单库存
     */
    private void restoreOrderStock(Long orderId) {
        List<OrderProduct> products = orderProductMapper.selectList(
                new LambdaQueryWrapper<OrderProduct>()
                        .eq(OrderProduct::getOrderId, orderId));
        for (OrderProduct op : products) {
            // 恢复Redis库存
            cacheService.restoreStock(op.getProductId(), op.getQuantity());
            // 恢复数据库库存
            productMapper.update(null,
                    new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Product>()
                            .eq(Product::getId, op.getProductId())
                            .setSql("stock = stock + " + op.getQuantity())
                            .setSql("sales = sales - " + op.getQuantity()));
        }
    }

    /**
     * 根据订单ID和用户ID获取订单（权限校验）
     */
    private OrderInfo getOrderForUser(Long orderId, Long userId) {
        OrderInfo order = orderInfoMapper.selectById(orderId);
        if (order == null || order.getDelFlag() == 1) {
            throw new BusinessException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException("无权操作该订单");
        }
        return order;
    }

    /**
     * 生成订单号：时间戳 + 6位随机数
     */
    private String generateOrderNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = ThreadLocalRandom.current().nextInt(100000, 999999);
        return timestamp + random;
    }
}