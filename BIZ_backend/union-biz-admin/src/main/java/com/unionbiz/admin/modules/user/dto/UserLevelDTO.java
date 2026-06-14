package com.unionbiz.admin.modules.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 用户等级DTO
 *
 * @author UnionBiz Team
 */
@Data
@Schema(description = "用户等级DTO")
public class UserLevelDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "等级名称不能为空")
    @Size(max = 50, message = "等级名称不能超过50个字符")
    @Schema(description = "等级名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Size(max = 500, message = "等级图标URL不能超过500个字符")
    @Schema(description = "等级图标")
    private String icon;

    @NotNull(message = "所需经验值不能为空")
    @Min(value = 0, message = "所需经验值不能为负数")
    @Schema(description = "所需经验值", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer experience;

    @NotNull(message = "折扣比例不能为空")
    @DecimalMin(value = "0.01", message = "折扣比例必须大于0")
    @DecimalMax(value = "10.00", message = "折扣比例不能超过10")
    @Schema(description = "折扣比例", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal discount;

    @Schema(description = "是否启用：0-禁用，1-启用")
    private Integer isShow;

    @Min(value = 0, message = "排序值不能为负数")
    @Schema(description = "排序")
    private Integer sort;
}
