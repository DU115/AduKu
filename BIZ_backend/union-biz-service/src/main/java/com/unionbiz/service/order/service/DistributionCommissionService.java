package com.unionbiz.service.order.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.unionbiz.service.finance.entity.UserBalanceLog;
import com.unionbiz.service.finance.mapper.UserBalanceLogMapper;
import com.unionbiz.service.order.entity.OrderInfo;
import com.unionbiz.service.order.mapper.OrderInfoMapper;
import com.unionbiz.service.user.entity.User;
import com.unionbiz.service.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * 分销返佣服务
 * <p>订单确认收货后计算并发放分销佣金</p>
 * <p>一级返佣（直接推广人）：订单实付金额 * 一级比例（默认10%）</p>
 * <p>二级返佣（推广人的推广人）：订单实付金额 * 二级比例（默认5%）</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DistributionCommissionService {

    private final UserMapper userMapper;
    private final OrderInfoMapper orderInfoMapper;
    private final UserBalanceLogMapper userBalanceLogMapper;
    private final com.unionbiz.service.distribution.service.DistributionService distributionService;

    /** 一级佣金比例（默认10%） */
    private static final BigDecimal LEVEL1_RATE = new BigDecimal("0.10");
    /** 二级佣金比例（默认5%） */
    private static final BigDecimal LEVEL2_RATE = new BigDecimal("0.05");
    /** 最低返佣金额 */
    private static final BigDecimal MIN_COMMISSION = new BigDecimal("0.01");

    /**
     * 计算并发放分销佣金（确认收货后触发）
     *
     * @param orderId 订单ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void calculateCommission(Long orderId) {
        OrderInfo order = orderInfoMapper.selectById(orderId);
        if (order == null || order.getDelFlag() == 1) {
            log.warn("佣金计算失败，订单不存在，orderId: {}", orderId);
            return;
        }

        // 只有已付款的订单才计算佣金
        if (order.getStatus() < 2 || order.getStatus() > 4) {
            log.warn("佣金计算跳过，订单状态不满足，orderId: {}, status: {}", orderId, order.getStatus());
            return;
        }

        if (order.getPayPrice() == null || order.getPayPrice().compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        User buyer = userMapper.selectById(order.getUserId());
        if (buyer == null || buyer.getSpreadUid() == null || buyer.getSpreadUid() == 0) {
            log.debug("用户无推广人，跳过分销佣金，userId: {}", order.getUserId());
            return;
        }

        // 一级佣金：直接推广人
        grantLevel1Commission(order, buyer);

        // 二级佣金：推广人的推广人
        grantLevel2Commission(order, buyer);

        log.info("分销佣金计算完成，orderId: {}", orderId);
    }

    /**
     * 发放一级佣金（直接推广人）
     */
    private void grantLevel1Commission(OrderInfo order, User buyer) {
        Long spreadUid = buyer.getSpreadUid();
        User spreader = userMapper.selectById(spreadUid);
        if (spreader == null || spreader.getStatus() != 1) {
            log.warn("一级推广人不存在或已禁用，spreadUid: {}", spreadUid);
            return;
        }

        BigDecimal commission = order.getPayPrice().multiply(LEVEL1_RATE).setScale(2, RoundingMode.HALF_UP);
        if (commission.compareTo(MIN_COMMISSION) < 0) {
            return;
        }

        // 增加推广人余额
        spreader.setBalance(spreader.getBalance().add(commission));
        userMapper.updateById(spreader);

        // 记录余额日志
        UserBalanceLog balanceLog = new UserBalanceLog();
        balanceLog.setUserId(spreadUid);
        balanceLog.setAmount(commission);
        balanceLog.setBalance(spreader.getBalance());
        balanceLog.setType("commission");
        balanceLog.setRemark("订单号: " + order.getOrderNo() + " 一级分销佣金 " + commission + "元");
        balanceLog.setCreateTime(LocalDateTime.now());
        userBalanceLogMapper.insert(balanceLog);

        // 更新分销员佣金统计
        try {
            distributionService.addCommission(spreadUid, commission);
        } catch (Exception e) {
            log.warn("更新一级分销员佣金统计失败，userId: {}", spreadUid, e);
        }

        log.info("一级分销佣金发放成功，spreaderId: {}, orderId: {}, commission: {}",
                spreadUid, order.getId(), commission);
    }

    /**
     * 发放二级佣金（推广人的推广人）
     */
    private void grantLevel2Commission(OrderInfo order, User buyer) {
        Long spreadUid = buyer.getSpreadUid();
        User level1Spreader = userMapper.selectById(spreadUid);
        if (level1Spreader == null || level1Spreader.getSpreadUid() == null
                || level1Spreader.getSpreadUid() == 0) {
            return;
        }

        Long level2Uid = level1Spreader.getSpreadUid();
        User level2Spreader = userMapper.selectById(level2Uid);
        if (level2Spreader == null || level2Spreader.getStatus() != 1) {
            return;
        }

        BigDecimal commission = order.getPayPrice().multiply(LEVEL2_RATE).setScale(2, RoundingMode.HALF_UP);
        if (commission.compareTo(MIN_COMMISSION) < 0) {
            return;
        }

        // 增加二级推广人余额
        level2Spreader.setBalance(level2Spreader.getBalance().add(commission));
        userMapper.updateById(level2Spreader);

        // 记录余额日志
        UserBalanceLog balanceLog = new UserBalanceLog();
        balanceLog.setUserId(level2Uid);
        balanceLog.setAmount(commission);
        balanceLog.setBalance(level2Spreader.getBalance());
        balanceLog.setType("commission");
        balanceLog.setRemark("订单号: " + order.getOrderNo() + " 二级分销佣金 " + commission + "元");
        balanceLog.setCreateTime(LocalDateTime.now());
        userBalanceLogMapper.insert(balanceLog);

        // 更新分销员佣金统计
        try {
            distributionService.addCommission(level2Uid, commission);
        } catch (Exception e) {
            log.warn("更新二级分销员佣金统计失败，userId: {}", level2Uid, e);
        }

        log.info("二级分销佣金发放成功，spreaderId: {}, orderId: {}, commission: {}",
                level2Uid, order.getId(), commission);
    }

    /**
     * 查询用户的分销佣金总额
     *
     * @param userId 用户ID
     * @return 佣金总额
     */
    public BigDecimal getUserTotalCommission(Long userId) {
        return userBalanceLogMapper.selectList(
                new LambdaQueryWrapper<UserBalanceLog>()
                        .eq(UserBalanceLog::getUserId, userId)
                        .eq(UserBalanceLog::getType, "commission"))
                .stream()
                .map(UserBalanceLog::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}