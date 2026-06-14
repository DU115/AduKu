package com.unionbiz.admin.modules.decoration.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 主题色配置VO
 *
 * @author UnionBiz Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "主题色配置VO")
public class ThemeConfigVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主题名称")
    private String themeName;

    @Schema(description = "主色调（#RRGGBB格式）")
    private String primaryColor;

    @Schema(description = "辅色调（#RRGGBB格式）")
    private String secondaryColor;

    @Schema(description = "背景色（#RRGGBB格式）")
    private String backgroundColor;

    @Schema(description = "文字色（#RRGGBB格式）")
    private String textColor;

    @Schema(description = "价格色（#RRGGBB格式）")
    private String priceColor;

    @Schema(description = "底部导航背景色（#RRGGBB格式）")
    private String tabBarBgColor;

    @Schema(description = "底部导航选中色（#RRGGBB格式）")
    private String tabBarActiveColor;

    @Schema(description = "底部导航未选中色（#RRGGBB格式）")
    private String tabBarInactiveColor;

    @Schema(description = "当前使用的预设主题标识")
    private String presetKey;

    /**
     * 预设主题条目
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "预设主题条目")
    public static class PresetTheme implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(description = "预设标识")
        private String key;

        @Schema(description = "预设名称")
        private String name;

        @Schema(description = "主色调")
        private String primaryColor;

        @Schema(description = "辅色调")
        private String secondaryColor;

        @Schema(description = "背景色")
        private String backgroundColor;

        @Schema(description = "文字色")
        private String textColor;

        @Schema(description = "价格色")
        private String priceColor;

        @Schema(description = "底部导航背景色")
        private String tabBarBgColor;

        @Schema(description = "底部导航选中色")
        private String tabBarActiveColor;

        @Schema(description = "底部导航未选中色")
        private String tabBarInactiveColor;
    }
}