package com.unionbiz.admin.modules.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 商品保障服务DTO
 *
 * @author UnionBiz Team
 */
@Data
@Schema(description = "商品保障服务请求参数")
public class ProductGuaranteeDTO {

    @NotBlank(message = "保障服务名称不能为空")
    @Size(max = 100, message = "保障服务名称不能超过100个字符")
    @Schema(description = "保障服务名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "图标")
    private String icon;

    @Size(max = 500, message = "服务描述不能超过500个字符")
    @Schema(description = "服务描述")
    private String description;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer status;
}