package com.unionbiz.admin.modules.decoration.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.admin.modules.decoration.dto.MaterialDTO;
import com.unionbiz.admin.modules.decoration.service.MaterialService;
import com.unionbiz.admin.modules.decoration.vo.MaterialVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.common.enums.ResultCodeEnum;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.decoration.entity.Material;
import com.unionbiz.service.decoration.entity.MaterialCategory;
import com.unionbiz.service.decoration.mapper.MaterialCategoryMapper;
import com.unionbiz.service.decoration.mapper.MaterialMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 素材管理服务实现类
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MaterialServiceImpl implements MaterialService {

    private final MaterialMapper materialMapper;
    private final MaterialCategoryMapper materialCategoryMapper;

    @Override
    public R<List<MaterialVO>> listMaterials(PageParam pageParam, Long categoryId, String name, String type) {
        LambdaQueryWrapper<Material> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(categoryId != null, Material::getCategoryId, categoryId);
        wrapper.like(name != null && !name.isEmpty(), Material::getName, name);
        wrapper.eq(type != null && !type.isEmpty(), Material::getType, type);
        wrapper.orderByDesc(Material::getCreateTime);

        Page<Material> page = new Page<>(pageParam.getPageNum(), pageParam.getPageSize());
        Page<Material> result = materialMapper.selectPage(page, wrapper);

        List<MaterialVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        return R.ok(voList);
    }

    @Override
    public MaterialVO getMaterialById(Long id) {
        Material material = materialMapper.selectById(id);
        if (material == null) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "素材不存在");
        }
        return convertToVO(material);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createMaterial(MaterialDTO dto) {
        Material material = new Material();
        material.setCategoryId(dto.getCategoryId());
        material.setName(dto.getName());
        material.setType(dto.getType());
        material.setUrl(dto.getUrl());
        material.setSize(dto.getSize());
        materialMapper.insert(material);

        log.info("创建素材成功，素材ID: {}, 名称: {}", material.getId(), material.getName());
        return material.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMaterial(Long id, MaterialDTO dto) {
        Material material = materialMapper.selectById(id);
        if (material == null) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "素材不存在");
        }

        material.setCategoryId(dto.getCategoryId());
        material.setName(dto.getName());
        material.setType(dto.getType());
        material.setUrl(dto.getUrl());
        material.setSize(dto.getSize());
        materialMapper.updateById(material);

        log.info("更新素材成功，素材ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteMaterial(Long id) {
        Material material = materialMapper.selectById(id);
        if (material == null) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "素材不存在");
        }
        materialMapper.deleteById(id);
        log.info("删除素材成功，素材ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDeleteMaterials(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        materialMapper.deleteBatchIds(ids);
        log.info("批量删除素材成功，数量: {}", ids.size());
    }

    /**
     * 实体转VO
     */
    private MaterialVO convertToVO(Material material) {
        MaterialVO vo = MaterialVO.builder()
                .id(material.getId())
                .categoryId(material.getCategoryId())
                .name(material.getName())
                .type(material.getType())
                .url(material.getUrl())
                .size(material.getSize())
                .createTime(material.getCreateTime())
                .build();

        // 查询分类名称
        if (material.getCategoryId() != null) {
            MaterialCategory category = materialCategoryMapper.selectById(material.getCategoryId());
            if (category != null) {
                vo.setCategoryName(category.getName());
            }
        }
        return vo;
    }
}