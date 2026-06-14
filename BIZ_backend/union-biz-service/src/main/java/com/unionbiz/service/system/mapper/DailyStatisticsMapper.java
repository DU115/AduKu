package com.unionbiz.service.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.unionbiz.service.system.entity.DailyStatistics;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 每日数据统计Mapper接口
 *
 * @author UnionBiz Team
 */
@Mapper
public interface DailyStatisticsMapper extends BaseMapper<DailyStatistics> {

    /**
     * 查询每日销售额趋势（利用MySQL 8.0 LAG窗口函数计算环比）
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 趋势数据列表，包含prev_day_sales和growth_rate
     */
    @Select("""
            SELECT
                stat_date,
                total_sales,
                LAG(total_sales, 1) OVER (ORDER BY stat_date) AS prev_day_sales,
                CASE
                    WHEN LAG(total_sales, 1) OVER (ORDER BY stat_date) IS NULL THEN 0
                    WHEN LAG(total_sales, 1) OVER (ORDER BY stat_date) = 0 THEN 0
                    ELSE ROUND((total_sales - LAG(total_sales, 1) OVER (ORDER BY stat_date))
                         / LAG(total_sales, 1) OVER (ORDER BY stat_date) * 100, 2)
                END AS growth_rate
            FROM daily_statistics
            WHERE stat_date >= #{startDate} AND stat_date <= #{endDate}
            ORDER BY stat_date
            """)
    List<Map<String, Object>> selectSalesTrendWithGrowth(@Param("startDate") LocalDate startDate,
                                                         @Param("endDate") LocalDate endDate);

    /**
     * 查询用户增长趋势（利用MySQL 8.0窗口函数计算累计用户数）
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 趋势数据列表
     */
    @Select("""
            SELECT
                stat_date,
                new_user_count,
                SUM(new_user_count) OVER (ORDER BY stat_date) AS cumulative_users,
                LAG(new_user_count, 1) OVER (ORDER BY stat_date) AS prev_day_users
            FROM daily_statistics
            WHERE stat_date >= #{startDate} AND stat_date <= #{endDate}
            ORDER BY stat_date
            """)
    List<Map<String, Object>> selectUserGrowthTrend(@Param("startDate") LocalDate startDate,
                                                     @Param("endDate") LocalDate endDate);

    /**
     * 查询销售额7天移动平均（利用MySQL 8.0 AVG窗口函数）
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 趋势数据列表
     */
    @Select("""
            SELECT
                stat_date,
                total_sales,
                ROUND(AVG(total_sales) OVER (ORDER BY stat_date ROWS BETWEEN 6 PRECEDING AND CURRENT ROW), 2) AS moving_avg_7d
            FROM daily_statistics
            WHERE stat_date >= #{startDate} AND stat_date <= #{endDate}
            ORDER BY stat_date
            """)
    List<Map<String, Object>> selectSalesMovingAverage(@Param("startDate") LocalDate startDate,
                                                        @Param("endDate") LocalDate endDate);
}