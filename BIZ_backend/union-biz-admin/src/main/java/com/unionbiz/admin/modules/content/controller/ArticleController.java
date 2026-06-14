package com.unionbiz.admin.modules.content.controller;

import com.unionbiz.admin.modules.content.dto.ArticleDTO;
import com.unionbiz.admin.modules.content.service.ArticleService;
import com.unionbiz.admin.modules.content.vo.ArticleVO;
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
 * 文章管理控制器
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/article")
@RequiredArgsConstructor
@Tag(name = "文章管理", description = "文章CRUD接口")
public class ArticleController {

    private final ArticleService articleService;

    @GetMapping("/list")
    @RequiresPermission(value = "content:article:list", description = "文章列表查询")
    @Operation(summary = "文章列表", description = "分页查询文章列表")
    public R<List<ArticleVO>> list(PageParam pageParam,
                                   @RequestParam(required = false) Long categoryId,
                                   @RequestParam(required = false) String title,
                                   @RequestParam(required = false) Integer isShow) {
        return articleService.listArticles(pageParam, categoryId, title, isShow);
    }

    @GetMapping("/{id}")
    @RequiresPermission(value = "content:article:query", description = "文章详情查询")
    @Operation(summary = "文章详情", description = "根据ID查询文章详情")
    public R<ArticleVO> getById(@PathVariable Long id) {
        return R.ok(articleService.getArticleById(id));
    }

    @PostMapping
    @RequiresPermission(value = "content:article:add", description = "新增文章")
    @Operation(summary = "新增文章", description = "创建新文章")
    public R<Long> create(@Valid @RequestBody ArticleDTO dto) {
        return R.ok(articleService.createArticle(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission(value = "content:article:edit", description = "修改文章")
    @Operation(summary = "修改文章", description = "更新文章信息")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody ArticleDTO dto) {
        articleService.updateArticle(id, dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @RequiresPermission(value = "content:article:remove", description = "删除文章")
    @Operation(summary = "删除文章", description = "删除文章")
    public R<Void> delete(@PathVariable Long id) {
        articleService.deleteArticle(id);
        return R.ok();
    }
}
