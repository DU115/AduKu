package com.unionbiz.service.marketing.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.marketing.entity.*;
import com.unionbiz.service.marketing.mapper.*;
import com.unionbiz.service.order.entity.OrderInfo;
import com.unionbiz.service.order.entity.OrderProduct;
import com.unionbiz.service.order.mapper.OrderInfoMapper;
import com.unionbiz.service.order.mapper.OrderProductMapper;
import com.unionbiz.service.product.entity.Product;
import com.unionbiz.service.product.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 前台砍价服务层
 * <p>发起砍价、帮砍一刀、砍价详情、砍价成功自动创建订单</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FrontBargainService {

    private final BargainActivityMapper bargainActivityMapper;
    private final BargainRecordMapper bargainRecordMapper;
    private final BargainHelpRecordMapper bargainHelpRecordMapper;
    private final ProductMapper productMapper;
    private final OrderInfoMapper orderInfoMapper;
    private final OrderProductMapper orderProductMapper;

    /**
     * 获取砍价活动列表（分页，进行中的活动）
     *
     * @param pageParam 分页参数
     * @return 砍价活动列表（含商品信息）
     */
    public Page<Map<String, Object>> getBargainList(PageParam pageParam) {
        LambdaQueryWrapper<BargainActivity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BargainActivity::getStatus, 1);
        wrapper.orderByDesc(BargainActivity::getCreateTime);
        Page<BargainActivity> activityPage = bargainActivityMapper.selectPage(
                new Page<>(pageParam.getPageNum(), pageParam.getPageSize()), wrapper);

        Page<Map<String, Object>> resultPage = new Page<>(
                activityPage.getCurrent(), activityPage.getSize(), activityPage.getTotal());
        List<Map<String, Object>> records = new ArrayList<>();
        for (BargainActivity activity : activityPage.getRecords()) {
            Map<String, Object> map = new LinkedHashMap<>();
            Product product = productMapper.selectById(activity.getProductId());
            map.put("activity", activity);
            map.put("product", product);
            records.add(map);
        }
        resultPage.setRecords(records);
        return resultPage;
    }

    /**
     * 发起砍价
     * <p>用户对某个砍价活动发起砍价，创建砍价记录</p>
     *
     * @param userId     用户ID
     * @param activityId 砍价活动ID
     * @return 砍价记录
     */
    public BargainRecord startBargain(Long userId, Long activityId) {
        // 校验活动
        BargainActivity activity = bargainActivityMapper.selectById(activityId);
        if (activity == null || activity.getStatus() != 1) {
            throw new BusinessException("砍价活动不存在或已关闭");
        }

        // 检查用户是否已发起过该活动的砍价（进行中的）
        BargainRecord existing = bargainRecordMapper.selectOne(
                new LambdaQueryWrapper<BargainRecord>()
                        .eq(BargainRecord::getActivityId, activityId)
                        .eq(BargainRecord::getUserId, userId)
                        .eq(BargainRecord::getStatus, 0));
        if (existing != null) {
            throw new BusinessException("您已发起过此砍价，请勿重复发起");
        }

        // 创建砍价记录（currentPrice初始为原价，remainCount初始为砍价上限次数）
        BargainRecord record = new BargainRecord();
        record.setActivityId(activityId);
        record.setUserId(userId);
        record.setCurrentPrice(activity.getOriginalPrice());
        record.setTotalCount(activity.getBargainLimit());
        record.setRemainCount(activity.getBargainLimit());
        record.setStatus(0); // 进行中
        bargainRecordMapper.insert(record);

        log.info("发起砍价成功，userId: {}, activityId: {}, recordId: {}", userId, activityId, record.getId());
        return record;
    }

    /**
     * 帮砍一刀
     * <p>帮砍价发起人砍一刀，随机减少金额</p>
     * <p>随机金额规则：剩余可砍金额的5%~30%，确保不低于最低价</p>
     *
     * @param helpUserId 帮砍用户ID
     * @param recordId   砍价记录ID
     * @return 砍价记录（更新后）
     */
    @Transactional(rollbackFor = Exception.class)
    public BargainRecord helpBargain(Long helpUserId, Long recordId) {
        // 1. 校验砍价记录
        BargainRecord record = bargainRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("砍价记录不存在");
        }
        if (record.getStatus() != 0) {
            throw new BusinessException("砍价已结束，无法帮砍");
        }
        if (record.getRemainCount() <= 0) {
            throw new BusinessException("砍价次数已用完");
        }
        if (record.getUserId().equals(helpUserId)) {
            throw new BusinessException("不能帮自己砍价");
        }

        // 2. 检查该用户是否已帮砍过
        Long helpCount = bargainHelpRecordMapper.selectCount(
                new LambdaQueryWrapper<BargainHelpRecord>()
                        .eq(BargainHelpRecord::getRecordId, recordId)
                        .eq(BargainHelpRecord::getHelpUserId, helpUserId));
        if (helpCount > 0) {
            throw new BusinessException("您已帮砍过此商品，请勿重复帮砍");
        }

        // 3. 获取砍价活动信息
        BargainActivity activity = bargainActivityMapper.selectById(record.getActivityId());
        if (activity == null) {
            throw new BusinessException("砍价活动不存在");
        }

        // 4. 计算随机砍价金额
        BigDecimal currentPrice = record.getCurrentPrice();
        BigDecimal minPrice = activity.getMinPrice();
        BigDecimal canBargainAmount = currentPrice.subtract(minPrice);

        if (canBargainAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("已砍至最低价");
        }

        // 随机砍价金额 = 剩余可砍金额的5%~30%
        BigDecimal minCut = canBargainAmount.multiply(new BigDecimal("0.05")).setScale(2, RoundingMode.HALF_UP);
        BigDecimal maxCut = canBargainAmount.multiply(new BigDecimal("0.30")).setScale(2, RoundingMode.HALF_UP);

        if (minCut.compareTo(BigDecimal.ZERO) <= 0) {
            minCut = new BigDecimal("0.01");
        }

        BigDecimal helpPrice = randomBigDecimal(minCut, maxCut);

        // 确保砍价后不低于最低价
        BigDecimal afterPrice = currentPrice.subtract(helpPrice);
        if (afterPrice.compareTo(minPrice) < 0) {
            afterPrice = minPrice;
            helpPrice = currentPrice.subtract(minPrice);
        }

        // 5. 保存帮砍记录
        BargainHelpRecord helpRecord = new BargainHelpRecord();
        helpRecord.setRecordId(recordId);
        helpRecord.setHelpUserId(helpUserId);
        helpRecord.setHelpPrice(helpPrice);
        helpRecord.setAfterPrice(afterPrice);
        bargainHelpRecordMapper.insert(helpRecord);

        // 6. 更新砍价记录
        record.setCurrentPrice(afterPrice);
        record.setRemainCount(record.getRemainCount() - 1);

        // 判断是否砍价成功（达到最低价或次数用完）
        if (afterPrice.compareTo(minPrice) <= 0) {
            record.setStatus(1); // 已成功
            log.info("砍价成功！recordId: {}, 最终价格: {}", recordId, afterPrice);
        } else if (record.getRemainCount() <= 0) {
            // 次数用完但未达到最低价，标记为已结束
            record.setStatus(2); // 已结束
            log.info("砍价次数用完，recordId: {}, 最终价格: {}", recordId, afterPrice);
        }

        bargainRecordMapper.updateById(record);
        log.info("帮砍成功，helpUserId: {}, recordId: {}, 砍掉: {}, 现价: {}",
                helpUserId, recordId, helpPrice, afterPrice);
        return record;
    }

    /**
     * 砍价详情
     * <p>包含砍价记录、活动信息、商品信息、帮砍记录列表</p>
     *
     * @param recordId 砍价记录ID
     * @param userId   当前用户ID（可选）
     * @return 砍价详情
     */
    public Map<String, Object> getBargainDetail(Long recordId, Long userId) {
        BargainRecord record = bargainRecordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("砍价记录不存在");
        }

        BargainActivity activity = bargainActivityMapper.selectById(record.getActivityId());
        Product product = activity != null ? productMapper.selectById(activity.getProductId()) : null;

        // 查询帮砍记录列表
        List<BargainHelpRecord> helpRecords = bargainHelpRecordMapper.selectList(
                new LambdaQueryWrapper<BargainHelpRecord>()
                        .eq(BargainHelpRecord::getRecordId, recordId)
                        .orderByDesc(BargainHelpRecord::getCreateTime));

        // 判断当前用户是否已帮砍过
        boolean hasHelped = false;
        if (userId != null) {
            Long count = bargainHelpRecordMapper.selectCount(
                    new LambdaQueryWrapper<BargainHelpRecord>()
                            .eq(BargainHelpRecord::getRecordId, recordId)
                            .eq(BargainHelpRecord::getHelpUserId, userId));
            hasHelped = count > 0;
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("record", record);
        result.put("activity", activity);
        result.put("product", product);
        result.put("helpRecords", helpRecords);
        result.put("hasHelped", hasHelped);
        return result;
    }

    /**
     * 砍价成功后创建订单
     * <p>仅砍价成功状态（status=1）可创建订单</p>
     *
     * @param userId   用户ID
     * @param recordId 砍价记录ID
     * @return 订单信息
     */
    @Transactional(rollbackFor = Exception.class)
    public OrderInfo createBargainOrder(Long userId, Long recordId) {
        BargainRecord record = bargainRecordMapper.selectById(recordId);
        if (record == null || !record.getUserId().equals(userId)) {
            throw new BusinessException("砍价记录不存在或无权操作");
        }
        if (record.getStatus() != 1) {
            throw new BusinessException("砍价尚未成功，无法下单");
        }

        BargainActivity activity = bargainActivityMapper.selectById(record.getActivityId());
        if (activity == null) {
            throw new BusinessException("砍价活动不存在");
        }

        Product product = productMapper.selectById(activity.getProductId());
        if (product == null) {
            throw new BusinessException("关联商品不存在");
        }

        // 检查库存
        if (product.getStock() <= 0) {
            throw new BusinessException("商品库存不足");
        }

        // 生成订单号
        String orderNo = "B" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + ThreadLocalRandom.current().nextInt(100000, 999999);

        // 创建订单
        OrderInfo order = new OrderInfo();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setTotalPrice(record.getCurrentPrice());
        order.setPayPrice(record.getCurrentPrice());
        order.setFreightPrice(BigDecimal.ZERO);
        order.setStatus(0); // 待付款
        order.setRemark("砍价订单");
        orderInfoMapper.insert(order);

        // 创建订单商品
        OrderProduct orderProduct = new OrderProduct();
        orderProduct.setOrderId(order.getId());
        orderProduct.setProductId(product.getId());
        orderProduct.setProductName(product.getName());
        orderProduct.setProductImage(product.getImage());
        orderProduct.setPrice(product.getPrice());
        orderProduct.setPayPrice(record.getCurrentPrice());
        orderProduct.setQuantity(1);
        orderProduct.setCreateTime(LocalDateTime.now());
        orderProductMapper.insert(orderProduct);

        // 扣减活动库存
        if (activity.getStock() != null && activity.getStock() > 0) {
            activity.setStock(activity.getStock() - 1);
            bargainActivityMapper.updateById(activity);
        }

        log.info("砍价订单创建成功，userId: {}, recordId: {}, orderNo: {}, 价格: {}",
                userId, recordId, orderNo, record.getCurrentPrice());
        return order;
    }

    /**
     * 用户的砍价记录列表
     *
     * @param userId    用户ID
     * @param pageParam 分页参数
     * @param status    状态（可选：0进行中/1已成功/2已结束）
     * @return 砍价记录列表
     */
    public Page<Map<String, Object>> getMyBargainList(Long userId, PageParam pageParam, Integer status) {
        LambdaQueryWrapper<BargainRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BargainRecord::getUserId, userId);
        if (status != null) {
            wrapper.eq(BargainRecord::getStatus, status);
        }
        wrapper.orderByDesc(BargainRecord::getCreateTime);
        Page<BargainRecord> recordPage = bargainRecordMapper.selectPage(
                new Page<>(pageParam.getPageNum(), pageParam.getPageSize()), wrapper);

        Page<Map<String, Object>> resultPage = new Page<>(
                recordPage.getCurrent(), recordPage.getSize(), recordPage.getTotal());
        List<Map<String, Object>> records = new ArrayList<>();
        for (BargainRecord record : recordPage.getRecords()) {
            Map<String, Object> map = new LinkedHashMap<>();
            BargainActivity activity = bargainActivityMapper.selectById(record.getActivityId());
            Product product = activity != null ? productMapper.selectById(activity.getProductId()) : null;
            map.put("record", record);
            map.put("activity", activity);
            map.put("product", product);
            records.add(map);
        }
        resultPage.setRecords(records);
        return resultPage;
    }

    /**
     * 生成指定范围内的随机BigDecimal
     */
    private BigDecimal randomBigDecimal(BigDecimal min, BigDecimal max) {
        if (min.compareTo(max) >= 0) {
            return min;
        }
        double minVal = min.doubleValue();
        double maxVal = max.doubleValue();
        double randomVal = minVal + ThreadLocalRandom.current().nextDouble() * (maxVal - minVal);
        return BigDecimal.valueOf(randomVal).setScale(2, RoundingMode.HALF_UP);
    }
}