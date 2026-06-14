package com.unionbiz.admin.modules.user.controller;

import com.unionbiz.admin.modules.user.dto.UserTagDTO;
import com.unionbiz.admin.modules.user.service.UserTagService;
import com.unionbiz.admin.modules.user.vo.UserTagVO;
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
 * 用户标签管理控制器
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/user/tag")
@RequiredArgsConstructor
@Tag(name = "用户标签管理", description = "用户标签CRUD接口")
public class UserTagController {

    private final UserTagService userTagService;

    @GetMapping("/list")
    @RequiresPermission(value = "user:tag:list", description = "用户标签列表查询")
    @Operation(summary = "用户标签列表", description = "查询用户标签列表")
    public R<List<UserTagVO>> list(@RequestParam(required = false) String name) {
        return userTagService.listTags(name);
    }

    @GetMapping("/{id}")
    @RequiresPermission(value = "user:tag:query", description = "用户标签详情查询")
    @Operation(summary = "用户标签详情", description = "根据ID查询用户标签详情")
    public R<UserTagVO> getById(@PathVariable Long id) {
        return R.ok(userTagService.getTagById(id));
    }

    @PostMapping
    @RequiresPermission(value = "user:tag:add", description = "新增用户标签")
    @Operation(summary = "新增用户标签", description = "创建新用户标签")
    public R<Long> create(@Valid @RequestBody UserTagDTO dto) {
        return R.ok(userTagService.createTag(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission(value = "user:tag:edit", description = "修改用户标签")
    @Operation(summary = "修改用户标签", description = "更新用户标签信息")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody UserTagDTO dto) {
        userTagService.updateTag(id, dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @RequiresPermission(value = "user:tag:remove", description = "删除用户标签")
    @Operation(summary = "删除用户标签", description = "删除用户标签")
    public R<Void> delete(@PathVariable Long id) {
        userTagService.deleteTag(id);
        return R.ok();
    }
}
