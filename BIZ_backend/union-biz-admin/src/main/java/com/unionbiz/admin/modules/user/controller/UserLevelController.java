package com.unionbiz.admin.modules.user.controller;

import com.unionbiz.admin.modules.user.dto.UserLevelDTO;
import com.unionbiz.admin.modules.user.service.UserLevelService;
import com.unionbiz.admin.modules.user.vo.UserLevelVO;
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
 * 用户等级管理控制器
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/user/level")
@RequiredArgsConstructor
@Tag(name = "用户等级管理", description = "用户等级CRUD接口")
public class UserLevelController {

    private final UserLevelService userLevelService;

    @GetMapping("/list")
    @RequiresPermission(value = "user:level:list", description = "用户等级列表查询")
    @Operation(summary = "用户等级列表", description = "查询用户等级列表")
    public R<List<UserLevelVO>> list(@RequestParam(required = false) String name,
                                     @RequestParam(required = false) Integer isShow) {
        return userLevelService.listLevels(name, isShow);
    }

    @GetMapping("/{id}")
    @RequiresPermission(value = "user:level:query", description = "用户等级详情查询")
    @Operation(summary = "用户等级详情", description = "根据ID查询用户等级详情")
    public R<UserLevelVO> getById(@PathVariable Long id) {
        return R.ok(userLevelService.getLevelById(id));
    }

    @PostMapping
    @RequiresPermission(value = "user:level:add", description = "新增用户等级")
    @Operation(summary = "新增用户等级", description = "创建新用户等级")
    public R<Long> create(@Valid @RequestBody UserLevelDTO dto) {
        return R.ok(userLevelService.createLevel(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission(value = "user:level:edit", description = "修改用户等级")
    @Operation(summary = "修改用户等级", description = "更新用户等级信息")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody UserLevelDTO dto) {
        userLevelService.updateLevel(id, dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @RequiresPermission(value = "user:level:remove", description = "删除用户等级")
    @Operation(summary = "删除用户等级", description = "删除用户等级")
    public R<Void> delete(@PathVariable Long id) {
        userLevelService.deleteLevel(id);
        return R.ok();
    }
}
