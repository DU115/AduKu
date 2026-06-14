package com.unionbiz.admin.modules.system.service;

import com.unionbiz.admin.modules.system.dto.SysRoleDTO;
import com.unionbiz.admin.modules.system.vo.SysRoleVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;

import java.util.List;

/**
 * 角色管理服务接口
 *
 * @author UnionBiz Team
 */
public interface SysRoleService {

    /**
     * 分页查询角色列表
     *
     * @param pageParam 分页参数
     * @param name      角色名称（可选）
     * @param status    状态（可选）
     * @return 角色列表
     */
    R<List<SysRoleVO>> listRoles(PageParam pageParam, String name, Integer status);

    /**
     * 根据ID查询角色详情
     *
     * @param id 角色ID
     * @return 角色详情
     */
    SysRoleVO getRoleById(Long id);

    /**
     * 创建角色
     *
     * @param dto 角色信息
     * @return 角色ID
     */
    Long createRole(SysRoleDTO dto);

    /**
     * 更新角色
     *
     * @param id  角色ID
     * @param dto 角色信息
     */
    void updateRole(Long id, SysRoleDTO dto);

    /**
     * 删除角色
     *
     * @param id 角色ID
     */
    void deleteRole(Long id);

    /**
     * 修改角色状态
     *
     * @param id     角色ID
     * @param status 状态
     */
    void updateRoleStatus(Long id, Integer status);

    /**
     * 分配角色菜单权限
     *
     * @param roleId  角色ID
     * @param menuIds 菜单ID列表
     */
    void assignMenus(Long roleId, List<Long> menuIds);
}
