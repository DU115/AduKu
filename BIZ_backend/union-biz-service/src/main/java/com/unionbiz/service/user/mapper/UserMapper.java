package com.unionbiz.service.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.unionbiz.service.user.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户Mapper接口
 *
 * @author UnionBiz Team
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}