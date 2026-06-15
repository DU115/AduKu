package com.unionbiz.service.marketing.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.marketing.entity.SeckillActivity;
import com.unionbiz.service.marketing.entity.SeckillProduct;
import com.unionbiz.service.marketing.mapper.SeckillActivityMapper;
import com.unionbiz.service.marketing.mapper.SeckillProductMapper;
import com.unionbiz.service.product.entity.Product;
import com.unionbiz.service.product.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 秒杀活动服务层
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SeckillService extends ServiceImpl<SeckillActivityMapper, SeckillActivity> {

    private final SeckillProductMapper seckillProductMapper;
    private final ProductMapper productMapper;

    /**
     * 分页查询秒杀活动列表（含关联的秒杀商品信息）
     */
    public Page<Map<String, Object>> getPage(PageParam pageParam, String name, Integer status) {
        LambdaQueryWrapper<SeckillActivity> wrapper = new LambdaQueryWrapper<>();
        if (name != null && !name.isBlank()) {
            wrapper.like(SeckillActivity::getName, name);
        }
        if (status != null) {
            wrapper.eq(SeckillActivity::getStatus, status);
        }
        wrapper.orderByDesc(SeckillActivity::getCreateTime);
        Page<SeckillActivity> activityPage = page(
                new Page<>(pageParam.getPageNum(), pageParam.getPageSize()), wrapper);

        List<SeckillActivity> activities = activityPage.getRecords();
        if (activities.isEmpty()) {
            Page<Map<String, Object>> emptyPage = new Page<>(activityPage.getCurrent(), activityPage.getSize(), 0);
            emptyPage.setRecords(Collections.emptyList());
            return emptyPage;
        }

        // 批量查询关联的秒杀商品
        List<Long> activityIds = activities.stream().map(SeckillActivity::getId).toList();
        List<SeckillProduct> allProducts = seckillProductMapper.selectList(
                new LambdaQueryWrapper<SeckillProduct>()
                        .in(SeckillProduct::getActivityId, activityIds));

        // 批量查询商品基本信息
        Set<Long> productIds = allProducts.stream()
                .map(SeckillProduct::getProductId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, Product> productMap = new HashMap<>();
        if (!productIds.isEmpty()) {
            List<Product> products = productMapper.selectBatchIds(productIds);
            productMap = products.stream().collect(Collectors.toMap(Product::getId, p -> p));
        }

        // 按活动ID分组秒杀商品
        Map<Long, List<SeckillProduct>> productGroupMap = allProducts.stream()
                .collect(Collectors.groupingBy(SeckillProduct::getActivityId));
        Map<Long, Product> finalProductMap = productMap;

        // 组装返回数据
        List<Map<String, Object>> records = new ArrayList<>();
        for (SeckillActivity activity : activities) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", activity.getId());
            map.put("name", activity.getName());
            map.put("startTime", activity.getStartTime());
            map.put("endTime", activity.getEndTime());
            map.put("banner", activity.getBanner());
            map.put("sort", activity.getSort());
            map.put("status", activity.getStatus());
            map.put("createTime", activity.getCreateTime());

            // 关联秒杀商品（含商品名称、图片等）
            List<SeckillProduct> spList = productGroupMap.getOrDefault(activity.getId(), Collections.emptyList());
            List<Map<String, Object>> productList = new ArrayList<>();
            for (SeckillProduct sp : spList) {
                Map<String, Object> spMap = new LinkedHashMap<>();
                spMap.put("id", sp.getId());
                spMap.put("productId", sp.getProductId());
                spMap.put("seckillPrice", sp.getSeckillPrice());
                spMap.put("seckillStock", sp.getSeckillStock());
                spMap.put("sort", sp.getSort());
                spMap.put("status", sp.getStatus());
                Product product = finalProductMap.get(sp.getProductId());
                if (product != null) {
                    spMap.put("productName", product.getName());
                    spMap.put("productImage", product.getImage());
                    spMap.put("originalPrice", product.getPrice());
                }
                productList.add(spMap);
            }
            map.put("products", productList);
            records.add(map);
        }

        Page<Map<String, Object>> resultPage = new Page<>(activityPage.getCurrent(), activityPage.getSize(), activityPage.getTotal());
        resultPage.setRecords(records);
        return resultPage;
    }

    /**
     * 新增秒杀活动
     */
    public void addActivity(SeckillActivity activity) {
        save(activity);
        log.info("新增秒杀活动成功，activityId: {}", activity.getId());
    }

    /**
     * 修改秒杀活动
     */
    public void updateActivity(SeckillActivity activity) {
        if (activity.getId() == null) {
            throw new BusinessException("活动ID不能为空");
        }
        updateById(activity);
        log.info("修改秒杀活动成功，activityId: {}", activity.getId());
    }

    /**
     * 删除秒杀活动（同时删除关联的秒杀商品）
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteActivity(Long id) {
        removeById(id);
        seckillProductMapper.delete(
                new LambdaQueryWrapper<SeckillProduct>()
                        .eq(SeckillProduct::getActivityId, id));
        log.info("删除秒杀活动成功，activityId: {}", id);
    }

    /**
     * 获取活动详情（含秒杀商品列表）
     */
    public Map<String, Object> getActivityDetail(Long activityId) {
        SeckillActivity activity = getById(activityId);
        if (activity == null) {
            throw new BusinessException("秒杀活动不存在");
        }

        List<SeckillProduct> products = seckillProductMapper.selectList(
                new LambdaQueryWrapper<SeckillProduct>()
                        .eq(SeckillProduct::getActivityId, activityId));

        Set<Long> productIds = products.stream()
                .map(SeckillProduct::getProductId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, Product> productMap = new HashMap<>();
        if (!productIds.isEmpty()) {
            productMap = productMapper.selectBatchIds(productIds).stream()
                    .collect(Collectors.toMap(Product::getId, p -> p));
        }

        List<Map<String, Object>> productList = new ArrayList<>();
        for (SeckillProduct sp : products) {
            Map<String, Object> spMap = new LinkedHashMap<>();
            spMap.put("id", sp.getId());
            spMap.put("productId", sp.getProductId());
            spMap.put("seckillPrice", sp.getSeckillPrice());
            spMap.put("seckillStock", sp.getSeckillStock());
            spMap.put("sort", sp.getSort());
            spMap.put("status", sp.getStatus());
            Product product = productMap.get(sp.getProductId());
            if (product != null) {
                spMap.put("productName", product.getName());
                spMap.put("productImage", product.getImage());
                spMap.put("originalPrice", product.getPrice());
            }
            productList.add(spMap);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("activity", activity);
        result.put("products", productList);
        return result;
    }

    // ==================== 秒杀商品管理 ====================

    /**
     * 查询活动下的秒杀商品列表
     */
    public List<Map<String, Object>> getSeckillProducts(Long activityId) {
        List<SeckillProduct> products = seckillProductMapper.selectList(
                new LambdaQueryWrapper<SeckillProduct>()
                        .eq(SeckillProduct::getActivityId, activityId)
                        .orderByAsc(SeckillProduct::getSort));

        Set<Long> productIds = products.stream()
                .map(SeckillProduct::getProductId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, Product> productMap = new HashMap<>();
        if (!productIds.isEmpty()) {
            productMap = productMapper.selectBatchIds(productIds).stream()
                    .collect(Collectors.toMap(Product::getId, p -> p));
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (SeckillProduct sp : products) {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", sp.getId());
            map.put("activityId", sp.getActivityId());
            map.put("productId", sp.getProductId());
            map.put("seckillPrice", sp.getSeckillPrice());
            map.put("seckillStock", sp.getSeckillStock());
            map.put("sort", sp.getSort());
            map.put("status", sp.getStatus());
            Product product = productMap.get(sp.getProductId());
            if (product != null) {
                map.put("productName", product.getName());
                map.put("productImage", product.getImage());
                map.put("originalPrice", product.getPrice());
            }
            result.add(map);
        }
        return result;
    }

    /**
     * 新增秒杀商品
     */
    public void addSeckillProduct(SeckillProduct seckillProduct) {
        if (seckillProduct.getActivityId() == null) {
            throw new BusinessException("活动ID不能为空");
        }
        if (seckillProduct.getProductId() == null) {
            throw new BusinessException("商品ID不能为空");
        }
        seckillProductMapper.insert(seckillProduct);
        log.info("新增秒杀商品成功，activityId: {}, productId: {}", seckillProduct.getActivityId(), seckillProduct.getProductId());
    }

    /**
     * 修改秒杀商品
     */
    public void updateSeckillProduct(SeckillProduct seckillProduct) {
        if (seckillProduct.getId() == null) {
            throw new BusinessException("秒杀商品ID不能为空");
        }
        seckillProductMapper.updateById(seckillProduct);
        log.info("修改秒杀商品成功，seckillProductId: {}", seckillProduct.getId());
    }

    /**
     * 删除秒杀商品
     */
    public void deleteSeckillProduct(Long id) {
        seckillProductMapper.deleteById(id);
        log.info("删除秒杀商品成功，seckillProductId: {}", id);
    }
}
