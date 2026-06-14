package com.unionbiz.service.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.product.entity.ProductCategory;
import com.unionbiz.service.product.mapper.ProductCategoryMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 商品分类服务层
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
public class CategoryService extends ServiceImpl<ProductCategoryMapper, ProductCategory> {

    /**
     * 获取分类树形结构
     *
     * @return 树形分类列表
     */
    public List<ProductCategory> getCategoryTree() {
        List<ProductCategory> allCategories = list(new LambdaQueryWrapper<ProductCategory>()
                .orderByAsc(ProductCategory::getSort)
                .orderByAsc(ProductCategory::getId));
        return buildTree(allCategories, 0L);
    }

    /**
     * 获取全部分类（平铺）
     *
     * @return 分类列表
     */
    public List<ProductCategory> getAllCategories() {
        return list(new LambdaQueryWrapper<ProductCategory>()
                .orderByAsc(ProductCategory::getSort)
                .orderByAsc(ProductCategory::getId));
    }

    /**
     * 新增分类
     *
     * @param category 分类信息
     */
    public void addCategory(ProductCategory category) {
        save(category);
        log.info("新增分类成功，categoryId: {}, name: {}", category.getId(), category.getName());
    }

    /**
     * 修改分类
     *
     * @param category 分类信息
     */
    public void updateCategory(ProductCategory category) {
        if (category.getId() == null) {
            throw new BusinessException("分类ID不能为空");
        }
        updateById(category);
        log.info("修改分类成功，categoryId: {}", category.getId());
    }

    /**
     * 删除分类
     *
     * @param categoryId 分类ID
     */
    public void deleteCategory(Long categoryId) {
        if (categoryId == null) {
            throw new BusinessException("分类ID不能为空");
        }
        long childCount = count(new LambdaQueryWrapper<ProductCategory>()
                .eq(ProductCategory::getPid, categoryId));
        if (childCount > 0) {
            throw new BusinessException("该分类下有子分类，不能删除");
        }
        removeById(categoryId);
        log.info("删除分类成功，categoryId: {}", categoryId);
    }

    /**
     * 切换分类显示状态
     *
     * @param categoryId 分类ID
     * @param isShow     显示状态
     */
    public void updateShowStatus(Long categoryId, Integer isShow) {
        ProductCategory category = new ProductCategory();
        category.setId(categoryId);
        category.setIsShow(isShow);
        updateById(category);
        log.info("分类{}操作成功，categoryId: {}", isShow == 1 ? "显示" : "隐藏", categoryId);
    }

    /**
     * 构建分类树形结构
     */
    private List<ProductCategory> buildTree(List<ProductCategory> categories, Long parentId) {
        return categories.stream()
                .filter(c -> {
                    if (parentId == 0L) {
                        return c.getPid() == null || c.getPid() == 0;
                    }
                    return parentId.equals(c.getPid());
                })
                .peek(c -> c.setChildren(buildTree(categories, c.getId())))
                .collect(Collectors.toList());
    }
}