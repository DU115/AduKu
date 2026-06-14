package com.unionbiz.admin.modules.statistics.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 控制台概览数据VO
 *
 * @author UnionBiz Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "控制台概览数据VO")
public class OverviewVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "今日销售额")
    private BigDecimal todaySales;

    @Schema(description = "昨日销售额")
    private BigDecimal yesterdaySales;

    @Schema(description = "今日订单数")
    private Integer todayOrders;

    @Schema(description = "昨日订单数")
    private Integer yesterdayOrders;

    @Schema(description = "今日新增用户")
    private Integer todayUsers;

    @Schema(description = "昨日新增用户")
    private Integer yesterdayUsers;

    @Schema(description = "今日访问量")
    private Integer todayVisits;

    @Schema(description = "昨日访问量")
    private Integer yesterdayVisits;

    @Schema(description = "待发货订单数")
    private Integer pendingShipOrders;

    @Schema(description = "退款中订单数")
    private Integer refundingOrders;

    @Schema(description = "待审核提现数")
    private Integer pendingWithdraw;

    @Schema(description = "上架商品数")
    private Integer onlineProducts;

    @Schema(description = "下架商品数")
    private Integer offlineProducts;
}
