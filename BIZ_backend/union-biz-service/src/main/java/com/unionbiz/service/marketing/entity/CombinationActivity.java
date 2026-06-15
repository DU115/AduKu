package com.unionbiz.service.marketing.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.unionbiz.common.config.CustomLocalDateTimeDeserializer;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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

    @NotBlank(message = "活动名称不能为空")
    @Size(max = 100, message = "活动名称不能超过100个字符")
    @Schema(description = "活动名称")
    private String name;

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

    @Schema(description = "开始时间")
    @JsonDeserialize(using = CustomLocalDateTimeDeserializer.class)
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    @JsonDeserialize(using = CustomLocalDateTimeDeserializer.class)
    private LocalDateTime endTime;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer status;
}
