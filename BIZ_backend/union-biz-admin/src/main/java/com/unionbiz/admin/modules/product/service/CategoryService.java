package com.unionbiz.admin.modules.product.service;

import com.unionbiz.admin.modules.product.dto.CategoryDTO;
import com.unionbiz.admin.modules.product.vo.CategoryVO;
import com.unionbiz.common.dto.R;

import java.util.List;

/**
 * 商品分类服务接口
 *
 * @author UnionBiz Team
 */
public interface CategoryService {

    /**
     * 查询分类列表（树形结构）
     *
     * @param name   分类名称（可选）
     * @param status 状态（可选）
     * @return 分类树形列表
     */
    R<List<CategoryVO>> listCategories(String name, Integer status);

    /**
     * 根据ID查询分类详情
     *
     * @param id 分类ID
     * @return 分类详情
     */
    CategoryVO getCategoryById(Long id);

    /**
     * 创建分类
     *
     * @param dto 分类信息
     * @return 分类ID
     */
    Long createCategory(CategoryDTO dto);

    /**
     * 更新分类
     *
     * @param id  分类ID
     * @param dto 分类信息
     */
    void updateCategory(Long id, CategoryDTO dto);

    /**
     * 删除分类
     *
     * @param id 分类ID
     */
    void deleteCategory(Long id);

    /**
     * 修改分类显示状态
     *
     * @param id     分类ID
     * @param isShow 显示状态
     */
    void updateCategoryShow(Long id, Integer isShow);
}
