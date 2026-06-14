package com.unionbiz.admin.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 修改购物车数量请求DTO
 *
 * @author UnionBiz Team
 */
@Data
@Schema(description = "修改购物车数量请求参数")
public class CartUpdateNumDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull(message = "购物车ID不能为空")
    @Schema(description = "购物车ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long cartId;

    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量至少为1")
    @Schema(description = "数量", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer num;
}