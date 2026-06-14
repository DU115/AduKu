package com.unionbiz.service.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.system.entity.SysRole;
import com.unionbiz.service.system.entity.SysRoleMenu;
import com.unionbiz.service.system.mapper.SysRoleMapper;
import com.unionbiz.service.system.mapper.SysRoleMenuMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 角色管理服务层
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SysRoleService extends ServiceImpl<SysRoleMapper, SysRole> {

    private final SysRoleMenuMapper roleMenuMapper;

    /**
     * 分页查询角色列表
     *
     * @param pageParam 分页参数
     * @param name      角色名称（模糊查询，可选）
     * @param status    状态（可选）
     * @return 分页结果
     */
    public Page<SysRole> getRolePage(PageParam pageParam, String name, Integer status) {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isBlank()) {
            wrapper.like(SysRole::getName, name);
        }
        if (status != null) {
            wrapper.eq(SysRole::getStatus, status);
        }
        wrapper.orderByAsc(SysRole::getId);
        return page(new Page<>(pageParam.getPageNum(), pageParam.getPageSize()), wrapper);
    }

    /**
     * 获取所有启用的角色列表
     *
     * @return 角色列表
     */
    public List<SysRole> getAllEnabledRoles() {
        return list(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getStatus, 1)
                .orderByAsc(SysRole::getId));
    }

    /**
     * 新增角色
     *
     * @param role 角色信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void addRole(SysRole role) {
        // 校验角色标识唯一性
        if (role.getCode() != null) {
            long count = count(new LambdaQueryWrapper<SysRole>()
                    .eq(SysRole::getCode, role.getCode()));
            if (count > 0) {
                throw new BusinessException("角色标识已存在");
            }
        }
        save(role);
        log.info("新增角色成功，roleId: {}, name: {}", role.getId(), role.getName());
    }

    /**
     * 修改角色
     *
     * @param role 角色信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateRole(SysRole role) {
        if (role.getId() == null) {
            throw new BusinessException("角色ID不能为空");
        }
        // 校验角色标识唯一性（排除自身）
        if (role.getCode() != null) {
            long count = count(new LambdaQueryWrapper<SysRole>()
                    .eq(SysRole::getCode, role.getCode())
                    .ne(SysRole::getId, role.getId()));
            if (count > 0) {
                throw new BusinessException("角色标识已存在");
            }
        }
        updateById(role);
        log.info("修改角色成功，roleId: {}", role.getId());
    }

    /**
     * 删除角色
     *
     * @param roleId 角色ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(Long roleId) {
        if (roleId == null) {
            throw new BusinessException("角色ID不能为空");
        }
        // TODO: 校验是否有管理员使用该角色
        removeById(roleId);
        // 同时删除角色菜单关联
        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>()
                .eq(SysRoleMenu::getRoleId, roleId));
        log.info("删除角色成功，roleId: {}", roleId);
    }

    /**
     * 分配角色菜单权限
     *
     * @param roleId  角色ID
     * @param menuIds 菜单ID列表
     */
    @Transactional(rollbackFor = Exception.class)
    public void assignMenus(Long roleId, List<Long> menuIds) {
        if (roleId == null) {
            throw new BusinessException("角色ID不能为空");
        }
        // 先删除原有关联
        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>()
                .eq(SysRoleMenu::getRoleId, roleId));
        // 批量插入新关联
        if (menuIds != null && !menuIds.isEmpty()) {
            for (Long menuId : menuIds) {
                SysRoleMenu roleMenu = new SysRoleMenu();
                roleMenu.setRoleId(roleId);
                roleMenu.setMenuId(menuId);
                roleMenuMapper.insert(roleMenu);
            }
        }
        log.info("分配角色菜单权限成功，roleId: {}, menuCount: {}", roleId,
                menuIds != null ? menuIds.size() : 0);
    }

    /**
     * 获取角色关联的菜单ID列表
     *
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    public List<Long> getRoleMenuIds(Long roleId) {
        List<SysRoleMenu> roleMenus = roleMenuMapper.selectList(
                new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, roleId));
        return roleMenus.stream().map(SysRoleMenu::getMenuId).toList();
    }
}