package com.unionbiz.admin.modules.decoration.service;

import com.unionbiz.admin.modules.decoration.dto.PageTemplateDTO;
import com.unionbiz.admin.modules.decoration.vo.PageTemplateVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;

import java.util.List;

/**
 * 页面模板管理服务接口
 *
 * @author UnionBiz Team
 */
public interface PageTemplateService {

    /**
     * 分页查询页面模板列表
     *
     * @param pageParam 分页参数
     * @param name      模板名称（可选）
     * @param type      模板类型（可选）
     * @param status    状态（可选）
     * @return 页面模板列表
     */
    R<List<PageTemplateVO>> listTemplates(PageParam pageParam, String name, String type, Integer status);

    /**
     * 根据ID查询页面模板详情
     *
     * @param id 模板ID
     * @return 页面模板详情
     */
    PageTemplateVO getTemplateById(Long id);

    /**
     * 创建页面模板（JSON格式存储组件配置）
     *
     * @param dto 页面模板信息
     * @return 模板ID
     */
    Long createTemplate(PageTemplateDTO dto);

    /**
     * 更新页面模板
     *
     * @param id  模板ID
     * @param dto 页面模板信息
     */
    void updateTemplate(Long id, PageTemplateDTO dto);

    /**
     * 删除页面模板
     *
     * @param id 模板ID
     */
    void deleteTemplate(Long id);

    /**
     * 发布页面模板
     *
     * @param id 模板ID
     */
    void publishTemplate(Long id);

    /**
     * 取消发布页面模板（恢复为草稿）
     *
     * @param id 模板ID
     */
    void unpublishTemplate(Long id);
}