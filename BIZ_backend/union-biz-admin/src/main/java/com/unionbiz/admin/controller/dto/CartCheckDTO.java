package com.unionbiz.admin.controller.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 购物车勾选请求DTO
 *
 * @author UnionBiz Team
 */
@Data
@Schema(description = "购物车勾选请求参数")
public class CartCheckDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "购物车ID列表，为空则全选/取消全选")
    private List<Long> cartIds;

    @NotNull(message = "勾选状态不能为空")
    @Schema(description = "勾选状态：0-取消，1-选中", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer checked;
}