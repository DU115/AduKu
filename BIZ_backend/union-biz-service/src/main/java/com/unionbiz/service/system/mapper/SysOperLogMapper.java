package com.unionbiz.service.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.unionbiz.service.system.entity.SysOperLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 操作日志Mapper接口
 *
 * @author UnionBiz Team
 */
@Mapper
public interface SysOperLogMapper extends BaseMapper<SysOperLog> {
}