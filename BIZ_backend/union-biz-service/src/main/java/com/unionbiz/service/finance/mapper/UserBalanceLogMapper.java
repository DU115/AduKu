package com.unionbiz.service.finance.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.unionbiz.service.finance.entity.UserBalanceLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 资金变动日志Mapper接口
 *
 * @author UnionBiz Team
 */
@Mapper
public interface UserBalanceLogMapper extends BaseMapper<UserBalanceLog> {
}