package com.unionbiz.service.cart.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.unionbiz.service.cart.entity.Cart;
import org.apache.ibatis.annotations.Mapper;

/**
 * 购物车Mapper接口
 *
 * @author UnionBiz Team
 */
@Mapper
public interface CartMapper extends BaseMapper<Cart> {
}