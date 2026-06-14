package com.unionbiz.admin.modules.finance.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.admin.modules.finance.service.FinanceService;
import com.unionbiz.admin.modules.finance.vo.WithdrawVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.common.enums.ResultCodeEnum;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.finance.entity.UserBalanceLog;
import com.unionbiz.service.finance.entity.WithdrawApply;
import com.unionbiz.service.finance.mapper.UserBalanceLogMapper;
import com.unionbiz.service.finance.mapper.WithdrawApplyMapper;
import com.unionbiz.service.user.entity.User;
import com.unionbiz.service.user.mapper.UserMapper;
import com.unionbiz.service.distribution.service.DistributionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 财务管理服务实现类
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FinanceServiceImpl implements FinanceService {

    private final WithdrawApplyMapper withdrawApplyMapper;
    private final UserBalanceLogMapper userBalanceLogMapper;
    private final UserMapper userMapper;
    private final DistributionService distributionService;

    private static final Map<Integer, String> STATUS_TEXT_MAP = Map.of(
            0, "待审核",
            1, "已通过",
            2, "已拒绝"
    );

    @Override
    public R<List<WithdrawVO>> listWithdraws(PageParam pageParam, Integer status) {
        LambdaQueryWrapper<WithdrawApply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(status != null, WithdrawApply::getStatus, status);
        wrapper.orderByDesc(WithdrawApply::getCreateTime);

        Page<WithdrawApply> page = new Page<>(pageParam.getPageNum(), pageParam.getPageSize());
        Page<WithdrawApply> result = withdrawApplyMapper.selectPage(page, wrapper);

        List<WithdrawVO> voList = result.getRecords().stream().map(this::convertToVO).collect(Collectors.toList());
        return R.ok(voList);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void auditWithdraw(Long id, Boolean agree, String remark) {
        WithdrawApply withdraw = withdrawApplyMapper.selectById(id);
        if (withdraw == null) {
            throw new BusinessException(ResultCodeEnum.DATA_NOT_EXIST, "提现申请不存在");
        }
        if (withdraw.getStatus() != 0) {
            throw new BusinessException(ResultCodeEnum.OPERATION_FAILED, "该申请已审核");
        }

        if (agree) {
            withdraw.setStatus(1);
            // 扣减用户余额
            User user = userMapper.selectById(withdraw.getUserId());
            if (user != null) {
                BigDecimal currentBalance = user.getBalance() != null ? user.getBalance() : BigDecimal.ZERO;
                if (currentBalance.compareTo(withdraw.getAmount()) < 0) {
                    throw new BusinessException(ResultCodeEnum.OPERATION_FAILED, "用户余额不足，无法提现");
                }
                BigDecimal newBalance = currentBalance.subtract(withdraw.getAmount());
                user.setBalance(newBalance);
                userMapper.updateById(user);

                // 记录余额日志
                UserBalanceLog balanceLog = new UserBalanceLog();
                balanceLog.setUserId(withdraw.getUserId());
                balanceLog.setAmount(withdraw.getAmount().negate());
                balanceLog.setBalance(newBalance);
                balanceLog.setType("withdraw");
                balanceLog.setRemark("提现审核通过，扣除余额 -" + withdraw.getAmount() + "元");
                balanceLog.setCreateTime(LocalDateTime.now());
                userBalanceLogMapper.insert(balanceLog);

                // 更新分销员已提现金额
                try {
                    distributionService.addWithdrawAmount(withdraw.getUserId(), withdraw.getAmount());
                } catch (Exception e) {
                    log.warn("更新分销员提现金额失败，userId: {}", withdraw.getUserId(), e);
                }
            }
            log.info("提现审核通过，申请ID: {}, 金额: {}", id, withdraw.getAmount());
        } else {
            withdraw.setStatus(2);
            // 退回冻结的佣金
            try {
                distributionService.unfreezeCommission(withdraw.getUserId(), withdraw.getAmount());
            } catch (Exception e) {
                log.warn("退回冻结佣金失败，userId: {}", withdraw.getUserId(), e);
            }
            log.info("提现审核拒绝，申请ID: {}, 原因: {}", id, remark);
        }
        withdraw.setAuditTime(LocalDateTime.now());
        withdraw.setAuditRemark(remark);
        withdrawApplyMapper.updateById(withdraw);
    }

    @Override
    public R<List<UserBalanceLog>> listRechargeLogs(PageParam pageParam, Long userId) {
        LambdaQueryWrapper<UserBalanceLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserBalanceLog::getType, "recharge");
        wrapper.eq(userId != null, UserBalanceLog::getUserId, userId);
        wrapper.orderByDesc(UserBalanceLog::getCreateTime);

        Page<UserBalanceLog> page = new Page<>(pageParam.getPageNum(), pageParam.getPageSize());
        Page<UserBalanceLog> result = userBalanceLogMapper.selectPage(page, wrapper);
        return R.ok(result.getRecords());
    }

    @Override
    public R<List<UserBalanceLog>> listBalanceLogs(PageParam pageParam, String type) {
        LambdaQueryWrapper<UserBalanceLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(type != null && !type.isEmpty(), UserBalanceLog::getType, type);
        wrapper.orderByDesc(UserBalanceLog::getCreateTime);

        Page<UserBalanceLog> page = new Page<>(pageParam.getPageNum(), pageParam.getPageSize());
        Page<UserBalanceLog> result = userBalanceLogMapper.selectPage(page, wrapper);
        return R.ok(result.getRecords());
    }

    @Override
    public R<List<UserBalanceLog>> listCommissionLogs(PageParam pageParam, Long userId) {
        LambdaQueryWrapper<UserBalanceLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserBalanceLog::getType, "commission");
        wrapper.eq(userId != null, UserBalanceLog::getUserId, userId);
        wrapper.orderByDesc(UserBalanceLog::getCreateTime);

        Page<UserBalanceLog> page = new Page<>(pageParam.getPageNum(), pageParam.getPageSize());
        Page<UserBalanceLog> result = userBalanceLogMapper.selectPage(page, wrapper);
        return R.ok(result.getRecords());
    }

    @Override
    public Map<String, Object> getFinanceOverview() {
        Map<String, Object> overview = new HashMap<>();

        // 待审核提现数量
        long pendingWithdrawCount = withdrawApplyMapper.selectCount(
                new LambdaQueryWrapper<WithdrawApply>().eq(WithdrawApply::getStatus, 0));
        overview.put("pendingWithdrawCount", pendingWithdrawCount);

        // 今日充值总额
        LocalDateTime todayStart = LocalDateTime.now().toLocalDate().atStartOfDay();
        List<UserBalanceLog> todayRecharges = userBalanceLogMapper.selectList(
                new LambdaQueryWrapper<UserBalanceLog>()
                        .eq(UserBalanceLog::getType, "recharge")
                        .ge(UserBalanceLog::getCreateTime, todayStart));
        BigDecimal todayRechargeTotal = todayRecharges.stream()
                .map(UserBalanceLog::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        overview.put("todayRechargeTotal", todayRechargeTotal);

        // 今日提现总额
        List<UserBalanceLog> todayWithdraws = userBalanceLogMapper.selectList(
                new LambdaQueryWrapper<UserBalanceLog>()
                        .eq(UserBalanceLog::getType, "withdraw")
                        .ge(UserBalanceLog::getCreateTime, todayStart));
        BigDecimal todayWithdrawTotal = todayWithdraws.stream()
                .map(UserBalanceLog::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        overview.put("todayWithdrawTotal", todayWithdrawTotal.abs());

        // 今日佣金总额
        List<UserBalanceLog> todayCommissions = userBalanceLogMapper.selectList(
                new LambdaQueryWrapper<UserBalanceLog>()
                        .eq(UserBalanceLog::getType, "commission")
                        .ge(UserBalanceLog::getCreateTime, todayStart));
        BigDecimal todayCommissionTotal = todayCommissions.stream()
                .map(UserBalanceLog::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        overview.put("todayCommissionTotal", todayCommissionTotal);

        log.info("获取财务概览统计完成");
        return overview;
    }

    /**
     * 转换为VO
     */
    private WithdrawVO convertToVO(WithdrawApply withdraw) {
        User user = userMapper.selectById(withdraw.getUserId());
        return WithdrawVO.builder()
                .id(withdraw.getId())
                .userId(withdraw.getUserId())
                .userNickname(user != null ? user.getNickname() : null)
                .userPhone(user != null ? user.getPhone() : null)
                .amount(withdraw.getAmount())
                .payType(withdraw.getPayType())
                .status(withdraw.getStatus())
                .statusText(STATUS_TEXT_MAP.getOrDefault(withdraw.getStatus(), "未知"))
                .auditTime(withdraw.getAuditTime())
                .auditRemark(withdraw.getAuditRemark())
                .createTime(withdraw.getCreateTime())
                .build();
    }
}