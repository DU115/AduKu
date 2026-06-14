package com.unionbiz.admin.modules.marketing.service;

import com.unionbiz.admin.modules.marketing.vo.CouponVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.service.marketing.entity.Coupon;

import java.util.List;

/**
 * 优惠券管理服务接口
 *
 * @author UnionBiz Team
 */
public interface CouponService {

    /**
     * 分页查询优惠券列表
     *
     * @param pageParam 分页参数
     * @param name      优惠券名称（可选）
     * @param type      类型（可选）
     * @param status    状态（可选）
     * @return 优惠券列表
     */
    R<List<CouponVO>> listCoupons(PageParam pageParam, String name, Integer type, Integer status);

    /**
     * 根据ID查询优惠券详情
     *
     * @param id 优惠券ID
     * @return 优惠券详情
     */
    CouponVO getCouponById(Long id);

    /**
     * 创建优惠券
     *
     * @param coupon 优惠券信息
     * @return 优惠券ID
     */
    Long createCoupon(Coupon coupon);

    /**
     * 更新优惠券
     *
     * @param id     优惠券ID
     * @param coupon 优惠券信息
     */
    void updateCoupon(Long id, Coupon coupon);

    /**
     * 删除优惠券
     *
     * @param id 优惠券ID
     */
    void deleteCoupon(Long id);
}
