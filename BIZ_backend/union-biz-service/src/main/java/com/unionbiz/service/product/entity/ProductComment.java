package com.unionbiz.service.product.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 商品评论实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "product_comment", autoResultMap = true)
@Schema(description = "商品评论")
public class ProductComment extends BaseEntity {

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "关联订单ID")
    private Long orderId;

    @Schema(description = "商家回复内容")
    private String replyContent;

    @Schema(description = "评分（1-5）")
    private Integer star;

    @Schema(description = "评论内容")
    private String content;

    @Schema(description = "评论图片")
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> pictures;

    @Schema(description = "是否显示：0-隐藏，1-显示")
    private Integer isShow;
}