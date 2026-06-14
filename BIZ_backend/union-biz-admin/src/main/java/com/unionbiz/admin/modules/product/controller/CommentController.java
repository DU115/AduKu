package com.unionbiz.admin.modules.product.controller;

import com.unionbiz.admin.modules.product.service.CommentService;
import com.unionbiz.admin.modules.product.vo.CommentVO;
import com.unionbiz.admin.security.RequiresPermission;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 评论管理控制器
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/comment")
@RequiredArgsConstructor
@Tag(name = "评论管理", description = "商品评论管理接口")
public class CommentController {

    private final CommentService commentService;

    @GetMapping("/list")
    @RequiresPermission(value = "product:comment:list", description = "评论列表查询")
    @Operation(summary = "评论列表", description = "分页查询评论列表")
    public R<List<CommentVO>> list(PageParam pageParam,
                                   @RequestParam(required = false) Long productId,
                                   @RequestParam(required = false) Long userId,
                                   @RequestParam(required = false) Integer isShow) {
        return commentService.listComments(pageParam, productId, userId, isShow);
    }

    @DeleteMapping("/{id}")
    @RequiresPermission(value = "product:comment:remove", description = "删除评论")
    @Operation(summary = "删除评论", description = "删除评论")
    public R<Void> delete(@PathVariable Long id) {
        commentService.deleteComment(id);
        return R.ok();
    }

    @PutMapping("/{id}/show")
    @RequiresPermission(value = "product:comment:edit", description = "修改评论显示状态")
    @Operation(summary = "修改显示状态", description = "显示/隐藏评论")
    public R<Void> updateShow(@PathVariable Long id, @RequestParam Integer isShow) {
        commentService.updateCommentShow(id, isShow);
        return R.ok();
    }
}
