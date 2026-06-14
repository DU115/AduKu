package com.unionbiz.admin.modules.user.vo;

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
 * 用户等级VO
 *
 * @author UnionBiz Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "用户等级VO")
public class UserLevelVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "等级ID")
    private Long id;

    @Schema(description = "等级名称")
    private String name;

    @Schema(description = "等级图标")
    private String icon;

    @Schema(description = "所需经验值")
    private Integer experience;

    @Schema(description = "折扣比例")
    private BigDecimal discount;

    @Schema(description = "是否启用")
    private Integer isShow;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "关联用户数")
    private Long userCount;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
