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
 * 组合数据VO
 *
 * @author UnionBiz Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "组合数据VO")
public class ConfigGroupVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "组合数据ID")
    private Long id;

    @Schema(description = "所属配置分类ID")
    private Long categoryId;

    @Schema(description = "所属配置分类名称")
    private String categoryName;

    @Schema(description = "组合数据名称")
    private String name;

    @Schema(description = "组合数据编码")
    private String code;

    @Schema(description = "组合数据内容（JSON格式）")
    private List<Map<String, Object>> content;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}