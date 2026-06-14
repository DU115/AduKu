package com.unionbiz.admin.modules.product.service;

import com.unionbiz.admin.modules.product.dto.ProductDTO;
import com.unionbiz.admin.modules.product.dto.ProductQueryDTO;
import com.unionbiz.admin.modules.product.vo.ProductVO;
import com.unionbiz.common.dto.PageResult;
import com.unionbiz.common.dto.R;

import java.util.List;

/**
 * 商品管理服务接口
 *
 * @author UnionBiz Team
 */
public interface ProductService {

    /**
     * 分页查询商品列表
     *
     * @param queryDTO 查询条件
     * @return 商品分页结果
     */
    R<PageResult<ProductVO>> listProducts(ProductQueryDTO queryDTO);

    /**
     * 根据ID查询商品详情
     *
     * @param id 商品ID
     * @return 商品详情
     */
    ProductVO getProductById(Long id);

    /**
     * 创建商品
     *
     * @param dto 商品信息
     * @return 商品ID
     */
    Long createProduct(ProductDTO dto);

    /**
     * 更新商品
     *
     * @param id  商品ID
     * @param dto 商品信息
     */
    void updateProduct(Long id, ProductDTO dto);

    /**
     * 删除商品
     *
     * @param id 商品ID
     */
    void deleteProduct(Long id);

    /**
     * 商品审核
     *
     * @param id     商品ID
     * @param isShow 上架状态
     */
    void auditProduct(Long id, Integer isShow);

    /**
     * 批量审核商品
     *
     * @param ids    商品ID列表
     * @param isShow 上架状态
     */
    void batchAudit(List<Long> ids, Integer isShow);

    /**
     * 批量删除商品
     *
     * @param ids 商品ID列表
     */
    void batchDelete(List<Long> ids);
}
