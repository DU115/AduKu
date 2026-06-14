package com.unionbiz.admin.modules.decoration.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * 页面模板DTO
 *
 * @author UnionBiz Team
 */
@Data
@Schema(description = "页面模板DTO")
public class PageTemplateDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "模板名称不能为空")
    @Schema(description = "模板名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @NotBlank(message = "模板类型不能为空")
    @Schema(description = "类型：index/micropage", requiredMode = Schema.RequiredMode.REQUIRED)
    private String type;

    @Schema(description = "模板内容（JSON组件配置列表）")
    private List<Map<String, Object>> content;

    @Schema(description = "状态：0-草稿，1-已发布")
    private Integer status;
}