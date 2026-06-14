package com.unionbiz.admin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.service.marketing.entity.CombinationRecord;
import com.unionbiz.service.marketing.service.FrontCombinationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 前台拼团接口控制器
 * <p>为H5用户端提供拼团商品列表、开团、参团、拼团详情等接口</p>
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/front/combination")
@RequiredArgsConstructor
@Tag(name = "前台拼团", description = "拼团商品列表、开团、参团、拼团详情")
public class FrontCombinationController {

    private final FrontCombinationService frontCombinationService;

    /**
     * 开团/参团请求体
     */
    @lombok.Data
    public static class CombinationRequest {
        /** 拼团活动ID（开团时必填） */
        private Long activityId;
        /** 拼团记录ID（参团时必填） */
        private Long recordId;
    }

    @GetMapping("/list")
    @Operation(summary = "拼团商品列表", description = "获取进行中的拼团活动商品列表（分页，含正在进行的拼团数量）")
    public R<Page<Map<String, Object>>> list(PageParam pageParam) {
        return R.ok(frontCombinationService.getCombinationList(pageParam));
    }

    @PostMapping("/start")
    @Operation(summary = "开团", description = "发起新的拼团（创建拼团记录，成为团长）")
    public R<CombinationRecord> start(@RequestAttribute("userId") Long userId,
                                       @RequestBody CombinationRequest request) {
        CombinationRecord record = frontCombinationService.startCombination(userId, request.getActivityId());
        return R.ok(record);
    }

    @PostMapping("/join")
    @Operation(summary = "参团", description = "加入已有的拼团")
    public R<CombinationRecord> join(@RequestAttribute("userId") Long userId,
                                      @RequestBody CombinationRequest request) {
        CombinationRecord record = frontCombinationService.joinCombination(userId, request.getRecordId());
        return R.ok(record);
    }

    @GetMapping("/detail/{recordId}")
    @Operation(summary = "拼团详情", description = "获取拼团详情（含记录、活动、商品、成员列表、剩余时间）")
    public R<Map<String, Object>> detail(@PathVariable Long recordId,
                                          @RequestAttribute(value = "userId", required = false) Long userId) {
        return R.ok(frontCombinationService.getCombinationDetail(recordId, userId));
    }

    @GetMapping("/active/{activityId}")
    @Operation(summary = "进行中的拼团列表", description = "查询某个活动下正在进行的拼团列表（可供参团选择）")
    public R<Page<Map<String, Object>>> activeList(@PathVariable Long activityId,
                                                    PageParam pageParam) {
        return R.ok(frontCombinationService.getActiveCombinationList(activityId, pageParam));
    }
}