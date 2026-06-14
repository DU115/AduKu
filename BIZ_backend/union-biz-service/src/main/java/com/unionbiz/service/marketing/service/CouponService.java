package com.unionbiz.service.marketing.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.marketing.entity.Coupon;
import com.unionbiz.service.marketing.mapper.CouponMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 优惠券服务层
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
public class CouponService extends ServiceImpl<CouponMapper, Coupon> {

    /**
     * 分页查询优惠券列表
     */
    public Page<Coupon> getCouponPage(PageParam pageParam, String name, Integer type, Integer status) {
        LambdaQueryWrapper<Coupon> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isBlank()) {
            wrapper.like(Coupon::getName, name);
        }
        if (type != null) {
            wrapper.eq(Coupon::getType, type);
        }
        if (status != null) {
            wrapper.eq(Coupon::getStatus, status);
        }
        wrapper.orderByDesc(Coupon::getCreateTime);
        return page(new Page<>(pageParam.getPageNum(), pageParam.getPageSize()), wrapper);
    }

    public void addCoupon(Coupon coupon) {
        save(coupon);
        log.info("新增优惠券成功，couponId: {}, name: {}", coupon.getId(), coupon.getName());
    }

    public void updateCoupon(Coupon coupon) {
        if (coupon.getId() == null) {
            throw new BusinessException("优惠券ID不能为空");
        }
        updateById(coupon);
        log.info("修改优惠券成功，couponId: {}", coupon.getId());
    }

    public void deleteCoupon(Long couponId) {
        if (couponId == null) {
            throw new BusinessException("优惠券ID不能为空");
        }
        removeById(couponId);
        log.info("删除优惠券成功，couponId: {}", couponId);
    }
}