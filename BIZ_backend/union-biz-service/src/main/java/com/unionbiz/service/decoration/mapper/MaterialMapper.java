package com.unionbiz.service.decoration.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.unionbiz.service.decoration.entity.Material;
import org.apache.ibatis.annotations.Mapper;

/**
 * 素材Mapper接口
 *
 * @author UnionBiz Team
 */
@Mapper
public interface MaterialMapper extends BaseMapper<Material> {
}