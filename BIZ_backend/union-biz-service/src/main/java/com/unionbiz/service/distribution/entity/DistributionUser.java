package com.unionbiz.service.distribution.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 分销员实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("distribution_user")
@Schema(description = "分销员")
public class DistributionUser extends BaseEntity {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "推广用户数量")
    private Integer spreadCount;

    @Schema(description = "推广订单数量")
    private Integer orderCount;

    @Schema(description = "推广订单金额")
    private BigDecimal orderAmount;

    @Schema(description = "佣金总金额")
    private BigDecimal totalCommission;

    @Schema(description = "已提现金额")
    private BigDecimal withdrawAmount;

    @Schema(description = "冻结金额")
    private BigDecimal frozenAmount;
}