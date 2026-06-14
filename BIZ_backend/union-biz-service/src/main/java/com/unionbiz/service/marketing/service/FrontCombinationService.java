package com.unionbiz.service.marketing.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.marketing.entity.CombinationActivity;
import com.unionbiz.service.marketing.entity.CombinationMember;
import com.unionbiz.service.marketing.entity.CombinationRecord;
import com.unionbiz.service.marketing.mapper.CombinationActivityMapper;
import com.unionbiz.service.marketing.mapper.CombinationMemberMapper;
import com.unionbiz.service.marketing.mapper.CombinationRecordMapper;
import com.unionbiz.service.product.entity.Product;
import com.unionbiz.service.product.mapper.ProductMapper;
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
 * 前台拼团服务层
 * <p>拼团商品列表、参与拼团、拼团详情</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FrontCombinationService {

    private final CombinationActivityMapper combinationActivityMapper;
    private final CombinationRecordMapper combinationRecordMapper;
    private final CombinationMemberMapper combinationMemberMapper;
    private final ProductMapper productMapper;

    /**
     * 获取拼团商品列表（分页，进行中的活动）
     */
    public Page<Map<String, Object>> getCombinationList(PageParam pageParam) {
        LambdaQueryWrapper<CombinationActivity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CombinationActivity::getStatus, 1);
        wrapper.gt(CombinationActivity::getStock, 0);
        wrapper.orderByDesc(CombinationActivity::getCreateTime);
        Page<CombinationActivity> activityPage = combinationActivityMapper.selectPage(
                new Page<>(pageParam.getPageNum(), pageParam.getPageSize()), wrapper);

        Page<Map<String, Object>> resultPage = new Page<>(
                activityPage.getCurrent(), activityPage.getSize(), activityPage.getTotal());
        List<Map<String, Object>> records = new ArrayList<>();
        for (CombinationActivity activity : activityPage.getRecords()) {
            Map<String, Object> map = new LinkedHashMap<>();
            Product product = productMapper.selectById(activity.getProductId());
            map.put("activity", activity);
            map.put("product", product);
            Long activeCount = combinationRecordMapper.selectCount(
                    new LambdaQueryWrapper<CombinationRecord>()
                            .eq(CombinationRecord::getActivityId, activity.getId())
                            .eq(CombinationRecord::getStatus, 0));
            map.put("activeCount", activeCount);
            records.add(map);
        }
        resultPage.setRecords(records);
        return resultPage;
    }

    /**
     * 开团（发起新的拼团）
     */
    @Transactional(rollbackFor = Exception.class)
    public CombinationRecord startCombination(Long userId, Long activityId) {
        CombinationActivity activity = combinationActivityMapper.selectById(activityId);
        if (activity == null || activity.getStatus() != 1) {
            throw new BusinessException("拼团活动不存在或已关闭");
        }
        if (activity.getStock() <= 0) {
            throw new BusinessException("拼团活动库存不足");
        }

        CombinationRecord record = new CombinationRecord();
        record.setActivityId(activityId);
        record.setLeaderId(userId);
        record.setCurrentCount(1);
        record.setRequiredCount(activity.getCombinationCount());
        record.setStatus(0);
        record.setEndTime(LocalDateTime.now().plusHours(activity.getEffectiveTime()));
        combinationRecordMapper.insert(record);

        CombinationMember member = new CombinationMember();
        member.setRecordId(record.getId());
        member.setUserId(userId);
        member.setIsLeader(1);
        member.setStatus(0);
        combinationMemberMapper.insert(member);

        combinationActivityMapper.update(null,
                new LambdaUpdateWrapper<CombinationActivity>()
                        .eq(CombinationActivity::getId, activityId)
                        .gt(CombinationActivity::getStock, 0)
                        .setSql("stock = stock - 1"));

        log.info("开团成功，userId: {}, activityId: {}, recordId: {}", userId, activityId, record.getId());
        return record;
    }

    /**
     * 参团（加入已有的拼团）
     */
    @Transactional(rollbackFor = Exception.class)
    public CombinationRecord joinCombination(Long userId, Long recordId) {
        CombinationRecord record = combinationRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("拼团记录不存在");
        }
        if (record.getStatus() != 0) {
            throw new BusinessException("拼团已结束，无法参团");
        }
        if (LocalDateTime.now().isAfter(record.getEndTime())) {
            throw new BusinessException("拼团已超时");
        }

        Long memberCount = combinationMemberMapper.selectCount(
                new LambdaQueryWrapper<CombinationMember>()
                        .eq(CombinationMember::getRecordId, recordId)
                        .eq(CombinationMember::getUserId, userId));
        if (memberCount > 0) {
            throw new BusinessException("您已在此团中，请勿重复参团");
        }

        if (record.getCurrentCount() >= record.getRequiredCount()) {
            throw new BusinessException("该团已满员");
        }

        CombinationActivity activity = combinationActivityMapper.selectById(record.getActivityId());
        if (activity == null || activity.getStock() <= 0) {
            throw new BusinessException("拼团活动库存不足");
        }

        CombinationMember member = new CombinationMember();
        member.setRecordId(recordId);
        member.setUserId(userId);
        member.setIsLeader(0);
        member.setStatus(0);
        combinationMemberMapper.insert(member);

        record.setCurrentCount(record.getCurrentCount() + 1);
        if (record.getCurrentCount() >= record.getRequiredCount()) {
            record.setStatus(1);
            log.info("拼团成功！recordId: {}, 参团人数: {}", recordId, record.getCurrentCount());
        }
        combinationRecordMapper.updateById(record);

        combinationActivityMapper.update(null,
                new LambdaUpdateWrapper<CombinationActivity>()
                        .eq(CombinationActivity::getId, record.getActivityId())
                        .gt(CombinationActivity::getStock, 0)
                        .setSql("stock = stock - 1"));

        log.info("参团成功，userId: {}, recordId: {}, 当前人数: {}", userId, recordId, record.getCurrentCount());
        return record;
    }

    /**
     * 拼团详情
     */
    public Map<String, Object> getCombinationDetail(Long recordId, Long userId) {
        CombinationRecord record = combinationRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("拼团记录不存在");
        }

        CombinationActivity activity = combinationActivityMapper.selectById(record.getActivityId());
        Product product = activity != null ? productMapper.selectById(activity.getProductId()) : null;

        List<CombinationMember> members = combinationMemberMapper.selectList(
                new LambdaQueryWrapper<CombinationMember>()
                        .eq(CombinationMember::getRecordId, recordId)
                        .orderByAsc(CombinationMember::getCreateTime));

        boolean isInGroup = false;
        if (userId != null) {
            Long count = combinationMemberMapper.selectCount(
                    new LambdaQueryWrapper<CombinationMember>()
                            .eq(CombinationMember::getRecordId, recordId)
                            .eq(CombinationMember::getUserId, userId));
            isInGroup = count > 0;
        }

        long remainSeconds = 0;
        if (record.getStatus() == 0 && record.getEndTime() != null) {
            remainSeconds = java.time.Duration.between(LocalDateTime.now(), record.getEndTime()).getSeconds();
            if (remainSeconds < 0) remainSeconds = 0;
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("record", record);
        result.put("activity", activity);
        result.put("product", product);
        result.put("members", members);
        result.put("isInGroup", isInGroup);
        result.put("remainSeconds", remainSeconds);
        return result;
    }

    /**
     * 查询进行中的拼团列表（可供用户参团选择）
     */
    public Page<Map<String, Object>> getActiveCombinationList(Long activityId, PageParam pageParam) {
        LambdaQueryWrapper<CombinationRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CombinationRecord::getActivityId, activityId);
        wrapper.eq(CombinationRecord::getStatus, 0);
        wrapper.gt(CombinationRecord::getEndTime, LocalDateTime.now());
        wrapper.apply("current_count < required_count");
        wrapper.orderByDesc(CombinationRecord::getCreateTime);
        Page<CombinationRecord> recordPage = combinationRecordMapper.selectPage(
                new Page<>(pageParam.getPageNum(), pageParam.getPageSize()), wrapper);

        Page<Map<String, Object>> resultPage = new Page<>(
                recordPage.getCurrent(), recordPage.getSize(), recordPage.getTotal());
        List<Map<String, Object>> records = new ArrayList<>();
        for (CombinationRecord record : recordPage.getRecords()) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("record", record);
            Long memberCount = combinationMemberMapper.selectCount(
                    new LambdaQueryWrapper<CombinationMember>()
                            .eq(CombinationMember::getRecordId, record.getId()));
            map.put("memberCount", memberCount);
            long remainSeconds = java.time.Duration.between(LocalDateTime.now(), record.getEndTime()).getSeconds();
            map.put("remainSeconds", Math.max(0, remainSeconds));
            records.add(map);
        }
        resultPage.setRecords(records);
        return resultPage;
    }
}