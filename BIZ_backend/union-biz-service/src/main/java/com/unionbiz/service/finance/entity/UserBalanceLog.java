package com.unionbiz.service.finance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 资金变动日志实体类
 *
 * @author UnionBiz Team
 */
@Data
@TableName("user_balance_log")
@Schema(description = "资金变动日志")
public class UserBalanceLog implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "变动金额（正为收入，负为支出）")
    private BigDecimal amount;

    @Schema(description = "变动后余额")
    private BigDecimal balance;

    @Schema(description = "明细类型：recharge/pay/refund/withdraw/commission")
    private String type;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}