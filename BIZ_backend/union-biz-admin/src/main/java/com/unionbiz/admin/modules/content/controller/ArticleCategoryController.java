package com.unionbiz.admin.modules.content.controller;

import com.unionbiz.admin.modules.content.dto.ArticleCategoryDTO;
import com.unionbiz.admin.modules.content.service.ArticleCategoryService;
import com.unionbiz.admin.modules.content.vo.ArticleCategoryVO;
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
 * 文章分类管理控制器
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/article/category")
@RequiredArgsConstructor
@Tag(name = "文章分类管理", description = "文章分类CRUD接口")
public class ArticleCategoryController {

    private final ArticleCategoryService categoryService;

    @GetMapping("/list")
    @RequiresPermission(value = "content:category:list", description = "文章分类列表查询")
    @Operation(summary = "文章分类列表", description = "查询文章分类列表")
    public R<List<ArticleCategoryVO>> list(@RequestParam(required = false) String name,
                                           @RequestParam(required = false) Integer isShow) {
        return categoryService.listCategories(name, isShow);
    }

    @GetMapping("/{id}")
    @RequiresPermission(value = "content:category:query", description = "文章分类详情查询")
    @Operation(summary = "文章分类详情", description = "根据ID查询文章分类详情")
    public R<ArticleCategoryVO> getById(@PathVariable Long id) {
        return R.ok(categoryService.getCategoryById(id));
    }

    @PostMapping
    @RequiresPermission(value = "content:category:add", description = "新增文章分类")
    @Operation(summary = "新增文章分类", description = "创建新文章分类")
    public R<Long> create(@Valid @RequestBody ArticleCategoryDTO dto) {
        return R.ok(categoryService.createCategory(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission(value = "content:category:edit", description = "修改文章分类")
    @Operation(summary = "修改文章分类", description = "更新文章分类信息")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody ArticleCategoryDTO dto) {
        categoryService.updateCategory(id, dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @RequiresPermission(value = "content:category:remove", description = "删除文章分类")
    @Operation(summary = "删除文章分类", description = "删除文章分类")
    public R<Void> delete(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return R.ok();
    }
}
