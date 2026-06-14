package com.unionbiz.admin.modules.marketing.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券VO
 *
 * @author UnionBiz Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "优惠券VO")
public class CouponVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "优惠券ID")
    private Long id;

    @Schema(description = "优惠券名称")
    private String name;

    @Schema(description = "类型：1-满减，2-折扣，3-立减")
    private Integer type;

    @Schema(description = "类型描述")
    private String typeText;

    @Schema(description = "面值/折扣比例")
    private BigDecimal amount;

    @Schema(description = "使用门槛")
    private BigDecimal minAmount;

    @Schema(description = "发行数量")
    private Integer totalCount;

    @Schema(description = "已领取数量")
    private Integer receiveCount;

    @Schema(description = "已使用数量")
    private Integer useCount;

    @Schema(description = "有效期开始")
    private LocalDateTime startTime;

    @Schema(description = "有效期结束")
    private LocalDateTime endTime;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
