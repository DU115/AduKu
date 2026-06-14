package com.unionbiz.service.marketing.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 秒杀商品实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("seckill_product")
@Schema(description = "秒杀商品")
public class SeckillProduct extends BaseEntity {

    @Schema(description = "活动ID")
    private Long activityId;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "秒杀价")
    private BigDecimal seckillPrice;

    @Schema(description = "秒杀库存")
    private Integer seckillStock;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "展示状态：0-隐藏，1-显示")
    private Integer status;
}