package com.unionbiz.admin.modules.maintenance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 物流公司VO
 *
 * @author UnionBiz Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "物流公司VO")
public class ExpressCompanyVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "物流公司ID")
    private Long id;

    @Schema(description = "物流公司名称")
    private String name;

    @Schema(description = "物流公司编码")
    private String code;

    @Schema(description = "物流公司logo")
    private String logo;

    @Schema(description = "物流查询URL")
    private String url;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}