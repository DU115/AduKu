package com.unionbiz.admin.modules.system.controller;

import com.unionbiz.admin.modules.system.dto.SysMenuDTO;
import com.unionbiz.admin.modules.system.service.SysMenuService;
import com.unionbiz.admin.modules.system.vo.SysMenuVO;
import com.unionbiz.admin.security.RequiresPermission;
import com.unionbiz.common.dto.R;
import io.swagger.v3.oas.annotations.Operation;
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
 * 菜单管理控制器
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/sys/menu")
@RequiredArgsConstructor
@Tag(name = "菜单管理", description = "菜单权限CRUD接口")
public class SysMenuController {

    private final SysMenuService sysMenuService;

    @GetMapping("/list")
    @RequiresPermission(value = "system:menu:list", description = "菜单列表查询")
    @Operation(summary = "菜单列表", description = "查询菜单列表（树形结构）")
    public R<List<SysMenuVO>> list(@RequestParam(required = false) String name,
                                   @RequestParam(required = false) Integer status) {
        return R.ok(sysMenuService.listMenus(name, status));
    }

    @GetMapping("/{id}")
    @RequiresPermission(value = "system:menu:query", description = "菜单详情查询")
    @Operation(summary = "菜单详情", description = "根据ID查询菜单详情")
    public R<SysMenuVO> getById(@PathVariable Long id) {
        return R.ok(sysMenuService.getMenuById(id));
    }

    @PostMapping
    @RequiresPermission(value = "system:menu:add", description = "新增菜单")
    @Operation(summary = "新增菜单", description = "创建新菜单")
    public R<Long> create(@Valid @RequestBody SysMenuDTO dto) {
        return R.ok(sysMenuService.createMenu(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission(value = "system:menu:edit", description = "修改菜单")
    @Operation(summary = "修改菜单", description = "更新菜单信息")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody SysMenuDTO dto) {
        sysMenuService.updateMenu(id, dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @RequiresPermission(value = "system:menu:remove", description = "删除菜单")
    @Operation(summary = "删除菜单", description = "逻辑删除菜单")
    public R<Void> delete(@PathVariable Long id) {
        sysMenuService.deleteMenu(id);
        return R.ok();
    }
}
