package com.unionbiz.admin.modules.system.service;

import com.unionbiz.admin.modules.system.dto.PickupPointDTO;
import com.unionbiz.admin.modules.system.vo.PickupPointVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;

import java.util.List;

/**
 * 提货点管理服务接口
 *
 * @author UnionBiz Team
 */
public interface PickupPointService {

    /**
     * 分页查询提货点列表
     *
     * @param pageParam 分页参数
     * @param name      提货点名称（可选）
     * @param status    状态（可选）
     * @return 提货点列表
     */
    R<List<PickupPointVO>> listPickupPoints(PageParam pageParam, String name, Integer status);

    /**
     * 根据ID查询提货点详情
     *
     * @param id 提货点ID
     * @return 提货点详情
     */
    PickupPointVO getPickupPointById(Long id);

    /**
     * 查询全部启用的提货点
     *
     * @return 提货点列表
     */
    List<PickupPointVO> listAllEnabled();

    /**
     * 创建提货点
     *
     * @param dto 提货点信息
     * @return 提货点ID
     */
    Long createPickupPoint(PickupPointDTO dto);

    /**
     * 更新提货点
     *
     * @param id  提货点ID
     * @param dto 提货点信息
     */
    void updatePickupPoint(Long id, PickupPointDTO dto);

    /**
     * 删除提货点
     *
     * @param id 提货点ID
     */
    void deletePickupPoint(Long id);

    /**
     * 修改提货点状态
     *
     * @param id     提货点ID
     * @param status 状态
     */
    void updateStatus(Long id, Integer status);
}