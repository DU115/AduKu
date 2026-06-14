package com.unionbiz.service.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 用户等级实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_level")
@Schema(description = "用户等级")
public class UserLevel extends BaseEntity {

    @Schema(description = "等级名称")
    private String name;

    @Schema(description = "等级图标")
    private String icon;

    @Schema(description = "所需经验值")
    private Integer experience;

    @Schema(description = "折扣比例")
    private BigDecimal discount;

    @Schema(description = "是否启用：0-禁用，1-启用")
    private Integer isShow;

    @Schema(description = "排序")
    private Integer sort;
}