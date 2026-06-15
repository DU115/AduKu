package com.unionbiz.admin.modules.order.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.admin.modules.order.dto.DeliverDTO;
import com.unionbiz.admin.modules.order.dto.OrderQueryDTO;
import com.unionbiz.admin.modules.order.service.OrderExcelService;
import com.unionbiz.admin.modules.order.service.OrderService;
import com.unionbiz.admin.modules.order.vo.OrderVO;
import jakarta.servlet.http.HttpServletResponse;
import com.unionbiz.admin.security.RequiresPermission;
import com.unionbiz.common.dto.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 订单管理控制器
 *
 * @author UnionBiz Team
 */
@RestController
@RequestMapping("/api/v1/admin/order")
@RequiredArgsConstructor
@Tag(name = "订单管理", description = "订单管理接口")
public class OrderController {

    private final OrderService orderService;
    private final OrderExcelService orderExcelService;

    @GetMapping("/list")
    @RequiresPermission(value = "order:list:view", description = "订单列表查询")
    @Operation(summary = "订单列表", description = "分页查询订单列表")
    public R<Page<OrderVO>> list(OrderQueryDTO queryDTO) {
        return orderService.listOrders(queryDTO);
    }

    @GetMapping("/{id}")
    @RequiresPermission(value = "order:info:view", description = "订单详情查询")
    @Operation(summary = "订单详情", description = "根据ID查询订单详情")
    public R<OrderVO> getById(@PathVariable Long id) {
        return R.ok(orderService.getOrderById(id));
    }

    @PutMapping("/{id}/deliver")
    @RequiresPermission(value = "order:info:deliver", description = "订单发货")
    @Operation(summary = "订单发货", description = "填写物流信息并发货")
    public R<Void> deliver(@PathVariable Long id, @Valid @RequestBody DeliverDTO deliverDTO) {
        orderService.deliverOrder(id, deliverDTO);
        return R.ok();
    }

    @PostMapping("/{id}/refund/audit")
    @RequiresPermission(value = "order:info:refund", description = "退款审核")
    @Operation(summary = "退款审核", description = "审核退款申请")
    public R<Void> auditRefund(@PathVariable Long id,
                               @RequestParam Boolean agree,
                               @RequestParam(required = false) String remark) {
        orderService.auditRefund(id, agree, remark);
        return R.ok();
    }

    @GetMapping("/status-stats")
    @RequiresPermission(value = "order:list:view", description = "订单状态统计")
    @Operation(summary = "订单状态统计", description = "获取各状态订单数量")
    public R<List<Object>> statusStats() {
        return orderService.getOrderStatusStats();
    }

    @GetMapping("/export")
    @RequiresPermission(value = "order:list:view", description = "导出订单数据")
    @Operation(summary = "导出订单", description = "导出订单数据为Excel文件，支持按状态筛选")
    public void export(HttpServletResponse response,
                       @Parameter(description = "订单状态筛选（可选）")
                       @RequestParam(required = false) Integer status) {
        orderExcelService.exportOrders(response, status);
    }
}
