package com.unionbiz.admin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.service.distribution.entity.DistributionUser;
import com.unionbiz.service.distribution.service.DistributionService;
import com.unionbiz.service.order.entity.OrderInfo;
import com.unionbiz.service.user.entity.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 分销管理控制器（Admin端）
 * <p>分销配置读取/更新、分销员列表、推广人列表、推广订单列表</p>
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/distribution")
@RequiredArgsConstructor
@Tag(name = "分销管理", description = "分销配置、分销员列表、推广人列表、推广订单列表")
public class DistributionController {

    private final DistributionService distributionService;

    @GetMapping("/config")
    @Operation(summary = "获取分销配置", description = "获取所有分销配置项（key-value形式）")
    public R<Map<String, String>> getConfig() {
        return R.ok(distributionService.getConfigMap());
    }

    @PutMapping("/config")
    @Operation(summary = "更新分销配置", description = "批量更新分销配置项")
    public R<Void> updateConfig(@RequestBody Map<String, String> configMap) {
        distributionService.updateConfig(configMap);
        return R.ok();
    }

    @GetMapping("/users")
    @Operation(summary = "分销员列表", description = "分页查询分销员列表")
    public R<Page<DistributionUser>> userList(PageParam pageParam,
                                               @RequestParam(required = false) Long userId) {
        return R.ok(distributionService.getDistributionUserPage(pageParam, userId));
    }

    @GetMapping("/spreaders")
    @Operation(summary = "推广人列表", description = "查询指定推广人下级的用户列表")
    public R<Page<User>> spreaderList(PageParam pageParam,
                                       @RequestParam Long spreadUid) {
        return R.ok(distributionService.getSpreaderUserPage(pageParam, spreadUid));
    }

    @GetMapping("/orders")
    @Operation(summary = "推广订单列表", description = "查询推广人下级用户的订单列表")
    public R<Page<OrderInfo>> orderList(PageParam pageParam,
                                         @RequestParam Long spreadUid,
                                         @RequestParam(required = false) Integer status) {
        return R.ok(distributionService.getSpreaderOrderPage(pageParam, spreadUid, status));
    }
}