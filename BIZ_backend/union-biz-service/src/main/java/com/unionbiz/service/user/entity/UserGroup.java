package com.unionbiz.service.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户分组实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_group")
@Schema(description = "用户分组")
public class UserGroup extends BaseEntity {

    @Schema(description = "分组名称")
    private String name;

    @Schema(description = "分组描述")
    private String description;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "是否启用：0-禁用，1-启用")
    private Integer isShow;
}
