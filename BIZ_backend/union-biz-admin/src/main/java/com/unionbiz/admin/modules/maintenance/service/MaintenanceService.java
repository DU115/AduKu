package com.unionbiz.admin.modules.maintenance.service;

import com.unionbiz.admin.modules.maintenance.dto.ConfigCategoryDTO;
import com.unionbiz.admin.modules.maintenance.dto.ConfigGroupDTO;
import com.unionbiz.admin.modules.maintenance.dto.ExpressCompanyDTO;
import com.unionbiz.admin.modules.maintenance.dto.FormConfigDTO;
import com.unionbiz.admin.modules.maintenance.vo.ConfigCategoryVO;
import com.unionbiz.admin.modules.maintenance.vo.ConfigGroupVO;
import com.unionbiz.admin.modules.maintenance.vo.ExpressCompanyVO;
import com.unionbiz.admin.modules.maintenance.vo.FormConfigVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;

import java.util.List;

/**
 * 维护管理模块统一服务接口
 * <p>包含：物流公司管理、配置分类管理、组合数据管理、表单配置管理</p>
 *
 * @author UnionBiz Team
 */
public interface MaintenanceService {

    // ==================== 物流公司管理 ====================

    /**
     * 分页查询物流公司列表
     */
    R<List<ExpressCompanyVO>> listExpressCompanies(PageParam pageParam, String name, Integer status);

    /**
     * 查询全部启用的物流公司（下拉选择用）
     */
    List<ExpressCompanyVO> listAllEnabledExpressCompanies();

    /**
     * 根据ID查询物流公司详情
     */
    ExpressCompanyVO getExpressCompanyById(Long id);

    /**
     * 创建物流公司
     */
    Long createExpressCompany(ExpressCompanyDTO dto);

    /**
     * 更新物流公司
     */
    void updateExpressCompany(Long id, ExpressCompanyDTO dto);

    /**
     * 删除物流公司
     */
    void deleteExpressCompany(Long id);

    // ==================== 配置分类管理 ====================

    /**
     * 分页查询配置分类列表
     */
    R<List<ConfigCategoryVO>> listConfigCategories(PageParam pageParam, String name, Integer status);

    /**
     * 查询全部配置分类（下拉选择用）
     */
    List<ConfigCategoryVO> listAllConfigCategories();

    /**
     * 根据ID查询配置分类详情
     */
    ConfigCategoryVO getConfigCategoryById(Long id);

    /**
     * 创建配置分类
     */
    Long createConfigCategory(ConfigCategoryDTO dto);

    /**
     * 更新配置分类
     */
    void updateConfigCategory(Long id, ConfigCategoryDTO dto);

    /**
     * 删除配置分类
     */
    void deleteConfigCategory(Long id);

    // ==================== 组合数据管理 ====================

    /**
     * 分页查询组合数据列表
     */
    R<List<ConfigGroupVO>> listConfigGroups(PageParam pageParam, Long categoryId, String name, Integer status);

    /**
     * 根据编码查询组合数据
     */
    ConfigGroupVO getConfigGroupByCode(String code);

    /**
     * 根据ID查询组合数据详情
     */
    ConfigGroupVO getConfigGroupById(Long id);

    /**
     * 创建组合数据
     */
    Long createConfigGroup(ConfigGroupDTO dto);

    /**
     * 更新组合数据
     */
    void updateConfigGroup(Long id, ConfigGroupDTO dto);

    /**
     * 删除组合数据
     */
    void deleteConfigGroup(Long id);

    // ==================== 表单配置管理 ====================

    /**
     * 分页查询表单配置列表
     */
    R<List<FormConfigVO>> listFormConfigs(PageParam pageParam, String name, Integer status);

    /**
     * 根据编码查询表单配置
     */
    FormConfigVO getFormConfigByCode(String code);

    /**
     * 根据ID查询表单配置详情
     */
    FormConfigVO getFormConfigById(Long id);

    /**
     * 创建表单配置
     */
    Long createFormConfig(FormConfigDTO dto);

    /**
     * 更新表单配置
     */
    void updateFormConfig(Long id, FormConfigDTO dto);

    /**
     * 删除表单配置
     */
    void deleteFormConfig(Long id);
}