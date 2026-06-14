package com.unionbiz.admin.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.admin.controller.dto.CreateOrderDTO;
import com.unionbiz.admin.controller.dto.PayOrderDTO;
import com.unionbiz.admin.controller.dto.RefundDTO;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.dto.R;
import com.unionbiz.service.order.entity.OrderInfo;
import com.unionbiz.service.order.service.OrderCreateService;
import com.unionbiz.service.user.entity.UserAddress;
import com.unionbiz.service.user.mapper.UserAddressMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 前台订单接口控制器
 * <p>为H5用户端提供订单创建、支付、列表、详情、取消、收货、退款等接口</p>
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/front/order")
@RequiredArgsConstructor
@Tag(name = "前台订单", description = "用户端订单创建、支付、列表、详情、取消、收货、退款")
public class FrontOrderController {

    private final OrderCreateService orderCreateService;
    private final UserAddressMapper userAddressMapper;

    @PostMapping("/create")
    @Operation(summary = "创建订单", description = "从购物车选中商品创建订单，支持优惠券抵扣、积分抵扣、运费计算")
    public R<OrderInfo> createOrder(@RequestAttribute("userId") Long userId,
                                     @Valid @RequestBody CreateOrderDTO request) {
        // 查询收货地址
        UserAddress address = userAddressMapper.selectById(request.getAddressId());
        if (address == null || address.getDelFlag() == 1) {
            return R.badRequest("收货地址不存在");
        }

        String fullAddress = address.getProvince() + address.getCity()
                + address.getDistrict() + address.getDetail();

        OrderInfo order = orderCreateService.createOrder(
                userId,
                address.getId(),
                address.getRealName(),
                address.getPhone(),
                fullAddress,
                request.getCouponId(),
                request.getCouponDiscount(),
                request.getUseIntegral(),
                request.getRemark()
        );
        return R.ok(order);
    }

    @PostMapping("/pay")
    @Operation(summary = "订单支付", description = "模拟支付订单，更新订单状态为待发货")
    public R<Void> payOrder(@RequestAttribute("userId") Long userId,
                            @Valid @RequestBody PayOrderDTO request) {
        orderCreateService.payOrder(userId, request.getOrderId(), request.getPayType());
        return R.ok();
    }

    @GetMapping("/list")
    @Operation(summary = "订单列表", description = "按状态筛选订单列表：0待付款/1待发货/2待收货/3待评价/4完成/5取消/6退款中/7已退款")
    public R<Page<OrderInfo>> list(@RequestAttribute("userId") Long userId,
                                    PageParam pageParam,
                                    @RequestParam(required = false) Integer status) {
        return R.ok(orderCreateService.getOrderList(userId, pageParam, status));
    }

    @GetMapping("/{id}")
    @Operation(summary = "订单详情", description = "获取订单详情（含订单商品列表）")
    public R<Map<String, Object>> detail(@RequestAttribute("userId") Long userId,
                                          @PathVariable Long id) {
        return R.ok(orderCreateService.getOrderDetail(userId, id));
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "取消订单", description = "取消待付款的订单，恢复库存和积分")
    public R<Void> cancel(@RequestAttribute("userId") Long userId,
                          @PathVariable Long id) {
        orderCreateService.cancelOrder(userId, id);
        return R.ok();
    }

    @PostMapping("/{id}/confirm")
    @Operation(summary = "确认收货", description = "确认收货，订单状态变为待评价")
    public R<Void> confirm(@RequestAttribute("userId") Long userId,
                           @PathVariable Long id) {
        orderCreateService.confirmReceive(userId, id);
        return R.ok();
    }

    @PostMapping("/{id}/refund")
    @Operation(summary = "申请退款", description = "申请退款，订单状态变为退款中")
    public R<Void> refund(@RequestAttribute("userId") Long userId,
                          @PathVariable Long id,
                          @Valid @RequestBody RefundDTO request) {
        orderCreateService.applyRefund(userId, id, request.getReason());
        return R.ok();
    }
}