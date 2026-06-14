package com.unionbiz.service.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 用户实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user")
@Schema(description = "用户")
public class User extends BaseEntity {

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "昵称")
    private String nickname;

    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "密码（BCrypt加密）")
    private String password;

    @Schema(description = "余额")
    private BigDecimal balance;

    @Schema(description = "积分")
    private Integer integral;

    @Schema(description = "等级ID")
    private Long levelId;

    @Schema(description = "分组ID")
    private Long groupId;

    @Schema(description = "推广人ID")
    private Long spreadUid;

    @Schema(description = "用户来源：h5/miniapp/wechat")
    private String userType;

    @Schema(description = "状态：0-禁用，1-正常")
    private Integer status;
}