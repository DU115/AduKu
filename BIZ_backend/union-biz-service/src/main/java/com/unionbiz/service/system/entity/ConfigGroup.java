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
 * 组合数据实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "config_group", autoResultMap = true)
@Schema(description = "组合数据")
public class ConfigGroup extends BaseEntity {

    @Schema(description = "所属配置分类ID")
    private Long categoryId;

    @Schema(description = "组合数据名称")
    private String name;

    @Schema(description = "组合数据编码")
    private String code;

    @Schema(description = "组合数据内容（JSON格式）")
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Map<String, Object>> content;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer status;
}