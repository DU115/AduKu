package com.unionbiz.service.decoration.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;
import java.util.Map;

/**
 * 页面模板实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "page_template", autoResultMap = true)
@Schema(description = "页面模板")
public class PageTemplate extends BaseEntity {

    @Schema(description = "模板名称")
    private String name;

    @Schema(description = "类型：index/micropage")
    private String type;

    @Schema(description = "模板内容（JSON）")
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Map<String, Object>> content;

    @Schema(description = "状态：0-草稿，1-已发布")
    private Integer status;
}