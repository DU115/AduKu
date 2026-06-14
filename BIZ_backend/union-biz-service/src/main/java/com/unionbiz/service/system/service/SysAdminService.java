package com.unionbiz.service.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.unionbiz.service.system.entity.SysAdmin;
import com.unionbiz.service.system.entity.SysMenu;
import com.unionbiz.service.system.entity.SysRole;
import com.unionbiz.service.system.mapper.SysAdminMapper;
import com.unionbiz.service.system.mapper.SysMenuMapper;
import com.unionbiz.service.system.mapper.SysRoleMapper;
import com.unionbiz.service.system.mapper.SysRoleMenuMapper;
import com.unionbiz.service.system.entity.SysRoleMenu;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 管理员服务层
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysAdminService extends ServiceImpl<SysAdminMapper, SysAdmin> {

    private final SysRoleMapper roleMapper;
    private final SysRoleMenuMapper roleMenuMapper;
    private final SysMenuMapper menuMapper;

    /**
     * 根据用户名查询管理员
     *
     * @param username 用户名
     * @return 管理员信息
     */
    public SysAdmin getByUsername(String username) {
        return getOne(new LambdaQueryWrapper<SysAdmin>()
                .eq(SysAdmin::getUsername, username));
    }

    /**
     * 更新管理员最后登录信息
     *
     * @param adminId 管理员ID
     * @param ip      登录IP
     */
    public void updateLoginInfo(Long adminId, String ip) {
        SysAdmin admin = new SysAdmin();
        admin.setId(adminId);
        admin.setLastLoginTime(LocalDateTime.now());
        admin.setLastLoginIp(ip);
        updateById(admin);
        log.info("更新管理员登录信息，adminId: {}, ip: {}", adminId, ip);
    }

    /**
     * 获取管理员角色信息
     *
     * @param roleId 角色ID
     * @return 角色信息
     */
    public SysRole getRoleById(Long roleId) {
        return roleMapper.selectById(roleId);
    }

    /**
     * 获取角色的菜单权限列表
     *
     * @param roleId 角色ID
     * @return 菜单权限列表
     */
    public List<SysMenu> getMenusByRoleId(Long roleId) {
        // 查询角色关联的菜单ID列表
        List<SysRoleMenu> roleMenus = roleMenuMapper.selectList(
                new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, roleId));
        if (roleMenus == null || roleMenus.isEmpty()) {
            return List.of();
        }
        List<Long> menuIds = roleMenus.stream()
                .map(SysRoleMenu::getMenuId)
                .collect(Collectors.toList());
        // 查询菜单详情
        return menuMapper.selectBatchIds(menuIds);
    }

    /**
     * 获取管理员信息（含角色和权限）
     *
     * @param adminId 管理员ID
     * @return 管理员信息
     */
    public SysAdmin getAdminInfo(Long adminId) {
        return getById(adminId);
    }
}