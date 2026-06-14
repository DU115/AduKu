package com.unionbiz.admin.modules.system.controller;

import com.unionbiz.admin.modules.system.dto.PickupPointDTO;
import com.unionbiz.admin.modules.system.service.PickupPointService;
import com.unionbiz.admin.modules.system.vo.PickupPointVO;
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
 * 提货点管理控制器
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/pickup-point")
@RequiredArgsConstructor
@Tag(name = "提货点管理", description = "提货点CRUD接口")
public class PickupPointController {

    private final PickupPointService pickupPointService;

    @GetMapping("/list")
    @RequiresPermission(value = "setting:pickup:list", description = "提货点列表查询")
    @Operation(summary = "提货点列表", description = "分页查询提货点列表")
    public R<List<PickupPointVO>> list(PageParam pageParam,
                                       @RequestParam(required = false) String name,
                                       @RequestParam(required = false) Integer status) {
        return pickupPointService.listPickupPoints(pageParam, name, status);
    }

    @GetMapping("/all")
    @Operation(summary = "全部启用的提货点", description = "查询全部启用的提货点（下拉选择用）")
    public R<List<PickupPointVO>> all() {
        return R.ok(pickupPointService.listAllEnabled());
    }

    @GetMapping("/{id}")
    @RequiresPermission(value = "setting:pickup:query", description = "提货点详情查询")
    @Operation(summary = "提货点详情", description = "根据ID查询提货点详情")
    public R<PickupPointVO> getById(@PathVariable Long id) {
        return R.ok(pickupPointService.getPickupPointById(id));
    }

    @PostMapping
    @RequiresPermission(value = "setting:pickup:add", description = "新增提货点")
    @Operation(summary = "新增提货点", description = "创建新提货点")
    public R<Long> create(@Valid @RequestBody PickupPointDTO dto) {
        return R.ok(pickupPointService.createPickupPoint(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission(value = "setting:pickup:edit", description = "修改提货点")
    @Operation(summary = "修改提货点", description = "更新提货点信息")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody PickupPointDTO dto) {
        pickupPointService.updatePickupPoint(id, dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @RequiresPermission(value = "setting:pickup:remove", description = "删除提货点")
    @Operation(summary = "删除提货点", description = "逻辑删除提货点")
    public R<Void> delete(@PathVariable Long id) {
        pickupPointService.deletePickupPoint(id);
        return R.ok();
    }

    @PutMapping("/{id}/status")
    @RequiresPermission(value = "setting:pickup:edit", description = "修改提货点状态")
    @Operation(summary = "修改提货点状态", description = "启用/禁用提货点")
    public R<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        pickupPointService.updateStatus(id, status);
        return R.ok();
    }
}