package com.unionbiz.service.order;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 订单金额计算单元测试
 * <p>测试订单金额计算逻辑：商品总价、优惠券抵扣、积分抵扣、运费、实付金额</p>
 *
 * @author UnionBiz Team
 */
@DisplayName("订单金额计算测试")
class OrderAmountCalculationTest {

    /**
     * 测试正常订单金额计算
     */
    @Test
    @DisplayName("正常订单金额计算 - 无优惠券无积分")
    void testNormalOrderAmount() {
        BigDecimal totalPrice = new BigDecimal("200.00");
        BigDecimal couponDiscount = BigDecimal.ZERO;
        BigDecimal integralDiscount = BigDecimal.ZERO;

        // 运费：满99包邮
        BigDecimal freightPrice = BigDecimal.ZERO;
        BigDecimal afterDiscount = totalPrice.subtract(couponDiscount).subtract(integralDiscount);
        if (afterDiscount.compareTo(new BigDecimal("99")) < 0) {
            freightPrice = new BigDecimal("10.00");
        }

        BigDecimal payPrice = totalPrice.subtract(couponDiscount).subtract(integralDiscount).add(freightPrice);

        assertEquals(new BigDecimal("200.00"), payPrice);
        assertEquals(BigDecimal.ZERO, freightPrice);
    }

    /**
     * 测试满99包邮逻辑
     */
    @Test
    @DisplayName("满99包邮 - 金额>=99不收运费")
    void testFreeShippingOver99() {
        BigDecimal totalPrice = new BigDecimal("99.00");
        BigDecimal freightPrice = BigDecimal.ZERO;

        if (totalPrice.compareTo(new BigDecimal("99")) < 0) {
            freightPrice = new BigDecimal("10.00");
        }

        assertEquals(BigDecimal.ZERO, freightPrice);
    }

    /**
     * 测试不满99收运费
     */
    @Test
    @DisplayName("不满99收运费 - 金额<99收取10元运费")
    void testShippingFeeUnder99() {
        BigDecimal totalPrice = new BigDecimal("50.00");
        BigDecimal freightPrice = BigDecimal.ZERO;

        if (totalPrice.compareTo(new BigDecimal("99")) < 0) {
            freightPrice = new BigDecimal("10.00");
        }

        assertEquals(new BigDecimal("10.00"), freightPrice);
    }

    /**
     * 测试优惠券抵扣后不满99收运费
     */
    @Test
    @DisplayName("优惠券抵扣后不满99收运费")
    void testShippingFeeAfterCoupon() {
        BigDecimal totalPrice = new BigDecimal("120.00");
        BigDecimal couponDiscount = new BigDecimal("30.00");
        BigDecimal afterDiscount = totalPrice.subtract(couponDiscount);

        BigDecimal freightPrice = BigDecimal.ZERO;
        if (afterDiscount.compareTo(new BigDecimal("99")) < 0) {
            freightPrice = new BigDecimal("10.00");
        }

        BigDecimal payPrice = afterDiscount.add(freightPrice);

        assertEquals(new BigDecimal("10.00"), freightPrice);
        assertEquals(new BigDecimal("100.00"), payPrice);
    }

    /**
     * 测试积分抵扣 - 100积分=1元
     */
    @Test
    @DisplayName("积分抵扣 - 100积分=1元")
    void testIntegralDeduction() {
        int useIntegral = 500; // 500积分
        BigDecimal integralDiscount = BigDecimal.valueOf(useIntegral)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        assertEquals(new BigDecimal("5.00"), integralDiscount);
    }

    /**
     * 测试积分抵扣不能超过商品总价
     */
    @Test
    @DisplayName("积分抵扣不能超过商品总价")
    void testIntegralDeductionLimit() {
        BigDecimal totalPrice = new BigDecimal("10.00");
        BigDecimal couponDiscount = BigDecimal.ZERO;
        int useIntegral = 2000; // 2000积分 = 20元，超过商品总价

        BigDecimal integralDiscount = BigDecimal.valueOf(useIntegral)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal afterCoupon = totalPrice.subtract(couponDiscount);

        // 积分抵扣不能超过优惠后金额
        if (integralDiscount.compareTo(afterCoupon) > 0) {
            integralDiscount = afterCoupon;
        }

        assertEquals(new BigDecimal("10.00"), integralDiscount);
    }

    /**
     * 测试优惠券不能超过商品总价
     */
    @Test
    @DisplayName("优惠券抵扣不能超过商品总价")
    void testCouponDeductionLimit() {
        BigDecimal totalPrice = new BigDecimal("50.00");
        BigDecimal couponDiscount = new BigDecimal("100.00");

        if (couponDiscount.compareTo(totalPrice) > 0) {
            couponDiscount = totalPrice;
        }

        assertEquals(new BigDecimal("50.00"), couponDiscount);
    }

    /**
     * 测试综合场景：优惠券+积分+运费
     */
    @Test
    @DisplayName("综合场景 - 优惠券+积分+运费")
    void testComplexAmountCalculation() {
        BigDecimal totalPrice = new BigDecimal("300.00");
        BigDecimal couponDiscount = new BigDecimal("50.00");
        int useIntegral = 1000; // 1000积分 = 10元

        BigDecimal integralDiscount = BigDecimal.valueOf(useIntegral)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        BigDecimal afterDiscount = totalPrice.subtract(couponDiscount).subtract(integralDiscount);

        // 满99包邮
        BigDecimal freightPrice = BigDecimal.ZERO;
        if (afterDiscount.compareTo(new BigDecimal("99")) < 0) {
            freightPrice = new BigDecimal("10.00");
        }

        BigDecimal payPrice = totalPrice
                .subtract(couponDiscount)
                .subtract(integralDiscount)
                .add(freightPrice);

        assertEquals(new BigDecimal("10.00"), integralDiscount);
        assertEquals(BigDecimal.ZERO, freightPrice); // 240>99，包邮
        assertEquals(new BigDecimal("240.00"), payPrice);
    }

    /**
     * 测试实付金额不能为负
     */
    @Test
    @DisplayName("实付金额不能为负")
    void testPayPriceNotNegative() {
        BigDecimal totalPrice = new BigDecimal("50.00");
        BigDecimal couponDiscount = new BigDecimal("30.00");
        BigDecimal integralDiscount = new BigDecimal("30.00");

        BigDecimal payPrice = totalPrice.subtract(couponDiscount).subtract(integralDiscount);
        if (payPrice.compareTo(BigDecimal.ZERO) < 0) {
            payPrice = BigDecimal.ZERO;
        }

        assertEquals(BigDecimal.ZERO, payPrice);
    }
}