package com.unionbiz.admin.modules.decoration.service;

import com.unionbiz.admin.modules.decoration.dto.MaterialCategoryDTO;
import com.unionbiz.admin.modules.decoration.vo.MaterialCategoryVO;
import com.unionbiz.common.dto.R;

import java.util.List;

/**
 * 素材分类管理服务接口
 *
 * @author UnionBiz Team
 */
public interface MaterialCategoryService {

    /**
     * 查询素材分类树形列表
     *
     * @return 分类树形结构
     */
    R<List<MaterialCategoryVO>> listCategoryTree();

    /**
     * 查询全部素材分类（平铺列表）
     *
     * @return 分类列表
     */
    List<MaterialCategoryVO> listAllCategories();

    /**
     * 根据ID查询素材分类详情
     *
     * @param id 分类ID
     * @return 分类详情
     */
    MaterialCategoryVO getCategoryById(Long id);

    /**
     * 创建素材分类
     *
     * @param dto 分类信息
     * @return 分类ID
     */
    Long createCategory(MaterialCategoryDTO dto);

    /**
     * 更新素材分类
     *
     * @param id  分类ID
     * @param dto 分类信息
     */
    void updateCategory(Long id, MaterialCategoryDTO dto);

    /**
     * 删除素材分类
     *
     * @param id 分类ID
     */
    void deleteCategory(Long id);
}