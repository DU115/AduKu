package com.unionbiz.admin.modules.decoration.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 素材DTO
 *
 * @author UnionBiz Team
 */
@Data
@Schema(description = "素材DTO")
public class MaterialDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "素材分类ID")
    private Long categoryId;

    @NotBlank(message = "素材名称不能为空")
    @Schema(description = "素材名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @NotBlank(message = "素材类型不能为空")
    @Schema(description = "类型：image/video", requiredMode = Schema.RequiredMode.REQUIRED)
    private String type;

    @NotBlank(message = "素材URL不能为空")
    @Schema(description = "素材URL", requiredMode = Schema.RequiredMode.REQUIRED)
    private String url;

    @Schema(description = "文件大小（字节）")
    private Long size;
}