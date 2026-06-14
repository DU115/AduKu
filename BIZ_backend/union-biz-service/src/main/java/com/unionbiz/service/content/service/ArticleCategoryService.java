package com.unionbiz.service.content.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.content.entity.ArticleCategory;
import com.unionbiz.service.content.mapper.ArticleCategoryMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 文章分类服务层
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
public class ArticleCategoryService extends ServiceImpl<ArticleCategoryMapper, ArticleCategory> {

    /**
     * 获取全部文章分类
     *
     * @return 分类列表
     */
    public List<ArticleCategory> getAllCategories() {
        return list(new LambdaQueryWrapper<ArticleCategory>()
                .orderByAsc(ArticleCategory::getSort)
                .orderByAsc(ArticleCategory::getId));
    }

    /**
     * 新增文章分类
     */
    public void addCategory(ArticleCategory category) {
        save(category);
        log.info("新增文章分类成功，categoryId: {}, name: {}", category.getId(), category.getName());
    }

    /**
     * 修改文章分类
     */
    public void updateCategory(ArticleCategory category) {
        if (category.getId() == null) {
            throw new BusinessException("分类ID不能为空");
        }
        updateById(category);
        log.info("修改文章分类成功，categoryId: {}", category.getId());
    }

    /**
     * 删除文章分类
     */
    public void deleteCategory(Long categoryId) {
        if (categoryId == null) {
            throw new BusinessException("分类ID不能为空");
        }
        removeById(categoryId);
        log.info("删除文章分类成功，categoryId: {}", categoryId);
    }
}