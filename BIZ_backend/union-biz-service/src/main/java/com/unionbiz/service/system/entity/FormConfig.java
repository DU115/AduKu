package com.unionbiz.service.system.entity;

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
 * 表单配置实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "form_config", autoResultMap = true)
@Schema(description = "表单配置")
public class FormConfig extends BaseEntity {

    @Schema(description = "表单名称")
    private String name;

    @Schema(description = "表单编码")
    private String code;

    @Schema(description = "表单字段配置（JSON格式）")
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Map<String, Object>> fields;

    @Schema(description = "表单描述")
    private String description;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer status;
}