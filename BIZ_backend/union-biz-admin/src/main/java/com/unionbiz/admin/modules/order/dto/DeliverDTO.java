package com.unionbiz.admin.modules.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 发货信息DTO
 *
 * @author UnionBiz Team
 */
@Data
@Schema(description = "发货信息DTO")
public class DeliverDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "物流公司不能为空")
    @Schema(description = "物流公司", requiredMode = Schema.RequiredMode.REQUIRED)
    private String logisticsCompany;

    @NotBlank(message = "物流单号不能为空")
    @Schema(description = "物流单号", requiredMode = Schema.RequiredMode.REQUIRED)
    private String logisticsNo;
}
