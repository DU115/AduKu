package com.unionbiz.admin.modules.maintenance.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * 组合数据DTO
 *
 * @author UnionBiz Team
 */
@Data
@Schema(description = "组合数据DTO")
public class ConfigGroupDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "所属配置分类ID")
    private Long categoryId;

    @NotBlank(message = "组合数据名称不能为空")
    @Schema(description = "组合数据名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "组合数据编码")
    private String code;

    @Schema(description = "组合数据内容（JSON格式）")
    private List<Map<String, Object>> content;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer status;
}