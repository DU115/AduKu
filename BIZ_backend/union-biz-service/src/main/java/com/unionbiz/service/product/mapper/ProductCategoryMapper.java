package com.unionbiz.service.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.unionbiz.service.product.entity.ProductCategory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品分类Mapper接口
 *
 * @author UnionBiz Team
 */
@Mapper
public interface ProductCategoryMapper extends BaseMapper<ProductCategory> {
}