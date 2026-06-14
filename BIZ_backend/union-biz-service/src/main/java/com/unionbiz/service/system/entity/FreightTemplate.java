package com.unionbiz.service.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 运费模板实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("freight_template")
@Schema(description = "运费模板")
public class FreightTemplate extends BaseEntity {

    @Schema(description = "模板名称")
    private String name;

    @Schema(description = "计费方式：1-按件，2-按重量，3-按体积")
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
}