package com.unionbiz.admin.modules.admin.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 管理员信息响应体
 * <p>包含管理员基本信息、角色信息和权限列表</p>
 *
 * @author UnionBiz Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "管理员信息响应")
public class AdminInfoVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "管理员ID")
    private Long userId;

    @Schema(description = "用户名")
    private String username;

    @Schema(description = "昵称/真实姓名")
    private String nickname;

    @Schema(description = "头像URL")
    private String avatar;

    @Schema(description = "角色ID")
    private Long roleId;

    @Schema(description = "角色名称")
    private String roleName;

    @Schema(description = "角色标识")
    private String roleKey;

    @Schema(description = "权限列表")
    private List<String> permissions;

    /**
     * 角色信息内部类
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "角色信息")
    public static class RoleInfo implements Serializable {

        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(description = "角色ID")
        private Long roleId;

        @Schema(description = "角色名称")
        private String roleName;

        @Schema(description = "角色标识")
        private String roleKey;
    }
}
