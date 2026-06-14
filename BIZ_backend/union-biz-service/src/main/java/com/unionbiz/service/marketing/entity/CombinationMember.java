package com.unionbiz.service.marketing.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 拼团成员记录实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("combination_member")
@Schema(description = "拼团成员记录")
public class CombinationMember extends BaseEntity {

    @Schema(description = "拼团记录ID")
    private Long recordId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "是否团长：0-否，1-是")
    private Integer isLeader;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "状态：0-正常，1-已退款")
    private Integer status;
}