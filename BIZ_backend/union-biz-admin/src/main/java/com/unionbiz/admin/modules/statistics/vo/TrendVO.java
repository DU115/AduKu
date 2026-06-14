package com.unionbiz.admin.modules.statistics.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 趋势数据VO
 *
 * @author UnionBiz Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "趋势数据VO")
public class TrendVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "日期列表")
    private List<String> dates;

    @Schema(description = "数值列表")
    private List<BigDecimal> values;

    /**
     * 趋势项
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "趋势项")
    public static class TrendItem implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        @Schema(description = "日期")
        private String date;

        @Schema(description = "数值")
        private BigDecimal value;
    }
}
