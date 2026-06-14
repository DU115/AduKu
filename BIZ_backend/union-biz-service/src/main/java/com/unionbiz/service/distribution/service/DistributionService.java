package com.unionbiz.service.distribution.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.distribution.entity.DistributionConfig;
import com.unionbiz.service.distribution.entity.DistributionUser;
import com.unionbiz.service.distribution.mapper.DistributionConfigMapper;
import com.unionbiz.service.distribution.mapper.DistributionUserMapper;
import com.unionbiz.service.order.entity.OrderInfo;
import com.unionbiz.service.order.mapper.OrderInfoMapper;
import com.unionbiz.service.user.entity.User;
import com.unionbiz.service.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 分销管理服务层
 * <p>分销配置读取/更新、分销员列表、推广人列表、推广订单列表</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DistributionService extends ServiceImpl<DistributionConfigMapper, DistributionConfig> {

    private final DistributionConfigMapper distributionConfigMapper;
    private final DistributionUserMapper distributionUserMapper;
    private final UserMapper userMapper;
    private final OrderInfoMapper orderInfoMapper;

    /**
     * 获取分销配置列表
     *
     * @return 所有配置项（key-value形式）
     */
    public Map<String, String> getConfigMap() {
        List<DistributionConfig> configs = list();
        Map<String, String> configMap = new HashMap<>();
        for (DistributionConfig config : configs) {
            configMap.put(config.getConfigKey(), config.getConfigValue());
        }
        return configMap;
    }

    /**
     * 更新分销配置（批量）
     *
     * @param configMap 配置键值对
     */
    public void updateConfig(Map<String, String> configMap) {
        for (Map.Entry<String, String> entry : configMap.entrySet()) {
            DistributionConfig existing = getOne(
                    new LambdaQueryWrapper<DistributionConfig>()
                            .eq(DistributionConfig::getConfigKey, entry.getKey()));
            if (existing != null) {
                existing.setConfigValue(entry.getValue());
                distributionConfigMapper.updateById(existing);
            } else {
                DistributionConfig newConfig = new DistributionConfig();
                newConfig.setConfigKey(entry.getKey());
                newConfig.setConfigValue(entry.getValue());
                distributionConfigMapper.insert(newConfig);
            }
        }
        log.info("更新分销配置成功，keys: {}", configMap.keySet());
    }

    /**
     * 分销员列表（分页）
     *
     * @param pageParam 分页参数
     * @param userId    用户ID（可选）
     * @return 分销员列表
     */
    public Page<DistributionUser> getDistributionUserPage(PageParam pageParam, Long userId) {
        LambdaQueryWrapper<DistributionUser> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(DistributionUser::getUserId, userId);
        }
        wrapper.orderByDesc(DistributionUser::getTotalCommission);
        return distributionUserMapper.selectPage(
                new Page<>(pageParam.getPageNum(), pageParam.getPageSize()), wrapper);
    }

    /**
     * 推广人列表（通过用户的spreadUid查询被推广的用户）
     *
     * @param pageParam 分页参数
     * @param spreadUid 推广人用户ID
     * @return 被推广的用户列表
     */
    public Page<User> getSpreaderUserPage(PageParam pageParam, Long spreadUid) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getSpreadUid, spreadUid);
        wrapper.eq(User::getStatus, 1);
        wrapper.orderByDesc(User::getCreateTime);
        return userMapper.selectPage(
                new Page<>(pageParam.getPageNum(), pageParam.getPageSize()), wrapper);
    }

    /**
     * 推广订单列表（查询推广人下级用户的订单）
     *
     * @param pageParam 分页参数
     * @param spreadUid 推广人用户ID
     * @param status    订单状态（可选）
     * @return 推广订单列表
     */
    public Page<OrderInfo> getSpreaderOrderPage(PageParam pageParam, Long spreadUid, Integer status) {
        // 1. 查询推广人下级用户ID列表
        List<User> spreadUsers = userMapper.selectList(
                new LambdaQueryWrapper<User>()
                        .eq(User::getSpreadUid, spreadUid)
                        .select(User::getId));
        if (spreadUsers.isEmpty()) {
            return new Page<>(pageParam.getPageNum(), pageParam.getPageSize());
        }

        List<Long> userIds = spreadUsers.stream().map(User::getId).toList();

        // 2. 查询这些用户的订单
        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(OrderInfo::getUserId, userIds);
        if (status != null) {
            wrapper.eq(OrderInfo::getStatus, status);
        }
        wrapper.orderByDesc(OrderInfo::getCreateTime);
        return orderInfoMapper.selectPage(
                new Page<>(pageParam.getPageNum(), pageParam.getPageSize()), wrapper);
    }

    /**
     * 根据key获取分销配置值
     *
     * @param key 配置键
     * @return 配置值
     */
    public String getConfigValue(String key) {
        DistributionConfig config = getOne(
                new LambdaQueryWrapper<DistributionConfig>()
                        .eq(DistributionConfig::getConfigKey, key));
        return config != null ? config.getConfigValue() : null;
    }

    /**
     * 分销关系绑定（通过推广码绑定上下级关系）
     * <p>将用户绑定到推广人的下级，写入user.spread_uid</p>
     *
     * @param userId     被推广用户ID
     * @param spreadCode 推广码（推广人的用户ID）
     */
    @Transactional(rollbackFor = Exception.class)
    public void bindSpreader(Long userId, String spreadCode) {
        if (spreadCode == null || spreadCode.isBlank()) {
            throw new BusinessException("推广码不能为空");
        }

        Long spreadUid;
        try {
            spreadUid = Long.parseLong(spreadCode);
        } catch (NumberFormatException e) {
            throw new BusinessException("推广码格式不正确");
        }

        if (userId.equals(spreadUid)) {
            throw new BusinessException("不能将自己设为推广人");
        }

        // 校验推广人是否存在且有效
        User spreader = userMapper.selectById(spreadUid);
        if (spreader == null || spreader.getStatus() != 1) {
            throw new BusinessException("推广人不存在或已禁用");
        }

        // 校验用户是否存在
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 检查是否已经绑定
        if (user.getSpreadUid() != null && user.getSpreadUid() > 0) {
            throw new BusinessException("已绑定推广人，不可重复绑定");
        }

        // 检查不能形成循环（A推广B，B不能再推广A）
        if (spreader.getSpreadUid() != null && spreader.getSpreadUid().equals(userId)) {
            throw new BusinessException("推广关系不能形成循环");
        }

        // 绑定推广关系
        user.setSpreadUid(spreadUid);
        userMapper.updateById(user);

        // 更新推广人的推广用户数量
        updateSpreadCount(spreadUid);

        log.info("分销关系绑定成功，userId: {}, spreadUid: {}", userId, spreadUid);
    }

    /**
     * 更新分销员统计数据
     * <p>
     * 重新统计推广用户数量、推广订单数量、推广订单金额、总佣金
     * </p>
     *
     * @param userId 用户ID
     */
    public void updateDistributionStats(Long userId) {
        DistributionUser distUser = distributionUserMapper.selectOne(
                new LambdaQueryWrapper<DistributionUser>()
                        .eq(DistributionUser::getUserId, userId));
        if (distUser == null) {
            // 首次成为分销员，自动创建记录
            distUser = new DistributionUser();
            distUser.setUserId(userId);
            distUser.setSpreadCount(0);
            distUser.setOrderCount(0);
            distUser.setOrderAmount(java.math.BigDecimal.ZERO);
            distUser.setTotalCommission(java.math.BigDecimal.ZERO);
            distUser.setWithdrawAmount(java.math.BigDecimal.ZERO);
            distUser.setFrozenAmount(java.math.BigDecimal.ZERO);
            distributionUserMapper.insert(distUser);
        }

        // 更新推广用户数量
        updateSpreadCount(userId);

        // 更新推广订单统计
        Long spreadCount = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getSpreadUid, userId));
        distUser.setSpreadCount(spreadCount.intValue());

        // 查询下级用户ID列表
        java.util.List<User> spreadUsers = userMapper.selectList(
                new LambdaQueryWrapper<User>()
                        .eq(User::getSpreadUid, userId)
                        .select(User::getId));
        if (!spreadUsers.isEmpty()) {
            java.util.List<Long> userIds = spreadUsers.stream().map(User::getId).toList();

            // 查询推广订单数量和金额
            java.util.List<OrderInfo> orders = orderInfoMapper.selectList(
                    new LambdaQueryWrapper<OrderInfo>()
                            .in(OrderInfo::getUserId, userIds)
                            .ge(OrderInfo::getStatus, 3) // 已完成的订单
                            .eq(OrderInfo::getDelFlag, 0));
            distUser.setOrderCount(orders.size());
            distUser.setOrderAmount(orders.stream()
                    .map(OrderInfo::getPayPrice)
                    .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add));
        } else {
            distUser.setOrderCount(0);
            distUser.setOrderAmount(java.math.BigDecimal.ZERO);
        }

        distributionUserMapper.updateById(distUser);
        log.info("分销员统计数据更新完成，userId: {}", userId);
    }

    /**
     * 更新推广人推广用户数量
     *
     * @param spreadUid 推广人用户ID
     */
    private void updateSpreadCount(Long spreadUid) {
        DistributionUser distUser = distributionUserMapper.selectOne(
                new LambdaQueryWrapper<DistributionUser>()
                        .eq(DistributionUser::getUserId, spreadUid));
        if (distUser == null) {
            distUser = new DistributionUser();
            distUser.setUserId(spreadUid);
            distUser.setSpreadCount(0);
            distUser.setOrderCount(0);
            distUser.setOrderAmount(java.math.BigDecimal.ZERO);
            distUser.setTotalCommission(java.math.BigDecimal.ZERO);
            distUser.setWithdrawAmount(java.math.BigDecimal.ZERO);
            distUser.setFrozenAmount(java.math.BigDecimal.ZERO);
            distributionUserMapper.insert(distUser);
        }

        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<User>().eq(User::getSpreadUid, spreadUid));
        distUser.setSpreadCount(count.intValue());
        distributionUserMapper.updateById(distUser);
    }

    /**
     * 佣金冻结
     * <p>将分销员的可用佣金部分冻结（如提现申请时）</p>
     *
     * @param userId 用户ID
     * @param amount 冻结金额
     */
    @Transactional(rollbackFor = Exception.class)
    public void freezeCommission(Long userId, java.math.BigDecimal amount) {
        if (amount == null || amount.compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new BusinessException("冻结金额必须大于0");
        }

        DistributionUser distUser = distributionUserMapper.selectOne(
                new LambdaQueryWrapper<DistributionUser>()
                        .eq(DistributionUser::getUserId, userId));
        if (distUser == null) {
            throw new BusinessException("分销员不存在");
        }

        // 计算可用佣金 = 总佣金 - 已提现 - 已冻结
        java.math.BigDecimal available = distUser.getTotalCommission()
                .subtract(distUser.getWithdrawAmount() != null ? distUser.getWithdrawAmount() : java.math.BigDecimal.ZERO)
                .subtract(distUser.getFrozenAmount() != null ? distUser.getFrozenAmount() : java.math.BigDecimal.ZERO);
        if (available.compareTo(amount) < 0) {
            throw new BusinessException("可用佣金不足，当前可用: " + available + "元");
        }

        distUser.setFrozenAmount((distUser.getFrozenAmount() != null ? distUser.getFrozenAmount() : java.math.BigDecimal.ZERO).add(amount));
        distributionUserMapper.updateById(distUser);

        log.info("佣金冻结成功，userId: {}, amount: {}", userId, amount);
    }

    /**
     * 佣金解冻
     * <p>将冻结的佣金恢复为可用（如提现申请被拒绝时）</p>
     *
     * @param userId 用户ID
     * @param amount 解冻金额
     */
    @Transactional(rollbackFor = Exception.class)
    public void unfreezeCommission(Long userId, java.math.BigDecimal amount) {
        if (amount == null || amount.compareTo(java.math.BigDecimal.ZERO) <= 0) {
            return;
        }

        DistributionUser distUser = distributionUserMapper.selectOne(
                new LambdaQueryWrapper<DistributionUser>()
                        .eq(DistributionUser::getUserId, userId));
        if (distUser == null) {
            log.warn("佣金解冻失败，分销员不存在，userId: {}", userId);
            return;
        }

        java.math.BigDecimal frozen = distUser.getFrozenAmount() != null ? distUser.getFrozenAmount() : java.math.BigDecimal.ZERO;
        if (frozen.compareTo(amount) < 0) {
            distUser.setFrozenAmount(java.math.BigDecimal.ZERO);
        } else {
            distUser.setFrozenAmount(frozen.subtract(amount));
        }
        distributionUserMapper.updateById(distUser);

        log.info("佣金解冻成功，userId: {}, amount: {}", userId, amount);
    }

    /**
     * 更新分销员总佣金（佣金发放时调用）
     *
     * @param userId 用户ID
     * @param amount 佣金金额
     */
    @Transactional(rollbackFor = Exception.class)
    public void addCommission(Long userId, java.math.BigDecimal amount) {
        DistributionUser distUser = distributionUserMapper.selectOne(
                new LambdaQueryWrapper<DistributionUser>()
                        .eq(DistributionUser::getUserId, userId));
        if (distUser == null) {
            // 自动创建分销员记录
            distUser = new DistributionUser();
            distUser.setUserId(userId);
            distUser.setSpreadCount(0);
            distUser.setOrderCount(0);
            distUser.setOrderAmount(java.math.BigDecimal.ZERO);
            distUser.setTotalCommission(amount);
            distUser.setWithdrawAmount(java.math.BigDecimal.ZERO);
            distUser.setFrozenAmount(java.math.BigDecimal.ZERO);
            distributionUserMapper.insert(distUser);
        } else {
            distUser.setTotalCommission((distUser.getTotalCommission() != null
                    ? distUser.getTotalCommission() : java.math.BigDecimal.ZERO).add(amount));
            distributionUserMapper.updateById(distUser);
        }

        log.info("分销员佣金增加，userId: {}, amount: {}", userId, amount);
    }

    /**
     * 更新分销员已提现金额（提现审核通过时调用）
     *
     * @param userId 用户ID
     * @param amount 提现金额
     */
    @Transactional(rollbackFor = Exception.class)
    public void addWithdrawAmount(Long userId, java.math.BigDecimal amount) {
        DistributionUser distUser = distributionUserMapper.selectOne(
                new LambdaQueryWrapper<DistributionUser>()
                        .eq(DistributionUser::getUserId, userId));
        if (distUser == null) {
            log.warn("更新提现金额失败，分销员不存在，userId: {}", userId);
            return;
        }

        distUser.setWithdrawAmount((distUser.getWithdrawAmount() != null
                ? distUser.getWithdrawAmount() : java.math.BigDecimal.ZERO).add(amount));
        // 同时减少冻结金额
        java.math.BigDecimal frozen = distUser.getFrozenAmount() != null ? distUser.getFrozenAmount() : java.math.BigDecimal.ZERO;
        if (frozen.compareTo(amount) >= 0) {
            distUser.setFrozenAmount(frozen.subtract(amount));
        } else {
            distUser.setFrozenAmount(java.math.BigDecimal.ZERO);
        }

        distributionUserMapper.updateById(distUser);
        log.info("分销员提现金额更新，userId: {}, amount: {}", userId, amount);
    }
}
