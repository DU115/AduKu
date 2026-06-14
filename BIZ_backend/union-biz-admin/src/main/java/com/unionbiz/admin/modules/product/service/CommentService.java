package com.unionbiz.admin.modules.product.service;

import com.unionbiz.admin.modules.product.vo.CommentVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;

import java.util.List;

/**
 * 评论管理服务接口
 *
 * @author UnionBiz Team
 */
public interface CommentService {

    /**
     * 分页查询评论列表
     *
     * @param pageParam 分页参数
     * @param productId 商品ID（可选）
     * @param userId    用户ID（可选）
     * @param isShow    显示状态（可选）
     * @return 评论列表
     */
    R<List<CommentVO>> listComments(PageParam pageParam, Long productId, Long userId, Integer isShow);

    /**
     * 删除评论
     *
     * @param id 评论ID
     */
    void deleteComment(Long id);

    /**
     * 修改评论显示状态
     *
     * @param id     评论ID
     * @param isShow 显示状态
     */
    void updateCommentShow(Long id, Integer isShow);
}
