package com.unionbiz.service.product.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商品实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "product", autoResultMap = true)
@Schema(description = "商品")
public class Product extends BaseEntity {

    @Schema(description = "商家ID")
    private Long merId;

    @Schema(description = "分类ID")
    private Long categoryId;

    @Schema(description = "品牌ID")
    private Long brandId;

    @Schema(description = "商品名称")
    private String name;

    @Schema(description = "商品主图")
    private String image;

    @Schema(description = "商品图片集")
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> images;

    @Schema(description = "商品价格")
    private BigDecimal price;

    @Schema(description = "原价")
    private BigDecimal otPrice;

    @Schema(description = "库存")
    private Integer stock;

    @Schema(description = "线上销量")
    private Integer sales;

    @Schema(description = "虚拟销量（线下已售）")
    private Integer ficti;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "是否上架：0-下架，1-上架")
    private Integer isShow;

    @Schema(description = "商品详情（富文本）")
    private String description;

    @Schema(description = "商品标签（逗号分隔，如：新品,爆品,包邮）")
    private String tag;

    @Schema(description = "保障服务ID")
    private Long guaranteeId;

    @Schema(description = "采集来源URL")
    private String collectUrl;

    @Schema(description = "商品单位（如：件、箱、盒）")
    private String unitName;
}
