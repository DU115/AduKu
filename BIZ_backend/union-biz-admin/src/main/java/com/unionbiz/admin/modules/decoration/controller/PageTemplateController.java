package com.unionbiz.admin.modules.decoration.controller;

import com.unionbiz.admin.modules.decoration.dto.PageTemplateDTO;
import com.unionbiz.admin.modules.decoration.service.PageTemplateService;
import com.unionbiz.admin.modules.decoration.vo.PageTemplateVO;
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
 * 页面模板管理控制器
 * <p>页面模板CRUD接口，利用MySQL 8.0 JSON特性存储组件配置</p>
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/page-template")
@RequiredArgsConstructor
@Tag(name = "页面模板管理", description = "页面模板CRUD接口")
public class PageTemplateController {

    private final PageTemplateService pageTemplateService;

    @GetMapping("/list")
    @RequiresPermission(value = "decoration:page:list", description = "页面模板列表查询")
    @Operation(summary = "页面模板列表", description = "分页查询页面模板列表")
    public R<List<PageTemplateVO>> list(PageParam pageParam,
                                        @RequestParam(required = false) String name,
                                        @RequestParam(required = false) String type,
                                        @RequestParam(required = false) Integer status) {
        return pageTemplateService.listTemplates(pageParam, name, type, status);
    }

    @GetMapping("/{id}")
    @RequiresPermission(value = "decoration:page:query", description = "页面模板详情查询")
    @Operation(summary = "页面模板详情", description = "根据ID查询页面模板详情，包含JSON格式的组件配置")
    public R<PageTemplateVO> getById(@PathVariable Long id) {
        return R.ok(pageTemplateService.getTemplateById(id));
    }

    @PostMapping
    @RequiresPermission(value = "decoration:page:add", description = "新增页面模板")
    @Operation(summary = "新增页面模板", description = "创建新页面模板，JSON格式存储组件配置")
    public R<Long> create(@Valid @RequestBody PageTemplateDTO dto) {
        return R.ok(pageTemplateService.createTemplate(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission(value = "decoration:page:edit", description = "修改页面模板")
    @Operation(summary = "修改页面模板", description = "更新页面模板信息及组件配置")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody PageTemplateDTO dto) {
        pageTemplateService.updateTemplate(id, dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @RequiresPermission(value = "decoration:page:remove", description = "删除页面模板")
    @Operation(summary = "删除页面模板", description = "逻辑删除页面模板")
    public R<Void> delete(@PathVariable Long id) {
        pageTemplateService.deleteTemplate(id);
        return R.ok();
    }

    @PutMapping("/{id}/publish")
    @RequiresPermission(value = "decoration:page:edit", description = "发布页面模板")
    @Operation(summary = "发布页面模板", description = "将草稿状态的模板发布")
    public R<Void> publish(@PathVariable Long id) {
        pageTemplateService.publishTemplate(id);
        return R.ok();
    }

    @PutMapping("/{id}/unpublish")
    @RequiresPermission(value = "decoration:page:edit", description = "取消发布页面模板")
    @Operation(summary = "取消发布页面模板", description = "将已发布的模板恢复为草稿状态")
    public R<Void> unpublish(@PathVariable Long id) {
        pageTemplateService.unpublishTemplate(id);
        return R.ok();
    }
}