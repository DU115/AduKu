package com.unionbiz.service.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 运费模板地区运费实体类
 *
 * @author UnionBiz Team
 */
@Data
@TableName("freight_template_region")
@Schema(description = "运费模板地区运费")
public class FreightTemplateRegion implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "运费模板ID")
    private Long templateId;

    @Schema(description = "地区名称列表（JSON数组）")
    private String regionNames;

    @Schema(description = "首件/首重/首体积")
    private BigDecimal firstAmount;

    @Schema(description = "首费（元）")
    private BigDecimal firstPrice;

    @Schema(description = "续件/续重/续体积")
    private BigDecimal additionalAmount;

    @Schema(description = "续费（元）")
    private BigDecimal additionalPrice;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}