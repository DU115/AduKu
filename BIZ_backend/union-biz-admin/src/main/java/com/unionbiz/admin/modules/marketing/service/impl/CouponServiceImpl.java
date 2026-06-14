package com.unionbiz.admin.modules.marketing.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.admin.modules.marketing.service.CouponService;
import com.unionbiz.admin.modules.marketing.vo.CouponVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.common.enums.ResultCodeEnum;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.marketing.entity.Coupon;
import com.unionbiz.service.marketing.mapper.CouponMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 优惠券管理服务实现类
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final CouponMapper couponMapper;

    private static final Map<Integer, String> TYPE_TEXT_MAP = Map.of(
            1, "满减券",
            2, "折扣券",
            3, "立减券"
    );

    @Override
    public R<List<CouponVO>> listCoupons(PageParam pageParam, String name, Integer type, Integer status) {
        LambdaQueryWrapper<Coupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null && !name.isEmpty(), Coupon::getName, name);
        wrapper.eq(type != null, Coupon::getType, type);
        wrapper.eq(status != null, Coupon::getStatus, status);
        wrapper.eq(Coupon::getDelFlag, 0);
        wrapper.orderByDesc(Coupon::getCreateTime);

        Page<Coupon> page = new Page<>(pageParam.getPageNum(), pageParam.getPageSize());
        Page<Coupon> result = couponMapper.selectPage(page, wrapper);

        List<CouponVO> voList = result.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());
        return R.ok(voList);
    }

    @Override
    public CouponVO getCouponById(Long id) {
        Coupon coupon = couponMapper.selectById(id);
        if (coupon == null || coupon.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.COUPON_NOT_FOUND);
        }
        return convertToVO(coupon);
    }

    @Override
    public Long createCoupon(Coupon coupon) {
        coupon.setReceiveCount(0);
        coupon.setUseCount(0);
        coupon.setDelFlag(0);
        couponMapper.insert(coupon);
        log.info("创建优惠券成功，ID: {}, 名称: {}", coupon.getId(), coupon.getName());
        return coupon.getId();
    }

    @Override
    public void updateCoupon(Long id, Coupon coupon) {
        Coupon existing = couponMapper.selectById(id);
        if (existing == null || existing.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.COUPON_NOT_FOUND);
        }
        coupon.setId(id);
        couponMapper.updateById(coupon);
        log.info("更新优惠券成功，ID: {}", id);
    }

    @Override
    public void deleteCoupon(Long id) {
        Coupon coupon = couponMapper.selectById(id);
        if (coupon == null || coupon.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.COUPON_NOT_FOUND);
        }
        // 使用 deleteById 让 MyBatis-Plus @TableLogic 正确处理逻辑删除
        couponMapper.deleteById(id);
        log.info("删除优惠券成功，ID: {}", id);
    }

    private CouponVO convertToVO(Coupon coupon) {
        return CouponVO.builder()
                .id(coupon.getId())
                .name(coupon.getName())
                .type(coupon.getType())
                .typeText(TYPE_TEXT_MAP.getOrDefault(coupon.getType(), "未知"))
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
