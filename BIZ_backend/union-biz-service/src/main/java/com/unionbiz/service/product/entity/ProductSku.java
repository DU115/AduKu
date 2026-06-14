package com.unionbiz.service.product.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 商品SKU实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("product_sku")
@Schema(description = "商品SKU")
public class ProductSku extends BaseEntity {

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "规格名称")
    private String skuName;

    @Schema(description = "规格图片")
    private String image;

    @Schema(description = "SKU价格")
    private BigDecimal price;

    @Schema(description = "SKU库存")
    private Integer stock;

    @Schema(description = "SKU销量")
    private Integer sales;

    @Schema(description = "条码")
    private String barCode;
}