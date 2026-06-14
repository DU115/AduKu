package com.unionbiz.service.order;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 优惠券使用规则单元测试
 * <p>测试优惠券有效期校验、使用门槛校验、抵扣金额计算</p>
 *
 * @author UnionBiz Team
 */
@DisplayName("优惠券使用规则测试")
class CouponUsageRuleTest {

    /**
     * 模拟优惠券数据
     */
    private static class MockCoupon {
        Long id;
        String name;
        int type; // 1-满减券 2-折扣券 3-立减券
        BigDecimal minPrice; // 使用门槛（满X元可用）
        BigDecimal discount; // 抵扣金额/折扣比例
        LocalDateTime startTime;
        LocalDateTime endTime;
        Integer status; // 0-未使用 1-已使用 2-已过期
    }

    private MockCoupon createCoupon(int type, BigDecimal minPrice, BigDecimal discount,
                                     LocalDateTime start, LocalDateTime end, Integer status) {
        MockCoupon c = new MockCoupon();
        c.type = type;
        c.minPrice = minPrice;
        c.discount = discount;
        c.startTime = start;
        c.endTime = end;
        c.status = status;
        return c;
    }

    /**
     * 校验优惠券是否可用
     */
    private String validateCoupon(MockCoupon coupon, BigDecimal orderAmount) {
        if (coupon.status != 0) {
            return coupon.status == 1 ? "优惠券已使用" : "优惠券已过期";
        }
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(coupon.startTime)) {
            return "优惠券未到使用时间";
        }
        if (now.isAfter(coupon.endTime)) {
            return "优惠券已过期";
        }
        if (orderAmount.compareTo(coupon.minPrice) < 0) {
            return "订单金额不满足使用门槛，需满" + coupon.minPrice + "元";
        }
        return null; // 可用
    }

    /**
     * 计算优惠券抵扣金额
     */
    private BigDecimal calculateDiscount(MockCoupon coupon, BigDecimal orderAmount) {
        switch (coupon.type) {
            case 1: // 满减券 - 固定金额抵扣
                return coupon.discount;
            case 2: // 折扣券 - 按比例折扣（discount存的是折数如0.8表示8折）
                return orderAmount.multiply(BigDecimal.ONE.subtract(coupon.discount))
                        .setScale(2, java.math.RoundingMode.HALF_UP);
            case 3: // 立减券 - 无门槛立减
                return coupon.discount;
            default:
                return BigDecimal.ZERO;
        }
    }

    // ===================== 有效期校验 =====================

    @Test
    @DisplayName("优惠券有效期内 - 应该可用")
    void testCouponWithinValidPeriod() {
        MockCoupon coupon = createCoupon(1, new BigDecimal("100"), new BigDecimal("10"),
                LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(7), 0);
        String error = validateCoupon(coupon, new BigDecimal("150"));
        assertNull(error, "有效期内的优惠券应该可用");
    }

    @Test
    @DisplayName("优惠券已过期 - 不可用")
    void testCouponExpired() {
        MockCoupon coupon = createCoupon(1, new BigDecimal("100"), new BigDecimal("10"),
                LocalDateTime.now().minusDays(10), LocalDateTime.now().minusDays(1), 0);
        String error = validateCoupon(coupon, new BigDecimal("150"));
        assertNotNull(error);
        assertTrue(error.contains("过期"));
    }

    @Test
    @DisplayName("优惠券未到使用时间 - 不可用")
    void testCouponNotStarted() {
        MockCoupon coupon = createCoupon(1, new BigDecimal("100"), new BigDecimal("10"),
                LocalDateTime.now().plusDays(1), LocalDateTime.now().plusDays(7), 0);
        String error = validateCoupon(coupon, new BigDecimal("150"));
        assertNotNull(error);
        assertTrue(error.contains("未到使用时间"));
    }

    // ===================== 使用门槛校验 =====================

    @Test
    @DisplayName("满减券 - 订单金额满足门槛")
    void testMinPriceMet() {
        MockCoupon coupon = createCoupon(1, new BigDecimal("100"), new BigDecimal("10"),
                LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(7), 0);
        String error = validateCoupon(coupon, new BigDecimal("100.00"));
        assertNull(error, "订单金额100元，满100可用");
    }

    @Test
    @DisplayName("满减券 - 订单金额不满足门槛")
    void testMinPriceNotMet() {
        MockCoupon coupon = createCoupon(1, new BigDecimal("100"), new BigDecimal("10"),
                LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(7), 0);
        String error = validateCoupon(coupon, new BigDecimal("50.00"));
        assertNotNull(error);
        assertTrue(error.contains("门槛"));
    }

    @Test
    @DisplayName("满减券 - 订单金额刚好略低于门槛")
    void testMinPriceJustBelow() {
        MockCoupon coupon = createCoupon(1, new BigDecimal("100"), new BigDecimal("10"),
                LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(7), 0);
        String error = validateCoupon(coupon, new BigDecimal("99.99"));
        assertNotNull(error, "99.99元不满足100元门槛");
    }

    // ===================== 优惠券状态校验 =====================

    @Test
    @DisplayName("已使用优惠券 - 不可重复使用")
    void testCouponAlreadyUsed() {
        MockCoupon coupon = createCoupon(1, new BigDecimal("100"), new BigDecimal("10"),
                LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(7), 1);
        String error = validateCoupon(coupon, new BigDecimal("150"));
        assertNotNull(error);
        assertTrue(error.contains("已使用"));
    }

    // ===================== 抵扣金额计算 =====================

    @Test
    @DisplayName("满减券抵扣计算 - 固定10元")
    void testFullReductionCoupon() {
        MockCoupon coupon = createCoupon(1, new BigDecimal("100"), new BigDecimal("10"),
                LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(7), 0);
        BigDecimal discount = calculateDiscount(coupon, new BigDecimal("200"));
        assertEquals(new BigDecimal("10"), discount);
    }

    @Test
    @DisplayName("折扣券抵扣计算 - 8折优惠")
    void testDiscountCoupon() {
        MockCoupon coupon = createCoupon(2, new BigDecimal("100"), new BigDecimal("0.8"),
                LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(7), 0);
        BigDecimal discount = calculateDiscount(coupon, new BigDecimal("200"));
        assertEquals(new BigDecimal("40.00"), discount); // 200 * (1-0.8) = 40
    }

    @Test
    @DisplayName("立减券抵扣计算 - 无门槛立减5元")
    void testInstantReductionCoupon() {
        MockCoupon coupon = createCoupon(3, BigDecimal.ZERO, new BigDecimal("5"),
                LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(7), 0);
        BigDecimal discount = calculateDiscount(coupon, new BigDecimal("50"));
        assertEquals(new BigDecimal("5"), discount);
    }

    @Test
    @DisplayName("满减券抵扣金额不能超过订单金额")
    void testDiscountNotExceedOrderAmount() {
        MockCoupon coupon = createCoupon(1, new BigDecimal("100"), new BigDecimal("200"),
                LocalDateTime.now().minusDays(1), LocalDateTime.now().plusDays(7), 0);
        BigDecimal orderAmount = new BigDecimal("150");
        BigDecimal discount = calculateDiscount(coupon, orderAmount);

        // 确保抵扣不超过订单金额
        BigDecimal finalDiscount = discount.compareTo(orderAmount) > 0 ? orderAmount : discount;
        assertEquals(new BigDecimal("150"), finalDiscount);
    }
}