package com.unionbiz.admin.modules.decoration.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.unionbiz.admin.modules.decoration.dto.ThemeConfigDTO;
import com.unionbiz.admin.modules.decoration.vo.ThemeConfigVO;
import com.unionbiz.service.system.service.SysConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * 主题色配置服务
 * <p>管理商城主题色配置，支持预设主题一键切换和自定义主题色</p>
 * <p>数据存储在sys_config表中，key前缀为theme_</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ThemeConfigService {

    private final SysConfigService sysConfigService;
    private final ObjectMapper objectMapper;

    /** 配置键前缀 */
    private static final String KEY_PREFIX = "theme_";
    private static final String KEY_NAME = KEY_PREFIX + "name";
    private static final String KEY_PRIMARY_COLOR = KEY_PREFIX + "primary_color";
    private static final String KEY_SECONDARY_COLOR = KEY_PREFIX + "secondary_color";
    private static final String KEY_BG_COLOR = KEY_PREFIX + "background_color";
    private static final String KEY_TEXT_COLOR = KEY_PREFIX + "text_color";
    private static final String KEY_PRICE_COLOR = KEY_PREFIX + "price_color";
    private static final String KEY_TABBAR_BG_COLOR = KEY_PREFIX + "tabbar_bg_color";
    private static final String KEY_TABBAR_ACTIVE_COLOR = KEY_PREFIX + "tabbar_active_color";
    private static final String KEY_TABBAR_INACTIVE_COLOR = KEY_PREFIX + "tabbar_inactive_color";
    private static final String KEY_PRESET_KEY = KEY_PREFIX + "preset_key";

    /**
     * 获取当前主题色配置
     *
     * @return 主题色配置VO
     */
    public ThemeConfigVO getCurrentTheme() {
        return ThemeConfigVO.builder()
                .themeName(sysConfigService.getConfigValue(KEY_NAME))
                .primaryColor(sysConfigService.getConfigValue(KEY_PRIMARY_COLOR))
                .secondaryColor(sysConfigService.getConfigValue(KEY_SECONDARY_COLOR))
                .backgroundColor(sysConfigService.getConfigValue(KEY_BG_COLOR))
                .textColor(sysConfigService.getConfigValue(KEY_TEXT_COLOR))
                .priceColor(sysConfigService.getConfigValue(KEY_PRICE_COLOR))
                .tabBarBgColor(sysConfigService.getConfigValue(KEY_TABBAR_BG_COLOR))
                .tabBarActiveColor(sysConfigService.getConfigValue(KEY_TABBAR_ACTIVE_COLOR))
                .tabBarInactiveColor(sysConfigService.getConfigValue(KEY_TABBAR_INACTIVE_COLOR))
                .presetKey(sysConfigService.getConfigValue(KEY_PRESET_KEY))
                .build();
    }

    /**
     * 更新主题色配置（自定义）
     *
     * @param dto 主题色配置DTO
     */
    public void updateTheme(ThemeConfigDTO dto) {
        sysConfigService.saveConfig(KEY_NAME, dto.getThemeName(), "主题名称");
        sysConfigService.saveConfig(KEY_PRIMARY_COLOR, dto.getPrimaryColor(), "主题主色调");
        saveIfNotNull(KEY_SECONDARY_COLOR, dto.getSecondaryColor(), "主题辅色调");
        saveIfNotNull(KEY_BG_COLOR, dto.getBackgroundColor(), "主题背景色");
        saveIfNotNull(KEY_TEXT_COLOR, dto.getTextColor(), "主题文字色");
        saveIfNotNull(KEY_PRICE_COLOR, dto.getPriceColor(), "主题价格色");
        saveIfNotNull(KEY_TABBAR_BG_COLOR, dto.getTabBarBgColor(), "底部导航背景色");
        saveIfNotNull(KEY_TABBAR_ACTIVE_COLOR, dto.getTabBarActiveColor(), "底部导航选中色");
        saveIfNotNull(KEY_TABBAR_INACTIVE_COLOR, dto.getTabBarInactiveColor(), "底部导航未选中色");
        // 自定义主题时清除预设标识
        sysConfigService.saveConfig(KEY_PRESET_KEY, "", "当前预设主题标识");
        log.info("更新自定义主题色配置，主题名称: {}", dto.getThemeName());
    }

    /**
     * 获取预设主题列表
     *
     * @return 预设主题列表
     */
    public List<ThemeConfigVO.PresetTheme> getPresetThemes() {
        return getDefaultPresetThemes();
    }

    /**
     * 应用预设主题
     *
     * @param presetKey 预设主题标识
     */
    public void applyPresetTheme(String presetKey) {
        List<ThemeConfigVO.PresetTheme> presets = getDefaultPresetThemes();
        ThemeConfigVO.PresetTheme target = presets.stream()
                .filter(p -> p.getKey().equals(presetKey))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("不存在的预设主题: " + presetKey));

        sysConfigService.saveConfig(KEY_NAME, target.getName(), "主题名称");
        sysConfigService.saveConfig(KEY_PRIMARY_COLOR, target.getPrimaryColor(), "主题主色调");
        sysConfigService.saveConfig(KEY_SECONDARY_COLOR, target.getSecondaryColor(), "主题辅色调");
        sysConfigService.saveConfig(KEY_BG_COLOR, target.getBackgroundColor(), "主题背景色");
        sysConfigService.saveConfig(KEY_TEXT_COLOR, target.getTextColor(), "主题文字色");
        sysConfigService.saveConfig(KEY_PRICE_COLOR, target.getPriceColor(), "主题价格色");
        sysConfigService.saveConfig(KEY_TABBAR_BG_COLOR, target.getTabBarBgColor(), "底部导航背景色");
        sysConfigService.saveConfig(KEY_TABBAR_ACTIVE_COLOR, target.getTabBarActiveColor(), "底部导航选中色");
        sysConfigService.saveConfig(KEY_TABBAR_INACTIVE_COLOR, target.getTabBarInactiveColor(), "底部导航未选中色");
        sysConfigService.saveConfig(KEY_PRESET_KEY, presetKey, "当前预设主题标识");
        log.info("应用预设主题: {} ({})", target.getName(), presetKey);
    }

    /**
     * 如果值不为空则保存配置
     */
    private void saveIfNotNull(String key, String value, String description) {
        if (value != null) {
            sysConfigService.saveConfig(key, value, description);
        }
    }

    /**
     * 获取默认的预设主题列表（5种风格）
     */
    private List<ThemeConfigVO.PresetTheme> getDefaultPresetThemes() {
        List<ThemeConfigVO.PresetTheme> presets = new ArrayList<>();

        // 经典蓝
        presets.add(ThemeConfigVO.PresetTheme.builder()
                .key("classic_blue")
                .name("经典蓝")
                .primaryColor("#1677FF")
                .secondaryColor("#4096FF")
                .backgroundColor("#F5F8FF")
                .textColor("#333333")
                .priceColor("#FF4D4F")
                .tabBarBgColor("#FFFFFF")
                .tabBarActiveColor("#1677FF")
                .tabBarInactiveColor("#999999")
                .build());

        // 活力橙
        presets.add(ThemeConfigVO.PresetTheme.builder()
                .key("active_orange")
                .name("活力橙")
                .primaryColor("#FF6A00")
                .secondaryColor("#FF9A4D")
                .backgroundColor("#FFF8F0")
                .textColor("#333333")
                .priceColor("#FF2D2D")
                .tabBarBgColor("#FFFFFF")
                .tabBarActiveColor("#FF6A00")
                .tabBarInactiveColor("#999999")
                .build());

        // 清新绿
        presets.add(ThemeConfigVO.PresetTheme.builder()
                .key("fresh_green")
                .name("清新绿")
                .primaryColor("#52C41A")
                .secondaryColor("#73D13D")
                .backgroundColor("#F6FFF0")
                .textColor("#333333")
                .priceColor("#FF4D4F")
                .tabBarBgColor("#FFFFFF")
                .tabBarActiveColor("#52C41A")
                .tabBarInactiveColor("#999999")
                .build());

        // 典雅紫
        presets.add(ThemeConfigVO.PresetTheme.builder()
                .key("elegant_purple")
                .name("典雅紫")
                .primaryColor("#722ED1")
                .secondaryColor("#9254DE")
                .backgroundColor("#F9F0FF")
                .textColor("#333333")
                .priceColor("#FF4D4F")
                .tabBarBgColor("#FFFFFF")
                .tabBarActiveColor("#722ED1")
                .tabBarInactiveColor("#999999")
                .build());

        // 中国红
        presets.add(ThemeConfigVO.PresetTheme.builder()
                .key("china_red")
                .name("中国红")
                .primaryColor("#F5222D")
                .secondaryColor("#FF4D4F")
                .backgroundColor("#FFF1F0")
                .textColor("#333333")
                .priceColor("#CF1322")
                .tabBarBgColor("#FFFFFF")
                .tabBarActiveColor("#F5222D")
                .tabBarInactiveColor("#999999")
                .build());

        return presets;
    }
}