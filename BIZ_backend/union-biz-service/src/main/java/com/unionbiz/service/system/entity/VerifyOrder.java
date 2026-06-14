package com.unionbiz.service.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 核销订单记录实体类
 *
 * @author UnionBiz Team
 */
@Data
@TableName("verify_order")
@Schema(description = "核销订单记录")
public class VerifyOrder implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "主键ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单编号")
    private String orderNo;

    @Schema(description = "核销员ID")
    private Long verifierId;

    @Schema(description = "核销员姓名")
    private String verifierName;

    @Schema(description = "提货点ID")
    private Long pickupPointId;

    @Schema(description = "核销码")
    private String verifyCode;

    @Schema(description = "核销时间")
    private LocalDateTime verifyTime;

    @Schema(description = "状态：0-待核销，1-已核销")
    private Integer status;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}