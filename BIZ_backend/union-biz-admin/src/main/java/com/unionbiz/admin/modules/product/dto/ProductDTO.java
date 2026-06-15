package com.unionbiz.admin.modules.product.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 商品信息DTO
 *
 * @author UnionBiz Team
 */
@Data
@Schema(description = "商品信息DTO")
public class ProductDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull(message = "分类ID不能为空")
    @Schema(description = "分类ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long categoryId;

    @Schema(description = "品牌ID")
    private Long brandId;

    @NotBlank(message = "商品名称不能为空")
    @Size(max = 200, message = "商品名称不能超过200个字符")
    @Schema(description = "商品名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Size(max = 500, message = "商品主图URL不能超过500个字符")
    @Schema(description = "商品主图")
    private String image;

    @Schema(description = "商品图片集")
    private List<String> images;

    @NotNull(message = "商品价格不能为空")
    @DecimalMin(value = "0.01", message = "商品价格必须大于0")
    @Schema(description = "商品价格", requiredMode = Schema.RequiredMode.REQUIRED)
    private BigDecimal price;

    @DecimalMin(value = "0.00", message = "原价不能为负数")
    @Schema(description = "原价")
    private BigDecimal otPrice;

    @NotNull(message = "库存不能为空")
    @Min(value = 0, message = "库存不能为负数")
    @Schema(description = "库存", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer stock;

    @Min(value = 0, message = "虚拟销量不能为负数")
    @Schema(description = "虚拟销量")
    private Integer ficti;

    @Min(value = 0, message = "排序值不能为负数")
    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "是否上架：0-下架，1-上架")
    private Integer isShow;

    @Size(max = 65535, message = "商品详情内容过长")
    @Schema(description = "商品详情（富文本）")
    private String description;

    @Size(max = 100, message = "商品标签不能超过100个字符")
    @Schema(description = "商品标签")
    private String tag;

    @Schema(description = "保障服务ID")
    private Long guaranteeId;

    @Size(max = 500, message = "采集来源URL不能超过500个字符")
    @Schema(description = "采集来源URL")
    private String collectUrl;

    @Size(max = 20, message = "商品单位不能超过20个字符")
    @Schema(description = "商品单位（如：件、箱、盒）")
    private String unitName;
}
