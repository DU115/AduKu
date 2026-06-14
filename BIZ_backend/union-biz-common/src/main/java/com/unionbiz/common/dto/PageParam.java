package com.unionbiz.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 分页查询参数封装
 * <p>所有分页查询接口统一使用此对象接收分页参数</p>
 *
 * @author UnionBiz Team
 */
@Data
@Schema(description = "分页查询参数")
public class PageParam implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "当前页码", example = "1")
    @Min(value = 1, message = "页码最小为1")
    private int pageNum = 1;

    @Schema(description = "每页条数", example = "10")
    @Min(value = 1, message = "每页条数最小为1")
    @Max(value = 100, message = "每页条数最大为100")
    private int pageSize = 10;

    @Schema(description = "排序字段")
    private String orderBy;

    @Schema(description = "排序方式：true-升序，false-降序")
    private boolean asc = false;
}