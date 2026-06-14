package com.unionbiz.admin.modules.decoration.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.admin.modules.decoration.dto.AtmosphereDTO;
import com.unionbiz.admin.modules.decoration.service.AtmosphereService;
import com.unionbiz.admin.modules.decoration.vo.AtmosphereVO;
import com.unionbiz.admin.security.RequiresPermission;
import com.unionbiz.common.dto.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 活动氛围图管理控制器
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/decoration/atmosphere")
@RequiredArgsConstructor
@Tag(name = "活动氛围图管理", description = "活动氛围图的增删改查接口")
public class AtmosphereController {

    private final AtmosphereService atmosphereService;

    /**
     * 分页查询氛围图列表
     */
    @GetMapping("/list")
    @RequiresPermission(value = "decoration:atmosphere:query", description = "查看氛围图列表")
    @Operation(summary = "氛围图列表", description = "分页查询活动氛围图列表，支持按类型/名称/状态筛选")
    public R<Page<AtmosphereVO>> list(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") long size,
            @Parameter(description = "活动类型") @RequestParam(required = false) String type,
            @Parameter(description = "名称关键字") @RequestParam(required = false) String name,
            @Parameter(description = "状态：0-禁用，1-启用") @RequestParam(required = false) Integer status) {
        return R.ok(atmosphereService.listAtmospheres(current, size, type, name, status));
    }

    /**
     * 查询氛围图详情
     */
    @GetMapping("/{id}")
    @RequiresPermission(value = "decoration:atmosphere:query", description = "查看氛围图详情")
    @Operation(summary = "氛围图详情", description = "根据ID查询氛围图详情")
    public R<AtmosphereVO> detail(@PathVariable Long id) {
        return R.ok(atmosphereService.getAtmosphereById(id));
    }

    /**
     * 根据活动类型查询启用的氛围图列表
     */
    @GetMapping("/type/{type}")
    @RequiresPermission(value = "decoration:atmosphere:query", description = "按类型查看氛围图")
    @Operation(summary = "按类型查询氛围图", description = "根据活动类型查询已启用的氛围图列表")
    public R<List<AtmosphereVO>> listByType(@PathVariable String type) {
        return R.ok(atmosphereService.listByType(type));
    }

    /**
     * 创建氛围图
     */
    @PostMapping
    @RequiresPermission(value = "decoration:atmosphere:add", description = "新增氛围图")
    @Operation(summary = "新增氛围图", description = "创建新的活动氛围图")
    public R<Long> create(@Valid @RequestBody AtmosphereDTO dto) {
        return R.ok(atmosphereService.createAtmosphere(dto));
    }

    /**
     * 更新氛围图
     */
    @PutMapping("/{id}")
    @RequiresPermission(value = "decoration:atmosphere:edit", description = "编辑氛围图")
    @Operation(summary = "编辑氛围图", description = "更新活动氛围图信息")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody AtmosphereDTO dto) {
        atmosphereService.updateAtmosphere(id, dto);
        return R.ok();
    }

    /**
     * 删除氛围图
     */
    @DeleteMapping("/{id}")
    @RequiresPermission(value = "decoration:atmosphere:delete", description = "删除氛围图")
    @Operation(summary = "删除氛围图", description = "删除指定活动氛围图")
    public R<Void> delete(@PathVariable Long id) {
        atmosphereService.deleteAtmosphere(id);
        return R.ok();
    }

    /**
     * 更新氛围图状态
     */
    @PutMapping("/{id}/status")
    @RequiresPermission(value = "decoration:atmosphere:edit", description = "修改氛围图状态")
    @Operation(summary = "更新状态", description = "启用/禁用氛围图")
    public R<Void> updateStatus(
            @PathVariable Long id,
            @Parameter(description = "状态：0-禁用，1-启用") @RequestParam Integer status) {
        atmosphereService.updateStatus(id, status);
        return R.ok();
    }
}