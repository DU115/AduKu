package com.unionbiz.admin.modules.decoration.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.admin.modules.decoration.dto.FrameDTO;
import com.unionbiz.admin.modules.decoration.service.FrameService;
import com.unionbiz.admin.modules.decoration.vo.FrameVO;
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
 * 活动边框管理控制器
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/decoration/frame")
@RequiredArgsConstructor
@Tag(name = "活动边框管理", description = "活动边框的增删改查接口")
public class FrameController {

    private final FrameService frameService;

    /**
     * 分页查询边框列表
     */
    @GetMapping("/list")
    @RequiresPermission(value = "decoration:frame:query", description = "查看活动边框列表")
    @Operation(summary = "边框列表", description = "分页查询活动边框列表，支持按类型/名称/状态筛选")
    public R<Page<FrameVO>> list(
            @Parameter(description = "当前页码") @RequestParam(defaultValue = "1") long current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") long size,
            @Parameter(description = "活动类型") @RequestParam(required = false) String type,
            @Parameter(description = "名称关键字") @RequestParam(required = false) String name,
            @Parameter(description = "状态：0-禁用，1-启用") @RequestParam(required = false) Integer status) {
        return R.ok(frameService.listFrames(current, size, type, name, status));
    }

    /**
     * 查询边框详情
     */
    @GetMapping("/{id}")
    @RequiresPermission(value = "decoration:frame:query", description = "查看活动边框详情")
    @Operation(summary = "边框详情", description = "根据ID查询活动边框详情")
    public R<FrameVO> detail(@PathVariable Long id) {
        return R.ok(frameService.getFrameById(id));
    }

    /**
     * 根据活动类型查询启用的边框列表
     */
    @GetMapping("/type/{type}")
    @RequiresPermission(value = "decoration:frame:query", description = "按类型查看活动边框")
    @Operation(summary = "按类型查询边框", description = "根据活动类型查询已启用的边框列表")
    public R<List<FrameVO>> listByType(@PathVariable String type) {
        return R.ok(frameService.listByType(type));
    }

    /**
     * 创建边框
     */
    @PostMapping
    @RequiresPermission(value = "decoration:frame:add", description = "新增活动边框")
    @Operation(summary = "新增边框", description = "创建新的活动边框，支持颜色边框和图片边框两种样式")
    public R<Long> create(@Valid @RequestBody FrameDTO dto) {
        return R.ok(frameService.createFrame(dto));
    }

    /**
     * 更新边框
     */
    @PutMapping("/{id}")
    @RequiresPermission(value = "decoration:frame:edit", description = "编辑活动边框")
    @Operation(summary = "编辑边框", description = "更新活动边框信息")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody FrameDTO dto) {
        frameService.updateFrame(id, dto);
        return R.ok();
    }

    /**
     * 删除边框
     */
    @DeleteMapping("/{id}")
    @RequiresPermission(value = "decoration:frame:delete", description = "删除活动边框")
    @Operation(summary = "删除边框", description = "删除指定活动边框")
    public R<Void> delete(@PathVariable Long id) {
        frameService.deleteFrame(id);
        return R.ok();
    }

    /**
     * 更新边框状态
     */
    @PutMapping("/{id}/status")
    @RequiresPermission(value = "decoration:frame:edit", description = "修改活动边框状态")
    @Operation(summary = "更新状态", description = "启用/禁用活动边框")
    public R<Void> updateStatus(
            @PathVariable Long id,
            @Parameter(description = "状态：0-禁用，1-启用") @RequestParam Integer status) {
        frameService.updateStatus(id, status);
        return R.ok();
    }
}