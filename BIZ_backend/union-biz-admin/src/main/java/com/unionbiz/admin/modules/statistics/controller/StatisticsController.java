package com.unionbiz.admin.modules.statistics.controller;

import com.unionbiz.admin.modules.statistics.service.StatisticsService;
import com.unionbiz.admin.modules.statistics.vo.OverviewVO;
import com.unionbiz.admin.modules.statistics.vo.TrendVO;
import com.unionbiz.admin.security.RequiresPermission;
import com.unionbiz.common.dto.R;
import com.unionbiz.service.system.entity.DailyStatistics;
import com.unionbiz.service.system.entity.ProductSalesRank;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 控制台统计控制器
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/statistics")
@RequiredArgsConstructor
@Tag(name = "控制台统计", description = "控制台数据统计接口")
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/overview")
    @RequiresPermission(value = "dashboard:view", description = "控制台概览数据")
    @Operation(summary = "概览数据", description = "获取核心运营数据概览（今日/昨日对比）")
    public R<OverviewVO> overview() {
        return statisticsService.getOverview();
    }

    @GetMapping("/order-trend")
    @RequiresPermission(value = "dashboard:view", description = "订单趋势数据")
    @Operation(summary = "订单趋势", description = "获取订单趋势数据（按日统计）")
    public R<TrendVO> orderTrend(@RequestParam(required = false) Integer days) {
        return statisticsService.getOrderTrend(days);
    }

    @GetMapping("/user-trend")
    @RequiresPermission(value = "dashboard:view", description = "用户增长趋势数据")
    @Operation(summary = "用户趋势", description = "获取用户增长趋势数据（按日统计）")
    public R<TrendVO> userTrend(@RequestParam(required = false) Integer days) {
        return statisticsService.getUserTrend(days);
    }

    @GetMapping("/sales-trend")
    @RequiresPermission(value = "dashboard:view", description = "销售额趋势数据")
    @Operation(summary = "销售额趋势", description = "获取销售额趋势数据（按日统计）")
    public R<TrendVO> salesTrend(@RequestParam(required = false) Integer days) {
        return statisticsService.getSalesTrend(days);
    }

    /**
     * 查询历史每日统计数据
     */
    @GetMapping("/daily")
    @RequiresPermission(value = "dashboard:view", description = "查看每日统计数据")
    @Operation(summary = "每日统计数据", description = "查询历史每日统计数据，支持日期范围筛选")
    public R<List<DailyStatistics>> dailyStatistics(
            @Parameter(description = "开始日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return statisticsService.getDailyStatistics(startDate, endDate);
    }

    /**
     * 查询历史每日统计数据（带环比增长率，利用MySQL 8.0窗口函数）
     */
    @GetMapping("/daily/growth")
    @RequiresPermission(value = "dashboard:view", description = "查看每日统计环比数据")
    @Operation(summary = "每日统计环比", description = "查询历史每日统计数据，利用MySQL 8.0窗口函数计算环比增长率")
    public R<List<Map<String, Object>>> dailyStatisticsWithGrowth(
            @Parameter(description = "开始日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @Parameter(description = "结束日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return statisticsService.getDailyStatisticsWithGrowth(startDate, endDate);
    }

    /**
     * 查询商品销量排行
     */
    @GetMapping("/product-rank")
    @RequiresPermission(value = "dashboard:view", description = "查看商品销量排行")
    @Operation(summary = "商品销量排行", description = "查询商品销量排行统计，支持指定日期和条数限制")
    public R<List<ProductSalesRank>> productRank(
            @Parameter(description = "统计日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date,
            @Parameter(description = "返回条数限制") @RequestParam(required = false, defaultValue = "50") Integer limit) {
        return statisticsService.getProductRank(date, limit);
    }

    /**
     * 查询商品销量排行（含排名变化，利用MySQL 8.0窗口函数）
     */
    @GetMapping("/product-rank/change")
    @RequiresPermission(value = "dashboard:view", description = "查看商品销量排行变化")
    @Operation(summary = "商品销量排行变化", description = "查询商品销量排行，利用MySQL 8.0窗口函数计算排名变化")
    public R<List<Map<String, Object>>> productRankWithChange(
            @Parameter(description = "统计日期") @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate date,
            @Parameter(description = "返回条数限制") @RequestParam(required = false, defaultValue = "50") Integer limit) {
        return statisticsService.getProductRankWithChange(date, limit);
    }
}
