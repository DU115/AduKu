package com.unionbiz.admin.modules.maintenance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * 表单配置DTO
 *
 * @author UnionBiz Team
 */
@Data
@Schema(description = "表单配置DTO")
public class FormConfigDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "表单名称不能为空")
    @Schema(description = "表单名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "表单编码")
    private String code;

    @Schema(description = "表单字段配置（JSON格式）")
    private List<Map<String, Object>> fields;

    @Schema(description = "表单描述")
    private String description;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer status;
}