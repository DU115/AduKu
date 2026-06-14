package com.unionbiz.admin.modules.user.controller;

import com.unionbiz.admin.modules.user.dto.UserGroupDTO;
import com.unionbiz.admin.modules.user.service.UserGroupService;
import com.unionbiz.admin.modules.user.vo.UserGroupVO;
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
 * 用户分组管理控制器
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/user/group")
@RequiredArgsConstructor
@Tag(name = "用户分组管理", description = "用户分组CRUD接口")
public class UserGroupController {

    private final UserGroupService userGroupService;

    @GetMapping("/list")
    @RequiresPermission(value = "user:group:list", description = "用户分组列表查询")
    @Operation(summary = "用户分组列表", description = "分页查询用户分组列表")
    public R<List<UserGroupVO>> list(PageParam pageParam,
                                     @RequestParam(required = false) String name,
                                     @RequestParam(required = false) Integer isShow) {
        return userGroupService.listGroups(pageParam, name, isShow);
    }

    @GetMapping("/{id}")
    @RequiresPermission(value = "user:group:query", description = "用户分组详情查询")
    @Operation(summary = "用户分组详情", description = "根据ID查询用户分组详情")
    public R<UserGroupVO> getById(@PathVariable Long id) {
        return R.ok(userGroupService.getGroupById(id));
    }

    @PostMapping
    @RequiresPermission(value = "user:group:add", description = "新增用户分组")
    @Operation(summary = "新增用户分组", description = "创建新用户分组")
    public R<Long> create(@Valid @RequestBody UserGroupDTO dto) {
        return R.ok(userGroupService.createGroup(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission(value = "user:group:edit", description = "修改用户分组")
    @Operation(summary = "修改用户分组", description = "更新用户分组信息")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody UserGroupDTO dto) {
        userGroupService.updateGroup(id, dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @RequiresPermission(value = "user:group:remove", description = "删除用户分组")
    @Operation(summary = "删除用户分组", description = "删除用户分组")
    public R<Void> delete(@PathVariable Long id) {
        userGroupService.deleteGroup(id);
        return R.ok();
    }
}
