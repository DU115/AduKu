package com.unionbiz.admin.modules.system.service;

import com.unionbiz.admin.modules.system.dto.FreightTemplateDTO;
import com.unionbiz.admin.modules.system.vo.FreightTemplateVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;

import java.util.List;

/**
 * 运费模板管理服务接口
 *
 * @author UnionBiz Team
 */
public interface FreightTemplateService {

    /**
     * 分页查询运费模板列表
     *
     * @param pageParam 分页参数
     * @param name      模板名称（可选）
     * @param status    状态（可选）
     * @return 运费模板列表
     */
    R<List<FreightTemplateVO>> listTemplates(PageParam pageParam, String name, Integer status);

    /**
     * 根据ID查询运费模板详情（含地区运费）
     *
     * @param id 模板ID
     * @return 运费模板详情
     */
    FreightTemplateVO getTemplateById(Long id);

    /**
     * 查询全部启用的运费模板（下拉选择用）
     *
     * @return 运费模板列表
     */
    List<FreightTemplateVO> listAllEnabled();

    /**
     * 创建运费模板
     *
     * @param dto 运费模板信息
     * @return 模板ID
     */
    Long createTemplate(FreightTemplateDTO dto);

    /**
     * 更新运费模板
     *
     * @param id  模板ID
     * @param dto 运费模板信息
     */
    void updateTemplate(Long id, FreightTemplateDTO dto);

    /**
     * 删除运费模板
     *
     * @param id 模板ID
     */
    void deleteTemplate(Long id);

    /**
     * 修改运费模板状态
     *
     * @param id     模板ID
     * @param status 状态
     */
    void updateStatus(Long id, Integer status);
}