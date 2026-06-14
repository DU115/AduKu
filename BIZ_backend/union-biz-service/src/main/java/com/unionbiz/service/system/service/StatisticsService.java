package com.unionbiz.service.system.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.unionbiz.service.order.entity.OrderInfo;
import com.unionbiz.service.order.mapper.OrderInfoMapper;
import com.unionbiz.service.user.entity.User;
import com.unionbiz.service.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 控制台统计服务层
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final OrderInfoMapper orderInfoMapper;
    private final UserMapper userMapper;

    /**
     * 获取控制台概览数据
     *
     * @return 概览数据（今日销售额、今日订单数、今日新增用户、总用户数等）
     */
    public Map<String, Object> getDashboardOverview() {
        Map<String, Object> data = new HashMap<>();

        LocalDateTime todayStart = LocalDateTime.of(LocalDate.now(), LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(LocalDate.now(), LocalTime.MAX);
        LocalDateTime yesterdayStart = LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.MIN);
        LocalDateTime yesterdayEnd = LocalDateTime.of(LocalDate.now().minusDays(1), LocalTime.MAX);

        // 今日销售额
        BigDecimal todaySales = getOrderSales(todayStart, todayEnd);
        data.put("todaySales", todaySales);

        // 昨日销售额
        BigDecimal yesterdaySales = getOrderSales(yesterdayStart, yesterdayEnd);
        data.put("yesterdaySales", yesterdaySales);

        // 今日订单数
        long todayOrderCount = getOrderCount(todayStart, todayEnd);
        data.put("todayOrderCount", todayOrderCount);

        // 昨日订单数
        long yesterdayOrderCount = getOrderCount(yesterdayStart, yesterdayEnd);
        data.put("yesterdayOrderCount", yesterdayOrderCount);

        // 今日新增用户
        long todayUserCount = getUserCount(todayStart, todayEnd);
        data.put("todayUserCount", todayUserCount);

        // 昨日新增用户
        long yesterdayUserCount = getUserCount(yesterdayStart, yesterdayEnd);
        data.put("yesterdayUserCount", yesterdayUserCount);

        // 总用户数
        long totalUserCount = userMapper.selectCount(new LambdaQueryWrapper<>());
        data.put("totalUserCount", totalUserCount);

        // 待发货订单数
        long pendingDeliverCount = orderInfoMapper.selectCount(
                new LambdaQueryWrapper<OrderInfo>().eq(OrderInfo::getStatus, 1));
        data.put("pendingDeliverCount", pendingDeliverCount);

        // 退款中订单数
        long refundingCount = orderInfoMapper.selectCount(
                new LambdaQueryWrapper<OrderInfo>().eq(OrderInfo::getStatus, 6));
        data.put("refundingCount", refundingCount);

        return data;
    }

    /**
     * 获取指定时间范围内的订单销售额
     */
    private BigDecimal getOrderSales(LocalDateTime start, LocalDateTime end) {
        // 查询已完成付款的订单（status=1,2,3,4为已付款状态）
        java.util.List<OrderInfo> orders = orderInfoMapper.selectList(
                new LambdaQueryWrapper<OrderInfo>()
                        .ge(OrderInfo::getCreateTime, start)
                        .le(OrderInfo::getCreateTime, end)
                        .in(OrderInfo::getStatus, 1, 2, 3, 4));
        BigDecimal total = BigDecimal.ZERO;
        for (OrderInfo order : orders) {
            if (order.getPayPrice() != null) {
                total = total.add(order.getPayPrice());
            }
        }
        return total;
    }

    /**
     * 获取指定时间范围内的订单数量
     */
    private long getOrderCount(LocalDateTime start, LocalDateTime end) {
        return orderInfoMapper.selectCount(
                new LambdaQueryWrapper<OrderInfo>()
                        .ge(OrderInfo::getCreateTime, start)
                        .le(OrderInfo::getCreateTime, end));
    }

    /**
     * 获取指定时间范围内的新增用户数量
     */
    private long getUserCount(LocalDateTime start, LocalDateTime end) {
        return userMapper.selectCount(
                new LambdaQueryWrapper<User>()
                        .ge(User::getCreateTime, start)
                        .le(User::getCreateTime, end));
    }
}