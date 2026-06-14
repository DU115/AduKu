package com.unionbiz.admin.modules.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.admin.modules.product.service.CommentService;
import com.unionbiz.admin.modules.product.vo.CommentVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.common.enums.ResultCodeEnum;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.product.entity.Product;
import com.unionbiz.service.product.entity.ProductComment;
import com.unionbiz.service.product.mapper.ProductCommentMapper;
import com.unionbiz.service.product.mapper.ProductMapper;
import com.unionbiz.service.user.entity.User;
import com.unionbiz.service.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 评论管理服务实现类
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final ProductCommentMapper commentMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;

    @Override
    public R<List<CommentVO>> listComments(PageParam pageParam, Long productId, Long userId, Integer isShow) {
        LambdaQueryWrapper<ProductComment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(productId != null, ProductComment::getProductId, productId);
        wrapper.eq(userId != null, ProductComment::getUserId, userId);
        wrapper.eq(isShow != null, ProductComment::getIsShow, isShow);
        wrapper.orderByDesc(ProductComment::getCreateTime);

        Page<ProductComment> page = new Page<>(pageParam.getPageNum(), pageParam.getPageSize());
        Page<ProductComment> result = commentMapper.selectPage(page, wrapper);

        List<CommentVO> voList = result.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());
        return R.ok(voList);
    }

    @Override
    public void deleteComment(Long id) {
        ProductComment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "评论不存在");
        }
        commentMapper.deleteById(id);
        log.info("删除评论成功，评论ID: {}", id);
    }

    @Override
    public void updateCommentShow(Long id, Integer isShow) {
        ProductComment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "评论不存在");
        }
        comment.setIsShow(isShow);
        commentMapper.updateById(comment);
        log.info("修改评论显示状态成功，评论ID: {}, 状态: {}", id, isShow);
    }

    private CommentVO convertToVO(ProductComment comment) {
        CommentVO vo = CommentVO.builder()
                .id(comment.getId())
                .productId(comment.getProductId())
                .userId(comment.getUserId())
                .star(comment.getStar())
                .content(comment.getContent())
                .replyContent(comment.getReplyContent())
                .isShow(comment.getIsShow())
                .createTime(comment.getCreateTime())
                .build();

        // 查询商品名称
        if (comment.getProductId() != null) {
            Product product = productMapper.selectById(comment.getProductId());
            if (product != null) {
                vo.setProductName(product.getName());
            }
        }

        // 查询用户信息
        if (comment.getUserId() != null) {
            User user = userMapper.selectById(comment.getUserId());
            if (user != null) {
                vo.setUserNickname(user.getNickname());
                vo.setUserAvatar(user.getAvatar());
            }
        }

        return vo;
    }
}
