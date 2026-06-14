package com.unionbiz.admin.modules.decoration.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 活动边框VO
 *
 * @author UnionBiz Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "活动边框VO")
public class FrameVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "边框ID")
    private Long id;

    @Schema(description = "边框名称")
    private String name;

    @Schema(description = "活动类型：seckill-秒杀/bargain-砍价/combination-拼团/coupon-优惠券/general-通用")
    private String type;

    @Schema(description = "边框图片URL（图片边框模式）")
    private String frameImage;

    @Schema(description = "边框颜色（颜色边框模式，如#FF0000）")
    private String borderColor;

    @Schema(description = "背景颜色")
    private String bgColor;

    @Schema(description = "文字颜色")
    private String textColor;

    @Schema(description = "圆角大小（px）")
    private Integer borderRadius;

    @Schema(description = "边框宽度（px）")
    private Integer borderWidth;

    @Schema(description = "边框样式类型：1-颜色边框，2-图片边框")
    private Integer styleType;

    @Schema(description = "排序（数值越大越靠前）")
    private Integer sort;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer status;

    @Schema(description = "备注说明")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}