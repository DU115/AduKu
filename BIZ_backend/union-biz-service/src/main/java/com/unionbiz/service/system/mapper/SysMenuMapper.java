package com.unionbiz.service.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.unionbiz.service.system.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;

/**
 * 菜单权限Mapper接口
 *
 * @author UnionBiz Team
 */
@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenu> {
}