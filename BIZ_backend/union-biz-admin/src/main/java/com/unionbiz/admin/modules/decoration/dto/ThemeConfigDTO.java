package com.unionbiz.admin.modules.decoration.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 主题色配置DTO
 *
 * @author UnionBiz Team
 */
@Data
@Schema(description = "主题色配置DTO")
public class ThemeConfigDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "主题名称不能为空")
    @Schema(description = "主题名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String themeName;

    @NotBlank(message = "主色调不能为空")
    @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "主色调格式不正确，需为#RRGGBB")
    @Schema(description = "主色调（#RRGGBB格式）", requiredMode = Schema.RequiredMode.REQUIRED)
    private String primaryColor;

    @Schema(description = "辅色调（#RRGGBB格式）")
    @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "辅色调格式不正确，需为#RRGGBB")
    private String secondaryColor;

    @Schema(description = "背景色（#RRGGBB格式）")
    @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "背景色格式不正确，需为#RRGGBB")
    private String backgroundColor;

    @Schema(description = "文字色（#RRGGBB格式）")
    @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "文字色格式不正确，需为#RRGGBB")
    private String textColor;

    @Schema(description = "价格色（#RRGGBB格式）")
    @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "价格色格式不正确，需为#RRGGBB")
    private String priceColor;

    @Schema(description = "底部导航背景色（#RRGGBB格式）")
    @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "底部导航背景色格式不正确，需为#RRGGBB")
    private String tabBarBgColor;

    @Schema(description = "底部导航选中色（#RRGGBB格式）")
    @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "底部导航选中色格式不正确，需为#RRGGBB")
    private String tabBarActiveColor;

    @Schema(description = "底部导航未选中色（#RRGGBB格式）")
    @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "底部导航未选中色格式不正确，需为#RRGGBB")
    private String tabBarInactiveColor;

    @Schema(description = "预设主题标识（如classic_blue, active_orange等，为空表示自定义）")
    private String presetKey;
}