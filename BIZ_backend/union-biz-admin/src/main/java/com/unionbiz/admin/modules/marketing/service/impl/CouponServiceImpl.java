package com.unionbiz.admin.modules.marketing.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.admin.modules.marketing.service.CouponService;
import com.unionbiz.admin.modules.marketing.vo.CouponVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.marketing.entity.Coupon;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 优惠券管理服务实现
 * <p>桥接 admin 模块的 CouponService 接口与 service 层的 CouponService</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final com.unionbiz.service.marketing.service.CouponService couponCoreService;

    @SuppressWarnings("unchecked")
    @Override
    public R<List<CouponVO>> listCoupons(PageParam pageParam, String name, Integer type, Integer status) {
        Page<Coupon> page = couponCoreService.getCouponPage(pageParam, name, type, status);
        List<CouponVO> voList = page.getRecords().stream().map(this::toVO).toList();
        // 使用 R.ok() 包装分页结果，前端通过 res.data.records 和 res.data.total 取值
        Page<CouponVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        voPage.setRecords(voList);
        return (R<List<CouponVO>>) (R<?>) R.ok(voPage);
    }

    @Override
    public CouponVO getCouponById(Long id) {
        Coupon coupon = couponCoreService.getById(id);
        if (coupon == null) {
            throw new BusinessException("优惠券不存在");
        }
        return toVO(coupon);
    }

    @Override
    public Long createCoupon(Coupon coupon) {
        couponCoreService.addCoupon(coupon);
        return coupon.getId();
    }

    @Override
    public void updateCoupon(Long id, Coupon coupon) {
        coupon.setId(id);
        couponCoreService.updateCoupon(coupon);
    }

    @Override
    public void deleteCoupon(Long id) {
        couponCoreService.deleteCoupon(id);
    }

    /**
     * 实体转VO
     */
    private CouponVO toVO(Coupon coupon) {
        String typeText = switch (coupon.getType()) {
            case 1 -> "满减";
            case 2 -> "折扣";
            case 3 -> "立减";
            default -> "未知";
        };
        return CouponVO.builder()
                .id(coupon.getId())
                .name(coupon.getName())
                .type(coupon.getType())
                .typeText(typeText)
                .amount(coupon.getAmount())
                .minAmount(coupon.getMinAmount())
                .totalCount(coupon.getTotalCount())
                .receiveCount(coupon.getReceiveCount())
                .useCount(coupon.getUseCount())
                .startTime(coupon.getStartTime())
                .endTime(coupon.getEndTime())
                .status(coupon.getStatus())
                .createTime(coupon.getCreateTime())
                .build();
    }
}