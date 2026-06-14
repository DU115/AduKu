package com.unionbiz.service.marketing.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 砍价记录实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("bargain_record")
@Schema(description = "砍价记录")
public class BargainRecord extends BaseEntity {

    @Schema(description = "活动ID")
    private Long activityId;

    @Schema(description = "发起用户ID")
    private Long userId;

    @Schema(description = "当前价格")
    private BigDecimal currentPrice;

    @Schema(description = "总砍价次数")
    private Integer totalCount;

    @Schema(description = "剩余砍价次数")
    private Integer remainCount;

    @Schema(description = "状态：0-进行中，1-已成功，2-已结束")
    private Integer status;
}