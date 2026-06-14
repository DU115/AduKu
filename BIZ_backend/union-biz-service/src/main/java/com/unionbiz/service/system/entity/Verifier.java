package com.unionbiz.service.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 核销员实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("verifier")
@Schema(description = "核销员")
public class Verifier extends BaseEntity {

    @Schema(description = "核销员姓名")
    private String name;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "所属提货点ID")
    private Long pickupPointId;

    @Schema(description = "关联管理员ID")
    private Long adminId;

    @Schema(description = "核销次数")
    private Integer verifyCount;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer status;
}