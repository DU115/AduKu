package com.unionbiz.admin.modules.system.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 核销员VO
 *
 * @author UnionBiz Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "核销员VO")
public class VerifierVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "核销员ID")
    private Long id;

    @Schema(description = "核销员姓名")
    private String name;

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "所属提货点ID")
    private Long pickupPointId;

    @Schema(description = "所属提货点名称")
    private String pickupPointName;

    @Schema(description = "关联管理员ID")
    private Long adminId;

    @Schema(description = "核销次数")
    private Integer verifyCount;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer status;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}