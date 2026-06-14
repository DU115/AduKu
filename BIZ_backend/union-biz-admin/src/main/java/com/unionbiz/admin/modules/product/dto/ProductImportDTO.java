package com.unionbiz.admin.modules.product.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商品导入DTO（EasyExcel导入格式）
 *
 * @author UnionBiz Team
 */
@Data
public class ProductImportDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = "商品名称不能为空")
    @Size(max = 200, message = "商品名称不能超过200个字符")
    @ExcelProperty(value = "商品名称", index = 0)
    @ColumnWidth(30)
    private String name;

    @NotNull(message = "分类ID不能为空")
    @ExcelProperty(value = "分类ID", index = 1)
    @ColumnWidth(12)
    private Long categoryId;

    @ExcelProperty(value = "品牌ID", index = 2)
    @ColumnWidth(12)
    private Long brandId;

    @NotNull(message = "商品价格不能为空")
    @DecimalMin(value = "0.01", message = "商品价格必须大于0")
    @ExcelProperty(value = "商品价格", index = 3)
    @ColumnWidth(12)
    private BigDecimal price;

    @DecimalMin(value = "0.00", message = "原价不能为负数")
    @ExcelProperty(value = "原价", index = 4)
    @ColumnWidth(12)
    private BigDecimal otPrice;

    @NotNull(message = "库存不能为空")
    @Min(value = 0, message = "库存不能为负数")
    @ExcelProperty(value = "库存", index = 5)
    @ColumnWidth(10)
    private Integer stock;

    @Min(value = 0, message = "虚拟销量不能为负数")
    @ExcelProperty(value = "虚拟销量", index = 6)
    @ColumnWidth(10)
    private Integer ficti;

    @Size(max = 100, message = "商品标签不能超过100个字符")
    @ExcelProperty(value = "商品标签", index = 7)
    @ColumnWidth(20)
    private String tag;

    @Min(value = 0, message = "排序值不能为负数")
    @ExcelProperty(value = "排序", index = 8)
    @ColumnWidth(8)
    private Integer sort;
}