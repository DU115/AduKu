package com.unionbiz.admin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.service.product.entity.Product;
import com.unionbiz.service.product.entity.ProductCategory;
import com.unionbiz.service.product.entity.ProductComment;
import com.unionbiz.service.product.service.FrontProductService;
import com.unionbiz.service.user.entity.UserFavorite;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.unionbiz.admin.service.FileUploadService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 前台商品接口控制器
 * <p>为H5用户端提供商品浏览、分类、评论、收藏等接口</p>
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/front/product")
@RequiredArgsConstructor
@Tag(name = "前台商品", description = "用户端商品浏览、分类、评论、收藏")
public class FrontProductController {

    private final FrontProductService frontProductService;
    private final FileUploadService fileUploadService;

    @GetMapping("/list")
    @Operation(summary = "商品列表", description = "分页查询上架商品列表，支持分类筛选、关键词搜索、排序")
    public R<Page<Product>> list(PageParam pageParam,
                                 @RequestParam(required = false) Long categoryId,
                                 @RequestParam(required = false) String keyword,
                                 @RequestParam(required = false, defaultValue = "default") String sort) {
        Page<Product> page = frontProductService.getFrontProductList(pageParam, categoryId, keyword, sort);
        return R.ok(page);
    }

    @GetMapping("/{id}")
    @Operation(summary = "商品详情", description = "根据ID获取商品详情")
    public R<Product> getById(@PathVariable Long id) {
        return R.ok(frontProductService.getFrontProductDetail(id));
    }

    @GetMapping("/{id}/comments")
    @Operation(summary = "商品评论列表", description = "分页查询商品评论")
    public R<Page<ProductComment>> getComments(@PathVariable Long id, PageParam pageParam) {
        Page<ProductComment> page = frontProductService.getProductComments(id, pageParam);
        return R.ok(page);
    }

    @GetMapping("/category/tree")
    @Operation(summary = "商品分类树", description = "获取三级分类树形结构")
    public R<List<ProductCategory>> categoryTree() {
        return R.ok(frontProductService.getCategoryTree());
    }

    @GetMapping("/{id}/favorite/check")
    @Operation(summary = "检查是否已收藏", description = "检查当前用户是否已收藏指定商品")
    public R<Map<String, Boolean>> checkFavorite(@PathVariable Long id,
                                                  @RequestAttribute(value = "userId", required = false) Long userId) {
        boolean isFav = userId != null && frontProductService.isFavorite(userId, id);
        Map<String, Boolean> result = new HashMap<>(1);
        result.put("isFavorite", isFav);
        return R.ok(result);
    }

    @PostMapping("/{id}/favorite")
    @Operation(summary = "收藏商品", description = "用户收藏指定商品")
    public R<Void> addFavorite(@PathVariable Long id,
                               @RequestAttribute("userId") Long userId) {
        frontProductService.addFavorite(userId, id);
        return R.ok();
    }

    @DeleteMapping("/{id}/favorite")
    @Operation(summary = "取消收藏", description = "用户取消收藏指定商品")
    public R<Void> removeFavorite(@PathVariable Long id,
                                  @RequestAttribute("userId") Long userId) {
        frontProductService.removeFavorite(userId, id);
        return R.ok();
    }

    @GetMapping("/favorite/list")
    @Operation(summary = "我的收藏", description = "获取当前用户的收藏商品列表")
    public R<Page<UserFavorite>> favoriteList(PageParam pageParam,
                                              @RequestAttribute("userId") Long userId) {
        Page<UserFavorite> page = frontProductService.getFavoriteList(userId, pageParam);
        return R.ok(page);
    }

    @PostMapping("/comment/image")
    @Operation(summary = "评论图片上传", description = "上传评论图片，返回图片URL")
    public R<String> uploadCommentImage(@RequestAttribute("userId") Long userId,
                                         @RequestParam("file") MultipartFile file) {
        String url = fileUploadService.uploadImage(file, null, null, null, null);
        return R.ok(url);
    }

    @PostMapping("/comment")
    @Operation(summary = "提交评论", description = "用户对已购商品提交评论")
    public R<ProductComment> submitComment(@RequestAttribute("userId") Long userId,
                                           @Valid @RequestBody CommentRequest request) {
        ProductComment comment = frontProductService.addComment(
                userId, request.getProductId(), request.getOrderId(),
                request.getStar(), request.getContent(), request.getPictures());
        return R.ok(comment);
    }

    /**
     * 评论提交请求体
     */
    @Data
    public static class CommentRequest {
        @NotNull(message = "商品ID不能为空")
        private Long productId;

        private Long orderId;

        @NotNull(message = "评分不能为空")
        @Min(value = 1, message = "评分最小为1")
        @Max(value = 5, message = "评分最大为5")
        private Integer star;

        @NotBlank(message = "评论内容不能为空")
        private String content;

        private List<String> pictures;
    }
}
