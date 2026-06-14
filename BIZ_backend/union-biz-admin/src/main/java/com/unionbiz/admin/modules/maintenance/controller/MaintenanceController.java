package com.unionbiz.admin.modules.maintenance.controller;

import com.unionbiz.admin.modules.maintenance.dto.ConfigCategoryDTO;
import com.unionbiz.admin.modules.maintenance.dto.ConfigGroupDTO;
import com.unionbiz.admin.modules.maintenance.dto.ExpressCompanyDTO;
import com.unionbiz.admin.modules.maintenance.dto.FormConfigDTO;
import com.unionbiz.admin.modules.maintenance.service.MaintenanceService;
import com.unionbiz.admin.modules.maintenance.vo.ConfigCategoryVO;
import com.unionbiz.admin.modules.maintenance.vo.ConfigGroupVO;
import com.unionbiz.admin.modules.maintenance.vo.ExpressCompanyVO;
import com.unionbiz.admin.modules.maintenance.vo.FormConfigVO;
import com.unionbiz.admin.security.RequiresPermission;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 维护管理控制器
 * <p>包含：物流公司管理、配置分类管理、组合数据管理、表单配置管理</p>
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/maintenance")
@RequiredArgsConstructor
@Tag(name = "维护管理", description = "物流公司、配置分类、组合数据、表单配置管理接口")
public class MaintenanceController {

    private final MaintenanceService maintenanceService;

    // ==================== 物流公司管理 ====================

    @GetMapping("/express/list")
    @RequiresPermission(value = "maintenance:express:list", description = "物流公司列表查询")
    @Operation(summary = "物流公司列表", description = "分页查询物流公司列表")
    public R<List<ExpressCompanyVO>> listExpress(PageParam pageParam,
                                                  @RequestParam(required = false) String name,
                                                  @RequestParam(required = false) Integer status) {
        return maintenanceService.listExpressCompanies(pageParam, name, status);
    }

    @GetMapping("/express/all")
    @Operation(summary = "全部物流公司", description = "查询全部启用的物流公司（下拉选择用）")
    public R<List<ExpressCompanyVO>> allExpress() {
        return R.ok(maintenanceService.listAllEnabledExpressCompanies());
    }

    @GetMapping("/express/{id}")
    @RequiresPermission(value = "maintenance:express:query", description = "物流公司详情查询")
    @Operation(summary = "物流公司详情", description = "根据ID查询物流公司详情")
    public R<ExpressCompanyVO> getExpressById(@PathVariable Long id) {
        return R.ok(maintenanceService.getExpressCompanyById(id));
    }

    @PostMapping("/express")
    @RequiresPermission(value = "maintenance:express:add", description = "新增物流公司")
    @Operation(summary = "新增物流公司", description = "创建新物流公司")
    public R<Long> createExpress(@Valid @RequestBody ExpressCompanyDTO dto) {
        return R.ok(maintenanceService.createExpressCompany(dto));
    }

    @PutMapping("/express/{id}")
    @RequiresPermission(value = "maintenance:express:edit", description = "修改物流公司")
    @Operation(summary = "修改物流公司", description = "更新物流公司信息")
    public R<Void> updateExpress(@PathVariable Long id, @Valid @RequestBody ExpressCompanyDTO dto) {
        maintenanceService.updateExpressCompany(id, dto);
        return R.ok();
    }

    @DeleteMapping("/express/{id}")
    @RequiresPermission(value = "maintenance:express:remove", description = "删除物流公司")
    @Operation(summary = "删除物流公司", description = "逻辑删除物流公司")
    public R<Void> deleteExpress(@PathVariable Long id) {
        maintenanceService.deleteExpressCompany(id);
        return R.ok();
    }

    // ==================== 配置分类管理 ====================

    @GetMapping("/config-category/list")
    @RequiresPermission(value = "maintenance:configCategory:list", description = "配置分类列表查询")
    @Operation(summary = "配置分类列表", description = "分页查询配置分类列表")
    public R<List<ConfigCategoryVO>> listConfigCategory(PageParam pageParam,
                                                         @RequestParam(required = false) String name,
                                                         @RequestParam(required = false) Integer status) {
        return maintenanceService.listConfigCategories(pageParam, name, status);
    }

    @GetMapping("/config-category/all")
    @Operation(summary = "全部配置分类", description = "查询全部配置分类（下拉选择用）")
    public R<List<ConfigCategoryVO>> allConfigCategory() {
        return R.ok(maintenanceService.listAllConfigCategories());
    }

    @GetMapping("/config-category/{id}")
    @RequiresPermission(value = "maintenance:configCategory:query", description = "配置分类详情查询")
    @Operation(summary = "配置分类详情", description = "根据ID查询配置分类详情")
    public R<ConfigCategoryVO> getConfigCategoryById(@PathVariable Long id) {
        return R.ok(maintenanceService.getConfigCategoryById(id));
    }

    @PostMapping("/config-category")
    @RequiresPermission(value = "maintenance:configCategory:add", description = "新增配置分类")
    @Operation(summary = "新增配置分类", description = "创建新配置分类")
    public R<Long> createConfigCategory(@Valid @RequestBody ConfigCategoryDTO dto) {
        return R.ok(maintenanceService.createConfigCategory(dto));
    }

