package com.unionbiz.admin.modules.finance.service;

import com.unionbiz.admin.modules.finance.vo.WithdrawVO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.service.finance.entity.UserBalanceLog;
import com.unionbiz.service.finance.entity.WithdrawApply;

import java.util.List;
import java.util.Map;

/**
 * 财务管理服务接口
 *
 * @author UnionBiz Team
 */
public interface FinanceService {

    /**
     * 分页查询提现申请列表
     *
     * @param pageParam 分页参数
     * @param status    状态（可选）
     * @return 提现申请列表
     */
    R<List<WithdrawVO>> listWithdraws(PageParam pageParam, Integer status);

    /**
     * 审核提现申请
     *
     * @param id     申请ID
     * @param agree  是否同意
     * @param remark 审核备注
     */
    void auditWithdraw(Long id, Boolean agree, String remark);

    /**
     * 查询充值记录列表
     *
     * @param pageParam 分页参数
     * @param userId    用户ID（可选）
     * @return 充值记录列表
     */
    R<List<UserBalanceLog>> listRechargeLogs(PageParam pageParam, Long userId);

    /**
     * 查询资金监控（所有类型资金变动）
     *
     * @param pageParam 分页参数
     * @param type      变动类型（可选）
     * @return 资金变动列表
     */
    R<List<UserBalanceLog>> listBalanceLogs(PageParam pageParam, String type);

    /**
     * 查询佣金记录
     *
     * @param pageParam 分页参数
     * @param userId    用户ID（可选）
     * @return 佣金变动列表
     */
    R<List<UserBalanceLog>> listCommissionLogs(PageParam pageParam, Long userId);

    /**
     * 获取财务概览统计
     *
     * @return 财务统计数据
     */
    Map<String, Object> getFinanceOverview();
}
