package com.unionbiz.admin.modules.content.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 文章DTO
 *
 * @author UnionBiz Team
 */
@Data
@Schema(description = "文章DTO")
public class ArticleDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "文章分类ID")
    private Long categoryId;

    @NotBlank(message = "文章标题不能为空")
    @Schema(description = "文章标题", requiredMode = Schema.RequiredMode.REQUIRED)
    private String title;

    @Schema(description = "文章封面图")
    private String image;

    @Schema(description = "文章内容（富文本）")
    private String content;

    @Schema(description = "文章简介")
    private String description;

    @Schema(description = "作者")
    private String author;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "是否显示：0-隐藏，1-显示")
    private Integer isShow;
}
