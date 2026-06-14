package com.unionbiz.admin.modules.system.controller;

import com.unionbiz.admin.modules.system.dto.SysAdminDTO;
import com.unionbiz.admin.modules.system.service.SysAdminService;
import com.unionbiz.admin.modules.system.vo.SysAdminVO;
import com.unionbiz.admin.security.RequiresPermission;
import com.unionbiz.common.dto.PageParam;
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
 * 管理员管理控制器
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/sys/admin")
@RequiredArgsConstructor
@Tag(name = "管理员管理", description = "管理员CRUD接口")
public class SysAdminController {

    private final SysAdminService sysAdminService;

    @GetMapping("/list")
    @RequiresPermission(value = "system:user:list", description = "管理员列表查询")
    @Operation(summary = "管理员列表", description = "分页查询管理员列表")
    public R<List<SysAdminVO>> list(PageParam pageParam,
                                    @RequestParam(required = false) String username,
                                    @RequestParam(required = false) Integer status) {
        return sysAdminService.listAdmins(pageParam, username, status);
    }

    @GetMapping("/{id}")
    @RequiresPermission(value = "system:user:query", description = "管理员详情查询")
    @Operation(summary = "管理员详情", description = "根据ID查询管理员详情")
    public R<SysAdminVO> getById(@PathVariable Long id) {
        return R.ok(sysAdminService.getAdminById(id));
    }

    @PostMapping
    @RequiresPermission(value = "system:user:add", description = "新增管理员")
    @Operation(summary = "新增管理员", description = "创建新管理员")
    public R<Long> create(@Valid @RequestBody SysAdminDTO dto) {
        return R.ok(sysAdminService.createAdmin(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission(value = "system:user:edit", description = "修改管理员")
    @Operation(summary = "修改管理员", description = "更新管理员信息")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody SysAdminDTO dto) {
        sysAdminService.updateAdmin(id, dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @RequiresPermission(value = "system:user:remove", description = "删除管理员")
    @Operation(summary = "删除管理员", description = "逻辑删除管理员")
    public R<Void> delete(@PathVariable Long id) {
        sysAdminService.deleteAdmin(id);
        return R.ok();
    }

    @PutMapping("/{id}/status")
    @RequiresPermission(value = "system:user:edit", description = "修改管理员状态")
    @Operation(summary = "修改管理员状态", description = "启用/禁用管理员")
    public R<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        sysAdminService.updateAdminStatus(id, status);
        return R.ok();
    }

    @PutMapping("/{id}/resetPwd")
    @RequiresPermission(value = "system:user:resetPwd", description = "重置管理员密码")
    @Operation(summary = "重置密码", description = "重置管理员密码")
    public R<Void> resetPassword(@PathVariable Long id, @RequestParam String password) {
        sysAdminService.resetPassword(id, password);
        return R.ok();
    }
}
