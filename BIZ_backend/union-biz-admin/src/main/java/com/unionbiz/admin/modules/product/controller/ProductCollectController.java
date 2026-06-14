package com.unionbiz.admin.modules.product.controller;

import com.unionbiz.admin.modules.product.service.ProductCollectService;
import com.unionbiz.common.dto.R;
import com.unionbiz.service.product.entity.Product;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 商品采集管理控制器
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/product/collect")
@RequiredArgsConstructor
@Tag(name = "商品采集", description = "商品采集管理接口（Mock实现）")
public class ProductCollectController {

    private final ProductCollectService productCollectService;

    @GetMapping
    @Operation(summary = "采集商品信息", description = "根据来源URL采集商品信息（Mock）")
    public R<Map<String, Object>> collect(
            @Parameter(description = "来源URL", required = true)
            @RequestParam String sourceUrl) {
        return R.ok(productCollectService.collectProduct(sourceUrl));
    }

    @PostMapping("/batch")
    @Operation(summary = "批量采集商品信息", description = "根据多个来源URL批量采集商品信息（Mock）")
    public R<List<Map<String, Object>>> batchCollect(
            @RequestBody List<String> sourceUrls) {
        return R.ok(productCollectService.batchCollect(sourceUrls));
    }

    @PostMapping("/save")
    @Operation(summary = "保存采集商品", description = "将采集到的商品数据保存为商品")
    public R<Product> saveCollected(@RequestBody Map<String, Object> collectData,
                                    @RequestParam Long categoryId,
                                    @RequestParam(required = false) Long brandId) {
        return R.ok(productCollectService.saveCollectedProduct(collectData, categoryId, brandId));
    }
}