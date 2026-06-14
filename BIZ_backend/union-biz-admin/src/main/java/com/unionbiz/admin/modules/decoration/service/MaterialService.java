package com.unionbiz.admin.modules.decoration.service;

import com.unionbiz.admin.modules.decoration.dto.MaterialDTO;
import com.unionbiz.admin.modules.decoration.vo.MaterialVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;

import java.util.List;

/**
 * 素材管理服务接口
 *
 * @author UnionBiz Team
 */
public interface MaterialService {

    /**
     * 分页查询素材列表
     *
     * @param pageParam  分页参数
     * @param categoryId 素材分类ID（可选）
     * @param name       素材名称（可选）
     * @param type       素材类型（可选）
     * @return 素材列表
     */
    R<List<MaterialVO>> listMaterials(PageParam pageParam, Long categoryId, String name, String type);

    /**
     * 根据ID查询素材详情
     *
     * @param id 素材ID
     * @return 素材详情
     */
    MaterialVO getMaterialById(Long id);

    /**
     * 创建素材
     *
     * @param dto 素材信息
     * @return 素材ID
     */
    Long createMaterial(MaterialDTO dto);

    /**
     * 更新素材
     *
     * @param id  素材ID
     * @param dto 素材信息
     */
    void updateMaterial(Long id, MaterialDTO dto);

    /**
     * 删除素材
     *
     * @param id 素材ID
     */
    void deleteMaterial(Long id);

    /**
     * 批量删除素材
     *
     * @param ids 素材ID列表
     */
    void batchDeleteMaterials(List<Long> ids);
}