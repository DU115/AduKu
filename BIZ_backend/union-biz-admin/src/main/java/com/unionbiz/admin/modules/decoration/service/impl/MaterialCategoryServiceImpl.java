package com.unionbiz.admin.modules.decoration.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.unionbiz.admin.modules.decoration.dto.MaterialCategoryDTO;
import com.unionbiz.admin.modules.decoration.service.MaterialCategoryService;
import com.unionbiz.admin.modules.decoration.vo.MaterialCategoryVO;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 素材分类管理服务实现类
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MaterialCategoryServiceImpl implements MaterialCategoryService {

    private final MaterialCategoryMapper materialCategoryMapper;
    private final MaterialMapper materialMapper;

    @Override
    public R<List<MaterialCategoryVO>> listCategoryTree() {
        List<MaterialCategory> allCategories = materialCategoryMapper.selectList(
                new LambdaQueryWrapper<MaterialCategory>()
                        .orderByAsc(MaterialCategory::getSort)
                        .orderByDesc(MaterialCategory::getCreateTime));
        List<MaterialCategoryVO> voList = allCategories.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        return R.ok(buildTree(voList, 0L));
    }

    @Override
    public List<MaterialCategoryVO> listAllCategories() {
        List<MaterialCategory> allCategories = materialCategoryMapper.selectList(
                new LambdaQueryWrapper<MaterialCategory>()
                        .orderByAsc(MaterialCategory::getSort)
                        .orderByDesc(MaterialCategory::getCreateTime));
        return allCategories.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public MaterialCategoryVO getCategoryById(Long id) {
        MaterialCategory category = materialCategoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "素材分类不存在");
        }
        return convertToVO(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createCategory(MaterialCategoryDTO dto) {
        // 验证父分类是否存在
        if (dto.getPid() != null && dto.getPid() > 0) {
            MaterialCategory parent = materialCategoryMapper.selectById(dto.getPid());
            if (parent == null) {
                throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "父分类不存在");
            }
        }

        MaterialCategory category = new MaterialCategory();
        category.setPid(dto.getPid() != null ? dto.getPid() : 0L);
        category.setName(dto.getName());
        category.setSort(dto.getSort() != null ? dto.getSort() : 0);
        materialCategoryMapper.insert(category);

        log.info("创建素材分类成功，分类ID: {}, 名称: {}", category.getId(), category.getName());
        return category.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCategory(Long id, MaterialCategoryDTO dto) {
        MaterialCategory category = materialCategoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "素材分类不存在");
        }

        // 验证父分类不能是自己
        if (dto.getPid() != null && dto.getPid().equals(id)) {
            throw new BusinessException(ResultCodeEnum.OPERATION_FAILED, "父分类不能是自己");
        }

        category.setPid(dto.getPid() != null ? dto.getPid() : 0L);
        category.setName(dto.getName());
        category.setSort(dto.getSort() != null ? dto.getSort() : 0);
        materialCategoryMapper.updateById(category);

        log.info("更新素材分类成功，分类ID: {}", id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCategory(Long id) {
        MaterialCategory category = materialCategoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "素材分类不存在");
        }

        // 检查是否有子分类
        long childCount = materialCategoryMapper.selectCount(
                new LambdaQueryWrapper<MaterialCategory>().eq(MaterialCategory::getPid, id));
        if (childCount > 0) {
            throw new BusinessException(ResultCodeEnum.OPERATION_FAILED, "该分类下存在子分类，无法删除");
        }

        // 检查是否有关联素材
        long materialCount = materialMapper.selectCount(
                new LambdaQueryWrapper<Material>().eq(Material::getCategoryId, id));
        if (materialCount > 0) {
            throw new BusinessException(ResultCodeEnum.OPERATION_FAILED, "该分类下存在素材，无法删除");
        }

        materialCategoryMapper.deleteById(id);
        log.info("删除素材分类成功，分类ID: {}", id);
    }

    /**
     * 构建树形结构
     */
    private List<MaterialCategoryVO> buildTree(List<MaterialCategoryVO> allCategories, Long parentId) {
        // 按pid分组
        Map<Long, List<MaterialCategoryVO>> pidGroupMap = allCategories.stream()
                .collect(Collectors.groupingBy(c -> c.getPid() != null ? c.getPid() : 0L));
        return buildTreeRecursive(pidGroupMap, parentId);
    }

    private List<MaterialCategoryVO> buildTreeRecursive(Map<Long, List<MaterialCategoryVO>> pidGroupMap, Long parentId) {
        List<MaterialCategoryVO> children = pidGroupMap.getOrDefault(parentId, new ArrayList<>());
        for (MaterialCategoryVO child : children) {
            child.setChildren(buildTreeRecursive(pidGroupMap, child.getId()));
        }
        return children;
    }

    /**
     * 实体转VO
     */
    private MaterialCategoryVO convertToVO(MaterialCategory category) {
        return MaterialCategoryVO.builder()
                .id(category.getId())
                .pid(category.getPid())
                .name(category.getName())
                .sort(category.getSort())
                .createTime(category.getCreateTime())
                .build();
    }
}