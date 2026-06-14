package com.unionbiz.service.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.unionbiz.service.product.entity.ProductComment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品评论Mapper接口
 *
 * @author UnionBiz Team
 */
@Mapper
public interface ProductCommentMapper extends BaseMapper<ProductComment> {
}