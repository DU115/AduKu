package com.unionbiz.admin.modules.product.controller;

import com.unionbiz.admin.modules.product.dto.CategoryDTO;
import com.unionbiz.admin.modules.product.service.CategoryService;
import com.unionbiz.admin.modules.product.vo.CategoryVO;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 商品分类控制器
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/category")
@RequiredArgsConstructor
@Tag(name = "商品分类管理", description = "商品分类CRUD接口")
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping("/list")
    @RequiresPermission(value = "product:category:list", description = "分类列表查询")
    @Operation(summary = "分类列表", description = "查询分类列表（树形结构）")
    public R<List<CategoryVO>> list(@RequestParam(required = false) String name,
                                    @RequestParam(required = false) Integer isShow) {
        return categoryService.listCategories(name, isShow);
    }

    @GetMapping("/{id}")
    @RequiresPermission(value = "product:category:query", description = "分类详情查询")
    @Operation(summary = "分类详情", description = "根据ID查询分类详情")
    public R<CategoryVO> getById(@PathVariable Long id) {
        return R.ok(categoryService.getCategoryById(id));
    }

    @PostMapping
    @RequiresPermission(value = "product:category:add", description = "新增分类")
    @Operation(summary = "新增分类", description = "创建新分类")
    public R<Long> create(@Valid @RequestBody CategoryDTO dto) {
        return R.ok(categoryService.createCategory(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission(value = "product:category:edit", description = "修改分类")
    @Operation(summary = "修改分类", description = "更新分类信息")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody CategoryDTO dto) {
        categoryService.updateCategory(id, dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @RequiresPermission(value = "product:category:remove", description = "删除分类")
    @Operation(summary = "删除分类", description = "删除分类")
    public R<Void> delete(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return R.ok();
    }

    @PutMapping("/{id}/show")
    @RequiresPermission(value = "product:category:edit", description = "修改分类显示状态")
    @Operation(summary = "修改显示状态", description = "显示/隐藏分类")
    public R<Void> updateShow(@PathVariable Long id, @RequestParam Integer isShow) {
        categoryService.updateCategoryShow(id, isShow);
        return R.ok();
    }
}
