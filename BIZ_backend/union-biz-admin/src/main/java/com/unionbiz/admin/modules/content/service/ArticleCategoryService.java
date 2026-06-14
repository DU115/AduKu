package com.unionbiz.admin.modules.content.service;

import com.unionbiz.admin.modules.content.dto.ArticleCategoryDTO;
import com.unionbiz.admin.modules.content.vo.ArticleCategoryVO;
import com.unionbiz.common.dto.R;

import java.util.List;

/**
 * 文章分类服务接口
 *
 * @author UnionBiz Team
 */
public interface ArticleCategoryService {

    /**
     * 查询文章分类列表
     *
     * @param name   分类名称（可选）
     * @param isShow 显示状态（可选）
     * @return 分类列表
     */
    R<List<ArticleCategoryVO>> listCategories(String name, Integer isShow);

    /**
     * 根据ID查询分类详情
     *
     * @param id 分类ID
     * @return 分类详情
     */
    ArticleCategoryVO getCategoryById(Long id);

    /**
     * 创建分类
     *
     * @param dto 分类信息
     * @return 分类ID
     */
    Long createCategory(ArticleCategoryDTO dto);

    /**
     * 更新分类
     *
     * @param id  分类ID
     * @param dto 分类信息
     */
    void updateCategory(Long id, ArticleCategoryDTO dto);

    /**
     * 删除分类
     *
     * @param id 分类ID
     */
    void deleteCategory(Long id);
}
