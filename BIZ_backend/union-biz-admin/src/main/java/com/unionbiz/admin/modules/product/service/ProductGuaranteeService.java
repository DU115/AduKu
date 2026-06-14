package com.unionbiz.admin.modules.product.service;

import com.unionbiz.admin.modules.product.dto.ProductGuaranteeDTO;
import com.unionbiz.admin.modules.product.vo.ProductGuaranteeVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;

import java.util.List;

/**
 * 商品保障服务管理接口
 *
 * @author UnionBiz Team
 */
public interface ProductGuaranteeService {

    /**
     * 分页查询保障服务列表
     *
     * @param pageParam 分页参数
     * @param name      服务名称（可选）
     * @param status    状态（可选）
     * @return 保障服务列表
     */
    R<List<ProductGuaranteeVO>> listGuarantees(PageParam pageParam, String name, Integer status);

    /**
     * 根据ID查询保障服务详情
     *
     * @param id 保障服务ID
     * @return 保障服务详情
     */
    ProductGuaranteeVO getGuaranteeById(Long id);

    /**
     * 创建保障服务
     *
     * @param dto 保障服务信息
     * @return 保障服务ID
     */
    Long createGuarantee(ProductGuaranteeDTO dto);

    /**
     * 更新保障服务
     *
     * @param id  保障服务ID
     * @param dto 保障服务信息
     */
    void updateGuarantee(Long id, ProductGuaranteeDTO dto);

    /**
     * 删除保障服务
     *
     * @param id 保障服务ID
     */
    void deleteGuarantee(Long id);

    /**
     * 更新保障服务状态
     *
     * @param id     保障服务ID
     * @param status 状态：0-禁用，1-启用
     */
    void updateStatus(Long id, Integer status);

    /**
     * 获取所有启用的保障服务（不分页）
     *
     * @return 保障服务列表
     */
    List<ProductGuaranteeVO> listAllEnabled();
}