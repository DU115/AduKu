package com.unionbiz.admin.modules.system.service;

import com.unionbiz.admin.modules.system.dto.VerifierDTO;
import com.unionbiz.admin.modules.system.vo.VerifierVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;

import java.util.List;

/**
 * 核销员管理服务接口
 *
 * @author UnionBiz Team
 */
public interface VerifierService {

    /**
     * 分页查询核销员列表
     *
     * @param pageParam     分页参数
     * @param name          核销员姓名（可选）
     * @param pickupPointId 所属提货点ID（可选）
     * @param status        状态（可选）
     * @return 核销员列表
     */
    R<List<VerifierVO>> listVerifiers(PageParam pageParam, String name, Long pickupPointId, Integer status);

    /**
     * 根据ID查询核销员详情
     *
     * @param id 核销员ID
     * @return 核销员详情
     */
    VerifierVO getVerifierById(Long id);

    /**
     * 查询全部启用的核销员
     *
     * @param pickupPointId 所属提货点ID（可选）
     * @return 核销员列表
     */
    List<VerifierVO> listAllEnabled(Long pickupPointId);

    /**
     * 创建核销员
     *
     * @param dto 核销员信息
     * @return 核销员ID
     */
    Long createVerifier(VerifierDTO dto);

    /**
     * 更新核销员
     *
     * @param id  核销员ID
     * @param dto 核销员信息
     */
    void updateVerifier(Long id, VerifierDTO dto);

    /**
     * 删除核销员
     *
     * @param id 核销员ID
     */
    void deleteVerifier(Long id);

    /**
     * 修改核销员状态
     *
     * @param id     核销员ID
     * @param status 状态
     */
    void updateStatus(Long id, Integer status);
}