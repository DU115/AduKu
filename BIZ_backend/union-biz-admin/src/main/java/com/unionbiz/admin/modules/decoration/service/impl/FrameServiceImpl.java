package com.unionbiz.admin.modules.decoration.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.admin.modules.decoration.dto.FrameDTO;
import com.unionbiz.admin.modules.decoration.service.FrameService;
import com.unionbiz.admin.modules.decoration.vo.FrameVO;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.decoration.entity.ActivityFrame;
import com.unionbiz.service.decoration.mapper.ActivityFrameMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 活动边框管理服务实现类
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FrameServiceImpl implements FrameService {

    private final ActivityFrameMapper frameMapper;

    @Override
    public Page<FrameVO> listFrames(long current, long size, String type, String name, Integer status) {
        Page<ActivityFrame> page = new Page<>(current, size);
        LambdaQueryWrapper<ActivityFrame> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(type), ActivityFrame::getType, type)
                .like(StringUtils.hasText(name), ActivityFrame::getName, name)
                .eq(status != null, ActivityFrame::getStatus, status)
                .orderByDesc(ActivityFrame::getSort)
                .orderByDesc(ActivityFrame::getCreateTime);

        Page<ActivityFrame> result = frameMapper.selectPage(page, wrapper);
        Page<FrameVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream().map(this::toVO).collect(Collectors.toList()));
        return voPage;
    }

    @Override
    public FrameVO getFrameById(Long id) {
        ActivityFrame entity = frameMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("活动边框不存在");
        }
        return toVO(entity);
    }

    @Override
    public List<FrameVO> listByType(String type) {
        LambdaQueryWrapper<ActivityFrame> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivityFrame::getType, type)
                .eq(ActivityFrame::getStatus, 1)
                .orderByDesc(ActivityFrame::getSort)
                .orderByDesc(ActivityFrame::getCreateTime);
        return frameMapper.selectList(wrapper).stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createFrame(FrameDTO dto) {
        ActivityFrame entity = new ActivityFrame();
        entity.setName(dto.getName());
        entity.setType(dto.getType());
        entity.setFrameImage(dto.getFrameImage());
        entity.setBorderColor(dto.getBorderColor());
        entity.setBgColor(dto.getBgColor());
        entity.setTextColor(dto.getTextColor() != null ? dto.getTextColor() : "#FFFFFF");
        entity.setBorderRadius(dto.getBorderRadius() != null ? dto.getBorderRadius() : 8);
        entity.setBorderWidth(dto.getBorderWidth() != null ? dto.getBorderWidth() : 2);
        entity.setStyleType(dto.getStyleType() != null ? dto.getStyleType() : 1);
        entity.setSort(dto.getSort() != null ? dto.getSort() : 0);
        entity.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        entity.setRemark(dto.getRemark());
        frameMapper.insert(entity);
        log.info("创建活动边框成功，id: {}，name: {}", entity.getId(), entity.getName());
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateFrame(Long id, FrameDTO dto) {
        ActivityFrame entity = frameMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("活动边框不存在");
        }
        entity.setName(dto.getName());
        entity.setType(dto.getType());
        entity.setFrameImage(dto.getFrameImage());
        entity.setBorderColor(dto.getBorderColor());
        entity.setBgColor(dto.getBgColor());
        if (dto.getTextColor() != null) {
            entity.setTextColor(dto.getTextColor());
        }
        if (dto.getBorderRadius() != null) {
            entity.setBorderRadius(dto.getBorderRadius());
        }
        if (dto.getBorderWidth() != null) {
            entity.setBorderWidth(dto.getBorderWidth());
        }
        if (dto.getStyleType() != null) {
            entity.setStyleType(dto.getStyleType());
        }
        if (dto.getSort() != null) {
            entity.setSort(dto.getSort());
        }
        if (dto.getStatus() != null) {
            entity.setStatus(dto.getStatus());
        }
        entity.setRemark(dto.getRemark());
        frameMapper.updateById(entity);
        log.info("更新活动边框成功，id: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFrame(Long id) {
        ActivityFrame entity = frameMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("活动边框不存在");
        }
        frameMapper.deleteById(id);
        log.info("删除活动边框成功，id: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status) {
        ActivityFrame entity = frameMapper.selectById(id);
        if (entity == null) {
            throw new BusinessException("活动边框不存在");
        }
        entity.setStatus(status);
        frameMapper.updateById(entity);
        log.info("更新活动边框状态成功，id: {}，status: {}", id, status);
    }

    /**
     * Entity转VO
     */
    private FrameVO toVO(ActivityFrame entity) {
        return FrameVO.builder()
                .id(entity.getId())
                .name(entity.getName())
                .type(entity.getType())
                .frameImage(entity.getFrameImage())
                .borderColor(entity.getBorderColor())
                .bgColor(entity.getBgColor())
                .textColor(entity.getTextColor())
                .borderRadius(entity.getBorderRadius())
                .borderWidth(entity.getBorderWidth())
                .styleType(entity.getStyleType())
                .sort(entity.getSort())
                .status(entity.getStatus())
                .remark(entity.getRemark())
                .createTime(entity.getCreateTime())
                .updateTime(entity.getUpdateTime())
                .build();
    }
}