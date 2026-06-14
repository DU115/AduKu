package com.unionbiz.service.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.unionbiz.service.user.entity.UserAddress;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户收货地址Mapper接口
 *
 * @author UnionBiz Team
 */
@Mapper
public interface UserAddressMapper extends BaseMapper<UserAddress> {
}