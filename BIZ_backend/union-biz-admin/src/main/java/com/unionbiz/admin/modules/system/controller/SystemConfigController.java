package com.unionbiz.admin.modules.system.controller;

import com.unionbiz.common.dto.R;
import com.unionbiz.service.system.entity.SysConfig;
import com.unionbiz.service.system.service.SysConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 系统配置参数管理控制器
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/system/config")
@RequiredArgsConstructor
@Tag(name = "系统配置管理", description = "系统配置参数CRUD接口")
public class SystemConfigController {

    private final SysConfigService sysConfigService;

    @GetMapping("/list")
    @Operation(summary = "配置列表", description = "获取全部系统配置参数")
    public R<Map<String, String>> list() {
        return R.ok(sysConfigService.getAllConfigMap());
    }

    @GetMapping("/{key}")
    @Operation(summary = "获取配置值", description = "根据key获取配置值")
    public R<String> getValue(@PathVariable String key) {
        String value = sysConfigService.getConfigValue(key);
        return R.ok(value);
    }

    @PostMapping
    @Operation(summary = "保存配置", description = "保存或更新系统配置参数")
    public R<Void> save(@RequestBody SysConfig sysConfig) {
        sysConfigService.saveConfig(sysConfig.getConfigKey(), sysConfig.getConfigValue(), sysConfig.getDescription());
        return R.ok();
    }

    @PutMapping
    @Operation(summary = "批量更新配置", description = "批量更新系统配置参数")
    public R<Void> batchUpdate(@RequestBody Map<String, String> configMap) {
        sysConfigService.batchUpdate(configMap);
        return R.ok();
    }
}