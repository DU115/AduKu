package com.unionbiz.admin.modules.statistics.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.unionbiz.admin.modules.statistics.service.StatisticsService;
import com.unionbiz.admin.modules.statistics.vo.OverviewVO;
import com.unionbiz.admin.modules.statistics.vo.TrendVO;
import com.unionbiz.common.dto.R;
import com.unionbiz.service.order.entity.OrderInfo;
import com.unionbiz.service.order.mapper.OrderInfoMapper;
import com.unionbiz.service.product.entity.Product;
import com.unionbiz.service.product.mapper.ProductMapper;
import com.unionbiz.service.system.entity.DailyStatistics;
import com.unionbiz.service.system.entity.ProductSalesRank;
import com.unionbiz.service.system.mapper.DailyStatisticsMapper;
import com.unionbiz.service.system.mapper.ProductSalesRankMapper;
import com.unionbiz.service.user.entity.User;
import com.unionbiz.service.user.mapper.UserMapper;
import com.unionbiz.service.finance.mapper.WithdrawApplyMapper;
import com.unionbiz.service.finance.entity.WithdrawApply;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 控制台统计服务实现类
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final OrderInfoMapper orderInfoMapper;
    private final UserMapper userMapper;
    private final ProductMapper productMapper;
    private final WithdrawApplyMapper withdrawApplyMapper;
    private final DailyStatisticsMapper dailyStatisticsMapper;
    private final ProductSalesRankMapper productSalesRankMapper;

    @Override
    public R<OverviewVO> getOverview() {
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);

        LocalDateTime todayStart = today.atStartOfDay();
        LocalDateTime todayEnd = today.atTime(LocalTime.MAX);
        LocalDateTime yesterdayStart = yesterday.atStartOfDay();
        LocalDateTime yesterdayEnd = yesterday.atTime(LocalTime.MAX);

        // 今日销售额
        BigDecimal todaySales = getOrderSales(todayStart, todayEnd);
        // 昨日销售额
        BigDecimal yesterdaySales = getOrderSales(yesterdayStart, yesterdayEnd);

        // 今日订单数
        Integer todayOrders = getOrderCount(todayStart, todayEnd).intValue();
        // 昨日订单数
        Integer yesterdayOrders = getOrderCount(yesterdayStart, yesterdayEnd).intValue();

        // 今日新增用户
        Integer todayUsers = getUserCount(todayStart, todayEnd).intValue();
        // 昨日新增用户
        Integer yesterdayUsers = getUserCount(yesterdayStart, yesterdayEnd).intValue();

        // 待发货订单数
        Integer pendingShipOrders = orderInfoMapper.selectCount(
                new LambdaQueryWrapper<OrderInfo>()
                        .eq(OrderInfo::getStatus, 2)
                        .eq(OrderInfo::getDelFlag, 0)).intValue();

        // 退款中订单数
        Integer refundingOrders = orderInfoMapper.selectCount(
                new LambdaQueryWrapper<OrderInfo>()
                        .eq(OrderInfo::getStatus, 7)
                        .eq(OrderInfo::getDelFlag, 0)).intValue();

        // 待审核提现数
        Integer pendingWithdraw = withdrawApplyMapper.selectCount(
                new LambdaQueryWrapper<WithdrawApply>().eq(WithdrawApply::getStatus, 0)).intValue();

        // 上架商品数
        Integer onlineProducts = productMapper.selectCount(
                new LambdaQueryWrapper<Product>()
                        .eq(Product::getIsShow, 1)
                        .eq(Product::getDelFlag, 0)).intValue();

        // 下架商品数
        Integer offlineProducts = productMapper.selectCount(
                new LambdaQueryWrapper<Product>()
                        .eq(Product::getIsShow, 0)
                        .eq(Product::getDelFlag, 0)).intValue();

        OverviewVO overview = OverviewVO.builder()
                .todaySales(todaySales)
                .yesterdaySales(yesterdaySales)
                .todayOrders(todayOrders)
                .yesterdayOrders(yesterdayOrders)
                .todayUsers(todayUsers)
                .yesterdayUsers(yesterdayUsers)
                .todayVisits(0) // 访问量需要额外统计
                .yesterdayVisits(0)
                .pendingShipOrders(pendingShipOrders)
                .refundingOrders(refundingOrders)
                .pendingWithdraw(pendingWithdraw)
                .onlineProducts(onlineProducts)
                .offlineProducts(offlineProducts)
                .build();

        return R.ok(overview);
    }

    @Override
    public R<TrendVO> getOrderTrend(Integer days) {
        days = days != null ? days : 7;
        List<TrendVO.TrendItem> items = new ArrayList<>();
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days - 1);

        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            LocalDateTime dayStart = date.atStartOfDay();
            LocalDateTime dayEnd = date.atTime(LocalTime.MAX);
            Long count = getOrderCount(dayStart, dayEnd);
            items.add(TrendVO.TrendItem.builder()
                    .date(date.format(DateTimeFormatter.ofPattern("MM-dd")))
                    .value(BigDecimal.valueOf(count))
                    .build());
        }

        TrendVO trend = TrendVO.builder()
                .dates(items.stream().map(TrendVO.TrendItem::getDate).collect(Collectors.toList()))
                .values(items.stream().map(TrendVO.TrendItem::getValue).collect(Collectors.toList()))
                .build();

        return R.ok(trend);
    }

    @Override
    public R<TrendVO> getUserTrend(Integer days) {
        days = days != null ? days : 7;
        List<TrendVO.TrendItem> items = new ArrayList<>();
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days - 1);

        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            LocalDateTime dayStart = date.atStartOfDay();
            LocalDateTime dayEnd = date.atTime(LocalTime.MAX);
            Long count = getUserCount(dayStart, dayEnd);
            items.add(TrendVO.TrendItem.builder()
                    .date(date.format(DateTimeFormatter.ofPattern("MM-dd")))
                    .value(BigDecimal.valueOf(count))
                    .build());
        }

        TrendVO trend = TrendVO.builder()
                .dates(items.stream().map(TrendVO.TrendItem::getDate).collect(Collectors.toList()))
                .values(items.stream().map(TrendVO.TrendItem::getValue).collect(Collectors.toList()))
                .build();

        return R.ok(trend);
    }

    @Override
    public R<TrendVO> getSalesTrend(Integer days) {
        days = days != null ? days : 7;
        List<TrendVO.TrendItem> items = new ArrayList<>();
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days - 1);

        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            LocalDateTime dayStart = date.atStartOfDay();
            LocalDateTime dayEnd = date.atTime(LocalTime.MAX);
            BigDecimal sales = getOrderSales(dayStart, dayEnd);
            items.add(TrendVO.TrendItem.builder()
                    .date(date.format(DateTimeFormatter.ofPattern("MM-dd")))
                    .value(sales)
                    .build());
        }

        TrendVO trend = TrendVO.builder()
                .dates(items.stream().map(TrendVO.TrendItem::getDate).collect(Collectors.toList()))
                .values(items.stream().map(TrendVO.TrendItem::getValue).collect(Collectors.toList()))
                .build();

        return R.ok(trend);
    }

    /**
     * 获取时间段内的订单销售额
     */
    private BigDecimal getOrderSales(LocalDateTime start, LocalDateTime end) {
        List<OrderInfo> orders = orderInfoMapper.selectList(
                new LambdaQueryWrapper<OrderInfo>()
                        .ge(OrderInfo::getCreateTime, start)
                        .le(OrderInfo::getCreateTime, end)
                        .in(OrderInfo::getStatus, 2, 3, 4, 5) // 已支付的订单
                        .eq(OrderInfo::getDelFlag, 0));
        return orders.stream()
                .map(OrderInfo::getPayPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 获取时间段内的订单数
     */
    private Long getOrderCount(LocalDateTime start, LocalDateTime end) {
        return orderInfoMapper.selectCount(
                new LambdaQueryWrapper<OrderInfo>()
                        .ge(OrderInfo::getCreateTime, start)
                        .le(OrderInfo::getCreateTime, end)
                        .ne(OrderInfo::getStatus, 6) // 排除已取消
                        .ne(OrderInfo::getStatus, 8) // 排除已退款
                        .eq(OrderInfo::getDelFlag, 0));
    }

    /**
     * 获取时间段内的新增用户数
     */
    private Long getUserCount(LocalDateTime start, LocalDateTime end) {
        return userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .ge(User::getCreateTime, start)
                        .le(User::getCreateTime, end)
                        .eq(User::getDelFlag, 0));
    }

    @Override
    public R<List<DailyStatistics>> getDailyStatistics(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) {
            startDate = LocalDate.now().minusDays(30);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        List<DailyStatistics> list = dailyStatisticsMapper.selectList(
                new LambdaQueryWrapper<DailyStatistics>()
                        .ge(DailyStatistics::getStatDate, startDate)
                        .le(DailyStatistics::getStatDate, endDate)
                        .orderByAsc(DailyStatistics::getStatDate));
        return R.ok(list);
    }

    @Override
    public R<List<Map<String, Object>>> getDailyStatisticsWithGrowth(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) {
            startDate = LocalDate.now().minusDays(30);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        List<Map<String, Object>> result = dailyStatisticsMapper.selectSalesTrendWithGrowth(startDate, endDate);
        return R.ok(result);
    }

    @Override
    public R<List<ProductSalesRank>> getProductRank(LocalDate date, Integer limit) {
        if (date == null) {
            date = LocalDate.now().minusDays(1);
        }
        if (limit == null || limit <= 0) {
            limit = 50;
        }
        List<ProductSalesRank> list = productSalesRankMapper.selectList(
                new LambdaQueryWrapper<ProductSalesRank>()
                        .eq(ProductSalesRank::getStatDate, date)
                        .orderByAsc(ProductSalesRank::getRankNo)
                        .last("LIMIT " + limit));
        return R.ok(list);
    }

    @Override
    public R<List<Map<String, Object>>> getProductRankWithChange(LocalDate date, Integer limit) {
        if (date == null) {
            date = LocalDate.now().minusDays(1);
        }
        if (limit == null || limit <= 0) {
            limit = 50;
        }
        List<Map<String, Object>> result = productSalesRankMapper.selectRankWithChange(date, limit);
        return R.ok(result);
    }
}
