package com.unionbiz.service.marketing.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 积分变动日志实体类
 *
 * @author UnionBiz Team
 */
@Data
@TableName("integral_log")
@Schema(description = "积分变动日志")
public class IntegralLog implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "变动标题")
    private String title;

    @Schema(description = "变动积分（正为增加，负为扣减）")
    private Integer integral;

    @Schema(description = "变动后积分余额")
    private Integer balance;

    @Schema(description = "变动类型：order_pay/order_refund/sign_in/exchange")
    private String type;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}