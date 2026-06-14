package com.unionbiz.admin.modules.maintenance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 物流公司DTO
 *
 * @author UnionBiz Team
 */
@Data
@Schema(description = "物流公司DTO")
public class ExpressCompanyDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "物流公司名称不能为空")
    @Schema(description = "物流公司名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "物流公司编码")
    private String code;

    @Schema(description = "物流公司logo")
    private String logo;

    @Schema(description = "物流查询URL")
    private String url;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer status;
}