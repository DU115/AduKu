package com.unionbiz.admin.modules.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 运费模板地区运费DTO
 *
 * @author UnionBiz Team
 */
@Data
@Schema(description = "运费模板地区运费DTO")
public class FreightRegionDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "地区运费ID（编辑时传入）")
    private Long id;

    @Schema(description = "地区名称列表")
    private List<String> regionNames;

    @Schema(description = "首件/首重/首体积")
    private BigDecimal firstAmount;

    @Schema(description = "首费（元）")
    private BigDecimal firstPrice;

    @Schema(description = "续件/续重/续体积")
    private BigDecimal additionalAmount;

    @Schema(description = "续费（元）")
    private BigDecimal additionalPrice;
}