package com.unionbiz.service.marketing.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.marketing.entity.Coupon;
import com.unionbiz.service.marketing.entity.CouponRecord;
import com.unionbiz.service.marketing.mapper.CouponMapper;
import com.unionbiz.service.marketing.mapper.CouponRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 优惠券校验服务
 * <p>
 * 提供优惠券有效性校验、抵扣金额计算、使用标记、退回等功能。
 * 供订单创建和退款流程调用。
 * </p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CouponValidationService {

    private final CouponMapper couponMapper;
    private final CouponRecordMapper couponRecordMapper;

    /**
     * 校验优惠券有效性并返回抵扣金额
     * <p>
     * 校验规则：
     * 1. 优惠券记录存在且属于当前用户
     * 2. 优惠券状态为未使用（status=0）
     * 3. 优惠券在有效期内
     * 4. 订单金额满足使用门槛
     * </p>
     *
     * @param userId          用户ID
     * @param couponRecordId  优惠券记录ID
     * @param orderAmount     订单商品总价（抵扣前）
     * @return 优惠券抵扣金额
     */
    public BigDecimal validateCoupon(Long userId, Long couponRecordId, BigDecimal orderAmount) {
        // 1. 校验优惠券记录
        CouponRecord record = couponRecordMapper.selectById(couponRecordId);
        if (record == null) {
            throw new BusinessException("优惠券记录不存在");
        }
        if (!record.getUserId().equals(userId)) {
            throw new BusinessException("优惠券不属于当前用户");
        }
        if (record.getStatus() != 0) {
            throw new BusinessException("优惠券已使用或已过期");
        }

        // 2. 校验优惠券本身
        Coupon coupon = couponMapper.selectById(record.getCouponId());
        if (coupon == null) {
            throw new BusinessException("优惠券不存在");
        }
        if (coupon.getStatus() != 1) {
            throw new BusinessException("优惠券已停用");
        }

        // 3. 校验有效期
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(coupon.getStartTime())) {
            throw new BusinessException("优惠券尚未生效");
        }
        if (now.isAfter(coupon.getEndTime())) {
            // 自动标记为过期
            markCouponExpired(record);
            throw new BusinessException("优惠券已过期");
        }

        // 4. 校验使用门槛
        if (coupon.getMinAmount() != null && coupon.getMinAmount().compareTo(BigDecimal.ZERO) > 0) {
            if (orderAmount.compareTo(coupon.getMinAmount()) < 0) {
                throw new BusinessException("订单金额未满" + coupon.getMinAmount() + "元，不满足优惠券使用门槛");
            }
        }

        // 5. 计算抵扣金额
        return calculateDiscount(coupon, orderAmount);
    }

    /**
     * 计算优惠券抵扣金额
     * <p>
     * 三种券型：
     * - 满减券(type=1)：直接抵扣amount元
     * - 折扣券(type=2)：订单金额 * (1 - 折扣比例)，不超过maxAmount
     * - 立减券(type=3)：直接抵扣amount元
     * </p>
     *
     * @param coupon      优惠券
     * @param orderAmount 订单商品总价
     * @return 抵扣金额
     */
    public BigDecimal calculateDiscount(Coupon coupon, BigDecimal orderAmount) {
        BigDecimal discount;

        switch (coupon.getType()) {
            case 1: // 满减券
            case 3: // 立减券
                discount = coupon.getAmount();
                break;
            case 2: // 折扣券
                // amount字段存储折扣比例（如80表示8折）
                BigDecimal discountRate = coupon.getAmount().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
                discount = orderAmount.multiply(BigDecimal.ONE.subtract(discountRate)).setScale(2, RoundingMode.HALF_UP);
                // 最大优惠金额限制
                if (coupon.getMaxAmount() != null && coupon.getMaxAmount().compareTo(BigDecimal.ZERO) > 0) {
                    if (discount.compareTo(coupon.getMaxAmount()) > 0) {
                        discount = coupon.getMaxAmount();
                    }
                }
                break;
            default:
                discount = BigDecimal.ZERO;
                break;
        }

        // 抵扣金额不超过订单金额
        if (discount.compareTo(orderAmount) > 0) {
            discount = orderAmount;
        }

        return discount;
    }

    /**
     * 标记优惠券为已使用
     *
     * @param couponRecordId 优惠券记录ID
     * @param orderId        订单ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void markCouponUsed(Long couponRecordId, Long orderId) {
        CouponRecord record = couponRecordMapper.selectById(couponRecordId);
        if (record == null || record.getStatus() != 0) {
            log.warn("标记优惠券使用失败，记录不存在或状态异常，recordId: {}", couponRecordId);
            return;
        }

        // 更新优惠券记录状态
        record.setStatus(1); // 已使用
        record.setOrderId(orderId);
        record.setUseTime(LocalDateTime.now());
        couponRecordMapper.updateById(record);

        // 更新优惠券已使用数量
        Coupon coupon = couponMapper.selectById(record.getCouponId());
        if (coupon != null) {
            coupon.setUseCount(coupon.getUseCount() + 1);
            couponMapper.updateById(coupon);
        }

        log.info("优惠券标记已使用成功，recordId: {}, orderId: {}", couponRecordId, orderId);
    }

    /**
     * 退回优惠券（订单取消/退款时调用）
     * <p>
     * 将优惠券记录状态恢复为未使用，减少已使用数量
     * </p>
     *
     * @param orderId 订单ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void returnCoupon(Long orderId) {
        CouponRecord record = couponRecordMapper.selectOne(
                new LambdaQueryWrapper<CouponRecord>()
                        .eq(CouponRecord::getOrderId, orderId)
                        .eq(CouponRecord::getStatus, 1));
        if (record == null) {
            log.debug("订单无优惠券使用记录，orderId: {}", orderId);
            return;
        }

        // 恢复优惠券记录为未使用
        record.setStatus(0);
        record.setOrderId(null);
        record.setUseTime(null);
        couponRecordMapper.updateById(record);

        // 减少优惠券已使用数量
        Coupon coupon = couponMapper.selectById(record.getCouponId());
        if (coupon != null && coupon.getUseCount() > 0) {
            coupon.setUseCount(coupon.getUseCount() - 1);
            couponMapper.updateById(coupon);
        }

        log.info("优惠券退回成功，recordId: {}, orderId: {}", record.getId(), orderId);
    }

    /**
     * 标记优惠券为已过期
     *
     * @param record 优惠券记录
     */
    private void markCouponExpired(CouponRecord record) {
        record.setStatus(2); // 已过期
        couponRecordMapper.updateById(record);
    }

    /**
     * 批量检查并标记过期优惠券
     * <p>可由定时任务调用，将已过期但状态仍为未使用的优惠券标记为过期</p>
     *
     * @return 标记数量
     */
    @Transactional(rollbackFor = Exception.class)
    public int markExpiredCoupons() {
        LocalDateTime now = LocalDateTime.now();
        // 查询已过期但状态仍为未使用的优惠券记录
        List<CouponRecord> expiredRecords = couponRecordMapper.selectList(
                new LambdaQueryWrapper<CouponRecord>()
                        .eq(CouponRecord::getStatus, 0)
                        .inSql(CouponRecord::getCouponId,
                                "SELECT id FROM coupon WHERE end_time < '" + now + "'"));

        int count = 0;
        for (CouponRecord record : expiredRecords) {
            record.setStatus(2);
            couponRecordMapper.updateById(record);
            count++;
        }

        if (count > 0) {
            log.info("批量标记过期优惠券完成，数量: {}", count);
        }
        return count;
    }
}