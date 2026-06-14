package com.unionbiz.admin.modules.system.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 管理员信息DTO
 * <p>用于管理员新增/编辑时的请求参数</p>
 *
 * @author UnionBiz Team
 */
@Data
@Schema(description = "管理员信息DTO")
public class SysAdminDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 30, message = "用户名长度必须在3-30个字符之间")
    @Schema(description = "用户名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    @Size(min = 6, max = 50, message = "密码长度必须在6-50个字符之间")
    @Schema(description = "密码（新增时必填）")
    private String password;

    @Size(max = 50, message = "真实姓名不能超过50个字符")
    @Schema(description = "真实姓名")
    private String realName;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    @Schema(description = "手机号")
    private String phone;

    @Size(max = 500, message = "头像URL不能超过500个字符")
    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "角色ID")
    private Long roleId;

    @Schema(description = "状态：0-禁用，1-正常")
    private Integer status;

    @Schema(description = "是否接收短信：0-否，1-是")
    private Integer isSms;
}
