package com.unionbiz.admin.modules.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.unionbiz.admin.modules.system.dto.FreightRegionDTO;
import com.unionbiz.admin.modules.system.dto.FreightTemplateDTO;
import com.unionbiz.admin.modules.system.service.FreightTemplateService;
import com.unionbiz.admin.modules.system.vo.FreightRegionVO;
import com.unionbiz.admin.modules.system.vo.FreightTemplateVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.common.enums.ResultCodeEnum;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.system.entity.FreightTemplate;
import com.unionbiz.service.system.entity.FreightTemplateRegion;
import com.unionbiz.service.system.mapper.FreightTemplateMapper;
import com.unionbiz.service.system.mapper.FreightTemplateRegionMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 运费模板管理服务实现类
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FreightTemplateServiceImpl implements FreightTemplateService {

    private final FreightTemplateMapper freightTemplateMapper;
    private final FreightTemplateRegionMapper freightTemplateRegionMapper;
    private final ObjectMapper objectMapper;

    @Override
    public R<List<FreightTemplateVO>> listTemplates(PageParam pageParam, String name, Integer status) {
        LambdaQueryWrapper<FreightTemplate> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null && !name.isEmpty(), FreightTemplate::getName, name);
        wrapper.eq(status != null, FreightTemplate::getStatus, status);
        wrapper.eq(FreightTemplate::getDelFlag, 0);
        wrapper.orderByAsc(FreightTemplate::getSort);

        Page<FreightTemplate> page = new Page<>(pageParam.getPageNum(), pageParam.getPageSize());
        Page<FreightTemplate> result = freightTemplateMapper.selectPage(page, wrapper);

        List<FreightTemplateVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        return R.ok(voList);
    }

    @Override
    public FreightTemplateVO getTemplateById(Long id) {
        FreightTemplate template = freightTemplateMapper.selectById(id);
        if (template == null || template.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "运费模板不存在");
        }
        FreightTemplateVO vo = convertToVO(template);
        // 加载地区运费
        vo.setRegions(loadRegions(id));
        return vo;
    }

    @Override
    public List<FreightTemplateVO> listAllEnabled() {
        List<FreightTemplate> list = freightTemplateMapper.selectList(
                new LambdaQueryWrapper<FreightTemplate>()
                        .eq(FreightTemplate::getStatus, 1)
                        .eq(FreightTemplate::getDelFlag, 0)
                        .orderByAsc(FreightTemplate::getSort));
        return list.stream().map(this::convertToVO).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createTemplate(FreightTemplateDTO dto) {
        FreightTemplate template = new FreightTemplate();
        template.setName(dto.getName());
        template.setType(dto.getType());
        template.setFirstAmount(dto.getFirstAmount());
        template.setFirstPrice(dto.getFirstPrice());
        template.setAdditionalAmount(dto.getAdditionalAmount());
        template.setAdditionalPrice(dto.getAdditionalPrice());
        template.setIsFree(dto.getIsFree() != null ? dto.getIsFree() : 0);
        template.setFreeAmount(dto.getFreeAmount());
        template.setSort(dto.getSort() != null ? dto.getSort() : 0);
        template.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        template.setDelFlag(0);
        freightTemplateMapper.insert(template);

        // 保存地区运费
        if (dto.getRegions() != null && !dto.getRegions().isEmpty()) {
            saveRegions(template.getId(), dto.getRegions());
        }

        log.info("创建运费模板成功，模板ID: {}, 名称: {}", template.getId(), template.getName());
        return template.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTemplate(Long id, FreightTemplateDTO dto) {
        FreightTemplate template = freightTemplateMapper.selectById(id);
        if (template == null || template.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "运费模板不存在");
        }

        template.setName(dto.getName());
        template.setType(dto.getType());
        template.setFirstAmount(dto.getFirstAmount());
        template.setFirstPrice(dto.getFirstPrice());
        template.setAdditionalAmount(dto.getAdditionalAmount());
        template.setAdditionalPrice(dto.getAdditionalPrice());
        template.setIsFree(dto.getIsFree());
        template.setFreeAmount(dto.getFreeAmount());
        template.setSort(dto.getSort());
        template.setStatus(dto.getStatus());
        freightTemplateMapper.updateById(template);

        // 删除旧地区运费，重新保存
        freightTemplateRegionMapper.delete(
                new LambdaQueryWrapper<FreightTemplateRegion>()
                        .eq(FreightTemplateRegion::getTemplateId, id));
        if (dto.getRegions() != null && !dto.getRegions().isEmpty()) {
            saveRegions(id, dto.getRegions());
        }

        log.info("更新运费模板成功，模板ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTemplate(Long id) {
        FreightTemplate template = freightTemplateMapper.selectById(id);
        if (template == null || template.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "运费模板不存在");
        }
        // 使用 deleteById 让 MyBatis-Plus @TableLogic 正确处理逻辑删除
        freightTemplateMapper.deleteById(id);
        // 同时删除关联的地区运费
        freightTemplateRegionMapper.delete(
                new LambdaQueryWrapper<FreightTemplateRegion>()
                        .eq(FreightTemplateRegion::getTemplateId, id));
        log.info("删除运费模板成功，模板ID: {}", id);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        FreightTemplate template = freightTemplateMapper.selectById(id);
        if (template == null || template.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "运费模板不存在");
        }
        template.setStatus(status);
        freightTemplateMapper.updateById(template);
        log.info("修改运费模板状态，模板ID: {}, 状态: {}", id, status);
    }

    /**
     * 保存地区运费配置
     */
    private void saveRegions(Long templateId, List<FreightRegionDTO> regions) {
        for (FreightRegionDTO regionDTO : regions) {
            FreightTemplateRegion region = new FreightTemplateRegion();
            region.setTemplateId(templateId);
            try {
                region.setRegionNames(objectMapper.writeValueAsString(regionDTO.getRegionNames()));
            } catch (Exception e) {
                log.error("序列化地区名称失败", e);
                region.setRegionNames("[]");
            }
            region.setFirstAmount(regionDTO.getFirstAmount());
            region.setFirstPrice(regionDTO.getFirstPrice());
            region.setAdditionalAmount(regionDTO.getAdditionalAmount());
            region.setAdditionalPrice(regionDTO.getAdditionalPrice());
            freightTemplateRegionMapper.insert(region);
        }
    }

    /**
     * 加载运费模板的地区运费配置
     */
    private List<FreightRegionVO> loadRegions(Long templateId) {
        List<FreightTemplateRegion> regions = freightTemplateRegionMapper.selectList(
                new LambdaQueryWrapper<FreightTemplateRegion>()
                        .eq(FreightTemplateRegion::getTemplateId, templateId));
        return regions.stream().map(r -> {
            FreightRegionVO vo = FreightRegionVO.builder()
                    .id(r.getId())
                    .templateId(r.getTemplateId())
                    .firstAmount(r.getFirstAmount())
                    .firstPrice(r.getFirstPrice())
                    .additionalAmount(r.getAdditionalAmount())
                    .additionalPrice(r.getAdditionalPrice())
                    .build();
            try {
                List<String> names = objectMapper.readValue(r.getRegionNames(), new TypeReference<List<String>>() {});
                vo.setRegionNames(names);
            } catch (Exception e) {
                vo.setRegionNames(new ArrayList<>());
            }
            return vo;
        }).collect(Collectors.toList());
    }

    /**
     * 实体转VO
     */
    private FreightTemplateVO convertToVO(FreightTemplate template) {
        return FreightTemplateVO.builder()
                .id(template.getId())
                .name(template.getName())
                .type(template.getType())
                .firstAmount(template.getFirstAmount())
                .firstPrice(template.getFirstPrice())
                .additionalAmount(template.getAdditionalAmount())
                .additionalPrice(template.getAdditionalPrice())
                .isFree(template.getIsFree())
                .freeAmount(template.getFreeAmount())
                .sort(template.getSort())
                .status(template.getStatus())
                .createTime(template.getCreateTime())
                .build();
    }
}