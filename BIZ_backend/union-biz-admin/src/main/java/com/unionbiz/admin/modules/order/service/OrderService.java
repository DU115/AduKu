package com.unionbiz.admin.modules.order.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.admin.modules.order.dto.DeliverDTO;
import com.unionbiz.admin.modules.order.dto.OrderQueryDTO;
import com.unionbiz.admin.modules.order.vo.OrderVO;
import com.unionbiz.common.dto.R;

import java.util.List;

/**
 * 订单管理服务接口
 *
 * @author UnionBiz Team
 */
public interface OrderService {

    /**
     * 分页查询订单列表
     *
     * @param queryDTO 查询条件
     * @return 订单列表
     */
    R<Page<OrderVO>> listOrders(OrderQueryDTO queryDTO);

    /**
     * 根据ID查询订单详情
     *
     * @param id 订单ID
     * @return 订单详情
     */
    OrderVO getOrderById(Long id);

    /**
     * 订单发货
     *
     * @param id        订单ID
     * @param deliverDTO 发货信息
     */
    void deliverOrder(Long id, DeliverDTO deliverDTO);

    /**
     * 审核退款
     *
     * @param id     订单ID
     * @param agree  是否同意
     * @param remark 审核备注
     */
    void auditRefund(Long id, Boolean agree, String remark);

    /**
     * 获取订单状态统计
     *
     * @return 各状态订单数量
     */
    R<List<Object>> getOrderStatusStats();
}
