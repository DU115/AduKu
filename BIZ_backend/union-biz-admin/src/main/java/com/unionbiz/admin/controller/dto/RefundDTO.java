package com.unionbiz.admin.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 退款申请请求DTO
 *
 * @author UnionBiz Team
 */
@Data
@Schema(description = "退款申请请求参数")
public class RefundDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Size(max = 200, message = "退款原因不能超过200个字符")
    @Schema(description = "退款原因")
    private String reason;
}