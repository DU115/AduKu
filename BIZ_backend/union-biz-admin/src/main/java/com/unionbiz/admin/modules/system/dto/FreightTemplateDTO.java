package com.unionbiz.admin.modules.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 运费模板DTO
 * <p>用于运费模板新增/编辑时的请求参数</p>
 *
 * @author UnionBiz Team
 */
@Data
@Schema(description = "运费模板DTO")
public class FreightTemplateDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "模板名称不能为空")
    @Schema(description = "模板名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @NotNull(message = "计费方式不能为空")
    @Schema(description = "计费方式：1-按件，2-按重量，3-按体积", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer type;

    @Schema(description = "首件/首重/首体积")
    private BigDecimal firstAmount;

    @Schema(description = "首费（元）")
    private BigDecimal firstPrice;

    @Schema(description = "续件/续重/续体积")
    private BigDecimal additionalAmount;

    @Schema(description = "续费（元）")
    private BigDecimal additionalPrice;

    @Schema(description = "是否全场包邮：0-否，1-是")
    private Integer isFree;

    @Schema(description = "满X元包邮（0表示不启用）")
    private BigDecimal freeAmount;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer status;

    @Schema(description = "指定地区运费列表")
    private List<FreightRegionDTO> regions;
}