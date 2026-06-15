package com.unionbiz.admin.modules.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.admin.modules.order.dto.DeliverDTO;
import com.unionbiz.admin.modules.order.dto.OrderQueryDTO;
import com.unionbiz.admin.modules.order.service.OrderService;
import com.unionbiz.admin.modules.order.vo.OrderProductVO;
import com.unionbiz.admin.modules.order.vo.OrderVO;
import com.unionbiz.common.cache.CacheService;
import com.unionbiz.common.dto.R;
import com.unionbiz.common.enums.ResultCodeEnum;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.marketing.entity.CouponRecord;
import com.unionbiz.service.marketing.entity.IntegralLog;
import com.unionbiz.service.marketing.mapper.CouponRecordMapper;
import com.unionbiz.service.marketing.mapper.IntegralLogMapper;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 订单管理服务实现类
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderInfoMapper orderInfoMapper;
    private final OrderProductMapper orderProductMapper;
    private final UserMapper userMapper;
    private final ProductMapper productMapper;
    private final CouponRecordMapper couponRecordMapper;
    private final IntegralLogMapper integralLogMapper;
    private final CacheService cacheService;

    /** 订单状态描述映射 */
    private static final Map<Integer, String> STATUS_TEXT_MAP = Map.of(
            0, "待付款",
            1, "待发货",
            2, "待收货",
            3, "待评价",
            4, "交易完成",
            5, "已取消",
            6, "退款中",
            7, "已退款"
    );

    @Override
    public R<Page<OrderVO>> listOrders(OrderQueryDTO queryDTO) {
        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(queryDTO.getOrderNo() != null && !queryDTO.getOrderNo().isEmpty(), OrderInfo::getOrderNo, queryDTO.getOrderNo());
        wrapper.eq(queryDTO.getUserId() != null, OrderInfo::getUserId, queryDTO.getUserId());
        wrapper.eq(queryDTO.getStatus() != null, OrderInfo::getStatus, queryDTO.getStatus());
        wrapper.eq(queryDTO.getPayType() != null, OrderInfo::getPayType, queryDTO.getPayType());
        wrapper.ge(queryDTO.getStartTime() != null, OrderInfo::getCreateTime, queryDTO.getStartTime());
        wrapper.le(queryDTO.getEndTime() != null, OrderInfo::getCreateTime, queryDTO.getEndTime());
        wrapper.eq(OrderInfo::getDelFlag, 0);
        wrapper.orderByDesc(OrderInfo::getCreateTime);

        Page<OrderInfo> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        Page<OrderInfo> result = orderInfoMapper.selectPage(page, wrapper);

        Page<OrderVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::convertToVO).collect(Collectors.toList()));
        return R.ok(voPage);
    }

    @Override
    public OrderVO getOrderById(Long id) {
        OrderInfo order = orderInfoMapper.selectById(id);
        if (order == null || order.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.ORDER_NOT_FOUND);
        }
        return convertToVO(order);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deliverOrder(Long id, DeliverDTO deliverDTO) {
        OrderInfo order = orderInfoMapper.selectById(id);
        if (order == null || order.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.ORDER_NOT_FOUND);
        }
        if (order.getStatus() != 1) {
            throw new BusinessException(ResultCodeEnum.ORDER_STATUS_ERROR, "当前订单状态不允许发货");
        }

        order.setLogisticsCompany(deliverDTO.getLogisticsCompany());
        order.setLogisticsNo(deliverDTO.getLogisticsNo());
        order.setStatus(2); // 待收货
        order.setDeliveryTime(LocalDateTime.now());
        orderInfoMapper.updateById(order);
        log.info("订单发货成功，订单ID: {}, 物流: {} {}", id, deliverDTO.getLogisticsCompany(), deliverDTO.getLogisticsNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditRefund(Long id, Boolean agree, String remark) {
        OrderInfo order = orderInfoMapper.selectById(id);
        if (order == null || order.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.ORDER_NOT_FOUND);
        }
        if (order.getStatus() != 6) {
            throw new BusinessException(ResultCodeEnum.ORDER_STATUS_ERROR, "当前订单状态不是退款中");
        }

        if (agree) {
            order.setStatus(7); // 已退款
            // 退款恢复库存
            restoreOrderStock(order.getId());
            // 退回优惠券
            restoreCoupon(order);
            // 退回积分
            restoreIntegral(order);
            // 退回余额（如果使用余额支付）
            restoreBalance(order);
            log.info("退款审核通过，订单ID: {}，已恢复库存/优惠券/积分/余额", id);
        } else {
            order.setStatus(2); // 退回待收货状态
            log.info("退款审核拒绝，订单ID: {}, 原因: {}", id, remark);
        }
        order.setRemark(remark);
        orderInfoMapper.updateById(order);
    }

    @Override
    public R<List<Object>> getOrderStatusStats() {
        List<Object> stats = new ArrayList<>();
        for (Map.Entry<Integer, String> entry : STATUS_TEXT_MAP.entrySet()) {
            long count = orderInfoMapper.selectCount(
                    new LambdaQueryWrapper<OrderInfo>()
                            .eq(OrderInfo::getStatus, entry.getKey())
                            .eq(OrderInfo::getDelFlag, 0));
            stats.add(Map.of("status", entry.getKey(), "text", entry.getValue(), "count", count));
        }
        return R.ok(stats);
    }

    /**
     * 退款恢复库存
     */
    private void restoreOrderStock(Long orderId) {
        List<OrderProduct> products = orderProductMapper.selectList(
                new LambdaQueryWrapper<OrderProduct>().eq(OrderProduct::getOrderId, orderId));
        for (OrderProduct op : products) {
            // 恢复数据库库存
            productMapper.update(null,
                    new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<Product>()
                            .eq(Product::getId, op.getProductId())
                            .setSql("stock = stock + " + op.getQuantity())
                            .setSql("sales = sales - " + op.getQuantity()));
            // 恢复Redis库存
            cacheService.restoreStock(op.getProductId(), op.getQuantity());
        }
        log.info("退款恢复库存成功，orderId: {}", orderId);
    }

    /**
     * 退回优惠券（如果订单使用了优惠券）
     */
    private void restoreCoupon(OrderInfo order) {
        if (order.getCouponId() == null || order.getCouponId() == 0) {
            return;
        }
        CouponRecord record = couponRecordMapper.selectOne(
                new LambdaQueryWrapper<CouponRecord>()
                        .eq(CouponRecord::getCouponId, order.getCouponId())
                        .eq(CouponRecord::getOrderId, order.getId())
                        .eq(CouponRecord::getStatus, 1)
                        .last("LIMIT 1"));
        if (record != null) {
            record.setStatus(0); // 恢复为未使用
            record.setOrderId(null);
            record.setUseTime(null);
            couponRecordMapper.updateById(record);
            log.info("退款退回优惠券成功，couponId: {}, orderId: {}", order.getCouponId(), order.getId());
        }
    }

    /**
     * 退回积分
     */
    private void restoreIntegral(OrderInfo order) {
        if (order.getIntegralPrice() == null || order.getIntegralPrice().compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        int integral = order.getIntegralPrice().multiply(BigDecimal.valueOf(100)).intValue();
        User user = userMapper.selectById(order.getUserId());
        if (user != null) {
            user.setIntegral(user.getIntegral() + integral);
            userMapper.updateById(user);

            // 记录积分日志
            IntegralLog logEntity = new IntegralLog();
            logEntity.setUserId(order.getUserId());
            logEntity.setTitle("订单退款积分退回");
            logEntity.setIntegral(integral);
            logEntity.setBalance(user.getIntegral());
            logEntity.setType("order_refund");
            logEntity.setRemark("订单号: " + order.getOrderNo() + " 退款积分退回");
            logEntity.setCreateTime(LocalDateTime.now());
            integralLogMapper.insert(logEntity);

            log.info("退款退回积分成功，userId: {}, integral: {}, orderId: {}", order.getUserId(), integral, order.getId());
        }
    }

    /**
     * 退回余额（如果使用余额支付）
     */
    private void restoreBalance(OrderInfo order) {
        if (order.getPayType() == null || !"balance".equals(order.getPayType())) {
            return;
        }
        if (order.getPayPrice() == null || order.getPayPrice().compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        User user = userMapper.selectById(order.getUserId());
        if (user != null) {
            user.setBalance(user.getBalance().add(order.getPayPrice()));
            userMapper.updateById(user);
            log.info("退款退回余额成功，userId: {}, amount: {}, orderId: {}",
                    order.getUserId(), order.getPayPrice(), order.getId());
        }
    }

    private OrderVO convertToVO(OrderInfo order) {
        // 查询用户信息
        User user = userMapper.selectById(order.getUserId());

        // 查询订单商品
        List<OrderProduct> products = orderProductMapper.selectList(
                new LambdaQueryWrapper<OrderProduct>().eq(OrderProduct::getOrderId, order.getId()));
        List<OrderProductVO> productVOs = products.stream().map(p -> OrderProductVO.builder()
                .productId(p.getProductId())
                .productName(p.getProductName())
                .productImage(p.getProductImage())
                .price(p.getPrice())
                .payPrice(p.getPayPrice())
                .quantity(p.getQuantity())
                .skuInfo(p.getSkuInfo())
                .build()).collect(Collectors.toList());

        return OrderVO.builder()
                .id(order.getId())
                .orderNo(order.getOrderNo())
                .userId(order.getUserId())
                .userNickname(user != null ? user.getNickname() : null)
                .userPhone(user != null ? user.getPhone() : null)
                .totalPrice(order.getTotalPrice())
                .payPrice(order.getPayPrice())
                .freightPrice(order.getFreightPrice())
                .couponPrice(order.getCouponPrice())
                .integralPrice(order.getIntegralPrice())
                .payType(order.getPayType())
                .payTime(order.getPayTime())
                .status(order.getStatus())
                .statusText(STATUS_TEXT_MAP.getOrDefault(order.getStatus(), "未知"))
                .remark(order.getRemark())
                .receiverName(order.getReceiverName())
                .receiverPhone(order.getReceiverPhone())
                .receiverAddress(order.getReceiverAddress())
                .logisticsCompany(order.getLogisticsCompany())
                .logisticsNo(order.getLogisticsNo())
                .deliveryTime(order.getDeliveryTime())
                .receiveTime(order.getReceiveTime())
                .createTime(order.getCreateTime())
                .products(productVOs)
                .build();
    }
}
