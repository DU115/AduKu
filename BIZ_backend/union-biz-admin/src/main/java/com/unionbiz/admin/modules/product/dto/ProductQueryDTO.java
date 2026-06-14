package com.unionbiz.admin.modules.product.dto;

import com.unionbiz.common.dto.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 商品查询条件DTO
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "商品查询条件")
public class ProductQueryDTO extends PageParam {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "商品名称（模糊查询）")
    private String name;

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "品牌ID")
    private Long brandId;

    @Schema(description = "上架状态：0-下架，1-上架")
    private Integer isShow;
}
