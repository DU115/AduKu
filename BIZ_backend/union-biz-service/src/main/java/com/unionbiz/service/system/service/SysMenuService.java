package com.unionbiz.service.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.system.entity.SysMenu;
import com.unionbiz.service.system.mapper.SysMenuMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜单权限管理服务层
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
public class SysMenuService extends ServiceImpl<SysMenuMapper, SysMenu> {

    /**
     * 获取菜单树形列表
     *
     * @return 树形菜单列表
     */
    public List<SysMenu> getMenuTree() {
        List<SysMenu> allMenus = list(new LambdaQueryWrapper<SysMenu>()
                .orderByAsc(SysMenu::getSort)
                .orderByAsc(SysMenu::getId));
        return buildTree(allMenus, 0L);
    }

    /**
     * 获取全部菜单（平铺）
     *
     * @return 菜单列表
     */
    public List<SysMenu> getAllMenus() {
        return list(new LambdaQueryWrapper<SysMenu>()
                .orderByAsc(SysMenu::getSort)
                .orderByAsc(SysMenu::getId));
    }

    /**
     * 新增菜单
     *
     * @param menu 菜单信息
     */
    public void addMenu(SysMenu menu) {
        save(menu);
        log.info("新增菜单成功，menuId: {}, name: {}", menu.getId(), menu.getName());
    }

    /**
     * 修改菜单
     *
     * @param menu 菜单信息
     */
    public void updateMenu(SysMenu menu) {
        if (menu.getId() == null) {
            throw new BusinessException("菜单ID不能为空");
        }
        // 不能将自己设为自己的子菜单
        if (menu.getPid() != null && menu.getPid().equals(menu.getId())) {
            throw new BusinessException("父菜单不能是自己");
        }
        updateById(menu);
        log.info("修改菜单成功，menuId: {}", menu.getId());
    }

    /**
     * 删除菜单
     *
     * @param menuId 菜单ID
     */
    public void deleteMenu(Long menuId) {
        if (menuId == null) {
            throw new BusinessException("菜单ID不能为空");
        }
        // 检查是否有子菜单
        long childCount = count(new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getPid, menuId));
        if (childCount > 0) {
            throw new BusinessException("该菜单下有子菜单，不能删除");
        }
        removeById(menuId);
        log.info("删除菜单成功，menuId: {}", menuId);
    }

    /**
     * 构建菜单树形结构
     *
     * @param menus    所有菜单列表
     * @param parentId 父菜单ID
     * @return 树形结构
     */
    private List<SysMenu> buildTree(List<SysMenu> menus, Long parentId) {
        return menus.stream()
                .filter(m -> {
                    if (parentId == 0L) {
                        return m.getPid() == null || m.getPid() == 0;
                    }
                    return parentId.equals(m.getPid());
                })
                .peek(m -> m.setChildren(buildTree(menus, m.getId())))
                .collect(Collectors.toList());
    }
}