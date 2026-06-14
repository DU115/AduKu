package com.unionbiz.admin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.service.distribution.entity.DistributionUser;
import com.unionbiz.service.finance.entity.UserBalanceLog;
import com.unionbiz.service.finance.entity.WithdrawApply;
import com.unionbiz.service.finance.service.FrontFinanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 前台财务接口控制器
 * <p>为H5用户端提供余额、佣金、提现等接口</p>
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/front/finance")
@RequiredArgsConstructor
@Tag(name = "前台财务", description = "用户端余额、佣金、提现")
public class FrontFinanceController {

    private final FrontFinanceService frontFinanceService;

    /**
     * 提现申请请求体
     */
    @Data
    public static class WithdrawRequest {
        private BigDecimal amount;
        private String payType;
        private Map<String, Object> accountInfo;
    }

    /**
     * 充值请求体
     */
    @Data
    public static class RechargeRequest {
        private BigDecimal amount;
    }

    @PostMapping("/recharge")
    @Operation(summary = "余额充值", description = "用户余额充值（模拟支付成功后调用）")
    public R<Map<String, Object>> recharge(@RequestAttribute("userId") Long userId,
                                            @RequestBody RechargeRequest request) {
        BigDecimal newBalance = frontFinanceService.recharge(userId, request.getAmount());
        return R.ok(Map.of("balance", newBalance));
    }

    @GetMapping("/balance/log")
    @Operation(summary = "余额变动记录", description = "查询当前用户的余额变动记录")
    public R<Page<UserBalanceLog>> balanceLog(PageParam pageParam,
                                               @RequestAttribute("userId") Long userId,
                                               @RequestParam(required = false) String type) {
        Page<UserBalanceLog> page = frontFinanceService.getBalanceLogList(userId, pageParam, type);
        return R.ok(page);
    }

    @GetMapping("/commission/log")
    @Operation(summary = "佣金记录", description = "查询当前用户的佣金记录")
    public R<Page<UserBalanceLog>> commissionLog(PageParam pageParam,
                                                  @RequestAttribute("userId") Long userId) {
        Page<UserBalanceLog> page = frontFinanceService.getCommissionLogList(userId, pageParam);
        return R.ok(page);
    }

    @GetMapping("/commission/info")
    @Operation(summary = "佣金概览", description = "获取当前用户的分销佣金概览信息")
    public R<DistributionUser> commissionInfo(@RequestAttribute("userId") Long userId) {
        DistributionUser info = frontFinanceService.getDistributionInfo(userId);
        return R.ok(info);
    }

    @PostMapping("/withdraw/apply")
    @Operation(summary = "申请提现", description = "用户提交提现申请")
    public R<Void> applyWithdraw(@RequestAttribute("userId") Long userId,
                                  @RequestBody WithdrawRequest request) {
        frontFinanceService.applyWithdraw(userId, request.getAmount(),
                request.getPayType(), request.getAccountInfo());
        return R.ok();
    }

    @GetMapping("/withdraw/list")
    @Operation(summary = "我的提现记录", description = "查询当前用户的提现申请记录")
    public R<Page<WithdrawApply>> withdrawList(PageParam pageParam,
                                               @RequestAttribute("userId") Long userId) {
        Page<WithdrawApply> page = frontFinanceService.getWithdrawList(userId, pageParam);
        return R.ok(page);
    }
}