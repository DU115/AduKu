package com.unionbiz.admin.modules.system.controller;

import com.unionbiz.admin.modules.system.dto.VerifierDTO;
import com.unionbiz.admin.modules.system.service.VerifierService;
import com.unionbiz.admin.modules.system.vo.VerifierVO;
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
 * 核销员管理控制器
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/verifier")
@RequiredArgsConstructor
@Tag(name = "核销员管理", description = "核销员CRUD接口")
public class VerifierController {

    private final VerifierService verifierService;

    @GetMapping("/list")
    @RequiresPermission(value = "setting:verifier:list", description = "核销员列表查询")
    @Operation(summary = "核销员列表", description = "分页查询核销员列表")
    public R<List<VerifierVO>> list(PageParam pageParam,
                                    @RequestParam(required = false) String name,
                                    @RequestParam(required = false) Long pickupPointId,
                                    @RequestParam(required = false) Integer status) {
        return verifierService.listVerifiers(pageParam, name, pickupPointId, status);
    }

    @GetMapping("/all")
    @Operation(summary = "全部启用的核销员", description = "查询全部启用的核销员（下拉选择用）")
    public R<List<VerifierVO>> all(@RequestParam(required = false) Long pickupPointId) {
        return R.ok(verifierService.listAllEnabled(pickupPointId));
    }

    @GetMapping("/{id}")
    @RequiresPermission(value = "setting:verifier:query", description = "核销员详情查询")
    @Operation(summary = "核销员详情", description = "根据ID查询核销员详情")
    public R<VerifierVO> getById(@PathVariable Long id) {
        return R.ok(verifierService.getVerifierById(id));
    }

    @PostMapping
    @RequiresPermission(value = "setting:verifier:add", description = "新增核销员")
    @Operation(summary = "新增核销员", description = "创建新核销员")
    public R<Long> create(@Valid @RequestBody VerifierDTO dto) {
        return R.ok(verifierService.createVerifier(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission(value = "setting:verifier:edit", description = "修改核销员")
    @Operation(summary = "修改核销员", description = "更新核销员信息")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody VerifierDTO dto) {
        verifierService.updateVerifier(id, dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @RequiresPermission(value = "setting:verifier:remove", description = "删除核销员")
    @Operation(summary = "删除核销员", description = "逻辑删除核销员")
    public R<Void> delete(@PathVariable Long id) {
        verifierService.deleteVerifier(id);
        return R.ok();
    }

    @PutMapping("/{id}/status")
    @RequiresPermission(value = "setting:verifier:edit", description = "修改核销员状态")
    @Operation(summary = "修改核销员状态", description = "启用/禁用核销员")
    public R<Void> updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        verifierService.updateStatus(id, status);
        return R.ok();
    }
}