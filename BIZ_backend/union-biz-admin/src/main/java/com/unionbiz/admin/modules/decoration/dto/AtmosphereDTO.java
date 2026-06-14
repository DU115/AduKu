package com.unionbiz.admin.modules.decoration.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 活动氛围图DTO
 *
 * @author UnionBiz Team
 */
@Data
@Schema(description = "活动氛围图DTO")
public class AtmosphereDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "氛围图ID（编辑时必填）")
    private Long id;

    @NotBlank(message = "氛围图名称不能为空")
    @Size(max = 100, message = "氛围图名称长度不能超过100个字符")
    @Schema(description = "氛围图名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @NotBlank(message = "活动类型不能为空")
    @Schema(description = "活动类型：seckill-秒杀/bargain-砍价/combination-拼团/coupon-优惠券/general-通用",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String type;

    @NotBlank(message = "氛围图图片URL不能为空")
    @Schema(description = "氛围图图片URL", requiredMode = Schema.RequiredMode.REQUIRED)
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