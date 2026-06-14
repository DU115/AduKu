package com.unionbiz.service.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 商品销量排行统计实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("product_sales_rank")
@Schema(description = "商品销量排行统计")
public class ProductSalesRank extends BaseEntity {

    @Schema(description = "统计日期")
    private LocalDate statDate;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "商品主图")
    private String productImage;

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "当日销量")
    private Integer salesCount;

    @Schema(description = "当日销售额")
    private BigDecimal salesAmount;

    @Schema(description = "累计总销量")
    private Integer totalSalesCount;

    @Schema(description = "当日排名")
    private Integer rankNo;

    @Schema(description = "排名变化（正数上升，负数下降，0不变）")
    private Integer rankChange;
}