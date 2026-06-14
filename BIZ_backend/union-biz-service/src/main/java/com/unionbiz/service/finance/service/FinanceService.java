package com.unionbiz.service.finance.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.finance.entity.WithdrawApply;
import com.unionbiz.service.finance.mapper.WithdrawApplyMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 财务管理服务层
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
public class FinanceService extends ServiceImpl<WithdrawApplyMapper, WithdrawApply> {

    /**
     * 分页查询提现申请列表
     *
     * @param pageParam 分页参数
     * @param status    状态（可选）
     * @param userId    用户ID（可选）
     * @return 分页结果
     */
    public Page<WithdrawApply> getWithdrawPage(PageParam pageParam, Integer status, Long userId) {
        LambdaQueryWrapper<WithdrawApply> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(WithdrawApply::getStatus, status);
        }
        if (userId != null) {
            wrapper.eq(WithdrawApply::getUserId, userId);
        }
        wrapper.orderByDesc(WithdrawApply::getCreateTime);
        return page(new Page<>(pageParam.getPageNum(), pageParam.getPageSize()), wrapper);
    }

    /**
     * 提现审核
     *
     * @param withdrawId 提现申请ID
     * @param agree      是否同意
     * @param remark     审核备注
     */
    public void auditWithdraw(Long withdrawId, boolean agree, String remark) {
        WithdrawApply withdraw = getById(withdrawId);
        if (withdraw == null) {
            throw new BusinessException("提现申请不存在");
        }
        if (withdraw.getStatus() != 0) {
            throw new BusinessException("该申请已审核");
        }
        WithdrawApply update = new WithdrawApply();
        update.setId(withdrawId);
        update.setStatus(agree ? 1 : 2);
        update.setAuditTime(LocalDateTime.now());
        update.setAuditRemark(remark);
        updateById(update);
        log.info("提现审核{}，withdrawId: {}, agree: {}", agree ? "通过" : "拒绝", withdrawId, agree);

        // TODO: 审核通过后，从用户余额扣除提现金额
    }
}