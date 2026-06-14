package com.unionbiz.admin.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.unionbiz.service.finance.service.FrontFinanceService;
import com.unionbiz.service.marketing.entity.CombinationActivity;
import com.unionbiz.service.marketing.entity.CombinationMember;
import com.unionbiz.service.marketing.entity.CombinationRecord;
import com.unionbiz.service.marketing.mapper.CombinationActivityMapper;
import com.unionbiz.service.marketing.mapper.CombinationMemberMapper;
import com.unionbiz.service.marketing.mapper.CombinationRecordMapper;
import com.unionbiz.service.order.entity.OrderInfo;
import com.unionbiz.service.order.entity.OrderProduct;
import com.unionbiz.service.order.mapper.OrderInfoMapper;
import com.unionbiz.service.order.mapper.OrderProductMapper;
import com.unionbiz.service.product.entity.Product;
import com.unionbiz.service.product.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 拼团到期自动失败定时任务
 * <p>处理到期未满员的拼团：标记失败 + 退款 + 恢复库存</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CombinationTimeoutTask {

    private final CombinationRecordMapper combinationRecordMapper;
    private final CombinationMemberMapper combinationMemberMapper;
    private final CombinationActivityMapper combinationActivityMapper;
    private final OrderInfoMapper orderInfoMapper;
    private final OrderProductMapper orderProductMapper;
    private final ProductMapper productMapper;
    private final FrontFinanceService frontFinanceService;

    /**
     * 每5分钟执行一次：处理到期未满员的拼团
     */
    @Scheduled(fixedRate = 300000) // 5分钟
    public void failExpiredCombinations() {
        List<CombinationRecord> records = combinationRecordMapper.selectList(
                new LambdaQueryWrapper<CombinationRecord>()
                        .eq(CombinationRecord::getStatus, 0) // 拼团中
                        .le(CombinationRecord::getEndTime, LocalDateTime.now()));

        if (records.isEmpty()) {
            return;
        }

        log.info("开始处理过期拼团，共{}个", records.size());
        for (CombinationRecord record : records) {
            try {
                failCombination(record);
                log.info("拼团已到期失败并完成退款，拼团ID: {}", record.getId());
            } catch (Exception e) {
                log.error("处理过期拼团失败，拼团ID: {}", record.getId(), e);
            }
        }
    }

    /**
     * 处理单个拼团失败：标记失败 + 退款给已参团用户 + 恢复库存
     *
     * @param record 拼团记录
     */
    @Transactional(rollbackFor = Exception.class)
    public void failCombination(CombinationRecord record) {
        // 1. 标记拼团失败
        record.setStatus(2); // 已失败
        combinationRecordMapper.updateById(record);

        // 2. 查询该拼团所有成员
        List<CombinationMember> members = combinationMemberMapper.selectList(
                new LambdaQueryWrapper<CombinationMember>()
                        .eq(CombinationMember::getRecordId, record.getId())
                        .eq(CombinationMember::getStatus, 0)); // 仅退款未退款的成员

        if (members.isEmpty()) {
            log.warn("拼团无成员记录，跳过退款，拼团ID: {}", record.getId());
            return;
        }

        // 3. 查询拼团活动（获取拼团商品信息）
        CombinationActivity activity = combinationActivityMapper.selectById(record.getActivityId());

        // 4. 逐个成员退款
        for (CombinationMember member : members) {
            try {
                refundMember(member, activity, record.getId());
            } catch (Exception e) {
                log.error("拼团成员退款失败，拼团ID: {}, 成员ID: {}, 用户ID: {}",
                        record.getId(), member.getId(), member.getUserId(), e);
            }
        }
    }

    /**
     * 退款给单个拼团成员：更新订单状态 + 恢复库存 + 退还余额
     *
     * @param member   拼团成员
     * @param activity 拼团活动
     * @param recordId 拼团记录ID（用于日志）
     */
    private void refundMember(CombinationMember member, CombinationActivity activity, Long recordId) {
        // 4.1 更新订单状态为已取消
        if (member.getOrderId() != null) {
            OrderInfo order = orderInfoMapper.selectById(member.getOrderId());
            if (order != null && order.getStatus() != null && order.getStatus() < 5) {
                // 取消订单
                order.setStatus(5); // 已取消
                order.setRemark("拼团失败，系统自动退款");
                orderInfoMapper.updateById(order);

                // 4.2 恢复商品库存
                List<OrderProduct> orderProducts = orderProductMapper.selectList(
                        new LambdaQueryWrapper<OrderProduct>()
                                .eq(OrderProduct::getOrderId, order.getId()));
                for (OrderProduct op : orderProducts) {
                    productMapper.update(null,
                            new LambdaUpdateWrapper<Product>()
                                    .eq(Product::getId, op.getProductId())
                                    .setSql("stock = stock + " + op.getQuantity())
                                    .setSql("sales = sales - " + op.getQuantity()));
                    log.info("拼团失败恢复库存，拼团ID: {}, 商品ID: {}, 数量: {}",
                            recordId, op.getProductId(), op.getQuantity());
                }

                // 4.3 退还余额（如果使用了余额支付）
                if (order.getPayPrice() != null && order.getPayPrice().compareTo(BigDecimal.ZERO) > 0) {
                    frontFinanceService.refundBalance(
                            order.getUserId(),
                            order.getPayPrice(),
                            "拼团失败退款，拼团ID: " + recordId + "，订单号: " + order.getOrderNo());
                    log.info("拼团失败退还余额，拼团ID: {}, 用户ID: {}, 金额: {}",
                            recordId, order.getUserId(), order.getPayPrice());
                }
            }
        }

        // 4.4 标记成员为已退款
        member.setStatus(1); // 已退款
        combinationMemberMapper.updateById(member);

        log.info("拼团成员退款完成，拼团ID: {}, 用户ID: {}", recordId, member.getUserId());
    }
}
