package com.unionbiz.admin.modules.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 商品分类DTO
 *
 * @author UnionBiz Team
 */
@Data
@Schema(description = "商品分类DTO")
public class CategoryDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Min(value = 0, message = "父分类ID不能为负数")
    @Schema(description = "父分类ID，0为顶级分类")
    private Long pid;

    @NotBlank(message = "分类名称不能为空")
    @Size(max = 100, message = "分类名称不能超过100个字符")
    @Schema(description = "分类名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Size(max = 500, message = "分类图标URL不能超过500个字符")
    @Schema(description = "分类图标URL")
    private String icon;

    @Schema(description = "分类层级：1-一级，2-二级，3-三级（不传时根据pid自动计算）")
    private Integer level;

    @Min(value = 0, message = "排序值不能为负数")
    @Schema(description = "排序值")
    private Integer sort;

    @Schema(description = "是否显示：0-隐藏，1-显示")
    private Integer isShow;
}
