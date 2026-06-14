package com.unionbiz.admin.modules.admin.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 管理员登录响应体
 * <p>登录成功后返回的 Token 和管理员基本信息</p>
 *
 * @author UnionBiz Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "管理员登录响应")
public class AdminLoginVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "JWT Token")
    private String token;

    @Schema(description = "管理员ID")
    private Long userId;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "昵称/真实姓名")
    private String nickname;

    @Schema(description = "头像URL")
    private String avatar;

    @Schema(description = "角色标识")
    private String roleKey;
}
