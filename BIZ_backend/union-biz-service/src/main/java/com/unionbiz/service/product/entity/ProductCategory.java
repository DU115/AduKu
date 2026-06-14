package com.unionbiz.service.product.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 商品分类实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("product_category")
@Schema(description = "商品分类")
public class ProductCategory extends BaseEntity {

    @Schema(description = "父分类ID，0为顶级分类")
    private Long pid;

    @Schema(description = "分类名称")
    private String name;

    @Schema(description = "分类图标URL")
    private String icon;

    @Schema(description = "分类层级：1-一级，2-二级，3-三级")
    private Integer level;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "是否显示：0-隐藏，1-显示")
    private Integer isShow;

    @Schema(description = "子分类列表")
    @TableField(exist = false)
    private List<ProductCategory> children;
}