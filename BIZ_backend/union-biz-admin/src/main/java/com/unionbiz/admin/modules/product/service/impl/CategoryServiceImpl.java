package com.unionbiz.admin.modules.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.unionbiz.admin.modules.product.dto.CategoryDTO;
import com.unionbiz.admin.modules.product.service.CategoryService;
import com.unionbiz.admin.modules.product.vo.CategoryVO;
import com.unionbiz.common.dto.R;
import com.unionbiz.common.enums.ResultCodeEnum;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.product.entity.ProductCategory;
import com.unionbiz.service.product.mapper.ProductCategoryMapper;
import com.unionbiz.service.product.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 商品分类服务实现类
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final ProductCategoryMapper categoryMapper;
    private final ProductMapper productMapper;

    @Override
    public R<List<CategoryVO>> listCategories(String name, Integer status) {
        LambdaQueryWrapper<ProductCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(name != null && !name.isEmpty(), ProductCategory::getName, name);
        wrapper.eq(status != null, ProductCategory::getIsShow, status);
        wrapper.eq(ProductCategory::getDelFlag, 0);
        wrapper.orderByAsc(ProductCategory::getSort);

        List<ProductCategory> allCategories = categoryMapper.selectList(wrapper);
        List<CategoryVO> voList = allCategories.stream().map(this::convertToVO).collect(Collectors.toList());
        return R.ok(buildCategoryTree(voList));
    }

    @Override
    public CategoryVO getCategoryById(Long id) {
        ProductCategory category = categoryMapper.selectById(id);
        if (category == null || category.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.CATEGORY_NOT_FOUND);
        }
        return convertToVO(category);
    }

    @Override
    public Long createCategory(CategoryDTO dto) {
        ProductCategory category = new ProductCategory();
        Long pid = dto.getPid() != null ? dto.getPid() : 0L;
        category.setPid(pid);
        category.setName(dto.getName());
        category.setIcon(dto.getIcon());
        // 根据pid自动计算分类层级：顶级(pid=0)为1级，否则为父级level+1
        if (dto.getLevel() != null) {
            category.setLevel(dto.getLevel());
        } else if (pid == 0L) {
            category.setLevel(1);
        } else {
            ProductCategory parent = categoryMapper.selectById(pid);
            if (parent == null) {
                throw new BusinessException("父分类不存在");
            }
            category.setLevel(Math.min(parent.getLevel() + 1, 3));
        }
        category.setSort(dto.getSort() != null ? dto.getSort() : 0);
        category.setIsShow(dto.getIsShow() != null ? dto.getIsShow() : 1);
        category.setDelFlag(0);
        categoryMapper.insert(category);

        log.info("创建商品分类成功，分类ID: {}, 分类名称: {}", category.getId(), category.getName());
        return category.getId();
    }

    @Override
    public void updateCategory(Long id, CategoryDTO dto) {
        ProductCategory category = categoryMapper.selectById(id);
        if (category == null || category.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.CATEGORY_NOT_FOUND);
        }

        category.setPid(dto.getPid());
        category.setName(dto.getName());
        category.setIcon(dto.getIcon());
        category.setLevel(dto.getLevel());
        category.setSort(dto.getSort());
        category.setIsShow(dto.getIsShow());
        categoryMapper.updateById(category);
        log.info("更新商品分类成功，分类ID: {}", id);
    }

    @Override
    public void deleteCategory(Long id) {
        ProductCategory category = categoryMapper.selectById(id);
        if (category == null || category.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.CATEGORY_NOT_FOUND);
        }

        // 检查是否有子分类
        long childCount = categoryMapper.selectCount(
                new LambdaQueryWrapper<ProductCategory>()
                        .eq(ProductCategory::getPid, id)
                        .eq(ProductCategory::getDelFlag, 0));
        if (childCount > 0) {
            throw new BusinessException(ResultCodeEnum.CATEGORY_HAS_CHILDREN);
        }

        // 检查是否关联商品
        long productCount = productMapper.selectCount(
                new LambdaQueryWrapper<com.unionbiz.service.product.entity.Product>()
                        .eq(com.unionbiz.service.product.entity.Product::getCategoryId, id)
                        .eq(com.unionbiz.service.product.entity.Product::getDelFlag, 0));
        if (productCount > 0) {
            throw new BusinessException(ResultCodeEnum.CATEGORY_HAS_PRODUCTS);
        }

        // 使用 deleteById 让 MyBatis-Plus @TableLogic 正确处理逻辑删除
        categoryMapper.deleteById(id);
        log.info("删除商品分类成功，分类ID: {}", id);
    }

    @Override
    public void updateCategoryShow(Long id, Integer isShow) {
        ProductCategory category = categoryMapper.selectById(id);
        if (category == null || category.getDelFlag() == 1) {
            throw new BusinessException(ResultCodeEnum.CATEGORY_NOT_FOUND);
        }
        category.setIsShow(isShow);
        categoryMapper.updateById(category);
        log.info("修改分类显示状态成功，分类ID: {}, 状态: {}", id, isShow);
    }

    /**
     * 构建分类树形结构
     */
    private List<CategoryVO> buildCategoryTree(List<CategoryVO> allCategories) {
        List<CategoryVO> tree = new ArrayList<>();
        for (CategoryVO category : allCategories) {
            if (category.getPid() == null || category.getPid() == 0) {
                tree.add(category);
            }
        }
        for (CategoryVO root : tree) {
            root.setChildren(findChildren(root.getId(), allCategories));
        }
        return tree;
    }

    private List<CategoryVO> findChildren(Long parentId, List<CategoryVO> allCategories) {
        List<CategoryVO> children = allCategories.stream()
                .filter(c -> parentId.equals(c.getPid()))
                .collect(Collectors.toList());
        for (CategoryVO child : children) {
            child.setChildren(findChildren(child.getId(), allCategories));
        }
        return children.isEmpty() ? null : children;
    }

    private CategoryVO convertToVO(ProductCategory category) {
        return CategoryVO.builder()
                .id(category.getId())
                .pid(category.getPid())
                .name(category.getName())
                .icon(category.getIcon())
                .level(category.getLevel())
                .sort(category.getSort())
                .isShow(category.getIsShow())
                .createTime(category.getCreateTime())
                .build();
    }
}
