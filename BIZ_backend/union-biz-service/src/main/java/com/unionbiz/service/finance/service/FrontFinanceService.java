package com.unionbiz.service.finance.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.distribution.entity.DistributionUser;
import com.unionbiz.service.distribution.mapper.DistributionUserMapper;
import com.unionbiz.service.finance.entity.UserBalanceLog;
import com.unionbiz.service.finance.entity.WithdrawApply;
import com.unionbiz.service.finance.mapper.UserBalanceLogMapper;
import com.unionbiz.service.finance.mapper.WithdrawApplyMapper;
import com.unionbiz.service.user.entity.User;
import com.unionbiz.service.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 前台财务服务层
 * <p>
 * 为H5用户端提供余额、佣金、提现等功能
 * </p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FrontFinanceService {

    private final UserMapper userMapper;
    private final UserBalanceLogMapper userBalanceLogMapper;
    private final WithdrawApplyMapper withdrawApplyMapper;
    private final DistributionUserMapper distributionUserMapper;

    /**
     * 查询用户余额变动记录
     *
     * @param userId    用户ID
     * @param pageParam 分页参数
     * @param type      变动类型（可选）
     * @return 余额变动记录
     */
    public Page<UserBalanceLog> getBalanceLogList(Long userId, PageParam pageParam, String type) {
        LambdaQueryWrapper<UserBalanceLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserBalanceLog::getUserId, userId);
        if (type != null && !type.isEmpty()) {
            wrapper.eq(UserBalanceLog::getType, type);
        }
        wrapper.orderByDesc(UserBalanceLog::getCreateTime);

        Page<UserBalanceLog> page = new Page<>(pageParam.getPageNum(), pageParam.getPageSize());
        return userBalanceLogMapper.selectPage(page, wrapper);
    }

    /**
     * 查询用户佣金记录
     *
     * @param userId    用户ID
     * @param pageParam 分页参数
     * @return 佣金记录
     */
    public Page<UserBalanceLog> getCommissionLogList(Long userId, PageParam pageParam) {
        LambdaQueryWrapper<UserBalanceLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserBalanceLog::getUserId, userId);
        wrapper.eq(UserBalanceLog::getType, "commission");
        wrapper.orderByDesc(UserBalanceLog::getCreateTime);

        Page<UserBalanceLog> page = new Page<>(pageParam.getPageNum(), pageParam.getPageSize());
        return userBalanceLogMapper.selectPage(page, wrapper);
    }

    /**
     * 获取用户分销信息（佣金概览）
     *
     * @param userId 用户ID
     * @return 分销信息
     */
    public DistributionUser getDistributionInfo(Long userId) {
        return distributionUserMapper.selectOne(
                new LambdaQueryWrapper<DistributionUser>()
                        .eq(DistributionUser::getUserId, userId));
    }

    /**
     * 用户申请提现
     *
     * @param userId      用户ID
     * @param amount      提现金额
     * @param payType     提现方式
     * @param accountInfo 收款账户信息
     */
    @Transactional(rollbackFor = Exception.class)
    public void applyWithdraw(Long userId, BigDecimal amount, String payType, Map<String, Object> accountInfo) {
        // 校验用户余额
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (user.getBalance() == null || user.getBalance().compareTo(amount) < 0) {
            throw new BusinessException("余额不足");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("提现金额必须大于0");
        }

        // 创建提现申请
        WithdrawApply withdraw = new WithdrawApply();
        withdraw.setUserId(userId);
        withdraw.setAmount(amount);
        withdraw.setPayType(payType);
        withdraw.setAccountInfo(accountInfo);
        withdraw.setStatus(0); // 待审核
        withdrawApplyMapper.insert(withdraw);

        log.info("用户提交提现申请，userId: {}, amount: {}, payType: {}", userId, amount, payType);
    }

    /**
     * 查询用户提现申请列表
     *
     * @param userId    用户ID
     * @param pageParam 分页参数
     * @return 提现申请列表
     */
    public Page<WithdrawApply> getWithdrawList(Long userId, PageParam pageParam) {
        LambdaQueryWrapper<WithdrawApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WithdrawApply::getUserId, userId);
        wrapper.orderByDesc(WithdrawApply::getCreateTime);

        Page<WithdrawApply> page = new Page<>(pageParam.getPageNum(), pageParam.getPageSize());
        return withdrawApplyMapper.selectPage(page, wrapper);
    }

    /**
     * 用户余额充值（模拟支付成功后调用）
     *
     * @param userId 用户ID
     * @param amount 充值金额
     * @return 充值后的余额
     */
    @Transactional(rollbackFor = Exception.class)
    public BigDecimal recharge(Long userId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("充值金额必须大于0");
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 增加用户余额
        BigDecimal newBalance = (user.getBalance() != null ? user.getBalance() : BigDecimal.ZERO).add(amount);
        user.setBalance(newBalance);
        userMapper.updateById(user);

        // 记录余额日志
        UserBalanceLog balanceLog = new UserBalanceLog();
        balanceLog.setUserId(userId);
        balanceLog.setAmount(amount);
        balanceLog.setBalance(newBalance);
        balanceLog.setType("recharge");
        balanceLog.setRemark("余额充值 +" + amount + "元");
        balanceLog.setCreateTime(LocalDateTime.now());
        userBalanceLogMapper.insert(balanceLog);

        log.info("用户余额充值成功，userId: {}, amount: {}, newBalance: {}", userId, amount, newBalance);
        return newBalance;
    }

    /**
     * 使用余额支付订单（扣减用户余额）
     *
     * @param userId 用户ID
     * @param amount 扣减金额
     * @param remark 备注
     */
    @Transactional(rollbackFor = Exception.class)
    public void deductBalance(Long userId, BigDecimal amount, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("扣减金额必须大于0");
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        BigDecimal currentBalance = user.getBalance() != null ? user.getBalance() : BigDecimal.ZERO;
        if (currentBalance.compareTo(amount) < 0) {
            throw new BusinessException("余额不足");
        }

        // 扣减余额
        BigDecimal newBalance = currentBalance.subtract(amount);
        user.setBalance(newBalance);
        userMapper.updateById(user);

        // 记录余额日志
        UserBalanceLog balanceLog = new UserBalanceLog();
        balanceLog.setUserId(userId);
        balanceLog.setAmount(amount.negate());
        balanceLog.setBalance(newBalance);
        balanceLog.setType("pay");
        balanceLog.setRemark(remark != null ? remark : "余额支付 -" + amount + "元");
        balanceLog.setCreateTime(LocalDateTime.now());
        userBalanceLogMapper.insert(balanceLog);

        log.info("余额扣减成功，userId: {}, amount: {}, newBalance: {}", userId, amount, newBalance);
    }

    /**
     * 退还余额（退款时调用）
     *
     * @param userId 用户ID
     * @param amount 退还金额
     * @param remark 备注
     */
    @Transactional(rollbackFor = Exception.class)
    public void refundBalance(Long userId, BigDecimal amount, String remark) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            log.warn("退款余额失败，用户不存在，userId: {}", userId);
            return;
        }

        // 增加余额
        BigDecimal newBalance = (user.getBalance() != null ? user.getBalance() : BigDecimal.ZERO).add(amount);
        user.setBalance(newBalance);
        userMapper.updateById(user);

        // 记录余额日志
        UserBalanceLog balanceLog = new UserBalanceLog();
        balanceLog.setUserId(userId);
        balanceLog.setAmount(amount);
        balanceLog.setBalance(newBalance);
        balanceLog.setType("refund");
        balanceLog.setRemark(remark != null ? remark : "订单退款 +" + amount + "元");
        balanceLog.setCreateTime(LocalDateTime.now());
        userBalanceLogMapper.insert(balanceLog);

        log.info("余额退还成功，userId: {}, amount: {}, newBalance: {}", userId, amount, newBalance);
    }
}
