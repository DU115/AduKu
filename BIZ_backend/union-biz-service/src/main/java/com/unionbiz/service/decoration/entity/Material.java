package com.unionbiz.service.decoration.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 素材实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("material")
@Schema(description = "素材")
public class Material extends BaseEntity {

    @Schema(description = "素材分类ID")
    private Long categoryId;

    @Schema(description = "素材名称")
    private String name;

    @Schema(description = "类型：image/video")
    private String type;

    @Schema(description = "素材URL")
    private String url;

    @Schema(description = "文件大小（字节）")
    private Long size;
}