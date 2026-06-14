package com.unionbiz.admin.modules.finance.controller;

import com.unionbiz.admin.modules.finance.service.FinanceService;
import com.unionbiz.admin.modules.finance.vo.WithdrawVO;
import com.unionbiz.admin.security.RequiresPermission;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.service.finance.entity.UserBalanceLog;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 财务管理控制器
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/finance")
@RequiredArgsConstructor
@Tag(name = "财务管理", description = "财务管理接口")
public class FinanceController {

    private final FinanceService financeService;

    @GetMapping("/withdraw/list")
    @RequiresPermission(value = "finance:withdraw:list", description = "提现申请列表查询")
    @Operation(summary = "提现申请列表", description = "分页查询提现申请列表")
    public R<List<WithdrawVO>> listWithdraws(PageParam pageParam,
                                              @RequestParam(required = false) Integer status) {
        return financeService.listWithdraws(pageParam, status);
    }

    @PostMapping("/withdraw/{id}/audit")
    @RequiresPermission(value = "finance:withdraw:audit", description = "提现审核")
    @Operation(summary = "提现审核", description = "审核提现申请")
    public R<Void> auditWithdraw(@PathVariable Long id,
                                  @RequestParam Boolean agree,
                                  @RequestParam(required = false) String remark) {
        financeService.auditWithdraw(id, agree, remark);
        return R.ok();
    }

    @GetMapping("/recharge/list")
    @RequiresPermission(value = "finance:recharge:list", description = "充值记录查询")
    @Operation(summary = "充值记录列表", description = "分页查询充值记录")
    public R<List<UserBalanceLog>> listRechargeLogs(PageParam pageParam,
                                                     @RequestParam(required = false) Long userId) {
        return financeService.listRechargeLogs(pageParam, userId);
    }

    @GetMapping("/balance/list")
    @RequiresPermission(value = "finance:balance:list", description = "资金监控查询")
    @Operation(summary = "资金监控列表", description = "分页查询所有类型资金变动记录")
    public R<List<UserBalanceLog>> listBalanceLogs(PageParam pageParam,
                                                    @RequestParam(required = false) String type) {
        return financeService.listBalanceLogs(pageParam, type);
    }

    @GetMapping("/commission/list")
    @RequiresPermission(value = "finance:commission:list", description = "佣金记录查询")
    @Operation(summary = "佣金记录列表", description = "分页查询佣金记录")
    public R<List<UserBalanceLog>> listCommissionLogs(PageParam pageParam,
                                                       @RequestParam(required = false) Long userId) {
        return financeService.listCommissionLogs(pageParam, userId);
    }

    @GetMapping("/overview")
    @RequiresPermission(value = "finance:overview:view", description = "财务概览")
    @Operation(summary = "财务概览统计", description = "获取今日充值/提现/佣金统计和待审核提现数量")
    public R<Map<String, Object>> overview() {
        return R.ok(financeService.getFinanceOverview());
    }
}