package com.unionbiz.admin.modules.order.service;

import com.alibaba.excel.EasyExcel;
import com.unionbiz.admin.modules.order.dto.OrderExportVO;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.order.entity.OrderInfo;
import com.unionbiz.service.order.mapper.OrderInfoMapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 订单Excel导出服务
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderExcelService {

    private final OrderInfoMapper orderInfoMapper;

    /** 订单状态映射 */
    private static final Map<Integer, String> STATUS_MAP = new HashMap<>();
    static {
        STATUS_MAP.put(0, "待付款");
        STATUS_MAP.put(1, "待发货");
        STATUS_MAP.put(2, "待收货");
        STATUS_MAP.put(3, "待评价");
        STATUS_MAP.put(4, "交易完成");
        STATUS_MAP.put(5, "已取消");
        STATUS_MAP.put(6, "退款中");
        STATUS_MAP.put(7, "已退款");
    }

    /**
     * 导出订单数据到Excel
     *
     * @param response HTTP响应
     * @param status   订单状态筛选（可选）
     */
    public void exportOrders(HttpServletResponse response, Integer status) {
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("订单数据_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")), StandardCharsets.UTF_8);
            response.setHeader("Content-Disposition", "attachment;filename=" + fileName + ".xlsx");

            List<OrderInfo> orders;
            if (status != null) {
                orders = orderInfoMapper.selectList(
                        new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<OrderInfo>()
                                .eq(OrderInfo::getStatus, status)
                                .orderByDesc(OrderInfo::getCreateTime)
                );
            } else {
                orders = orderInfoMapper.selectList(
                        new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<OrderInfo>()
                                .orderByDesc(OrderInfo::getCreateTime)
                );
            }

            List<OrderExportVO> exportList = new ArrayList<>(orders.size());
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            for (OrderInfo o : orders) {
                OrderExportVO vo = new OrderExportVO();
                vo.setId(o.getId());
                vo.setOrderNo(o.getOrderNo());
                vo.setUserId(o.getUserId());
                vo.setReceiverName(o.getReceiverName());
                vo.setReceiverPhone(o.getReceiverPhone());
                vo.setReceiverAddress(o.getReceiverAddress());
                vo.setTotalPrice(o.getTotalPrice());
                vo.setPayPrice(o.getPayPrice());
                vo.setFreightPrice(o.getFreightPrice());
                vo.setCouponPrice(o.getCouponPrice());
                vo.setIntegralPrice(o.getIntegralPrice());
                vo.setPayType(o.getPayType());
                vo.setStatusText(STATUS_MAP.getOrDefault(o.getStatus(), "未知"));
                vo.setLogisticsCompany(o.getLogisticsCompany());
                vo.setLogisticsNo(o.getLogisticsNo());
                vo.setRemark(o.getRemark());
                vo.setCreateTime(o.getCreateTime() != null ? o.getCreateTime().format(dtf) : "");
                vo.setPayTime(o.getPayTime() != null ? o.getPayTime().format(dtf) : "");
                exportList.add(vo);
            }

            EasyExcel.write(response.getOutputStream(), OrderExportVO.class).sheet("订单数据").doWrite(exportList);
            log.info("订单数据导出成功，共{}条", exportList.size());
        } catch (IOException e) {
            log.error("订单数据导出失败", e);
            throw new BusinessException("订单数据导出失败");
        }
    }
}