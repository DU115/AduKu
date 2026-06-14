package com.unionbiz.service.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.unionbiz.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单实体类
 *
 * @author UnionBiz Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("order_info")
@Schema(description = "订单信息")
public class OrderInfo extends BaseEntity {

    @Schema(description = "订单编号")
    private String orderNo;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "订单总价")
    private BigDecimal totalPrice;

    @Schema(description = "实付金额")
    private BigDecimal payPrice;

    @Schema(description = "运费")
    private BigDecimal freightPrice;

    @Schema(description = "优惠券ID")
    private Long couponId;

    @Schema(description = "优惠券抵扣金额")
    private BigDecimal couponPrice;

    @Schema(description = "积分抵扣金额")
    private BigDecimal integralPrice;

    @Schema(description = "支付方式：wechat/alipay/balance")
    private String payType;

    @Schema(description = "支付时间")
    private LocalDateTime payTime;

    @Schema(description = "订单状态：0-待付款，1-待发货，2-待收货，3-待评价，4-交易完成，5-已取消，6-退款中，7-已退款")
    private Integer status;

    @Schema(description = "订单备注")
    private String remark;

    @Schema(description = "收货人姓名")
    private String receiverName;

    @Schema(description = "收货人电话")
    private String receiverPhone;

    @Schema(description = "收货地址")
    private String receiverAddress;

    @Schema(description = "物流公司")
    private String logisticsCompany;

    @Schema(description = "物流单号")
    private String logisticsNo;

    @Schema(description = "发货时间")
    private LocalDateTime deliveryTime;

    @Schema(description = "收货时间")
    private LocalDateTime receiveTime;
}