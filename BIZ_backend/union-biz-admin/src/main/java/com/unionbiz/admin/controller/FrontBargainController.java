package com.unionbiz.admin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.service.marketing.entity.BargainRecord;
import com.unionbiz.service.marketing.service.FrontBargainService;
import com.unionbiz.service.order.entity.OrderInfo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 前台砍价接口控制器
 */
@RestController
@RequestMapping("/api/v1/front/bargain")
@RequiredArgsConstructor
@Tag(name = "前台砍价", description = "砍价活动列表、发起砍价、帮砍一刀、砍价详情、砍价订单")
public class FrontBargainController {

    private final FrontBargainService frontBargainService;

    @lombok.Data
    public static class StartBargainRequest {
        private Long activityId;
    }

    @lombok.Data
    public static class HelpBargainRequest {
        private Long recordId;
    }

    @GetMapping("/list")
    @Operation(summary = "砍价活动列表")
    public R<Page<Map<String, Object>>> list(PageParam pageParam) {
        return R.ok(frontBargainService.getBargainList(pageParam));
    }

    @PostMapping("/start")
    @Operation(summary = "发起砍价")
    public R<BargainRecord> startBargain(@RequestAttribute("userId") Long userId,
                                          @RequestBody StartBargainRequest request) {
        return R.ok(frontBargainService.startBargain(userId, request.getActivityId()));
    }

    @PostMapping("/help")
    @Operation(summary = "帮砍一刀")
    public R<BargainRecord> helpBargain(@RequestAttribute("userId") Long userId,
                                         @RequestBody HelpBargainRequest request) {
        return R.ok(frontBargainService.helpBargain(userId, request.getRecordId()));
    }

    @GetMapping("/detail/{recordId}")
    @Operation(summary = "砍价详情")
    public R<Map<String, Object>> detail(@PathVariable Long recordId,
                                          @RequestAttribute(value = "userId", required = false) Long userId) {
        return R.ok(frontBargainService.getBargainDetail(recordId, userId));
    }

    @PostMapping("/createOrder/{recordId}")
    @Operation(summary = "砍价成功下单")
    public R<OrderInfo> createOrder(@RequestAttribute("userId") Long userId,
                                     @PathVariable Long recordId) {
        return R.ok(frontBargainService.createBargainOrder(userId, recordId));
    }

    @GetMapping("/my")
    @Operation(summary = "我的砍价记录")
    public R<Page<Map<String, Object>>> myBargains(@RequestAttribute("userId") Long userId,
                                                     PageParam pageParam,
                                                     @RequestParam(required = false) Integer status) {
        return R.ok(frontBargainService.getMyBargainList(userId, pageParam, status));
    }
}