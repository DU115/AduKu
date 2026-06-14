package com.unionbiz.admin.modules.user.dto;

import com.unionbiz.common.dto.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 用户查询条件DTO
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "用户查询条件")
public class UserQueryDTO extends PageParam {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "手机号（模糊查询）")
    private String phone;

    @Schema(description = "昵称（模糊查询）")
    private String nickname;

    @Schema(description = "用户状态：0-禁用，1-正常")
    private Integer status;

    @Schema(description = "用户分组ID")
    private Long groupId;

    @Schema(description = "用户等级ID")
    private Long levelId;

    @Schema(description = "用户来源：h5/miniapp/wechat")
    private String userType;
}
