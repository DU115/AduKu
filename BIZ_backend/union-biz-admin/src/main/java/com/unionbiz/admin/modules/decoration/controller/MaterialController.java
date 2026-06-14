package com.unionbiz.admin.modules.decoration.controller;

import com.unionbiz.admin.modules.decoration.dto.MaterialDTO;
import com.unionbiz.admin.modules.decoration.service.MaterialService;
import com.unionbiz.admin.modules.decoration.vo.MaterialVO;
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
 * 素材管理控制器
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/material")
@RequiredArgsConstructor
@Tag(name = "素材管理", description = "素材CRUD接口")
public class MaterialController {

    private final MaterialService materialService;

    @GetMapping("/list")
    @RequiresPermission(value = "decoration:material:list", description = "素材列表查询")
    @Operation(summary = "素材列表", description = "分页查询素材列表")
    public R<List<MaterialVO>> list(PageParam pageParam,
                                    @RequestParam(required = false) Long categoryId,
                                    @RequestParam(required = false) String name,
                                    @RequestParam(required = false) String type) {
        return materialService.listMaterials(pageParam, categoryId, name, type);
    }

    @GetMapping("/{id}")
    @RequiresPermission(value = "decoration:material:query", description = "素材详情查询")
    @Operation(summary = "素材详情", description = "根据ID查询素材详情")
    public R<MaterialVO> getById(@PathVariable Long id) {
        return R.ok(materialService.getMaterialById(id));
    }

    @PostMapping
    @RequiresPermission(value = "decoration:material:add", description = "新增素材")
    @Operation(summary = "新增素材", description = "上传创建新素材")
    public R<Long> create(@Valid @RequestBody MaterialDTO dto) {
        return R.ok(materialService.createMaterial(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission(value = "decoration:material:edit", description = "修改素材")
    @Operation(summary = "修改素材", description = "更新素材信息")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody MaterialDTO dto) {
        materialService.updateMaterial(id, dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @RequiresPermission(value = "decoration:material:remove", description = "删除素材")
    @Operation(summary = "删除素材", description = "删除素材")
    public R<Void> delete(@PathVariable Long id) {
        materialService.deleteMaterial(id);
        return R.ok();
    }

    @DeleteMapping("/batch")
    @RequiresPermission(value = "decoration:material:remove", description = "批量删除素材")
    @Operation(summary = "批量删除素材", description = "批量删除素材")
    public R<Void> batchDelete(@RequestBody List<Long> ids) {
        materialService.batchDeleteMaterials(ids);
        return R.ok();
    }
}