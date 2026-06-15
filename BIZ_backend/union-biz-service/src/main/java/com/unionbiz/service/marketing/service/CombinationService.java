package com.unionbiz.service.marketing.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.marketing.entity.CombinationActivity;
import com.unionbiz.service.marketing.mapper.CombinationActivityMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 拼团活动服务层
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
public class CombinationService extends ServiceImpl<CombinationActivityMapper, CombinationActivity> {

    public Page<CombinationActivity> getPage(PageParam pageParam, String name, Integer status) {
        LambdaQueryWrapper<CombinationActivity> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isBlank()) {
            wrapper.like(CombinationActivity::getName, name);
        }
        if (status != null) {
            wrapper.eq(CombinationActivity::getStatus, status);
        }
        wrapper.orderByDesc(CombinationActivity::getCreateTime);
        return page(new Page<>(pageParam.getPageNum(), pageParam.getPageSize()), wrapper);
    }

    public void addActivity(CombinationActivity activity) {
        save(activity);
        log.info("新增拼团活动成功，activityId: {}", activity.getId());
    }

    public void updateActivity(CombinationActivity activity) {
        if (activity.getId() == null) {
            throw new BusinessException("活动ID不能为空");
        }
        updateById(activity);
        log.info("修改拼团活动成功，activityId: {}", activity.getId());
    }

    public void deleteActivity(Long id) {
        removeById(id);
        log.info("删除拼团活动成功，activityId: {}", id);
    }
}