package com.unionbiz.admin.modules.statistics.service;

import com.unionbiz.admin.modules.statistics.vo.OverviewVO;
import com.unionbiz.admin.modules.statistics.vo.TrendVO;
import com.unionbiz.common.dto.R;
import com.unionbiz.service.system.entity.DailyStatistics;
import com.unionbiz.service.system.entity.ProductSalesRank;

import java.time.LocalDate;
import java.util.List;

/**
 * 控制台统计服务接口
 *
 * @author UnionBiz Team
 */
public interface StatisticsService {

    /**
     * 获取核心运营数据概览（今日/昨日对比）
     *
     * @return 概览数据
     */
    R<OverviewVO> getOverview();

    /**
     * 获取订单趋势数据（按日统计）
     *
     * @param days 天数（默认7天）
     * @return 订单趋势
     */
    R<TrendVO> getOrderTrend(Integer days);

    /**
     * 获取用户增长趋势数据（按日统计）
     *
     * @param days 天数（默认7天）
     * @return 用户趋势
     */
    R<TrendVO> getUserTrend(Integer days);

    /**
     * 获取销售额趋势数据（按日统计）
     *
     * @param days 天数（默认7天）
     * @return 销售额趋势
     */
    R<TrendVO> getSalesTrend(Integer days);

    /**
     * 查询历史每日统计数据（支持MySQL 8.0窗口函数环比查询）
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 每日统计列表
     */
    R<List<DailyStatistics>> getDailyStatistics(LocalDate startDate, LocalDate endDate);

    /**
     * 查询历史每日统计数据（带环比增长率，利用MySQL 8.0窗口函数）
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 趋势数据（含环比增长率）
     */
    R<List<java.util.Map<String, Object>>> getDailyStatisticsWithGrowth(LocalDate startDate, LocalDate endDate);

    /**
     * 查询商品销量排行
     *
     * @param date  统计日期（默认最近一天）
     * @param limit 返回条数（默认50）
     * @return 商品排行列表
     */
    R<List<ProductSalesRank>> getProductRank(LocalDate date, Integer limit);

    /**
     * 查询商品销量排行（含排名变化，利用MySQL 8.0窗口函数）
     *
     * @param date  统计日期
     * @param limit 返回条数
     * @return 排行列表（含排名变化）
     */
    R<List<java.util.Map<String, Object>>> getProductRankWithChange(LocalDate date, Integer limit);
}
