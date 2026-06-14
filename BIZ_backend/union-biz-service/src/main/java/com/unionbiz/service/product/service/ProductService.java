package com.unionbiz.service.product.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.product.entity.Product;
import com.unionbiz.service.product.mapper.ProductMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 商品管理服务层
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
public class ProductService extends ServiceImpl<ProductMapper, Product> {

    /**
     * 分页查询商品列表
     *
     * @param pageParam  分页参数
     * @param name       商品名称（模糊查询）
     * @param categoryId 分类ID
     * @param isShow     上架状态
     * @return 分页结果
     */
    public Page<Product> getProductPage(PageParam pageParam, String name, Long categoryId, Integer isShow) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isBlank()) {
            wrapper.like(Product::getName, name);
        }
        if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }
        if (isShow != null) {
            wrapper.eq(Product::getIsShow, isShow);
        }
        wrapper.orderByDesc(Product::getCreateTime);
        return page(new Page<>(pageParam.getPageNum(), pageParam.getPageSize()), wrapper);
    }

    /**
     * 获取商品详情
     *
     * @param productId 商品ID
     * @return 商品信息
     */
    public Product getProductDetail(Long productId) {
        Product product = getById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        return product;
    }

    /**
     * 新增商品
     *
     * @param product 商品信息
     */
    public void addProduct(Product product) {
        save(product);
        log.info("新增商品成功，productId: {}, name: {}", product.getId(), product.getName());
    }

    /**
     * 修改商品
     *
     * @param product 商品信息
     */
    public void updateProduct(Product product) {
        if (product.getId() == null) {
            throw new BusinessException("商品ID不能为空");
        }
        updateById(product);
        log.info("修改商品成功，productId: {}", product.getId());
    }

    /**
     * 删除商品（逻辑删除）
     *
     * @param productId 商品ID
     */
    public void deleteProduct(Long productId) {
        if (productId == null) {
            throw new BusinessException("商品ID不能为空");
        }
        removeById(productId);
        log.info("删除商品成功，productId: {}", productId);
    }

    /**
     * 商品上架/下架
     *
     * @param productId 商品ID
     * @param isShow    1-上架，0-下架
     */
    public void updateShowStatus(Long productId, Integer isShow) {
        Product product = new Product();
        product.setId(productId);
        product.setIsShow(isShow);
        updateById(product);
        log.info("商品{}操作成功，productId: {}", isShow == 1 ? "上架" : "下架", productId);
    }

    /**
     * 批量删除商品
     *
     * @param productIds 商品ID列表
     */
    public void batchDelete(java.util.List<Long> productIds) {
        if (productIds == null || productIds.isEmpty()) {
            return;
        }
        removeByIds(productIds);
        log.info("批量删除商品成功，count: {}", productIds.size());
    }

    /**
     * 批量上架/下架
     *
     * @param productIds 商品ID列表
     * @param isShow     1-上架，0-下架
     */
    public void batchUpdateShow(java.util.List<Long> productIds, Integer isShow) {
        if (productIds == null || productIds.isEmpty()) {
            return;
        }
        for (Long productId : productIds) {
            Product product = new Product();
            product.setId(productId);
            product.setIsShow(isShow);
            updateById(product);
        }
        log.info("批量{}商品成功，count: {}", isShow == 1 ? "上架" : "下架", productIds.size());
    }
}