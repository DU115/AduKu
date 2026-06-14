package com.unionbiz.admin.modules.user.controller;

import com.unionbiz.admin.modules.user.dto.UserQueryDTO;
import com.unionbiz.admin.modules.user.dto.UserUpdateDTO;
import com.unionbiz.admin.modules.user.service.UserService;
import com.unionbiz.admin.modules.user.vo.UserVO;
import com.unionbiz.admin.security.RequiresPermission;
import com.unionbiz.common.dto.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 用户管理控制器
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/user")
@RequiredArgsConstructor
@Tag(name = "用户管理", description = "用户CRUD接口")
public class UserController {

    private final UserService userService;

    @GetMapping("/list")
    @RequiresPermission(value = "user:list:view", description = "用户列表查询")
    @Operation(summary = "用户列表", description = "分页查询用户列表")
    public R<List<UserVO>> list(UserQueryDTO queryDTO) {
        return userService.listUsers(queryDTO);
    }

    @GetMapping("/{id}")
    @RequiresPermission(value = "user:info:view", description = "用户详情查询")
    @Operation(summary = "用户详情", description = "根据ID查询用户详情")
    public R<UserVO> getById(@PathVariable Long id) {
        return R.ok(userService.getUserById(id));
    }

    @PutMapping("/{id}")
    @RequiresPermission(value = "user:info:edit", description = "修改用户")
    @Operation(summary = "修改用户", description = "更新用户信息")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody UserUpdateDTO updateDTO) {
        userService.updateUser(id, updateDTO);
        return R.ok();
    }

    @PutMapping("/{id}/status")
    @RequiresPermission(value = "user:info:edit", description = "修改用户状态")
    @Operation(summary = "修改用户状态", description = "启用/禁用用户")
    public R<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.updateUserStatus(id, status);
        return R.ok();
    }

    @PutMapping("/batch/group")
    @RequiresPermission(value = "user:info:edit", description = "批量设置分组")
    @Operation(summary = "批量设置分组", description = "批量设置用户分组")
    public R<Void> batchSetGroup(@RequestParam List<Long> userIds, @RequestParam Long groupId) {
        userService.batchSetGroup(userIds, groupId);
        return R.ok();
    }

    @PutMapping("/batch/tags")
    @RequiresPermission(value = "user:info:edit", description = "批量设置标签")
    @Operation(summary = "批量设置标签", description = "批量设置用户标签")
    public R<Void> batchSetTags(@RequestParam List<Long> userIds, @RequestParam List<Long> tagIds) {
        userService.batchSetTags(userIds, tagIds);
        return R.ok();
    }

    @PutMapping("/batch/level")
    @RequiresPermission(value = "user:info:edit", description = "批量设置等级")
    @Operation(summary = "批量设置等级", description = "批量设置用户等级")
    public R<Void> batchSetLevel(@RequestParam List<Long> userIds, @RequestParam Long levelId) {
        userService.batchSetLevel(userIds, levelId);
        return R.ok();
    }
}
