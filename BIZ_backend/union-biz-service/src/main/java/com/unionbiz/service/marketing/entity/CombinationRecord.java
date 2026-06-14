package com.unionbiz.service.marketing.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 拼团记录实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("combination_record")
@Schema(description = "拼团记录")
public class CombinationRecord extends BaseEntity {

    @Schema(description = "活动ID")
    private Long activityId;

    @Schema(description = "团长ID")
    private Long leaderId;

    @Schema(description = "当前参团人数")
    private Integer currentCount;

    @Schema(description = "所需成团人数")
    private Integer requiredCount;

    @Schema(description = "状态：0-拼团中，1-已成团，2-已失败")
    private Integer status;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;
}