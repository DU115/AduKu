package com.unionbiz.service.marketing.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.unionbiz.common.cache.CacheConstants;
import com.unionbiz.common.cache.CacheService;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.service.marketing.entity.IntegralLog;
import com.unionbiz.service.marketing.mapper.IntegralLogMapper;
import com.unionbiz.service.user.entity.User;
import com.unionbiz.service.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * 积分管理服务层
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IntegralService extends ServiceImpl<IntegralLogMapper, IntegralLog> {

    private final UserMapper userMapper;
    private final CacheService cacheService;

    /**
     * 分页查询积分日志
     */
    public Page<IntegralLog> getIntegralLogPage(PageParam pageParam, Long userId, String type) {
        LambdaQueryWrapper<IntegralLog> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(IntegralLog::getUserId, userId);
        }
        if (type != null && !type.isBlank()) {
            wrapper.eq(IntegralLog::getType, type);
        }
        wrapper.orderByDesc(IntegralLog::getCreateTime);
        return page(new Page<>(pageParam.getPageNum(), pageParam.getPageSize()), wrapper);
    }

    /**
     * 获取积分配置
     */
    public Map<String, String> getIntegralConfig() {
        Map<String, String> config = new HashMap<>();
        // TODO: 从sys_config表读取积分相关配置
        config.put("sign_integral", "10");
        config.put("order_integral_rate", "1");
        config.put("integral_exchange_rate", "100");
        return config;
    }

    /**
     * 保存积分配置
     */
    public void saveIntegralConfig(Map<String, String> config) {
        // TODO: 保存到sys_config表
        log.info("保存积分配置: {}", config);
    }

    /**
     * 用户签到积分发放（使用Redis去重，每天只能签到一次）
     *
     * @param userId 用户ID
     * @return 签到是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean sign(Long userId) {
        // 1. 检查今日是否已签到（Redis去重）
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String signKey = CacheConstants.SIGN_PREFIX + today + ":" + userId;

        if (cacheService.hasKey(signKey)) {
            log.warn("用户今日已签到，userId: {}", userId);
            return false;
        }

        // 2. 获取签到积分配置（默认10积分）
        int signIntegral = 10;
        String configValue = cacheService.getCachedConfig("sign_integral");
        if (configValue != null) {
            try {
                signIntegral = Integer.parseInt(configValue);
            } catch (NumberFormatException ignored) {
            }
        }

        // 3. 更新用户积分
        User user = userMapper.selectById(userId);
        if (user == null) {
            return false;
        }
        int newBalance = (user.getIntegral() != null ? user.getIntegral() : 0) + signIntegral;
        user.setIntegral(newBalance);
        userMapper.updateById(user);

        // 4. 记录积分日志
        IntegralLog logEntry = new IntegralLog();
        logEntry.setUserId(userId);
        logEntry.setTitle("每日签到");
        logEntry.setIntegral(signIntegral);
        logEntry.setBalance(newBalance);
        logEntry.setType("sign_in");
        logEntry.setRemark("每日签到奖励积分 +" + signIntegral);
        logEntry.setCreateTime(LocalDateTime.now());
        save(logEntry);

        // 5. 设置签到标记（Redis，过期至当天结束）
        long secondsUntilMidnight = LocalTime.now().toSecondOfDay();
        long expireSeconds = 86400 - secondsUntilMidnight;
        if (expireSeconds <= 0) expireSeconds = 60;
        cacheService.set(signKey, "1", expireSeconds);

        log.info("用户签到成功，userId: {}, 积分: +{}, 当前总积分: {}", userId, signIntegral, newBalance);
        return true;
    }
}