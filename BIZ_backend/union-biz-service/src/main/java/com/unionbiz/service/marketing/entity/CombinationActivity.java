package com.unionbiz.service.marketing.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 拼团活动实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("combination_activity")
@Schema(description = "拼团活动")
public class CombinationActivity extends BaseEntity {

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "拼团价")
    private BigDecimal combinationPrice;

    @Schema(description = "成团人数")
    private Integer combinationCount;

    @Schema(description = "活动时长（小时）")
    private Integer effectiveTime;

    @Schema(description = "限量")
    private Integer stock;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer status;
}