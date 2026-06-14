package com.unionbiz.admin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.service.marketing.service.FrontSeckillService;
import com.unionbiz.service.order.entity.OrderInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 前台秒杀接口控制器
 */
@RestController
@RequestMapping("/api/v1/front/seckill")
@RequiredArgsConstructor
@Tag(name = "前台秒杀", description = "秒杀商品列表、秒杀抢购、秒杀详情")
public class FrontSeckillController {

    private final FrontSeckillService frontSeckillService;

    @lombok.Data
    public static class SeckillBuyRequest {
        private Long seckillProductId;
    }

    @GetMapping("/list")
    @Operation(summary = "秒杀商品列表")
    public R<Page<Map<String, Object>>> list(PageParam pageParam) {
        return R.ok(frontSeckillService.getSeckillProductList(pageParam));
    }

    @PostMapping("/buy")
    @Operation(summary = "秒杀抢购")
    public R<OrderInfo> buy(@RequestAttribute("userId") Long userId,
                            @RequestBody SeckillBuyRequest request) {
        return R.ok(frontSeckillService.seckillBuy(userId, request.getSeckillProductId()));
    }

    @GetMapping("/detail/{seckillProductId}")
    @Operation(summary = "秒杀商品详情")
    public R<Map<String, Object>> detail(@PathVariable Long seckillProductId,
                                          @RequestAttribute(value = "userId", required = false) Long userId) {
        return R.ok(frontSeckillService.getSeckillDetail(seckillProductId, userId));
    }
}