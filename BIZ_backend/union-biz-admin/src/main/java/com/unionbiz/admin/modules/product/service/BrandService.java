package com.unionbiz.admin.modules.product.service;

import com.unionbiz.admin.modules.product.dto.BrandDTO;
import com.unionbiz.admin.modules.product.vo.BrandVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;

import java.util.List;

/**
 * 品牌管理服务接口
 *
 * @author UnionBiz Team
 */
public interface BrandService {

    /**
     * 分页查询品牌列表
     *
     * @param pageParam 分页参数
     * @param name      品牌名称（可选）
     * @param isShow    显示状态（可选）
     * @return 品牌列表
     */
    R<List<BrandVO>> listBrands(PageParam pageParam, String name, Integer isShow);

    /**
     * 根据ID查询品牌详情
     *
     * @param id 品牌ID
     * @return 品牌详情
     */
    BrandVO getBrandById(Long id);

    /**
     * 创建品牌
     *
     * @param dto 品牌信息
     * @return 品牌ID
     */
    Long createBrand(BrandDTO dto);

    /**
     * 更新品牌
     *
     * @param id  品牌ID
     * @param dto 品牌信息
     */
    void updateBrand(Long id, BrandDTO dto);

    /**
     * 删除品牌
     *
     * @param id 品牌ID
     */
    void deleteBrand(Long id);
}
