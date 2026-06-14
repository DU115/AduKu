package com.unionbiz.admin.modules.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 运费模板地区运费VO
 *
 * @author UnionBiz Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "运费模板地区运费VO")
public class FreightRegionVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "地区运费ID")
    private Long id;

    @Schema(description = "运费模板ID")
    private Long templateId;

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