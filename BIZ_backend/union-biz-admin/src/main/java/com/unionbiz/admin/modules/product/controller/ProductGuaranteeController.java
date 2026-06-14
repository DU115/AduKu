package com.unionbiz.admin.modules.product.controller;

import com.unionbiz.admin.modules.product.dto.ProductGuaranteeDTO;
import com.unionbiz.admin.modules.product.service.ProductGuaranteeService;
import com.unionbiz.admin.modules.product.vo.ProductGuaranteeVO;
import com.unionbiz.admin.security.RequiresPermission;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品保障服务管理控制器
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/product/guarantee")
@RequiredArgsConstructor
@Tag(name = "商品保障服务", description = "商品保障服务管理接口")
public class ProductGuaranteeController {

    private final ProductGuaranteeService guaranteeService;

    @GetMapping("/list")
    @RequiresPermission(value = "product:guarantee:list", description = "保障服务列表查询")
    @Operation(summary = "保障服务列表", description = "分页查询保障服务列表")
    public R<List<ProductGuaranteeVO>> list(PageParam pageParam,
                                            @Parameter(description = "服务名称") @RequestParam(required = false) String name,
                                            @Parameter(description = "状态") @RequestParam(required = false) Integer status) {
        return guaranteeService.listGuarantees(pageParam, name, status);
    }

    @GetMapping("/{id}")
    @RequiresPermission(value = "product:guarantee:view", description = "保障服务详情查询")
    @Operation(summary = "保障服务详情", description = "根据ID查询保障服务详情")
    public R<ProductGuaranteeVO> getById(@PathVariable Long id) {
        return R.ok(guaranteeService.getGuaranteeById(id));
    }

    @PostMapping
    @RequiresPermission(value = "product:guarantee:create", description = "创建保障服务")
    @Operation(summary = "创建保障服务", description = "新增保障服务")
    public R<Long> create(@Valid @RequestBody ProductGuaranteeDTO dto) {
        return R.ok(guaranteeService.createGuarantee(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission(value = "product:guarantee:update", description = "更新保障服务")
    @Operation(summary = "更新保障服务", description = "修改保障服务信息")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody ProductGuaranteeDTO dto) {
        guaranteeService.updateGuarantee(id, dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @RequiresPermission(value = "product:guarantee:delete", description = "删除保障服务")
    @Operation(summary = "删除保障服务", description = "逻辑删除保障服务")
    public R<Void> delete(@PathVariable Long id) {
        guaranteeService.deleteGuarantee(id);
        return R.ok();
    }

    @PutMapping("/{id}/status")
    @RequiresPermission(value = "product:guarantee:update", description = "更新保障服务状态")
    @Operation(summary = "更新保障服务状态", description = "启用/禁用保障服务")
    public R<Void> updateStatus(@PathVariable Long id,
                                @Parameter(description = "状态：0-禁用，1-启用", required = true)
                                @RequestParam Integer status) {
        guaranteeService.updateStatus(id, status);
        return R.ok();
    }

    @GetMapping("/all")
    @RequiresPermission(value = "product:guarantee:list", description = "查询所有启用的保障服务")
    @Operation(summary = "查询所有启用的保障服务", description = "获取所有启用状态的保障服务列表（不分页）")
    public R<List<ProductGuaranteeVO>> listAllEnabled() {
        return R.ok(guaranteeService.listAllEnabled());
    }
}