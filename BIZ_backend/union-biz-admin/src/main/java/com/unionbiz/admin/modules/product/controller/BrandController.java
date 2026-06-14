package com.unionbiz.admin.modules.product.controller;

import com.unionbiz.admin.modules.product.dto.BrandDTO;
import com.unionbiz.admin.modules.product.service.BrandService;
import com.unionbiz.admin.modules.product.vo.BrandVO;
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
 * 品牌管理控制器
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/brand")
@RequiredArgsConstructor
@Tag(name = "品牌管理", description = "品牌CRUD接口")
public class BrandController {

    private final BrandService brandService;

    @GetMapping("/list")
    @RequiresPermission(value = "product:brand:list", description = "品牌列表查询")
    @Operation(summary = "品牌列表", description = "分页查询品牌列表")
    public R<List<BrandVO>> list(PageParam pageParam,
                                 @RequestParam(required = false) String name,
                                 @RequestParam(required = false) Integer isShow) {
        return brandService.listBrands(pageParam, name, isShow);
    }

    @GetMapping("/{id}")
    @RequiresPermission(value = "product:brand:query", description = "品牌详情查询")
    @Operation(summary = "品牌详情", description = "根据ID查询品牌详情")
    public R<BrandVO> getById(@PathVariable Long id) {
        return R.ok(brandService.getBrandById(id));
    }

    @PostMapping
    @RequiresPermission(value = "product:brand:add", description = "新增品牌")
    @Operation(summary = "新增品牌", description = "创建新品牌")
    public R<Long> create(@Valid @RequestBody BrandDTO dto) {
        return R.ok(brandService.createBrand(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission(value = "product:brand:edit", description = "修改品牌")
    @Operation(summary = "修改品牌", description = "更新品牌信息")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody BrandDTO dto) {
        brandService.updateBrand(id, dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @RequiresPermission(value = "product:brand:remove", description = "删除品牌")
    @Operation(summary = "删除品牌", description = "删除品牌")
    public R<Void> delete(@PathVariable Long id) {
        brandService.deleteBrand(id);
        return R.ok();
    }
}
