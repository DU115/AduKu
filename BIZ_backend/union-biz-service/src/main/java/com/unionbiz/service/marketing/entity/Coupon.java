package com.unionbiz.service.marketing.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.unionbiz.common.config.CustomLocalDateTimeDeserializer;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("coupon")
@Schema(description = "优惠券")
public class Coupon extends BaseEntity {

    @NotBlank(message = "优惠券名称不能为空")
    @Size(max = 100, message = "优惠券名称不能超过100个字符")
    @Schema(description = "优惠券名称")
    private String name;

    @NotNull(message = "优惠券类型不能为空")
    @Schema(description = "类型：1-满减，2-折扣，3-立减")
    private Integer type;

    @NotNull(message = "面值不能为空")
    @Min(value = 0, message = "面值不能为负数")
    @Schema(description = "面值/折扣比例")
    private BigDecimal amount;

    @Schema(description = "使用门槛")
    private BigDecimal minAmount;

    @Schema(description = "最大优惠金额（折扣券适用）")
    private BigDecimal maxAmount;

    @NotNull(message = "发行数量不能为空")
    @Min(value = 1, message = "发行数量至少为1")
    @Schema(description = "发行数量")
    private Integer totalCount;

    @Schema(description = "已领取数量")
    private Integer receiveCount;

    @Schema(description = "已使用数量")
    private Integer useCount;

    @Schema(description = "领取方式：1-主动领取，2-定向发放")
    private Integer receiveType;

    @Schema(description = "有效期开始")
    @JsonDeserialize(using = CustomLocalDateTimeDeserializer.class)
    private LocalDateTime startTime;

    @Schema(description = "有效期结束")
    @JsonDeserialize(using = CustomLocalDateTimeDeserializer.class)
    private LocalDateTime endTime;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer status;
}