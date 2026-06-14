package com.unionbiz.service.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.unionbiz.service.product.entity.Product;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品Mapper接口
 *
 * @author UnionBiz Team
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {
}