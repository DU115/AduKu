package com.unionbiz.admin.modules.product.controller;

import com.unionbiz.admin.modules.product.dto.ProductDTO;
import com.unionbiz.admin.modules.product.dto.ProductQueryDTO;
import com.unionbiz.admin.modules.product.service.ProductExcelService;
import com.unionbiz.admin.modules.product.service.ProductService;
import com.unionbiz.admin.modules.product.vo.ProductVO;
import com.unionbiz.common.dto.PageResult;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;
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
 * 商品管理控制器
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/product")
@RequiredArgsConstructor
@Tag(name = "商品管理", description = "商品CRUD接口")
public class ProductController {

    private final ProductService productService;
    private final ProductExcelService productExcelService;

    @GetMapping("/list")
    @RequiresPermission(value = "product:info:list", description = "商品列表查询")
    @Operation(summary = "商品列表", description = "分页查询商品列表")
    public R<PageResult<ProductVO>> list(ProductQueryDTO queryDTO) {
        return productService.listProducts(queryDTO);
    }

    @GetMapping("/{id}")
    @RequiresPermission(value = "product:info:query", description = "商品详情查询")
    @Operation(summary = "商品详情", description = "根据ID查询商品详情")
    public R<ProductVO> getById(@PathVariable Long id) {
        return R.ok(productService.getProductById(id));
    }

    @PostMapping
    @RequiresPermission(value = "product:info:add", description = "新增商品")
    @Operation(summary = "新增商品", description = "创建新商品")
    public R<Long> create(@Valid @RequestBody ProductDTO dto) {
        return R.ok(productService.createProduct(dto));
    }

    @PutMapping("/{id}")
    @RequiresPermission(value = "product:info:edit", description = "修改商品")
    @Operation(summary = "修改商品", description = "更新商品信息")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody ProductDTO dto) {
        productService.updateProduct(id, dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @RequiresPermission(value = "product:info:remove", description = "删除商品")
    @Operation(summary = "删除商品", description = "删除商品")
    public R<Void> delete(@PathVariable Long id) {
        productService.deleteProduct(id);
        return R.ok();
    }

    @PutMapping("/{id}/audit")
    @RequiresPermission(value = "product:info:audit", description = "商品审核")
    @Operation(summary = "商品审核", description = "上架/下架商品")
    public R<Void> audit(@PathVariable Long id, @RequestParam Integer isShow) {
        productService.auditProduct(id, isShow);
        return R.ok();
    }

    @PutMapping("/batch/audit")
    @RequiresPermission(value = "product:info:audit", description = "批量审核商品")
    @Operation(summary = "批量审核", description = "批量上架/下架商品")
    public R<Void> batchAudit(@RequestParam List<Long> ids, @RequestParam Integer isShow) {
        productService.batchAudit(ids, isShow);
        return R.ok();
    }

    @DeleteMapping("/batch")
    @RequiresPermission(value = "product:info:remove", description = "批量删除商品")
    @Operation(summary = "批量删除", description = "批量删除商品")
    public R<Void> batchDelete(@RequestBody List<Long> ids) {
        productService.batchDelete(ids);
        return R.ok();
    }

    @GetMapping("/export")
    @RequiresPermission(value = "product:info:list", description = "导出商品数据")
    @Operation(summary = "导出商品", description = "导出商品数据为Excel文件")
    public void export(HttpServletResponse response) {
        productExcelService.exportProducts(response);
    }

    @PostMapping("/import")
    @RequiresPermission(value = "product:info:add", description = "导入商品数据")
    @Operation(summary = "导入商品", description = "从Excel文件导入商品数据")
    public R<Integer> importProducts(@RequestParam("file") MultipartFile file) {
        int count = productExcelService.importProducts(file);
        return R.ok(count);
    }
}
