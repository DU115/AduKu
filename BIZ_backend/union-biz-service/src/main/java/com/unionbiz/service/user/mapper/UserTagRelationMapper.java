package com.unionbiz.service.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.unionbiz.service.user.entity.UserTagRelation;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户标签关联Mapper接口
 *
 * @author UnionBiz Team
 */
@Mapper
public interface UserTagRelationMapper extends BaseMapper<UserTagRelation> {
}