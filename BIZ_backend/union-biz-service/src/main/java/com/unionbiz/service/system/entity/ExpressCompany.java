package com.unionbiz.service.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 物流公司实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("express_company")
@Schema(description = "物流公司")
public class ExpressCompany extends BaseEntity {

    @Schema(description = "物流公司名称")
    private String name;

    @Schema(description = "物流公司编码")
    private String code;

    @Schema(description = "物流公司logo")
    private String logo;

    @Schema(description = "物流查询URL")
    private String url;

    @Schema(description = "排序")
    private Integer sort;

    @Schema(description = "状态：0-禁用，1-启用")
    private Integer status;
}