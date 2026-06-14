package com.unionbiz.service.marketing.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.common.cache.CacheConstants;
import com.unionbiz.common.cache.CacheService;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.exception.BusinessException;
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
 * 前台积分服务层
 * <p>每日签到（Redis去重）、积分明细</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FrontIntegralService {

    private final IntegralLogMapper integralLogMapper;
    private final UserMapper userMapper;
    private final CacheService cacheService;

    /**
     * 每日签到
     * <p>使用Redis Set记录当天已签到用户，避免重复签到</p>
     * <p>签到积分从系统配置读取，默认10积分</p>
     *
     * @param userId 用户ID
     * @return 签到结果（含获得积分、当前总积分）
     */
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> signIn(Long userId) {
        // 1. 检查今日是否已签到
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String signKey = CacheConstants.SIGN_PREFIX + today + ":" + userId;

        if (cacheService.hasKey(signKey)) {
            throw new BusinessException("今日已签到，请勿重复签到");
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
            throw new BusinessException("用户不存在");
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
        integralLogMapper.insert(logEntry);

        // 5. 设置签到标记（Redis，过期时间为当天结束）
        long secondsUntilMidnight = LocalTime.now().toSecondOfDay();
        long expireSeconds = 86400 - secondsUntilMidnight;
        if (expireSeconds <= 0) expireSeconds = 60;
        cacheService.set(signKey, "1", expireSeconds);

        log.info("用户签到成功，userId: {}, 积分: +{}, 当前总积分: {}", userId, signIntegral, newBalance);

        Map<String, Object> result = new HashMap<>();
        result.put("integral", signIntegral);
        result.put("totalIntegral", newBalance);
        result.put("signTime", LocalDateTime.now());
        return result;
    }

    /**
     * 获取用户积分明细列表（分页）
     *
     * @param userId    用户ID
     * @param pageParam 分页参数
     * @param type      积分类型（可选：sign_in/order_pay/order_refund/exchange）
     * @return 积分明细列表
     */
    public Page<IntegralLog> getIntegralLogList(Long userId, PageParam pageParam, String type) {
        LambdaQueryWrapper<IntegralLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(IntegralLog::getUserId, userId);
        if (type != null && !type.isBlank()) {
            wrapper.eq(IntegralLog::getType, type);
        }
        wrapper.orderByDesc(IntegralLog::getCreateTime);
        return integralLogMapper.selectPage(
                new Page<>(pageParam.getPageNum(), pageParam.getPageSize()), wrapper);
    }

    /**
     * 获取用户签到状态
     *
     * @param userId 用户ID
     * @return 签到状态信息
     */
    public Map<String, Object> getSignStatus(Long userId) {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String signKey = CacheConstants.SIGN_PREFIX + today + ":" + userId;
        boolean signed = cacheService.hasKey(signKey);

        // 查询用户当前积分
        User user = userMapper.selectById(userId);
        int currentIntegral = user != null && user.getIntegral() != null ? user.getIntegral() : 0;

        // 获取签到积分配置
        int signIntegral = 10;
        String configValue = cacheService.getCachedConfig("sign_integral");
        if (configValue != null) {
            try {
                signIntegral = Integer.parseInt(configValue);
            } catch (NumberFormatException ignored) {
            }
        }

        // 查询本月签到天数
        LocalDate monthStart = LocalDate.now().withDayOfMonth(1);
        Long signDays = integralLogMapper.selectCount(
                new LambdaQueryWrapper<IntegralLog>()
                        .eq(IntegralLog::getUserId, userId)
                        .eq(IntegralLog::getType, "sign_in")
                        .ge(IntegralLog::getCreateTime, monthStart.atStartOfDay()));

        Map<String, Object> result = new HashMap<>();
        result.put("signed", signed);
        result.put("currentIntegral", currentIntegral);
        result.put("signIntegral", signIntegral);
        result.put("monthSignDays", signDays);
        return result;
    }

    /**
     * 积分冻结（如订单使用积分时临时冻结）
     *
     * @param userId   用户ID
     * @param integral 冻结积分数
     */
    @Transactional(rollbackFor = Exception.class)
    public void freezeIntegral(Long userId, int integral) {
        if (integral <= 0) {
            throw new BusinessException("冻结积分数必须大于0");
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        int currentIntegral = user.getIntegral() != null ? user.getIntegral() : 0;
        if (currentIntegral < integral) {
            throw new BusinessException("积分不足，当前积分: " + currentIntegral);
        }

        // 扣减可用积分
        user.setIntegral(currentIntegral - integral);
        userMapper.updateById(user);

        // 记录积分日志
        IntegralLog logEntry = new IntegralLog();
        logEntry.setUserId(userId);
        logEntry.setTitle("积分冻结");
        logEntry.setIntegral(-integral);
        logEntry.setBalance(user.getIntegral());
        logEntry.setType("freeze");
        logEntry.setRemark("积分冻结 -" + integral);
        logEntry.setCreateTime(LocalDateTime.now());
        integralLogMapper.insert(logEntry);

        log.info("积分冻结成功，userId: {}, integral: {}, 剩余: {}", userId, integral, user.getIntegral());
    }

    /**
     * 积分解冻（如订单取消时恢复积分）
     *
     * @param userId   用户ID
     * @param integral 解冻积分数
     * @param remark   备注说明
     */
    @Transactional(rollbackFor = Exception.class)
    public void unfreezeIntegral(Long userId, int integral, String remark) {
        if (integral <= 0) {
            return;
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            log.warn("积分解冻失败，用户不存在，userId: {}", userId);
            return;
        }

        // 恢复可用积分
        int currentIntegral = user.getIntegral() != null ? user.getIntegral() : 0;
        user.setIntegral(currentIntegral + integral);
        userMapper.updateById(user);

        // 记录积分日志
        IntegralLog logEntry = new IntegralLog();
        logEntry.setUserId(userId);
        logEntry.setTitle("积分解冻");
        logEntry.setIntegral(integral);
        logEntry.setBalance(user.getIntegral());
        logEntry.setType("unfreeze");
        logEntry.setRemark(remark != null ? remark : "积分解冻 +" + integral);
        logEntry.setCreateTime(LocalDateTime.now());
        integralLogMapper.insert(logEntry);

        log.info("积分解冻成功，userId: {}, integral: {}, 剩余: {}", userId, integral, user.getIntegral());
    }

    /**
     * 扣减积分（订单确认使用积分抵扣后调用）
     *
     * @param userId   用户ID
     * @param integral 扣减积分数
     * @param remark   备注
     */
    @Transactional(rollbackFor = Exception.class)
    public void deductIntegral(Long userId, int integral, String remark) {
        if (integral <= 0) {
            return;
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        int currentIntegral = user.getIntegral() != null ? user.getIntegral() : 0;
        if (currentIntegral < integral) {
            throw new BusinessException("积分不足");
        }

        user.setIntegral(currentIntegral - integral);
        userMapper.updateById(user);

        IntegralLog logEntry = new IntegralLog();
        logEntry.setUserId(userId);
        logEntry.setTitle("积分扣减");
        logEntry.setIntegral(-integral);
        logEntry.setBalance(user.getIntegral());
        logEntry.setType("exchange");
        logEntry.setRemark(remark != null ? remark : "积分扣减 -" + integral);
        logEntry.setCreateTime(LocalDateTime.now());
        integralLogMapper.insert(logEntry);

        log.info("积分扣减成功，userId: {}, integral: {}", userId, integral);
    }

    /**
     * 赠送积分（订单完成后赠送积分）
     *
     * @param userId   用户ID
     * @param integral 赠送积分数
     * @param title    日志标题
     * @param remark   备注
     */
    @Transactional(rollbackFor = Exception.class)
    public void grantIntegral(Long userId, int integral, String title, String remark) {
        if (integral <= 0) {
            return;
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            log.warn("赠送积分失败，用户不存在，userId: {}", userId);
            return;
        }

        int currentIntegral = user.getIntegral() != null ? user.getIntegral() : 0;
        user.setIntegral(currentIntegral + integral);
        userMapper.updateById(user);

        IntegralLog logEntry = new IntegralLog();
        logEntry.setUserId(userId);
        logEntry.setTitle(title != null ? title : "积分赠送");
        logEntry.setIntegral(integral);
        logEntry.setBalance(user.getIntegral());
        logEntry.setType("order_pay");
        logEntry.setRemark(remark != null ? remark : "赠送积分 +" + integral);
        logEntry.setCreateTime(LocalDateTime.now());
        integralLogMapper.insert(logEntry);

        log.info("积分赠送成功，userId: {}, integral: {}", userId, integral);
    }
}
