package com.unionbiz.admin.modules.system.controller;

import com.unionbiz.admin.modules.system.service.NotificationConfigService;
import com.unionbiz.admin.security.RequiresPermission;
import com.unionbiz.common.dto.R;
import com.unionbiz.service.system.entity.NotificationConfig;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 消息通知配置管理控制器
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/notification/config")
@RequiredArgsConstructor
@Tag(name = "消息通知配置", description = "消息通知渠道配置管理接口")
public class NotificationConfigController {

    private final NotificationConfigService notificationConfigService;

    /**
     * 获取所有通知配置列表
     */
    @GetMapping("/list")
    @RequiresPermission(value = "system:notification:query", description = "查看通知配置")
    @Operation(summary = "通知配置列表", description = "获取所有消息通知配置列表，包括各渠道的启用/禁用状态")
    public R<List<NotificationConfig>> list() {
        return R.ok(notificationConfigService.listAll());
    }

    /**
     * 更新通知配置
     */
    @PutMapping("/update")
    @RequiresPermission(value = "system:notification:edit", description = "修改通知配置")
    @Operation(summary = "更新通知配置", description = "更新消息通知配置信息（通知名称、场景说明、渠道开关等）")
    public R<Void> update(@RequestBody NotificationConfig config) {
        notificationConfigService.updateConfig(config);
        return R.ok();
    }

    /**
     * 更新通知渠道开关
     */
    @PutMapping("/{id}/channel")
    @RequiresPermission(value = "system:notification:edit", description = "修改通知渠道开关")
    @Operation(summary = "更新渠道开关", description = "单独启用/禁用某个通知渠道（公众号/小程序/短信）")
    public R<Void> updateChannel(
            @PathVariable Long id,
            @Parameter(description = "公众号模板开关：0-禁用，1-启用") @RequestParam(required = false) Integer wechatTemplate,
            @Parameter(description = "小程序订阅开关：0-禁用，1-启用") @RequestParam(required = false) Integer miniSubscribe,
            @Parameter(description = "短信通知开关：0-禁用，1-启用") @RequestParam(required = false) Integer smsNotify) {
        notificationConfigService.updateChannelSwitch(id, wechatTemplate, miniSubscribe, smsNotify);
        return R.ok();
    }
}