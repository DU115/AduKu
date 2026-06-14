package com.unionbiz.admin.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 创建订单请求DTO
 *
 * @author UnionBiz Team
 */
@Data
@Schema(description = "创建订单请求参数")
public class CreateOrderDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull(message = "收货地址ID不能为空")
    @Schema(description = "收货地址ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long addressId;

    @Schema(description = "优惠券ID（可选）")
    private Long couponId;

    @Schema(description = "优惠券抵扣金额（可选）")
    private BigDecimal couponDiscount;

    @Schema(description = "使用积分（可选）")
    private Integer useIntegral;

    @Size(max = 200, message = "订单备注不能超过200个字符")
    @Schema(description = "订单备注（可选）")
    private String remark;
}