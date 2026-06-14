package com.unionbiz.service.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户标签实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_tag")
@Schema(description = "用户标签")
public class UserTag extends BaseEntity {

    @Schema(description = "标签名称")
    private String name;
}