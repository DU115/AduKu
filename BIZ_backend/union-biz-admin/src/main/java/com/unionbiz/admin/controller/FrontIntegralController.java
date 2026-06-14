package com.unionbiz.admin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.service.marketing.entity.IntegralLog;
import com.unionbiz.service.marketing.service.FrontIntegralService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 前台积分接口控制器
 * <p>为H5用户端提供每日签到、积分明细、签到状态接口</p>
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/front/integral")
@RequiredArgsConstructor
@Tag(name = "前台积分", description = "每日签到、积分明细、签到状态")
public class FrontIntegralController {

    private final FrontIntegralService frontIntegralService;

    @PostMapping("/sign")
    @Operation(summary = "每日签到", description = "用户每日签到领取积分（Redis去重，每天只能签到一次）")
    public R<Map<String, Object>> signIn(@RequestAttribute("userId") Long userId) {
        Map<String, Object> result = frontIntegralService.signIn(userId);
        return R.ok(result);
    }

    @GetMapping("/log")
    @Operation(summary = "积分明细", description = "获取用户积分变动明细列表（分页，可按类型筛选）")
    public R<Page<IntegralLog>> logList(@RequestAttribute("userId") Long userId,
                                         PageParam pageParam,
                                         @RequestParam(required = false) String type) {
        return R.ok(frontIntegralService.getIntegralLogList(userId, pageParam, type));
    }

    @GetMapping("/signStatus")
    @Operation(summary = "签到状态", description = "获取用户签到状态（今日是否已签到、当前积分、本月签到天数）")
    public R<Map<String, Object>> signStatus(@RequestAttribute("userId") Long userId) {
        return R.ok(frontIntegralService.getSignStatus(userId));
    }
}