package com.unionbiz.admin.modules.system.service;

import com.unionbiz.admin.modules.system.dto.SysMenuDTO;
import com.unionbiz.admin.modules.system.vo.SysMenuVO;

import java.util.List;

/**
 * 菜单管理服务接口
 *
 * @author UnionBiz Team
 */
public interface SysMenuService {

    /**
     * 查询菜单列表（树形结构）
     *
     * @param name   菜单名称（可选）
     * @param status 状态（可选）
     * @return 菜单树形列表
     */
    List<SysMenuVO> listMenus(String name, Integer status);

    /**
     * 根据ID查询菜单详情
     *
     * @param id 菜单ID
     * @return 菜单详情
     */
    SysMenuVO getMenuById(Long id);

    /**
     * 创建菜单
     *
     * @param dto 菜单信息
     * @return 菜单ID
     */
    Long createMenu(SysMenuDTO dto);

    /**
     * 更新菜单
     *
     * @param id  菜单ID
     * @param dto 菜单信息
     */
    void updateMenu(Long id, SysMenuDTO dto);

    /**
     * 删除菜单
     *
     * @param id 菜单ID
     */
    void deleteMenu(Long id);
}
