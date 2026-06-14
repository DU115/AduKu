package com.unionbiz.service.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.product.entity.ProductComment;
import com.unionbiz.service.product.mapper.ProductCommentMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 商品评论服务层
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
public class CommentService extends ServiceImpl<ProductCommentMapper, ProductComment> {

    /**
     * 分页查询评论列表
     *
     * @param pageParam 分页参数
     * @param productId 商品ID（可选）
     * @param userId    用户ID（可选）
     * @return 分页结果
     */
    public Page<ProductComment> getCommentPage(PageParam pageParam, Long productId, Long userId) {
        LambdaQueryWrapper<ProductComment> wrapper = new LambdaQueryWrapper<>();
        if (productId != null) {
            wrapper.eq(ProductComment::getProductId, productId);
        }
        if (userId != null) {
            wrapper.eq(ProductComment::getUserId, userId);
        }
        wrapper.orderByDesc(ProductComment::getCreateTime);
        return page(new Page<>(pageParam.getPageNum(), pageParam.getPageSize()), wrapper);
    }

    /**
     * 删除评论
     *
     * @param commentId 评论ID
     */
    public void deleteComment(Long commentId) {
        if (commentId == null) {
            throw new BusinessException("评论ID不能为空");
        }
        removeById(commentId);
        log.info("删除评论成功，commentId: {}", commentId);
    }

    /**
     * 隐藏/显示评论
     *
     * @param commentId 评论ID
     * @param isShow    显示状态
     */
    public void updateShowStatus(Long commentId, Integer isShow) {
        ProductComment comment = new ProductComment();
        comment.setId(commentId);
        comment.setIsShow(isShow);
        updateById(comment);
        log.info("评论{}操作成功，commentId: {}", isShow == 1 ? "显示" : "隐藏", commentId);
    }
}