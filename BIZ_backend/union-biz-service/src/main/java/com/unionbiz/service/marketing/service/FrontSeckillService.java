package com.unionbiz.service.marketing.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.unionbiz.common.cache.CacheConstants;
import com.unionbiz.common.cache.CacheService;
import com.unionbiz.common.dto.PageParam;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.marketing.entity.SeckillActivity;
import com.unionbiz.service.marketing.entity.SeckillProduct;
import com.unionbiz.service.marketing.mapper.SeckillActivityMapper;
import com.unionbiz.service.marketing.mapper.SeckillProductMapper;
import com.unionbiz.service.order.entity.OrderInfo;
import com.unionbiz.service.order.entity.OrderProduct;
import com.unionbiz.service.order.mapper.OrderInfoMapper;
import com.unionbiz.service.order.mapper.OrderProductMapper;
import com.unionbiz.service.product.entity.Product;
import com.unionbiz.service.product.mapper.ProductMapper;
import com.unionbiz.service.user.entity.User;
import com.unionbiz.service.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 前台秒杀服务层
 * <p>秒杀商品列表、秒杀抢购（Redis Lua脚本预扣库存+防重复抢购+异步下单）</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FrontSeckillService {

    private final SeckillActivityMapper seckillActivityMapper;
    private final SeckillProductMapper seckillProductMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;
    private final OrderInfoMapper orderInfoMapper;
    private final OrderProductMapper orderProductMapper;
    private final CacheService cacheService;
    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 秒杀Lua脚本：原子性库存扣减 + 防重复抢购
     * KEYS[1] = seckill_stock:{seckillProductId}  秒杀商品库存
     * KEYS[2] = seckill_bought:{seckillProductId}:{userId}  用户已购标记
     * ARGV[1] = 扣减数量（1）
     * 返回值：1=成功，0=库存不足，-1=已抢购过
     */
    private static final String SECKILL_LUA = """
            local stock = tonumber(redis.call('get', KEYS[1]))
            if stock == nil then return 0 end
            if stock < tonumber(ARGV[1]) then return 0 end
            if redis.call('sismember', KEYS[2], '1') == 1 then return -1 end
            redis.call('decrby', KEYS[1], ARGV[1])
            redis.call('sadd', KEYS[2], '1')
            return 1
            """;

    /**
     * 预热秒杀库存到Redis
     * <p>在活动开始前将秒杀商品库存写入Redis</p>
     *
     * @param seckillProductId 秒杀商品ID
     */
    public void warmUpStock(Long seckillProductId) {
        SeckillProduct sp = seckillProductMapper.selectById(seckillProductId);
        if (sp == null) {
            throw new BusinessException("秒杀商品不存在");
        }
        String stockKey = CacheConstants.SECKILL_STOCK_PREFIX + seckillProductId;
        cacheService.set(stockKey, sp.getSeckillStock(), CacheConstants.SECKILL_STOCK_EXPIRE);
        log.info("预热秒杀库存成功，seckillProductId: {}, stock: {}", seckillProductId, sp.getSeckillStock());
    }

    /**
     * 批量预热所有进行中活动的秒杀库存
     */
    public void warmUpAllActiveStock() {
        List<SeckillActivity> activities = seckillActivityMapper.selectList(
                new LambdaQueryWrapper<SeckillActivity>()
                        .eq(SeckillActivity::getStatus, 1));
        for (SeckillActivity activity : activities) {
            List<SeckillProduct> products = seckillProductMapper.selectList(
                    new LambdaQueryWrapper<SeckillProduct>()
                            .eq(SeckillProduct::getActivityId, activity.getId())
                            .eq(SeckillProduct::getStatus, 1));
            for (SeckillProduct sp : products) {
                String stockKey = CacheConstants.SECKILL_STOCK_PREFIX + sp.getId();
                cacheService.set(stockKey, sp.getSeckillStock(), CacheConstants.SECKILL_STOCK_EXPIRE);
            }
        }
        log.info("批量预热秒杀库存完成，活动数: {}", activities.size());
    }

    /**
     * 获取秒杀商品列表（当前正在进行的活动商品）
     *
     * @param pageParam 分页参数
     * @return 秒杀商品列表（含活动信息）
     */
    public Page<Map<String, Object>> getSeckillProductList(PageParam pageParam) {
        LocalDateTime now = LocalDateTime.now();

        // 查询进行中的活动
        List<SeckillActivity> activities = seckillActivityMapper.selectList(
                new LambdaQueryWrapper<SeckillActivity>()
                        .eq(SeckillActivity::getStatus, 1)
                        .le(SeckillActivity::getStartTime, now)
                        .ge(SeckillActivity::getEndTime, now));

        if (activities.isEmpty()) {
            return new Page<>(pageParam.getPageNum(), pageParam.getPageSize());
        }

        List<Long> activityIds = activities.stream().map(SeckillActivity::getId).toList();

        // 查询活动关联的秒杀商品（分页）
        LambdaQueryWrapper<SeckillProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(SeckillProduct::getActivityId, activityIds);
        wrapper.eq(SeckillProduct::getStatus, 1);
        wrapper.orderByAsc(SeckillProduct::getSort);
        Page<SeckillProduct> spPage = seckillProductMapper.selectPage(
                new Page<>(pageParam.getPageNum(), pageParam.getPageSize()), wrapper);

        // 组装返回数据
        Map<Long, SeckillActivity> activityMap = new HashMap<>();
        for (SeckillActivity a : activities) {
            activityMap.put(a.getId(), a);
        }

        Page<Map<String, Object>> resultPage = new Page<>(spPage.getCurrent(), spPage.getSize(), spPage.getTotal());
        List<Map<String, Object>> records = new ArrayList<>();
        for (SeckillProduct sp : spPage.getRecords()) {
            Map<String, Object> map = new LinkedHashMap<>();
            Product product = productMapper.selectById(sp.getProductId());
            // 扁平化字段，便于前端直接使用
            map.put("id", sp.getId());
            map.put("seckillProductId", sp.getId());
            map.put("activityId", sp.getActivityId());
            if (product != null) {
                map.put("productId", product.getId());
                map.put("name", product.getName());
                map.put("productName", product.getName());
                map.put("image", product.getImage());
                map.put("productImage", product.getImage());
                map.put("price", product.getPrice());
            }
            map.put("seckillPrice", sp.getSeckillPrice());
            map.put("seckillStock", sp.getSeckillStock());
            map.put("sort", sp.getSort());
            // 从Redis获取剩余库存
            String stockKey = CacheConstants.SECKILL_STOCK_PREFIX + sp.getId();
            Object cachedStock = cacheService.get(stockKey);
            int remainStock = cachedStock != null ? Integer.parseInt(cachedStock.toString()) : sp.getSeckillStock();
            map.put("remainStock", remainStock);
            map.put("stock", remainStock);
            map.put("activity", activityMap.get(sp.getActivityId()));
            records.add(map);
        }
        resultPage.setRecords(records);
        return resultPage;
    }

    /**
     * 秒杀抢购
     * <p>Redis Lua脚本原子操作：扣减库存 + 防重复抢购</p>
     * <p>成功后创建秒杀订单</p>
     *
     * @param userId          用户ID
     * @param seckillProductId 秒杀商品ID
     * @return 秒杀订单信息
     */
    @Transactional(rollbackFor = Exception.class)
    public OrderInfo seckillBuy(Long userId, Long seckillProductId) {
        // 1. 校验秒杀商品
        SeckillProduct sp = seckillProductMapper.selectById(seckillProductId);
        if (sp == null || sp.getStatus() != 1) {
            throw new BusinessException("秒杀商品不存在或已下架");
        }

        // 2. 校验活动时间
        SeckillActivity activity = seckillActivityMapper.selectById(sp.getActivityId());
        if (activity == null || activity.getStatus() != 1) {
            throw new BusinessException("秒杀活动不存在或已关闭");
        }
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(activity.getStartTime()) || now.isAfter(activity.getEndTime())) {
            throw new BusinessException("秒杀活动未开始或已结束");
        }

        // 3. 检查Redis库存是否已预热
        String stockKey = CacheConstants.SECKILL_STOCK_PREFIX + seckillProductId;
        if (!cacheService.hasKey(stockKey)) {
            // 降级：预热库存
            warmUpStock(seckillProductId);
        }

        // 4. Lua脚本原子扣减库存 + 防重复抢购
        String boughtKey = CacheConstants.SECKILL_BOUGHT_PREFIX + seckillProductId + ":" + userId;
        DefaultRedisScript<Long> script = new DefaultRedisScript<>(SECKILL_LUA, Long.class);
        Long result = redisTemplate.execute(script, List.of(stockKey, boughtKey), 1);

        if (result == null || result == 0) {
            throw new BusinessException("秒杀商品已售罄");
        }
        if (result == -1) {
            throw new BusinessException("您已参与过此秒杀，请勿重复抢购");
        }

        // 5. 扣减数据库库存
        int updated = seckillProductMapper.update(null,
                new LambdaUpdateWrapper<SeckillProduct>()
                        .eq(SeckillProduct::getId, seckillProductId)
                        .gt(SeckillProduct::getSeckillStock, 0)
                        .setSql("seckill_stock = seckill_stock - 1"));
        if (updated == 0) {
            throw new BusinessException("秒杀库存不足");
        }

        // 6. 创建秒杀订单
        OrderInfo order = createSeckillOrder(userId, sp);
        log.info("秒杀抢购成功，userId: {}, seckillProductId: {}, orderNo: {}", userId, seckillProductId, order.getOrderNo());
        return order;
    }

    /**
     * 创建秒杀订单
     */
    private OrderInfo createSeckillOrder(Long userId, SeckillProduct sp) {
        Product product = productMapper.selectById(sp.getProductId());
        if (product == null) {
            throw new BusinessException("关联商品不存在");
        }

        // 生成订单号
        String orderNo = generateOrderNo();

        // 创建订单
        OrderInfo order = new OrderInfo();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setTotalPrice(sp.getSeckillPrice());
        order.setPayPrice(sp.getSeckillPrice());
        order.setFreightPrice(BigDecimal.ZERO);
        order.setStatus(0); // 待付款
        order.setRemark("秒杀订单");
        orderInfoMapper.insert(order);

        // 创建订单商品
        OrderProduct orderProduct = new OrderProduct();
        orderProduct.setOrderId(order.getId());
        orderProduct.setProductId(product.getId());
        orderProduct.setProductName(product.getName());
        orderProduct.setProductImage(product.getImage());
        orderProduct.setPrice(product.getPrice());
        orderProduct.setPayPrice(sp.getSeckillPrice());
        orderProduct.setQuantity(1);
        orderProduct.setCreateTime(LocalDateTime.now());
        orderProductMapper.insert(orderProduct);

        return order;
    }

    /**
     * 获取秒杀商品详情
     *
     * @param seckillProductId 秒杀商品ID
     * @param userId           用户ID（用于判断是否已抢购）
     * @return 秒杀商品详情
     */
    public Map<String, Object> getSeckillDetail(Long seckillProductId, Long userId) {
        SeckillProduct sp = seckillProductMapper.selectById(seckillProductId);
        if (sp == null) {
            throw new BusinessException("秒杀商品不存在");
        }

        Product product = productMapper.selectById(sp.getProductId());
        SeckillActivity activity = seckillActivityMapper.selectById(sp.getActivityId());

        // 获取剩余库存
        String stockKey = CacheConstants.SECKILL_STOCK_PREFIX + seckillProductId;
        Object cachedStock = cacheService.get(stockKey);
        int remainStock = cachedStock != null ? Integer.parseInt(cachedStock.toString()) : sp.getSeckillStock();

        // 判断用户是否已抢购
        boolean bought = false;
        if (userId != null) {
            String boughtKey = CacheConstants.SECKILL_BOUGHT_PREFIX + seckillProductId + ":" + userId;
            bought = cacheService.hasKey(boughtKey);
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("seckillProduct", sp);
        result.put("product", product);
        result.put("activity", activity);
        result.put("remainStock", remainStock);
        result.put("bought", bought);
        return result;
    }

    /**
     * 生成订单号：时间戳 + 6位随机数
     */
    private String generateOrderNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = ThreadLocalRandom.current().nextInt(100000, 999999);
        return "S" + timestamp + random;
    }
}