package com.unionbiz.service.finance.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 提现申请实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "withdraw_apply", autoResultMap = true)
@Schema(description = "提现申请")
public class WithdrawApply extends BaseEntity {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "提现金额")
    private BigDecimal amount;

    @Schema(description = "提现方式：wechat/alipay/bank")
    private String payType;

    @Schema(description = "收款账户信息（JSON）")
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> accountInfo;

    @Schema(description = "状态：0-待审核，1-已通过，2-已拒绝")
    private Integer status;

    @Schema(description = "审核时间")
    private LocalDateTime auditTime;

    @Schema(description = "审核备注")
    private String auditRemark;
}