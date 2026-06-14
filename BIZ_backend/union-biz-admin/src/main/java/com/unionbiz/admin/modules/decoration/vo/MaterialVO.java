package com.unionbiz.admin.modules.decoration.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 素材VO
 *
 * @author UnionBiz Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "素材VO")
public class MaterialVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "素材ID")
    private Long id;

    @Schema(description = "素材分类ID")
    private Long categoryId;

    @Schema(description = "素材分类名称")
    private String categoryName;

    @Schema(description = "素材名称")
    private String name;

    @Schema(description = "类型：image/video")
    private String type;

    @Schema(description = "素材URL")
    private String url;

    @Schema(description = "文件大小（字节）")
    private Long size;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}