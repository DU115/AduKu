package com.unionbiz.service.decoration.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * 活动氛围图实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("activity_atmosphere")
@Schema(description = "活动氛围图")
public class ActivityAtmosphere extends BaseEntity {

    @Schema(description = "氛围图名称")
    private String name;

    @Schema(description = "活动类型：seckill-秒杀/bargain-砍价/combination-拼团/coupon-优惠券/general-通用")
    private String type;

    @Schema(description = "氛围图图片URL")
    private String image;

    @Schema(description = "跳转链接")
    private String link;

    @Schema(description = "排序（数值越大越靠前）")
    private Integer sort;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer status;

    @Schema(description = "生效开始时间")
    private LocalDateTime startTime;

    @Schema(description = "生效结束时间")
    private LocalDateTime endTime;

    @Schema(description = "备注说明")
    private String remark;
}