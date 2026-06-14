package com.unionbiz.service.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.unionbiz.service.system.entity.VerifyOrder;
import org.apache.ibatis.annotations.Mapper;

/**
 * 核销订单记录 Mapper 接口
 *
 * @author UnionBiz Team
 */
@Mapper
public interface VerifyOrderMapper extends BaseMapper<VerifyOrder> {
}