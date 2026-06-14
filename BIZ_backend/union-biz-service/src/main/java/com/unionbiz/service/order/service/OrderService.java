package com.unionbiz.service.order.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.order.entity.OrderInfo;
import com.unionbiz.service.order.mapper.OrderInfoMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 订单管理服务层
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
public class OrderService extends ServiceImpl<OrderInfoMapper, OrderInfo> {

    /**
     * 分页查询订单列表
     *
     * @param pageParam  分页参数
     * @param orderNo    订单号（模糊查询）
     * @param status     订单状态
     * @param userId     用户ID
     * @param startTime  开始时间
     * @param endTime    结束时间
     * @return 分页结果
     */
    public Page<OrderInfo> getOrderPage(PageParam pageParam, String orderNo, Integer status,
                                         Long userId, LocalDateTime startTime, LocalDateTime endTime) {
        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<>();
        if (orderNo != null && !orderNo.isBlank()) {
            wrapper.like(OrderInfo::getOrderNo, orderNo);
        }
        if (status != null) {
            wrapper.eq(OrderInfo::getStatus, status);
        }
        if (userId != null) {
            wrapper.eq(OrderInfo::getUserId, userId);
        }
        if (startTime != null) {
            wrapper.ge(OrderInfo::getCreateTime, startTime);
        }
        if (endTime != null) {
            wrapper.le(OrderInfo::getCreateTime, endTime);
        }
        wrapper.orderByDesc(OrderInfo::getCreateTime);
        return page(new Page<>(pageParam.getPageNum(), pageParam.getPageSize()), wrapper);
    }

    /**
     * 获取订单详情
     *
     * @param orderId 订单ID
     * @return 订单信息
     */
    public OrderInfo getOrderDetail(Long orderId) {
        OrderInfo order = getById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        return order;
    }

    /**
     * 订单发货
     *
     * @param orderId          订单ID
     * @param logisticsCompany 物流公司
     * @param logisticsNo      物流单号
     */
    public void deliverOrder(Long orderId, String logisticsCompany, String logisticsNo) {
        OrderInfo order = getById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != 1) {
            throw new BusinessException("当前订单状态不允许发货");
        }
        OrderInfo update = new OrderInfo();
        update.setId(orderId);
        update.setStatus(2); // 待收货
        update.setLogisticsCompany(logisticsCompany);
        update.setLogisticsNo(logisticsNo);
        update.setDeliveryTime(LocalDateTime.now());
        updateById(update);
        log.info("订单发货成功，orderId: {}, logisticsNo: {}", orderId, logisticsNo);
    }

    /**
     * 退款审核
     *
     * @param orderId 订单ID
     * @param agree   是否同意退款
     */
    public void refundAudit(Long orderId, boolean agree) {
        OrderInfo order = getById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (order.getStatus() != 6) {
            throw new BusinessException("当前订单状态不是退款中");
        }
        OrderInfo update = new OrderInfo();
        update.setId(orderId);
        if (agree) {
            update.setStatus(7); // 已退款
            // TODO: 恢复库存、优惠券、积分
            log.info("退款审核通过，orderId: {}", orderId);
        } else {
            update.setStatus(4); // 交易完成（拒绝退款，恢复原状态）
            log.info("退款审核拒绝，orderId: {}", orderId);
        }
        updateById(update);
    }

    /**
     * 添加订单备注
     *
     * @param orderId 订单ID
     * @param remark  备注内容
     */
    public void addRemark(Long orderId, String remark) {
        OrderInfo update = new OrderInfo();
        update.setId(orderId);
        update.setRemark(remark);
        updateById(update);
        log.info("添加订单备注成功，orderId: {}", orderId);
    }
}