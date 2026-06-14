package com.unionbiz.admin.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.unionbiz.common.cache.CacheService;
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
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单超时自动取消定时任务
 * <p>超过30分钟未支付的订单自动取消，恢复库存/优惠券/积分</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderTimeoutTask {

    private final OrderInfoMapper orderInfoMapper;
    private final OrderProductMapper orderProductMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;
    private final CouponRecordMapper couponRecordMapper;
    private final IntegralLogMapper integralLogMapper;
    private final CacheService cacheService;

    /**
     * 每5分钟执行一次：取消超过30分钟未支付的订单
     */
    @Scheduled(fixedRate = 300000) // 5分钟
    public void cancelTimeoutOrders() {
        LocalDateTime timeout = LocalDateTime.now().minusMinutes(30);
        List<OrderInfo> orders = orderInfoMapper.selectList(
                new LambdaQueryWrapper<OrderInfo>()
                        .eq(OrderInfo::getStatus, 0) // 待付款
                        .le(OrderInfo::getCreateTime, timeout)
                        .eq(OrderInfo::getDelFlag, 0));

        if (orders.isEmpty()) {
            return;
        }

        log.info("开始处理超时订单，共{}单", orders.size());
        for (OrderInfo order : orders) {
            try {
                // 1. 恢复库存
                restoreOrderStock(order.getId());
                // 2. 退回优惠券
                restoreCoupon(order);
                // 3. 退回积分
                restoreIntegral(order);
                // 4. 更新订单状态
                order.setStatus(5); // 已取消
                order.setRemark("超时未支付，系统自动取消");
                orderInfoMapper.updateById(order);
                log.info("超时订单已取消，订单号: {}，已恢复库存/优惠券/积分", order.getOrderNo());
            } catch (Exception e) {
                log.error("取消超时订单失败，订单号: {}", order.getOrderNo(), e);
            }
        }
    }

    /**
     * 恢复订单库存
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
    }

    /**
     * 退回优惠券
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
            log.info("超时退回优惠券，couponId: {}, orderId: {}", order.getCouponId(), order.getId());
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
            logEntity.setTitle("订单超时取消积分退回");
            logEntity.setIntegral(integral);
            logEntity.setBalance(user.getIntegral());
            logEntity.setType("order_refund");
            logEntity.setRemark("订单号: " + order.getOrderNo() + " 超时取消积分退回");
            logEntity.setCreateTime(LocalDateTime.now());
            integralLogMapper.insert(logEntity);
        }
    }
}