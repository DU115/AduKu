package com.unionbiz.admin.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.unionbiz.service.order.entity.OrderInfo;
import com.unionbiz.service.order.entity.OrderProduct;
import com.unionbiz.service.order.mapper.OrderInfoMapper;
import com.unionbiz.service.order.mapper.OrderProductMapper;
import com.unionbiz.service.product.entity.Product;
import com.unionbiz.service.product.entity.ProductComment;
import com.unionbiz.service.product.mapper.ProductCommentMapper;
import com.unionbiz.service.product.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 商品标签自动更新定时任务
 * <p>统计近30天销量/评论数，自动更新商品标签</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProductTagTask {

    private final ProductMapper productMapper;
    private final OrderInfoMapper orderInfoMapper;
    private final OrderProductMapper orderProductMapper;
    private final ProductCommentMapper productCommentMapper;

    /**
     * 每天凌晨2点执行：统计近30天销量/评论数，自动更新商品标签
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void updateProductTags() {
        log.info("开始执行商品标签自动更新任务");
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);

        // 1. 查询所有上架商品
        List<Product> products = productMapper.selectList(
                new LambdaQueryWrapper<Product>()
                        .eq(Product::getIsShow, 1)
                        .eq(Product::getDelFlag, 0));
        if (products.isEmpty()) {
            log.info("没有上架商品，跳过标签更新");
            return;
        }

        // 2. 统计近30天内各商品的销量
        List<OrderInfo> recentOrders = orderInfoMapper.selectList(
                new LambdaQueryWrapper<OrderInfo>()
                        .ge(OrderInfo::getCreateTime, thirtyDaysAgo)
                        .in(OrderInfo::getStatus, List.of(1, 2, 3, 4)) // 已付款的订单
                        .eq(OrderInfo::getDelFlag, 0));
        Set<Long> orderIds = recentOrders.stream().map(OrderInfo::getId).collect(Collectors.toSet());

        Map<Long, Integer> salesMap = new HashMap<>();
        if (!orderIds.isEmpty()) {
            List<OrderProduct> orderProducts = orderProductMapper.selectList(
                    new LambdaQueryWrapper<OrderProduct>()
                            .in(OrderProduct::getOrderId, orderIds));
            for (OrderProduct op : orderProducts) {
                salesMap.merge(op.getProductId(), op.getQuantity(), Integer::sum);
            }
        }

        // 3. 统计近30天内各商品的评论数和好评数
        List<ProductComment> recentComments = productCommentMapper.selectList(
                new LambdaQueryWrapper<ProductComment>()
                        .ge(ProductComment::getCreateTime, thirtyDaysAgo)
                        .eq(ProductComment::getDelFlag, 0));

        Map<Long, int[]> commentMap = new HashMap<>(); // [总评论数, 好评数]
        for (ProductComment comment : recentComments) {
            int[] counts = commentMap.computeIfAbsent(comment.getProductId(), k -> new int[2]);
            counts[0]++;
            if (comment.getStar() != null && comment.getStar() >= 4) {
                counts[1]++;
            }
        }

        // 4. 逐个商品更新标签
        int updatedCount = 0;
        for (Product product : products) {
            Set<String> tags = new LinkedHashSet<>();

            // 新品：30天内上架
            if (product.getCreateTime() != null && product.getCreateTime().isAfter(thirtyDaysAgo)) {
                tags.add("新品");
            }

            // 自营：平台自营商品
            if (product.getMerId() == null || product.getMerId() == 0) {
                tags.add("自营");
            }

            // 包邮：商品价格 >= 99
            if (product.getPrice() != null && product.getPrice().compareTo(new BigDecimal("99")) >= 0) {
                tags.add("包邮");
            }

            // 获取近30天销量（虚拟销量 + 线上销量）
            int thirtyDaySales = salesMap.getOrDefault(product.getId(), 0);
            int totalSales = thirtyDaySales + (product.getFicti() != null ? product.getFicti() : 0);

            // 爆品：30天销量 > 100
            if (totalSales > 100) {
                tags.add("爆品");
            } else if (totalSales > 50) {
                // 热卖：30天销量 > 50
                tags.add("热卖");
            }

            // 优选：30天评论数 > 20 且好评率 > 90%
            int[] commentCounts = commentMap.getOrDefault(product.getId(), new int[2]);
            if (commentCounts[0] > 20) {
                double goodRate = (double) commentCounts[1] / commentCounts[0];
                if (goodRate > 0.9) {
                    tags.add("优选");
                }
            }

            // 更新标签
            String tagStr = String.join(",", tags);
            if (!tagStr.equals(product.getTag())) {
                Product update = new Product();
                update.setId(product.getId());
                update.setTag(tagStr);
                productMapper.updateById(update);
                updatedCount++;
            }
        }

        log.info("商品标签自动更新任务完成，共处理{}个商品，更新{}个", products.size(), updatedCount);
    }
}