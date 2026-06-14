package com.unionbiz.service.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.unionbiz.service.order.entity.OrderInfo;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单Mapper接口
 *
 * @author UnionBiz Team
 */
@Mapper
public interface OrderInfoMapper extends BaseMapper<OrderInfo> {
}