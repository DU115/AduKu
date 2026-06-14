package com.unionbiz.service.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.unionbiz.service.product.entity.ProductSku;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品SKU Mapper接口
 *
 * @author UnionBiz Team
 */
@Mapper
public interface ProductSkuMapper extends BaseMapper<ProductSku> {
}