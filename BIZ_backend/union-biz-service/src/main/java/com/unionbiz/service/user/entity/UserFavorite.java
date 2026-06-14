package com.unionbiz.service.user.entity;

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
 * 用户商品收藏实体类
 *
 * @author UnionBiz Team
 */
@Data
@TableName("user_favorite")
@Schema(description = "用户商品收藏")
public class UserFavorite implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "商品名称（冗余）")
    private String productName;

    @Schema(description = "商品图片（冗余）")
    private String productImage;

    @Schema(description = "商品价格（冗余）")
    private BigDecimal productPrice;

    @Schema(description = "收藏时间")
    private LocalDateTime createTime;
}