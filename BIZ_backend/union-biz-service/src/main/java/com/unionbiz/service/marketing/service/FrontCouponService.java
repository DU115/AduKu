package com.unionbiz.service.marketing.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.marketing.entity.Coupon;
import com.unionbiz.service.marketing.entity.CouponRecord;
import com.unionbiz.service.marketing.mapper.CouponMapper;
import com.unionbiz.service.marketing.mapper.CouponRecordMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 前台优惠券服务层
 * <p>可领取优惠券列表、领取优惠券、我的优惠券</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FrontCouponService {

    private final CouponMapper couponMapper;
    private final CouponRecordMapper couponRecordMapper;

    /**
     * 获取可领取优惠券列表（分页）
     * <p>仅显示启用状态、在有效期内、未领完的优惠券</p>
     *
     * @param pageParam 分页参数
     * @return 可领取优惠券列表
     */
    public Page<Coupon> getAvailableCouponList(PageParam pageParam) {
        LocalDateTime now = LocalDateTime.now();
        LambdaQueryWrapper<Coupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Coupon::getStatus, 1);
        wrapper.eq(Coupon::getReceiveType, 1); // 主动领取
        wrapper.le(Coupon::getStartTime, now);
        wrapper.ge(Coupon::getEndTime, now);
        // 还有剩余可领取数量
        wrapper.apply("receive_count < total_count");
        wrapper.orderByDesc(Coupon::getCreateTime);
        return couponMapper.selectPage(
                new Page<>(pageParam.getPageNum(), pageParam.getPageSize()), wrapper);
    }

    /**
     * 领取优惠券
     *
     * @param userId   用户ID
     * @param couponId 优惠券ID
     * @return 领取记录
     */
    @Transactional(rollbackFor = Exception.class)
    public CouponRecord receiveCoupon(Long userId, Long couponId) {
        // 1. 校验优惠券
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null) {
            throw new BusinessException("优惠券不存在");
        }
        if (coupon.getStatus() != 1) {
            throw new BusinessException("优惠券已停用");
        }

        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(coupon.getStartTime()) || now.isAfter(coupon.getEndTime())) {
            throw new BusinessException("优惠券不在领取时间内");
        }

        // 2. 检查是否已领完
        if (coupon.getReceiveCount() >= coupon.getTotalCount()) {
            throw new BusinessException("优惠券已被领完");
        }

        // 3. 检查用户是否已领取过（未使用的）
        Long receivedCount = couponRecordMapper.selectCount(
                new LambdaQueryWrapper<CouponRecord>()
                        .eq(CouponRecord::getCouponId, couponId)
                        .eq(CouponRecord::getUserId, userId)
                        .eq(CouponRecord::getStatus, 0));
        if (receivedCount > 0) {
            throw new BusinessException("您已领取过此优惠券，请勿重复领取");
        }

        // 4. 更新领取数量
        coupon.setReceiveCount(coupon.getReceiveCount() + 1);
        couponMapper.updateById(coupon);

        // 5. 创建领取记录
        CouponRecord record = new CouponRecord();
        record.setCouponId(couponId);
        record.setUserId(userId);
        record.setStatus(0); // 未使用
        record.setReceiveTime(now);
        couponRecordMapper.insert(record);

        log.info("领取优惠券成功，userId: {}, couponId: {}, recordId: {}", userId, couponId, record.getId());
        return record;
    }

    /**
     * 我的优惠券列表（分页）
     *
     * @param userId    用户ID
     * @param pageParam 分页参数
     * @param status    状态（可选：0-未使用，1-已使用，2-已过期）
     * @return 我的优惠券列表
     */
    public Page<Map<String, Object>> getMyCouponList(Long userId, PageParam pageParam, Integer status) {
        LambdaQueryWrapper<CouponRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CouponRecord::getUserId, userId);
        if (status != null) {
            wrapper.eq(CouponRecord::getStatus, status);
        }
        wrapper.orderByDesc(CouponRecord::getCreateTime);
        Page<CouponRecord> recordPage = couponRecordMapper.selectPage(
                new Page<>(pageParam.getPageNum(), pageParam.getPageSize()), wrapper);

        Page<Map<String, Object>> resultPage = new Page<>(
                recordPage.getCurrent(), recordPage.getSize(), recordPage.getTotal());
        List<Map<String, Object>> records = new ArrayList<>();
        for (CouponRecord couponRecord : recordPage.getRecords()) {
            Map<String, Object> map = new LinkedHashMap<>();
            Coupon coupon = couponMapper.selectById(couponRecord.getCouponId());
            map.put("record", couponRecord);
            map.put("coupon", coupon);
            records.add(map);
        }
        resultPage.setRecords(records);
        return resultPage;
    }

    /**
     * 根据优惠券记录ID获取优惠券详情（含优惠券信息）
     *
     * @param userId       用户ID
     * @param couponRecordId 优惠券记录ID
     * @return 优惠券记录详情
     */
    public Map<String, Object> getCouponRecordDetail(Long userId, Long couponRecordId) {
        CouponRecord record = couponRecordMapper.selectById(couponRecordId);
        if (record == null || !record.getUserId().equals(userId)) {
            throw new BusinessException("优惠券记录不存在");
        }
        Coupon coupon = couponMapper.selectById(record.getCouponId());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("record", record);
        result.put("coupon", coupon);
        return result;
    }
}