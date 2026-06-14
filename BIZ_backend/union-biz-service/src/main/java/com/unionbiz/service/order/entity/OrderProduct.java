package com.unionbiz.service.order.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单商品关联实体类
 *
 * @author UnionBiz Team
 */
@Data
@TableName("order_product")
@Schema(description = "订单商品")
public class OrderProduct implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "商品图片")
    private String productImage;

    @Schema(description = "商品单价")
    private BigDecimal price;

    @Schema(description = "实付单价")
    private BigDecimal payPrice;

    @Schema(description = "购买数量")
    private Integer quantity;

    @Schema(description = "SKU ID")
    private Long skuId;

    @Schema(description = "规格信息")
    private String skuInfo;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}