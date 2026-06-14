package com.unionbiz.admin.modules.system.controller;

import com.unionbiz.admin.modules.system.dto.SysRoleDTO;
import com.unionbiz.admin.modules.system.service.SysRoleService;
import com.unionbiz.admin.modules.system.vo.SysRoleVO;
import com.unionbiz.admin.security.RequiresPermission;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 角色管理控制器
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/sys/role")
@RequiredArgsConstructor
@Tag(name = "角色管理", description = "角色CRUD接口")
public class SysRoleController {

    private final SysRoleService sysRoleService;

    @GetMapping("/list")
    @RequiresPermission(value = "system:role:list", description = "角色列表查询")
    @Operation(summary = "角色列表", description = "分页查询角色列表")
    public R<List<SysRoleVO>> list(PageParam pageParam,
                                   @RequestParam(required = false) String name,
                                   @RequestParam(required = false) Integer status) {
        return sysRoleService.listRoles(pageParam, name, status);
    }

    @GetMapping("/{id}")
    @RequiresPermission(value = "system:role:query", description = "角色详情查询")
    @Operation(summary = "角色详情", description = "根据ID查询角色详情")
    public R<SysRoleVO> getById(@PathVariable Long id) {
        return R.ok(sysRoleService.getRoleById(id));
    }

    @PostMapping
    @RequiresPermission(value = "system:role:add", description = "新增角色")
    @Operation(summary = "新增角色", description = "创建新角色")
    public R<Long> create(@Valid @RequestBody SysRoleDTO dto) {
        return R.ok(sysRoleService.createRole(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission(value = "system:role:edit", description = "修改角色")
    @Operation(summary = "修改角色", description = "更新角色信息")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody SysRoleDTO dto) {
        sysRoleService.updateRole(id, dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @RequiresPermission(value = "system:role:remove", description = "删除角色")
    @Operation(summary = "删除角色", description = "逻辑删除角色")
    public R<Void> delete(@PathVariable Long id) {
        sysRoleService.deleteRole(id);
        return R.ok();
    }

    @PutMapping("/{id}/status")
    @RequiresPermission(value = "system:role:edit", description = "修改角色状态")
    @Operation(summary = "修改角色状态", description = "启用/禁用角色")
    public R<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        sysRoleService.updateRoleStatus(id, status);
        return R.ok();
    }

    @PutMapping("/{id}/menus")
    @RequiresPermission(value = "system:role:edit", description = "角色权限分配")
    @Operation(summary = "分配角色菜单权限", description = "为角色分配菜单权限（覆盖更新）")
    public R<Void> assignMenus(
            @Parameter(description = "角色ID", required = true) @PathVariable Long id,
            @Parameter(description = "菜单ID列表", required = true) @RequestBody List<Long> menuIds) {
        sysRoleService.assignMenus(id, menuIds);
        return R.ok();
    }
}
