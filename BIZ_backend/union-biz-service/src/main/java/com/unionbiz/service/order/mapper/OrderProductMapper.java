package com.unionbiz.service.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.unionbiz.service.order.entity.OrderProduct;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单商品Mapper接口
 *
 * @author UnionBiz Team
 */
@Mapper
public interface OrderProductMapper extends BaseMapper<OrderProduct> {
}