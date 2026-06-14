package com.unionbiz.service.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户收货地址实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("user_address")
@Schema(description = "用户收货地址")
public class UserAddress extends BaseEntity {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "收货人姓名")
    private String realName;

    @Schema(description = "收货人电话")
    private String phone;

    @Schema(description = "省")
    private String province;

    @Schema(description = "市")
    private String city;

    @Schema(description = "区/县")
    private String district;

    @Schema(description = "详细地址")
    private String detail;

    @Schema(description = "是否默认地址：0-否，1-是")
    private Integer isDefault;
}