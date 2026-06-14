package com.unionbiz.admin.modules.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 核销员DTO
 *
 * @author UnionBiz Team
 */
@Data
@Schema(description = "核销员DTO")
public class VerifierDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "核销员姓名不能为空")
    @Schema(description = "核销员姓名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "所属提货点ID")
    private Long pickupPointId;

    @Schema(description = "关联管理员ID")
    private Long adminId;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer status;
}