package com.unionbiz.admin.modules.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 菜单信息DTO
 * <p>用于菜单新增/编辑时的请求参数</p>
 *
 * @author UnionBiz Team
 */
@Data
@Schema(description = "菜单信息DTO")
public class SysMenuDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Min(value = 0, message = "父菜单ID不能为负数")
    @Schema(description = "父菜单ID，0为顶级菜单")
    private Long pid;

    @NotBlank(message = "菜单名称不能为空")
    @Size(max = 50, message = "菜单名称不能超过50个字符")
    @Schema(description = "菜单名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Size(max = 100, message = "菜单图标不能超过100个字符")
    @Schema(description = "菜单图标")
    private String icon;

    @Min(value = 0, message = "排序值不能为负数")
    @Schema(description = "排序")
    private Integer sort;

    @Size(max = 100, message = "权限标识不能超过100个字符")
    @Schema(description = "权限标识")
    private String permission;

    @Size(max = 200, message = "组件路径不能超过200个字符")
    @Schema(description = "组件路径")
    private String component;

    @NotNull(message = "菜单类型不能为空")
    @Schema(description = "类型：0-目录，1-菜单，2-按钮", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer type;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer status;
}
