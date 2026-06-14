package com.unionbiz.admin.modules.decoration.controller;

import com.unionbiz.admin.modules.decoration.dto.ThemeConfigDTO;
import com.unionbiz.admin.modules.decoration.service.ThemeConfigService;
import com.unionbiz.admin.modules.decoration.vo.ThemeConfigVO;
import com.unionbiz.admin.security.RequiresPermission;
import com.unionbiz.common.dto.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 主题色配置控制器（一键换色）
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/theme")
@RequiredArgsConstructor
@Tag(name = "主题色配置", description = "一键换色接口，管理商城主题色配置")
public class ThemeConfigController {

    private final ThemeConfigService themeConfigService;

    /**
     * 获取当前主题色配置
     */
    @GetMapping("/current")
    @RequiresPermission(value = "decoration:theme:query", description = "查看主题色配置")
    @Operation(summary = "获取当前主题色", description = "获取当前商城使用的主题色配置，用户端和管理端均可调用")
    public R<ThemeConfigVO> getCurrentTheme() {
        return R.ok(themeConfigService.getCurrentTheme());
    }

    /**
     * 更新主题色配置（自定义）
     */
    @PutMapping("/update")
    @RequiresPermission(value = "decoration:theme:edit", description = "修改主题色配置")
    @Operation(summary = "更新主题色", description = "自定义更新商城主题色配置")
    public R<Void> updateTheme(@Valid @RequestBody ThemeConfigDTO dto) {
        themeConfigService.updateTheme(dto);
        return R.ok();
    }

    /**
     * 获取预设主题列表
     */
    @GetMapping("/presets")
    @RequiresPermission(value = "decoration:theme:query", description = "查看主题色配置")
    @Operation(summary = "获取预设主题列表", description = "获取系统内置的5种预设主题风格列表")
    public R<List<ThemeConfigVO.PresetTheme>> getPresetThemes() {
        return R.ok(themeConfigService.getPresetThemes());
    }

    /**
     * 应用预设主题
     */
    @PostMapping("/apply-preset")
    @RequiresPermission(value = "decoration:theme:edit", description = "修改主题色配置")
    @Operation(summary = "应用预设主题", description = "一键切换到指定的预设主题风格，支持5种风格：经典蓝/活力橙/清新绿/典雅紫/中国红")
    public R<Void> applyPresetTheme(
            @Parameter(description = "预设主题标识，可选值：classic_blue/active_orange/fresh_green/elegant_purple/china_red", required = true)
            @RequestParam String presetKey) {
        themeConfigService.applyPresetTheme(presetKey);
        return R.ok();
    }
}