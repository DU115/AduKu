package com.unionbiz.admin.modules.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 用户分组DTO
 *
 * @author UnionBiz Team
 */
@Data
@Schema(description = "用户分组DTO")
public class UserGroupDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "分组名称不能为空")
    @Size(max = 50, message = "分组名称不能超过50个字符")
    @Schema(description = "分组名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Size(max = 255, message = "分组描述不能超过255个字符")
    @Schema(description = "分组描述")
    private String description;

    @Min(value = 0, message = "排序值不能为负数")
    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "是否启用：0-禁用，1-启用")
    private Integer isShow;
}
