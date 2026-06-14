package com.unionbiz.service.product.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 品牌实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("brand")
@Schema(description = "品牌")
public class Brand extends BaseEntity {

    @Schema(description = "品牌名称")
    private String name;

    @Schema(description = "品牌Logo")
    private String logo;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "是否显示：0-隐藏，1-显示")
    private Integer isShow;
}