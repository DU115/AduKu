package com.unionbiz.service.marketing.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 砍价帮砍记录实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("bargain_help_record")
@Schema(description = "砍价帮砍记录")
public class BargainHelpRecord extends BaseEntity {

    @Schema(description = "砍价记录ID")
    private Long recordId;

    @Schema(description = "帮砍用户ID")
    private Long helpUserId;

    @Schema(description = "砍掉金额")
    private BigDecimal helpPrice;

    @Schema(description = "砍价后价格")
    private BigDecimal afterPrice;
}