package com.unionbiz.admin.modules.decoration.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.admin.modules.decoration.dto.PageTemplateDTO;
import com.unionbiz.admin.modules.decoration.service.PageTemplateService;
import com.unionbiz.admin.modules.decoration.vo.PageTemplateVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.common.enums.ResultCodeEnum;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.decoration.entity.PageTemplate;
import com.unionbiz.service.decoration.mapper.PageTemplateMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 页面模板管理服务实现类
 * <p>利用MySQL 8.0 JSON特性存储组件配置</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PageTemplateServiceImpl implements PageTemplateService {

    private final PageTemplateMapper pageTemplateMapper;

    @Override
    public R<List<PageTemplateVO>> listTemplates(PageParam pageParam, String name, String type, Integer status) {
        LambdaQueryWrapper<PageTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null && !name.isEmpty(), PageTemplate::getName, name);
        wrapper.eq(type != null && !type.isEmpty(), PageTemplate::getType, type);
        wrapper.eq(status != null, PageTemplate::getStatus, status);
        wrapper.orderByDesc(PageTemplate::getCreateTime);

        Page<PageTemplate> page = new Page<>(pageParam.getPageNum(), pageParam.getPageSize());
        Page<PageTemplate> result = pageTemplateMapper.selectPage(page, wrapper);

        List<PageTemplateVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        return R.ok(voList);
    }

    @Override
    public PageTemplateVO getTemplateById(Long id) {
        PageTemplate template = pageTemplateMapper.selectById(id);
        if (template == null) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "页面模板不存在");
        }
        return convertToVO(template);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createTemplate(PageTemplateDTO dto) {
        PageTemplate template = new PageTemplate();
        template.setName(dto.getName());
        template.setType(dto.getType());
        template.setContent(dto.getContent());
        template.setStatus(dto.getStatus() != null ? dto.getStatus() : 0);
        pageTemplateMapper.insert(template);

        log.info("创建页面模板成功，模板ID: {}, 名称: {}", template.getId(), template.getName());
        return template.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTemplate(Long id, PageTemplateDTO dto) {
        PageTemplate template = pageTemplateMapper.selectById(id);
        if (template == null) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "页面模板不存在");
        }

        template.setName(dto.getName());
        template.setType(dto.getType());
        template.setContent(dto.getContent());
        if (dto.getStatus() != null) {
            template.setStatus(dto.getStatus());
        }
        pageTemplateMapper.updateById(template);

        log.info("更新页面模板成功，模板ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTemplate(Long id) {
        PageTemplate template = pageTemplateMapper.selectById(id);
        if (template == null) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "页面模板不存在");
        }
        pageTemplateMapper.deleteById(id);
        log.info("删除页面模板成功，模板ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishTemplate(Long id) {
        PageTemplate template = pageTemplateMapper.selectById(id);
        if (template == null) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "页面模板不存在");
        }
        template.setStatus(1);
        pageTemplateMapper.updateById(template);
        log.info("发布页面模板成功，模板ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unpublishTemplate(Long id) {
        PageTemplate template = pageTemplateMapper.selectById(id);
        if (template == null) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "页面模板不存在");
        }
        template.setStatus(0);
        pageTemplateMapper.updateById(template);
        log.info("取消发布页面模板成功，模板ID: {}", id);
    }

    /**
     * 实体转VO
     */
    private PageTemplateVO convertToVO(PageTemplate template) {
        return PageTemplateVO.builder()
                .id(template.getId())
                .name(template.getName())
                .type(template.getType())
                .content(template.getContent())
                .status(template.getStatus())
                .createTime(template.getCreateTime())
                .updateTime(template.getUpdateTime())
                .build();
    }
}