package com.unionbiz.service.content.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 文章实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("article")
@Schema(description = "文章")
public class Article extends BaseEntity {

    @Schema(description = "文章分类ID")
    private Long categoryId;

    @Schema(description = "文章标题")
    private String title;

    @Schema(description = "文章封面图")
    private String image;

    @Schema(description = "文章内容（富文本）")
    private String content;

    @Schema(description = "文章简介")
    private String description;

    @Schema(description = "作者")
    private String author;

    @Schema(description = "浏览量")
    private Integer readCount;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "是否显示：0-隐藏，1-显示")
    private Integer isShow;
}