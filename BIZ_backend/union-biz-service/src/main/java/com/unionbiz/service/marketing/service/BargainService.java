package com.unionbiz.service.marketing.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.marketing.entity.BargainActivity;
import com.unionbiz.service.marketing.mapper.BargainActivityMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 砍价活动服务层
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
public class BargainService extends ServiceImpl<BargainActivityMapper, BargainActivity> {

    public Page<BargainActivity> getPage(PageParam pageParam, String name, Integer status) {
        LambdaQueryWrapper<BargainActivity> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isBlank()) {
            wrapper.like(BargainActivity::getName, name);
        }
        if (status != null) {
            wrapper.eq(BargainActivity::getStatus, status);
        }
        wrapper.orderByDesc(BargainActivity::getCreateTime);
        return page(new Page<>(pageParam.getPageNum(), pageParam.getPageSize()), wrapper);
    }

    public void addActivity(BargainActivity activity) {
        save(activity);
        log.info("新增砍价活动成功，activityId: {}", activity.getId());
    }

    public void updateActivity(BargainActivity activity) {
        if (activity.getId() == null) {
            throw new BusinessException("活动ID不能为空");
        }
        updateById(activity);
        log.info("修改砍价活动成功，activityId: {}", activity.getId());
    }

    public void deleteActivity(Long id) {
        removeById(id);
        log.info("删除砍价活动成功，activityId: {}", id);
    }
}