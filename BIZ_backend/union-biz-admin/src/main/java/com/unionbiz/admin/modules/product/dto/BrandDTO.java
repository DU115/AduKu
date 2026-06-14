package com.unionbiz.admin.modules.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 品牌信息DTO
 *
 * @author UnionBiz Team
 */
@Data
@Schema(description = "品牌信息DTO")
public class BrandDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "品牌名称不能为空")
    @Size(max = 100, message = "品牌名称不能超过100个字符")
    @Schema(description = "品牌名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Size(max = 500, message = "品牌Logo URL不能超过500个字符")
    @Schema(description = "品牌Logo")
    private String logo;

    @Min(value = 0, message = "排序值不能为负数")
    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "是否显示")
    private Integer isShow;

    @Schema(description = "关联分类ID列表")
    private List<Long> categoryIds;
}
