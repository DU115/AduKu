package com.unionbiz.admin.modules.product.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商品导出VO（EasyExcel导出格式）
 *
 * @author UnionBiz Team
 */
@Data
public class ProductExportVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "商品ID", index = 0)
    @ColumnWidth(12)
    private Long id;

    @ExcelProperty(value = "商品名称", index = 1)
    @ColumnWidth(30)
    private String name;

    @ExcelProperty(value = "分类ID", index = 2)
    @ColumnWidth(12)
    private Long categoryId;

    @ExcelProperty(value = "品牌ID", index = 3)
    @ColumnWidth(12)
    private Long brandId;

    @ExcelProperty(value = "商品价格", index = 4)
    @ColumnWidth(12)
    private BigDecimal price;

    @ExcelProperty(value = "原价", index = 5)
    @ColumnWidth(12)
    private BigDecimal otPrice;

    @ExcelProperty(value = "库存", index = 6)
    @ColumnWidth(10)
    private Integer stock;

    @ExcelProperty(value = "销量", index = 7)
    @ColumnWidth(10)
    private Integer sales;

    @ExcelProperty(value = "虚拟销量", index = 8)
    @ColumnWidth(10)
    private Integer ficti;

    @ExcelProperty(value = "上架状态", index = 9)
    @ColumnWidth(10)
    private String isShowText;

    @ExcelProperty(value = "商品标签", index = 10)
    @ColumnWidth(20)
    private String tag;

    @ExcelProperty(value = "排序", index = 11)
    @ColumnWidth(8)
    private Integer sort;

    @ExcelProperty(value = "创建时间", index = 12)
    @ColumnWidth(20)
    private String createTime;
}