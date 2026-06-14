package com.unionbiz.admin.modules.decoration.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.admin.modules.decoration.dto.AtmosphereDTO;
import com.unionbiz.admin.modules.decoration.service.AtmosphereService;
import com.unionbiz.admin.modules.decoration.vo.AtmosphereVO;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.decoration.entity.ActivityAtmosphere;
import com.unionbiz.service.decoration.mapper.ActivityAtmosphereMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 活动氛围图管理服务实现类
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AtmosphereServiceImpl implements AtmosphereService {

    private final ActivityAtmosphereMapper atmosphereMapper;

    @Override
    public Page<AtmosphereVO> listAtmospheres(long current, long size, String type, String name, Integer status) {
        Page<ActivityAtmosphere> page = new Page<>(current, size);
        LambdaQueryWrapper<ActivityAtmosphere> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(type), ActivityAtmosphere::getType, type)
                .like(StringUtils.hasText(name), ActivityAtmosphere::getName, name)
                .eq(status != null, ActivityAtmosphere::getStatus, status)
                .orderByDesc(ActivityAtmosphere::getSort)
                .orderByDesc(ActivityAtmosphere::getCreateTime);

        Page<ActivityAtmosphere> result = atmosphereMapper.selectPage(page, wrapper);
        Page<AtmosphereVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::toVO).collect(Collectors.toList()));
        return voPage;
    }

    @Override
    public AtmosphereVO getAtmosphereById(Long id) {
        ActivityAtmosphere entity = atmosphereMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("氛围图不存在");
        }
        return toVO(entity);
    }

    @Override
    public List<AtmosphereVO> listByType(String type) {
        LambdaQueryWrapper<ActivityAtmosphere> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivityAtmosphere::getType, type)
                .eq(ActivityAtmosphere::getStatus, 1)
                .orderByDesc(ActivityAtmosphere::getSort)
                .orderByDesc(ActivityAtmosphere::getCreateTime);
        return atmosphereMapper.selectList(wrapper).stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createAtmosphere(AtmosphereDTO dto) {
        ActivityAtmosphere entity = new ActivityAtmosphere();
        entity.setName(dto.getName());
        entity.setType(dto.getType());
        entity.setImage(dto.getImage());
        entity.setLink(dto.getLink());
        entity.setSort(dto.getSort() != null ? dto.getSort() : 0);
        entity.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        entity.setStartTime(dto.getStartTime());
        entity.setEndTime(dto.getEndTime());
        entity.setRemark(dto.getRemark());
        atmosphereMapper.insert(entity);
        log.info("创建氛围图成功，id: {}，name: {}", entity.getId(), entity.getName());
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAtmosphere(Long id, AtmosphereDTO dto) {
        ActivityAtmosphere entity = atmosphereMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("氛围图不存在");
        }
        entity.setName(dto.getName());
        entity.setType(dto.getType());
        entity.setImage(dto.getImage());
        entity.setLink(dto.getLink());
        if (dto.getSort() != null) {
            entity.setSort(dto.getSort());
        }
        if (dto.getStatus() != null) {
            entity.setStatus(dto.getStatus());
        }
        entity.setStartTime(dto.getStartTime());
        entity.setEndTime(dto.getEndTime());
        entity.setRemark(dto.getRemark());
        atmosphereMapper.updateById(entity);
        log.info("更新氛围图成功，id: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAtmosphere(Long id) {
        ActivityAtmosphere entity = atmosphereMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("氛围图不存在");
        }
        atmosphereMapper.deleteById(id);
        log.info("删除氛围图成功，id: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        ActivityAtmosphere entity = atmosphereMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("氛围图不存在");
        }
        entity.setStatus(status);
        atmosphereMapper.updateById(entity);
        log.info("更新氛围图状态成功，id: {}，status: {}", id, status);
    }

    /**
     * Entity转VO
     */
    private AtmosphereVO toVO(ActivityAtmosphere entity) {
        return AtmosphereVO.builder()
                .id(entity.getId())
                .name(entity.getName())
                .type(entity.getType())
                .image(entity.getImage())
                .link(entity.getLink())
                .sort(entity.getSort())
                .status(entity.getStatus())
                .startTime(entity.getStartTime())
                .endTime(entity.getEndTime())
                .remark(entity.getRemark())
                .createTime(entity.getCreateTime())
                .updateTime(entity.getUpdateTime())
                .build();
    }
}