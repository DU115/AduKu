package com.unionbiz.admin.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 支付订单请求DTO
 *
 * @author UnionBiz Team
 */
@Data
@Schema(description = "支付订单请求参数")
public class PayOrderDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull(message = "订单ID不能为空")
    @Schema(description = "订单ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long orderId;

    @NotBlank(message = "支付方式不能为空")
    @Schema(description = "支付方式：wechat/alipay/balance", requiredMode = Schema.RequiredMode.REQUIRED)
    private String payType;
}