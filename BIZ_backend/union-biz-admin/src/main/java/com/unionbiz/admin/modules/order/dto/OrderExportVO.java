package com.unionbiz.admin.modules.order.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 订单导出VO（EasyExcel导出格式）
 *
 * @author UnionBiz Team
 */
@Data
public class OrderExportVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "订单ID", index = 0)
    @ColumnWidth(12)
    private Long id;

    @ExcelProperty(value = "订单编号", index = 1)
    @ColumnWidth(25)
    private String orderNo;

    @ExcelProperty(value = "用户ID", index = 2)
    @ColumnWidth(12)
    private Long userId;

    @ExcelProperty(value = "收货人", index = 3)
    @ColumnWidth(12)
    private String receiverName;

    @ExcelProperty(value = "收货电话", index = 4)
    @ColumnWidth(15)
    private String receiverPhone;

    @ExcelProperty(value = "收货地址", index = 5)
    @ColumnWidth(40)
    private String receiverAddress;

    @ExcelProperty(value = "订单总价", index = 6)
    @ColumnWidth(12)
    private BigDecimal totalPrice;

    @ExcelProperty(value = "实付金额", index = 7)
    @ColumnWidth(12)
    private BigDecimal payPrice;

    @ExcelProperty(value = "运费", index = 8)
    @ColumnWidth(10)
    private BigDecimal freightPrice;

    @ExcelProperty(value = "优惠券抵扣", index = 9)
    @ColumnWidth(12)
    private BigDecimal couponPrice;

    @ExcelProperty(value = "积分抵扣", index = 10)
    @ColumnWidth(12)
    private BigDecimal integralPrice;

    @ExcelProperty(value = "支付方式", index = 11)
    @ColumnWidth(12)
    private String payType;

    @ExcelProperty(value = "订单状态", index = 12)
    @ColumnWidth(12)
    private String statusText;

    @ExcelProperty(value = "物流公司", index = 13)
    @ColumnWidth(15)
    private String logisticsCompany;

    @ExcelProperty(value = "物流单号", index = 14)
    @ColumnWidth(20)
    private String logisticsNo;

    @ExcelProperty(value = "订单备注", index = 15)
    @ColumnWidth(30)
    private String remark;

    @ExcelProperty(value = "创建时间", index = 16)
    @ColumnWidth(20)
    private String createTime;

    @ExcelProperty(value = "支付时间", index = 17)
    @ColumnWidth(20)
    private String payTime;
}