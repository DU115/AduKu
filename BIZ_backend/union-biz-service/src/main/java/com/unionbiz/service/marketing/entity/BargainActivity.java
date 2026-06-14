package com.unionbiz.service.marketing.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 砍价活动实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("bargain_activity")
@Schema(description = "砍价活动")
public class BargainActivity extends BaseEntity {

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "原价")
    private BigDecimal originalPrice;

    @Schema(description = "最低价")
    private BigDecimal minPrice;

    @Schema(description = "每人砍价上限次数")
    private Integer bargainLimit;

    @Schema(description = "限量")
    private Integer stock;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer status;
}