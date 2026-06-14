package com.unionbiz.service.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.unionbiz.service.system.entity.ProductSalesRank;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * 商品销量排行统计Mapper接口
 *
 * @author UnionBiz Team
 */
@Mapper
public interface ProductSalesRankMapper extends BaseMapper<ProductSalesRank> {

    /**
     * 查询商品销量排行（利用MySQL 8.0 ROW_NUMBER窗口函数）
     *
     * @param statDate 统计日期
     * @param limit    返回条数限制
     * @return 排行数据列表
     */
    @Select("""
            SELECT
                product_id,
                product_name,
                product_image,
                category_name,
                sales_count,
                sales_amount,
                total_sales_count,
                ROW_NUMBER() OVER (ORDER BY sales_count DESC) AS rank_no
            FROM product_sales_rank
            WHERE stat_date = #{statDate}
            ORDER BY sales_count DESC
            LIMIT #{limit}
            """)
    List<Map<String, Object>> selectRankWithWindowFunction(@Param("statDate") LocalDate statDate,
                                                            @Param("limit") int limit);

    /**
     * 查询商品销量排行（含排名变化，对比前一天）
     *
     * @param statDate 统计日期
     * @param limit    返回条数限制
     * @return 排行数据列表，含today_rank和yesterday_rank
     */
    @Select("""
            SELECT
                t.product_id,
                t.product_name,
                t.product_image,
                t.category_name,
                t.sales_count,
                t.sales_amount,
                t.total_sales_count,
                t.rank_no AS today_rank,
                y.rank_no AS yesterday_rank,
                COALESCE(y.rank_no, 0) - t.rank_no AS rank_change
            FROM product_sales_rank t
            LEFT JOIN product_sales_rank y
                ON t.product_id = y.product_id AND y.stat_date = DATE_SUB(t.stat_date, INTERVAL 1 DAY)
            WHERE t.stat_date = #{statDate}
            ORDER BY t.rank_no
            LIMIT #{limit}
            """)
    List<Map<String, Object>> selectRankWithChange(@Param("statDate") LocalDate statDate,
                                                    @Param("limit") int limit);
}