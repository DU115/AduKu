package com.unionbiz.service.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 每日数据统计汇总实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("daily_statistics")
@Schema(description = "每日数据统计汇总")
public class DailyStatistics extends BaseEntity {

    @Schema(description = "统计日期")
    private LocalDate statDate;

    @Schema(description = "当日销售总额")
    private BigDecimal totalSales;

    @Schema(description = "当日订单总数")
    private Integer orderCount;

    @Schema(description = "当日已支付订单数")
    private Integer paidOrderCount;

    @Schema(description = "当日退款订单数")
    private Integer refundOrderCount;

    @Schema(description = "当日退款总金额")
    private BigDecimal refundAmount;

    @Schema(description = "当日客单价（平均每单金额）")
    private BigDecimal payPriceAvg;

    @Schema(description = "当日新增用户数")
    private Integer newUserCount;

    @Schema(description = "累计用户总数")
    private Integer totalUserCount;

    @Schema(description = "当日活跃用户数（有下单行为）")
    private Integer activeUserCount;

    @Schema(description = "当日新上架商品数")
    private Integer newProductCount;

    @Schema(description = "累计商品总数")
    private Integer totalProductCount;

    @Schema(description = "销售额环比增长率（%）")
    private BigDecimal salesGrowthRate;

    @Schema(description = "用户增长率（%）")
    private BigDecimal userGrowthRate;
}