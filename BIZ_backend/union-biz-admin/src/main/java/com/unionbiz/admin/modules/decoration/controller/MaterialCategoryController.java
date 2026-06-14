package com.unionbiz.admin.modules.decoration.controller;

import com.unionbiz.admin.modules.decoration.dto.MaterialCategoryDTO;
import com.unionbiz.admin.modules.decoration.service.MaterialCategoryService;
import com.unionbiz.admin.modules.decoration.vo.MaterialCategoryVO;
import com.unionbiz.admin.security.RequiresPermission;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 素材分类管理控制器
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/material-category")
@RequiredArgsConstructor
@Tag(name = "素材分类管理", description = "素材分类CRUD接口")
public class MaterialCategoryController {

    private final MaterialCategoryService materialCategoryService;

    @GetMapping("/tree")
    @RequiresPermission(value = "decoration:material:list", description = "素材分类树查询")
    @Operation(summary = "素材分类树", description = "查询素材分类树形结构")
    public R<List<MaterialCategoryVO>> tree() {
        return materialCategoryService.listCategoryTree();
    }

    @GetMapping("/all")
    @Operation(summary = "全部素材分类", description = "查询全部素材分类（平铺列表，下拉选择用）")
    public R<List<MaterialCategoryVO>> all() {
        return R.ok(materialCategoryService.listAllCategories());
    }

    @GetMapping("/{id}")
    @RequiresPermission(value = "decoration:material:query", description = "素材分类详情查询")
    @Operation(summary = "素材分类详情", description = "根据ID查询素材分类详情")
    public R<MaterialCategoryVO> getById(@PathVariable Long id) {
        return R.ok(materialCategoryService.getCategoryById(id));
    }

    @PostMapping
    @RequiresPermission(value = "decoration:material:add", description = "新增素材分类")
    @Operation(summary = "新增素材分类", description = "创建新素材分类")
    public R<Long> create(@Valid @RequestBody MaterialCategoryDTO dto) {
        return R.ok(materialCategoryService.createCategory(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission(value = "decoration:material:edit", description = "修改素材分类")
    @Operation(summary = "修改素材分类", description = "更新素材分类信息")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody MaterialCategoryDTO dto) {
        materialCategoryService.updateCategory(id, dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @RequiresPermission(value = "decoration:material:remove", description = "删除素材分类")
    @Operation(summary = "删除素材分类", description = "删除素材分类（需无子分类且无关联素材）")
    public R<Void> delete(@PathVariable Long id) {
        materialCategoryService.deleteCategory(id);
        return R.ok();
    }
}