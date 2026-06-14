package com.unionbiz.admin.modules.marketing.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 秒杀活动VO
 *
 * @author UnionBiz Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "秒杀活动VO")
public class SeckillActivityVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "活动ID")
    private Long id;

    @Schema(description = "活动名称")
    private String name;

    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @Schema(description = "结束时间")
    private LocalDateTime endTime;

    @Schema(description = "轮播图")
    private String banner;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "商品数量")
    private Integer productCount;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
