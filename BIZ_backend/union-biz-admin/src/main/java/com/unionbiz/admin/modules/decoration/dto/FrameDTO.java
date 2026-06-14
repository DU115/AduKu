package com.unionbiz.admin.modules.decoration.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 活动边框DTO
 *
 * @author UnionBiz Team
 */
@Data
@Schema(description = "活动边框DTO")
public class FrameDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "边框ID（编辑时必填）")
    private Long id;

    @NotBlank(message = "边框名称不能为空")
    @Size(max = 100, message = "边框名称长度不能超过100个字符")
    @Schema(description = "边框名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @NotBlank(message = "活动类型不能为空")
    @Schema(description = "活动类型：seckill-秒杀/bargain-砍价/combination-拼团/coupon-优惠券/general-通用",
            requiredMode = Schema.RequiredMode.REQUIRED)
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
}