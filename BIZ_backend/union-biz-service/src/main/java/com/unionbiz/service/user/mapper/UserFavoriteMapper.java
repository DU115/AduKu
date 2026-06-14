package com.unionbiz.service.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.unionbiz.service.user.entity.UserFavorite;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户商品收藏 Mapper 接口
 *
 * @author UnionBiz Team
 */
@Mapper
public interface UserFavoriteMapper extends BaseMapper<UserFavorite> {
}