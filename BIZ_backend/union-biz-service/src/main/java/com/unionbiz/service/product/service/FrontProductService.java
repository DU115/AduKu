package com.unionbiz.service.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.product.entity.Product;
import com.unionbiz.service.product.entity.ProductCategory;
import com.unionbiz.service.product.entity.ProductComment;
import com.unionbiz.service.product.mapper.ProductCategoryMapper;
import com.unionbiz.service.product.mapper.ProductCommentMapper;
import com.unionbiz.service.product.mapper.ProductMapper;
import com.unionbiz.service.user.entity.UserFavorite;
import com.unionbiz.service.user.mapper.UserFavoriteMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 前台商品服务层
 * <p>为H5用户端提供商品浏览、分类、评论、收藏等功能</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FrontProductService {

    private final ProductMapper productMapper;
    private final ProductCategoryMapper productCategoryMapper;
    private final ProductCommentMapper productCommentMapper;
    private final UserFavoriteMapper userFavoriteMapper;

    /**
     * 前台商品列表（只显示上架商品）
     *
     * @param pageParam  分页参数
     * @param categoryId 分类ID（可选）
     * @param keyword    搜索关键词（可选）
     * @param sort       排序方式：default/sales/price_asc/price_desc
     * @return 商品列表
     */
    public Page<Product> getFrontProductList(PageParam pageParam, Long categoryId, String keyword, String sort) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getIsShow, 1); // 只查上架商品
        wrapper.eq(Product::getDelFlag, 0);

        if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }
        if (keyword != null && !keyword.isBlank()) {
            wrapper.like(Product::getName, keyword);
        }

        // 排序
        if ("sales".equals(sort)) {
            wrapper.orderByDesc(Product::getSales);
        } else if ("price_asc".equals(sort)) {
            wrapper.orderByAsc(Product::getPrice);
        } else if ("price_desc".equals(sort)) {
            wrapper.orderByDesc(Product::getPrice);
        } else {
            wrapper.orderByAsc(Product::getSort);
            wrapper.orderByDesc(Product::getCreateTime);
        }

        Page<Product> page = new Page<>(pageParam.getPageNum(), pageParam.getPageSize());
        return productMapper.selectPage(page, wrapper);
    }

    /**
     * 获取商品详情（前台）
     *
     * @param productId 商品ID
     * @return 商品信息
     */
    public Product getFrontProductDetail(Long productId) {
        Product product = productMapper.selectById(productId);
        if (product == null || product.getDelFlag() == 1) {
            throw new BusinessException("商品不存在");
        }
        if (product.getIsShow() != 1) {
            throw new BusinessException("商品已下架");
        }
        return product;
    }

    /**
     * 获取商品评论列表
     *
     * @param productId 商品ID
     * @param pageParam 分页参数
     * @return 评论列表
     */
    public Page<ProductComment> getProductComments(Long productId, PageParam pageParam) {
        LambdaQueryWrapper<ProductComment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductComment::getProductId, productId);
        wrapper.eq(ProductComment::getIsShow, 1);
        wrapper.orderByDesc(ProductComment::getCreateTime);

        Page<ProductComment> page = new Page<>(pageParam.getPageNum(), pageParam.getPageSize());
        return productCommentMapper.selectPage(page, wrapper);
    }

    /**
     * 获取商品分类树形结构
     *
     * @return 一级分类（含子分类）
     */
    public List<ProductCategory> getCategoryTree() {
        // 查询所有显示的分类
        List<ProductCategory> allCategories = productCategoryMapper.selectList(
                new LambdaQueryWrapper<ProductCategory>()
                        .eq(ProductCategory::getIsShow, 1)
                        .eq(ProductCategory::getDelFlag, 0)
                        .orderByAsc(ProductCategory::getSort));

        // 按层级分组
        Map<Integer, List<ProductCategory>> levelMap = allCategories.stream()
                .collect(Collectors.groupingBy(ProductCategory::getLevel));

        // 构建树形结构
        List<ProductCategory> level1 = levelMap.getOrDefault(1, new ArrayList<>());
        List<ProductCategory> level2 = levelMap.getOrDefault(2, new ArrayList<>());
        List<ProductCategory> level3 = levelMap.getOrDefault(3, new ArrayList<>());

        // 三级挂到二级
        for (ProductCategory cat2 : level3) {
            for (ProductCategory parent : level2) {
                if (cat2.getPid().equals(parent.getId())) {
                    if (parent.getChildren() == null) {
                        parent.setChildren(new ArrayList<>());
                    }
                    parent.getChildren().add(cat2);
                    break;
                }
            }
        }

        // 二级挂到一级
        for (ProductCategory cat2 : level2) {
            for (ProductCategory parent : level1) {
                if (cat2.getPid().equals(parent.getId())) {
                    if (parent.getChildren() == null) {
                        parent.setChildren(new ArrayList<>());
                    }
                    parent.getChildren().add(cat2);
                    break;
                }
            }
        }

        return level1;
    }

    /**
     * 收藏商品
     *
     * @param userId    用户ID
     * @param productId 商品ID
     */
    public void addFavorite(Long userId, Long productId) {
        // 检查商品是否存在
        Product product = productMapper.selectById(productId);
        if (product == null || product.getDelFlag() == 1) {
            throw new BusinessException("商品不存在");
        }

        // 检查是否已收藏
        long count = userFavoriteMapper.selectCount(
                new LambdaQueryWrapper<UserFavorite>()
                        .eq(UserFavorite::getUserId, userId)
                        .eq(UserFavorite::getProductId, productId));
        if (count > 0) {
            throw new BusinessException("已收藏该商品");
        }

        UserFavorite favorite = new UserFavorite();
        favorite.setUserId(userId);
        favorite.setProductId(productId);
        favorite.setProductName(product.getName());
        favorite.setProductImage(product.getImage());
        favorite.setProductPrice(product.getPrice());
        userFavoriteMapper.insert(favorite);

        log.info("用户收藏商品，userId: {}, productId: {}", userId, productId);
    }

    /**
     * 取消收藏商品
     *
     * @param userId    用户ID
     * @param productId 商品ID
     */
    public void removeFavorite(Long userId, Long productId) {
        int deleted = userFavoriteMapper.delete(
                new LambdaQueryWrapper<UserFavorite>()
                        .eq(UserFavorite::getUserId, userId)
                        .eq(UserFavorite::getProductId, productId));
        if (deleted == 0) {
            throw new BusinessException("未收藏该商品");
        }
        log.info("用户取消收藏商品，userId: {}, productId: {}", userId, productId);
    }

    /**
     * 查询用户收藏列表
     *
     * @param userId    用户ID
     * @param pageParam 分页参数
     * @return 收藏列表
     */
    public Page<UserFavorite> getFavoriteList(Long userId, PageParam pageParam) {
        LambdaQueryWrapper<UserFavorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserFavorite::getUserId, userId);
        wrapper.orderByDesc(UserFavorite::getCreateTime);

        Page<UserFavorite> page = new Page<>(pageParam.getPageNum(), pageParam.getPageSize());
        return userFavoriteMapper.selectPage(page, wrapper);
    }

    /**
     * 检查商品是否已收藏
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @return 是否已收藏
     */
    public boolean isFavorite(Long userId, Long productId) {
        return userFavoriteMapper.selectCount(
                new LambdaQueryWrapper<UserFavorite>()
                        .eq(UserFavorite::getUserId, userId)
                        .eq(UserFavorite::getProductId, productId)) > 0;
    }

    /**
     * 用户提交评论
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @param orderId   关联订单ID（可选）
     * @param star      评分（1-5）
     * @param content   评论内容
     * @param pictures  评论图片列表（可选）
     * @return 新增的评论记录
     */
    public ProductComment addComment(Long userId, Long productId, Long orderId, Integer star, String content, List<String> pictures) {
        // 校验商品是否存在
        Product product = productMapper.selectById(productId);
        if (product == null || product.getDelFlag() == 1) {
            throw new BusinessException("商品不存在");
        }

        // 校验评分
        if (star == null || star < 1 || star > 5) {
            throw new BusinessException("评分必须在1-5之间");
        }

        // 校验内容
        if (content == null || content.isBlank()) {
            throw new BusinessException("评论内容不能为空");
        }

        // 如果关联了订单，防重复评论
        if (orderId != null) {
            Long count = productCommentMapper.selectCount(
                    new LambdaQueryWrapper<ProductComment>()
                            .eq(ProductComment::getUserId, userId)
                            .eq(ProductComment::getProductId, productId)
                            .eq(ProductComment::getOrderId, orderId)
                            .eq(ProductComment::getDelFlag, 0));
            if (count > 0) {
                throw new BusinessException("您已对该商品评价过");
            }
        }

        ProductComment comment = new ProductComment();
        comment.setUserId(userId);
        comment.setProductId(productId);
        comment.setOrderId(orderId);
        comment.setStar(star);
        comment.setContent(content);
        comment.setPictures(pictures);
        comment.setIsShow(1); // 默认显示
        productCommentMapper.insert(comment);

        log.info("用户提交评论成功，userId: {}, productId: {}, orderId: {}, star: {}", userId, productId, orderId, star);
        return comment;
    }
}