    @PutMapping("/config-category/{id}")
    @RequiresPermission(value = "maintenance:configCategory:edit", description = "修改配置分类")
    @Operation(summary = "修改配置分类", description = "更新配置分类信息")
    public R<Void> updateConfigCategory(@PathVariable Long id, @Valid @RequestBody ConfigCategoryDTO dto) {
        maintenanceService.updateConfigCategory(id, dto);
        return R.ok();
    }

    @DeleteMapping("/config-category/{id}")
    @RequiresPermission(value = "maintenance:configCategory:remove", description = "删除配置分类")
    @Operation(summary = "删除配置分类", description = "删除配置分类（需无关联组合数据）")
    public R<Void> deleteConfigCategory(@PathVariable Long id) {
        maintenanceService.deleteConfigCategory(id);
        return R.ok();
    }

    // ==================== 组合数据管理 ====================

    @GetMapping("/config-group/list")
    @RequiresPermission(value = "maintenance:configGroup:list", description = "组合数据列表查询")
    @Operation(summary = "组合数据列表", description = "分页查询组合数据列表")
    public R<List<ConfigGroupVO>> listConfigGroup(PageParam pageParam,
                                                   @RequestParam(required = false) Long categoryId,
                                                   @RequestParam(required = false) String name,
                                                   @RequestParam(required = false) Integer status) {
        return maintenanceService.listConfigGroups(pageParam, categoryId, name, status);
    }

    @GetMapping("/config-group/code/{code}")
    @Operation(summary = "按编码查询组合数据", description = "根据编码查询组合数据")
    public R<ConfigGroupVO> getConfigGroupByCode(@PathVariable String code) {
        return R.ok(maintenanceService.getConfigGroupByCode(code));
    }

    @GetMapping("/config-group/{id}")
    @RequiresPermission(value = "maintenance:configGroup:query", description = "组合数据详情查询")
    @Operation(summary = "组合数据详情", description = "根据ID查询组合数据详情")
    public R<ConfigGroupVO> getConfigGroupById(@PathVariable Long id) {
        return R.ok(maintenanceService.getConfigGroupById(id));
    }

    @PostMapping("/config-group")
    @RequiresPermission(value = "maintenance:configGroup:add", description = "新增组合数据")
    @Operation(summary = "新增组合数据", description = "创建新组合数据，JSON格式存储内容")
    public R<Long> createConfigGroup(@Valid @RequestBody ConfigGroupDTO dto) {
        return R.ok(maintenanceService.createConfigGroup(dto));
    }

    @PutMapping("/config-group/{id}")
    @RequiresPermission(value = "maintenance:configGroup:edit", description = "修改组合数据")
    @Operation(summary = "修改组合数据", description = "更新组合数据信息")
    public R<Void> updateConfigGroup(@PathVariable Long id, @Valid @RequestBody ConfigGroupDTO dto) {
        maintenanceService.updateConfigGroup(id, dto);
        return R.ok();
    }

    @DeleteMapping("/config-group/{id}")
    @RequiresPermission(value = "maintenance:configGroup:remove", description = "删除组合数据")
    @Operation(summary = "删除组合数据", description = "逻辑删除组合数据")
    public R<Void> deleteConfigGroup(@PathVariable Long id) {
        maintenanceService.deleteConfigGroup(id);
        return R.ok();
    }

    // ==================== 表单配置管理 ====================

    @GetMapping("/form-config/list")
    @RequiresPermission(value = "maintenance:formConfig:list", description = "表单配置列表查询")
    @Operation(summary = "表单配置列表", description = "分页查询表单配置列表")
    public R<List<FormConfigVO>> listFormConfig(PageParam pageParam,
                                                 @RequestParam(required = false) String name,
                                                 @RequestParam(required = false) Integer status) {
        return maintenanceService.listFormConfigs(pageParam, name, status);
    }

    @GetMapping("/form-config/code/{code}")
    @Operation(summary = "按编码查询表单配置", description = "根据编码查询表单配置")
    public R<FormConfigVO> getFormConfigByCode(@PathVariable String code) {
        return R.ok(maintenanceService.getFormConfigByCode(code));
    }

    @GetMapping("/form-config/{id}")
    @RequiresPermission(value = "maintenance:formConfig:query", description = "表单配置详情查询")
    @Operation(summary = "表单配置详情", description = "根据ID查询表单配置详情")
    public R<FormConfigVO> getFormConfigById(@PathVariable Long id) {
        return R.ok(maintenanceService.getFormConfigById(id));
    }

    @PostMapping("/form-config")
    @RequiresPermission(value = "maintenance:formConfig:add", description = "新增表单配置")
    @Operation(summary = "新增表单配置", description = "创建新表单配置，JSON格式存储字段配置")
    public R<Long> createFormConfig(@Valid @RequestBody FormConfigDTO dto) {
        return R.ok(maintenanceService.createFormConfig(dto));
    }

    @PutMapping("/form-config/{id}")
    @RequiresPermission(value = "maintenance:formConfig:edit", description = "修改表单配置")
    @Operation(summary = "修改表单配置", description = "更新表单配置信息")
    public R<Void> updateFormConfig(@PathVariable Long id, @Valid @RequestBody FormConfigDTO dto) {
        maintenanceService.updateFormConfig(id, dto);
        return R.ok();
    }

    @DeleteMapping("/form-config/{id}")
    @RequiresPermission(value = "maintenance:formConfig:remove", description = "删除表单配置")
    @Operation(summary = "删除表单配置", description = "逻辑删除表单配置")
    public R<Void> deleteFormConfig(@PathVariable Long id) {
        maintenanceService.deleteFormConfig(id);
        return R.ok();
    }
}