package com.unionbiz.admin.modules.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 角色信息DTO
 * <p>用于角色新增/编辑时的请求参数</p>
 *
 * @author UnionBiz Team
 */
@Data
@Schema(description = "角色信息DTO")
public class SysRoleDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "角色名称不能为空")
    @Size(max = 50, message = "角色名称不能超过50个字符")
    @Schema(description = "角色名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @NotBlank(message = "角色标识不能为空")
    @Size(max = 50, message = "角色标识不能超过50个字符")
    @Schema(description = "角色标识", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer status;

    @Size(max = 255, message = "备注不能超过255个字符")
    @Schema(description = "备注")
    private String remark;

    @Schema(description = "菜单ID列表")
    private List<Long> menuIds;
}
