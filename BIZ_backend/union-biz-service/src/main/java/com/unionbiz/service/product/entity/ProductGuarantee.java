package com.unionbiz.service.product.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商品保障服务实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("product_guarantee")
@Schema(description = "商品保障服务")
public class ProductGuarantee extends BaseEntity {

    @Schema(description = "保障服务名称")
    private String name;

    @Schema(description = "图标")
    private String icon;

    @Schema(description = "服务描述")
    private String description;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer status;
}