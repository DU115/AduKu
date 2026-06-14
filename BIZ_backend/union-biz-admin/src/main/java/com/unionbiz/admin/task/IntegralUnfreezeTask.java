package com.unionbiz.admin.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.unionbiz.service.marketing.entity.IntegralLog;
import com.unionbiz.service.marketing.mapper.IntegralLogMapper;
import com.unionbiz.service.user.entity.User;
import com.unionbiz.service.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 积分解冻定时任务
 * <p>
 * 处理订单完成后冻结积分的解冻逻辑：
 * 当用户通过积分抵扣下单后，如果订单在规定时间内未退款，则积分正式扣减生效；
 * 如果订单取消/退款，冻结的积分将返还给用户。
 * </p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class IntegralUnfreezeTask {

    private final IntegralLogMapper integralLogMapper;
    private final UserMapper userMapper;

    /**
     * 每小时执行一次：处理冻结超过7天的积分扣减记录
     * <p>
     * 当用户使用积分抵扣下单时，会先创建一条 type=exchange_frozen 的积分扣减记录。
     * 7天后如果没有退款，该积分扣减生效（变为永久扣除）；
     * 如果订单在7天内退款，冻结的积分将返还给用户。
     * </p>
     */
    @Scheduled(fixedRate = 3600000) // 1小时
    public void unfreezeIntegral() {
        LocalDateTime freezeDeadline = LocalDateTime.now().minusDays(7);

        // 查询7天前的冻结积分记录
        List<IntegralLog> frozenLogs = integralLogMapper.selectList(
                new LambdaQueryWrapper<IntegralLog>()
                        .eq(IntegralLog::getType, "exchange_frozen")
                        .le(IntegralLog::getCreateTime, freezeDeadline));

        if (frozenLogs.isEmpty()) {
            return;
        }

        log.info("开始处理积分解冻任务，共{}条冻结记录", frozenLogs.size());

        int successCount = 0;
        int failCount = 0;

        for (IntegralLog frozenLog : frozenLogs) {
            try {
                // 检查是否已经存在对应的解冻记录（防止重复处理）
                long unfreezeCount = integralLogMapper.selectCount(
                        new LambdaQueryWrapper<IntegralLog>()
                                .eq(IntegralLog::getUserId, frozenLog.getUserId())
                                .eq(IntegralLog::getType, "exchange_unfrozen")
                                .eq(IntegralLog::getRemark, "积分解冻，扣减生效，关联ID:" + frozenLog.getId()));

                if (unfreezeCount > 0) {
                    // 已处理过，跳过
                    continue;
                }

                // 将冻结记录类型更新为已扣减（正式生效）
                frozenLog.setType("exchange");
                frozenLog.setRemark("积分抵扣正式生效（已过冻结期7天），原冻结ID:" + frozenLog.getId());
                integralLogMapper.updateById(frozenLog);

                successCount++;
                log.info("积分解冻成功，用户ID: {}, 积分: {}", frozenLog.getUserId(), frozenLog.getIntegral());
            } catch (Exception e) {
                failCount++;
                log.error("积分解冻失败，冻结记录ID: {}, 用户ID: {}", frozenLog.getId(), frozenLog.getUserId(), e);
            }
        }

        log.info("积分解冻任务完成，成功: {}, 失败: {}", successCount, failCount);
    }

    /**
     * 每天凌晨2点执行：清理过期的冻结积分记录
     * <p>
     * 对于超过30天的冻结积分记录进行清理归档（将type标记为 exchange_expired）
     * </p>
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanExpiredFrozenIntegral() {
        LocalDateTime expireDeadline = LocalDateTime.now().minusDays(30);

        List<IntegralLog> expiredLogs = integralLogMapper.selectList(
                new LambdaQueryWrapper<IntegralLog>()
                        .eq(IntegralLog::getType, "exchange_frozen")
                        .le(IntegralLog::getCreateTime, expireDeadline));

        if (expiredLogs.isEmpty()) {
            return;
        }

        log.info("开始清理过期冻结积分记录，共{}条", expiredLogs.size());

        for (IntegralLog expiredLog : expiredLogs) {
            try {
                expiredLog.setType("exchange_expired");
                expiredLog.setRemark("冻结积分已过期（超过30天），自动标记为过期");
                integralLogMapper.updateById(expiredLog);
            } catch (Exception e) {
                log.error("清理过期冻结积分失败，记录ID: {}", expiredLog.getId(), e);
            }
        }

        log.info("清理过期冻结积分记录完成，处理{}条", expiredLogs.size());
    }
}