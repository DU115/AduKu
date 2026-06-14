package com.unionbiz.admin.modules.system.controller;

import com.unionbiz.admin.modules.system.dto.FreightTemplateDTO;
import com.unionbiz.admin.modules.system.service.FreightTemplateService;
import com.unionbiz.admin.modules.system.vo.FreightTemplateVO;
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
 * 运费模板管理控制器
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/freight-template")
@RequiredArgsConstructor
@Tag(name = "运费模板管理", description = "运费模板CRUD接口")
public class FreightTemplateController {

    private final FreightTemplateService freightTemplateService;

    @GetMapping("/list")
    @RequiresPermission(value = "setting:freight:list", description = "运费模板列表查询")
    @Operation(summary = "运费模板列表", description = "分页查询运费模板列表")
    public R<List<FreightTemplateVO>> list(PageParam pageParam,
                                           @RequestParam(required = false) String name,
                                           @RequestParam(required = false) Integer status) {
        return freightTemplateService.listTemplates(pageParam, name, status);
    }

    @GetMapping("/all")
    @Operation(summary = "全部启用的运费模板", description = "查询全部启用的运费模板（下拉选择用）")
    public R<List<FreightTemplateVO>> all() {
        return R.ok(freightTemplateService.listAllEnabled());
    }

    @GetMapping("/{id}")
    @RequiresPermission(value = "setting:freight:query", description = "运费模板详情查询")
    @Operation(summary = "运费模板详情", description = "根据ID查询运费模板详情（含地区运费）")
    public R<FreightTemplateVO> getById(@PathVariable Long id) {
        return R.ok(freightTemplateService.getTemplateById(id));
    }

    @PostMapping
    @RequiresPermission(value = "setting:freight:add", description = "新增运费模板")
    @Operation(summary = "新增运费模板", description = "创建新运费模板")
    public R<Long> create(@Valid @RequestBody FreightTemplateDTO dto) {
        return R.ok(freightTemplateService.createTemplate(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission(value = "setting:freight:edit", description = "修改运费模板")
    @Operation(summary = "修改运费模板", description = "更新运费模板信息")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody FreightTemplateDTO dto) {
        freightTemplateService.updateTemplate(id, dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @RequiresPermission(value = "setting:freight:remove", description = "删除运费模板")
    @Operation(summary = "删除运费模板", description = "逻辑删除运费模板")
    public R<Void> delete(@PathVariable Long id) {
        freightTemplateService.deleteTemplate(id);
        return R.ok();
    }

    @PutMapping("/{id}/status")
    @RequiresPermission(value = "setting:freight:edit", description = "修改运费模板状态")
    @Operation(summary = "修改运费模板状态", description = "启用/禁用运费模板")
    public R<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        freightTemplateService.updateStatus(id, status);
        return R.ok();
    }
}