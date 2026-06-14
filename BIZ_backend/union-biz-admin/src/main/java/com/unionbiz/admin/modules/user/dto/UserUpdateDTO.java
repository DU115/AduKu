package com.unionbiz.admin.modules.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 用户更新DTO
 *
 * @author UnionBiz Team
 */
@Data
@Schema(description = "用户更新DTO")
public class UserUpdateDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Size(max = 50, message = "昵称不能超过50个字符")
    @Schema(description = "昵称")
    private String nickname;

    @Size(max = 500, message = "头像URL不能超过500个字符")
    @Schema(description = "头像")
    private String avatar;

    @Schema(description = "等级ID")
    private Long levelId;

    @Schema(description = "分组ID")
    private Long groupId;

    @Schema(description = "状态：0-禁用，1-正常")
    private Integer status;

    @Schema(description = "标签ID列表")
    private List<Long> tagIds;
}
