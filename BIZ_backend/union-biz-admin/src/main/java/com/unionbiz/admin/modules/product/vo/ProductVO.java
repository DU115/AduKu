package com.unionbiz.admin.modules.product.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品信息VO
 *
 * @author UnionBiz Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "商品信息VO")
public class ProductVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "商品ID")
    private Long id;

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "品牌ID")
    private Long brandId;

    @Schema(description = "品牌名称")
    private String brandName;

    @Schema(description = "商品名称")
    private String name;

    @Schema(description = "商品主图")
    private String image;

    @Schema(description = "商品图片集")
    private List<String> images;

    @Schema(description = "商品价格")
    private BigDecimal price;

    @Schema(description = "原价")
    private BigDecimal otPrice;

    @Schema(description = "库存")
    private Integer stock;

    @Schema(description = "线上销量")
    private Integer sales;

    @Schema(description = "虚拟销量")
    private Integer ficti;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "是否上架")
    private Integer isShow;

    @Schema(description = "商品详情")
    private String description;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "商品单位")
    private String unitName;
}
