package com.unionbiz.service.marketing.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.marketing.entity.SeckillActivity;
import com.unionbiz.service.marketing.mapper.SeckillActivityMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 秒杀活动服务层
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
public class SeckillService extends ServiceImpl<SeckillActivityMapper, SeckillActivity> {

    public Page<SeckillActivity> getPage(PageParam pageParam, String name, Integer status) {
        LambdaQueryWrapper<SeckillActivity> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isBlank()) {
            wrapper.like(SeckillActivity::getName, name);
        }
        if (status != null) {
            wrapper.eq(SeckillActivity::getStatus, status);
        }
        wrapper.orderByDesc(SeckillActivity::getCreateTime);
        return page(new Page<>(pageParam.getPageNum(), pageParam.getPageSize()), wrapper);
    }

    public void addActivity(SeckillActivity activity) {
        save(activity);
        log.info("新增秒杀活动成功，activityId: {}", activity.getId());
    }

    public void updateActivity(SeckillActivity activity) {
        if (activity.getId() == null) {
            throw new BusinessException("活动ID不能为空");
        }
        updateById(activity);
        log.info("修改秒杀活动成功，activityId: {}", activity.getId());
    }

    public void deleteActivity(Long id) {
        removeById(id);
        log.info("删除秒杀活动成功，activityId: {}", id);
    }
}