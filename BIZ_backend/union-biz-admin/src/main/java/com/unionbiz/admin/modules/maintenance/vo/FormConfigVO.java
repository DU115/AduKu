package com.unionbiz.admin.modules.maintenance.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 表单配置VO
 *
 * @author UnionBiz Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "表单配置VO")
public class FormConfigVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "表单配置ID")
    private Long id;

    @Schema(description = "表单名称")
    private String name;

    @Schema(description = "表单编码")
    private String code;

    @Schema(description = "表单字段配置（JSON格式）")
    private List<Map<String, Object>> fields;

    @Schema(description = "表单描述")
    private String description;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}