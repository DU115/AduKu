package com.unionbiz.common.cache;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.concurrent.TimeUnit;

/**
 * Redis缓存业务服务
 * <p>封装商品缓存、用户信息缓存、系统配置缓存、管理员缓存等高频缓存操作</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Component
public class CacheService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    public CacheService(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
    }

    // ==================== 通用缓存操作 ====================

    /**
     * 设置缓存（带过期时间，秒）
     *
     * @param key     缓存Key
     * @param value   缓存值
     * @param seconds 过期时间（秒）
     */
    public void set(String key, Object value, long seconds) {
        redisTemplate.opsForValue().set(key, value, seconds, TimeUnit.SECONDS);
    }

    /**
     * 获取缓存
     *
     * @param key 缓存Key
     * @return 缓存值
     */
    public Object get(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    /**
     * 删除缓存
     *
     * @param key 缓存Key
     */
    public void delete(String key) {
        redisTemplate.delete(key);
    }

    /**
     * 批量删除缓存
     *
     * @param keys 缓存Key集合
     */
    public void delete(Collection<String> keys) {
        redisTemplate.delete(keys);
    }

    /**
     * 判断Key是否存在
     *
     * @param key 缓存Key
     * @return 是否存在
     */
    public boolean hasKey(String key) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    /**
     * 设置过期时间
     *
     * @param key     缓存Key
     * @param seconds 过期时间（秒）
     */
    public void expire(String key, long seconds) {
        redisTemplate.expire(key, seconds, TimeUnit.SECONDS);
    }

    /**
     * 自增操作（用于库存扣减等场景）
     *
     * @param key   缓存Key
     * @param delta 增量
     * @return 自增后的值
     */
    public Long increment(String key, long delta) {
        return redisTemplate.opsForValue().increment(key, delta);
    }

    // ==================== 用户信息缓存 ====================

    /**
     * 缓存用户信息
     *
     * @param userId 用户ID
     * @param user   用户对象
     */
    public void cacheUser(Long userId, Object user) {
        String key = CacheConstants.USER_PREFIX + userId;
        set(key, user, CacheConstants.USER_EXPIRE);
        log.debug("缓存用户信息，userId: {}", userId);
    }

    /**
     * 获取缓存的用户信息
     *
     * @param userId 用户ID
     * @param clazz  目标类型
     * @param <T>    泛型
     * @return 用户对象，不存在返回null
     */
    public <T> T getCachedUser(Long userId, Class<T> clazz) {
        String key = CacheConstants.USER_PREFIX + userId;
        Object value = get(key);
        if (value == null) {
            return null;
        }
        return convertValue(value, clazz);
    }

    /**
     * 删除用户缓存
     *
     * @param userId 用户ID
     */
    public void evictUser(Long userId) {
        String key = CacheConstants.USER_PREFIX + userId;
        delete(key);
        log.debug("清除用户缓存，userId: {}", userId);
    }

    // ==================== 管理员信息缓存 ====================

    /**
     * 缓存管理员信息
     *
     * @param adminId 管理员ID
     * @param admin   管理员对象
     */
    public void cacheAdmin(Long adminId, Object admin) {
        String key = CacheConstants.ADMIN_PREFIX + adminId;
        set(key, admin, CacheConstants.ADMIN_EXPIRE);
        log.debug("缓存管理员信息，adminId: {}", adminId);
    }

    /**
     * 获取缓存的管理员信息
     *
     * @param adminId 管理员ID
     * @param clazz   目标类型
     * @param <T>     泛型
     * @return 管理员对象，不存在返回null
     */
    public <T> T getCachedAdmin(Long adminId, Class<T> clazz) {
        String key = CacheConstants.ADMIN_PREFIX + adminId;
        Object value = get(key);
        if (value == null) {
            return null;
        }
        return convertValue(value, clazz);
    }

    /**
     * 删除管理员缓存
     *
     * @param adminId 管理员ID
     */
    public void evictAdmin(Long adminId) {
        String key = CacheConstants.ADMIN_PREFIX + adminId;
        delete(key);
        log.debug("清除管理员缓存，adminId: {}", adminId);
    }

    // ==================== 商品缓存 ====================

    /**
     * 缓存商品信息
     *
     * @param productId 商品ID
     * @param product   商品对象
     */
    public void cacheProduct(Long productId, Object product) {
        String key = CacheConstants.PRODUCT_PREFIX + productId;
        set(key, product, CacheConstants.PRODUCT_EXPIRE);
        log.debug("缓存商品信息，productId: {}", productId);
    }

    /**
     * 获取缓存的商品信息
     *
     * @param productId 商品ID
     * @param clazz     目标类型
     * @param <T>       泛型
     * @return 商品对象，不存在返回null
     */
    public <T> T getCachedProduct(Long productId, Class<T> clazz) {
        String key = CacheConstants.PRODUCT_PREFIX + productId;
        Object value = get(key);
        if (value == null) {
            return null;
        }
        return convertValue(value, clazz);
    }

    /**
     * 删除商品缓存
     *
     * @param productId 商品ID
     */
    public void evictProduct(Long productId) {
        String key = CacheConstants.PRODUCT_PREFIX + productId;
        delete(key);
        log.debug("清除商品缓存，productId: {}", productId);
    }

    // ==================== 商品库存缓存 ====================

    /**
     * 缓存商品库存
     *
     * @param productId 商品ID
     * @param stock     库存数量
     */
    public void cacheStock(Long productId, Integer stock) {
        String key = CacheConstants.STOCK_PREFIX + productId;
        set(key, stock, CacheConstants.PRODUCT_EXPIRE);
    }

    /**
     * 获取缓存的商品库存
     *
     * @param productId 商品ID
     * @return 库存数量，不存在返回null
     */
    public Integer getCachedStock(Long productId) {
        String key = CacheConstants.STOCK_PREFIX + productId;
        Object value = get(key);
        return value != null ? Integer.parseInt(value.toString()) : null;
    }

    /**
     * 预扣库存（原子递减操作）
     *
     * @param productId 商品ID
     * @param quantity  扣减数量
     * @return 剩余库存，如果扣减后小于0则返回null表示库存不足
     */
    public Long decrementStock(Long productId, long quantity) {
        String key = CacheConstants.STOCK_PREFIX + productId;
        Long remaining = increment(key, -quantity);
        if (remaining != null && remaining < 0) {
            // 库存不足，回滚
            increment(key, quantity);
            return null;
        }
        return remaining;
    }

    /**
     * 恢复库存
     *
     * @param productId 商品ID
     * @param quantity  恢复数量
     */
    public void restoreStock(Long productId, long quantity) {
        String key = CacheConstants.STOCK_PREFIX + productId;
        increment(key, quantity);
    }

    /**
     * 删除商品库存缓存
     *
     * @param productId 商品ID
     */
    public void evictStock(Long productId) {
        String key = CacheConstants.STOCK_PREFIX + productId;
        delete(key);
    }

    // ==================== 系统配置缓存 ====================

    /**
     * 缓存系统配置
     *
     * @param key   配置键
     * @param value 配置值
     */
    public void cacheConfig(String key, String value) {
        String cacheKey = CacheConstants.CONFIG_PREFIX + key;
        set(cacheKey, value, CacheConstants.CONFIG_EXPIRE);
    }

    /**
     * 获取缓存的系统配置
     *
     * @param key 配置键
     * @return 配置值，不存在返回null
     */
    public String getCachedConfig(String key) {
        String cacheKey = CacheConstants.CONFIG_PREFIX + key;
        Object value = get(cacheKey);
        return value != null ? value.toString() : null;
    }

    /**
     * 清除所有系统配置缓存
     */
    public void evictAllConfig() {
        Collection<String> keys = redisTemplate.keys(CacheConstants.CONFIG_PREFIX + "*");
        if (keys != null && !keys.isEmpty()) {
            delete(keys);
            log.info("清除所有系统配置缓存，共{}条", keys.size());
        }
    }

    /**
     * 删除指定系统配置缓存
     *
     * @param key 配置键
     */
    public void evictConfig(String key) {
        String cacheKey = CacheConstants.CONFIG_PREFIX + key;
        delete(cacheKey);
    }

    // ==================== Token缓存 ====================

    /**
     * 缓存用户Token
     *
     * @param userId 用户ID
     * @param token  Token值
     */
    public void cacheToken(Long userId, String token) {
        String key = CacheConstants.TOKEN_PREFIX + userId;
        set(key, token, CacheConstants.TOKEN_EXPIRE);
    }

    /**
     * 获取缓存的Token
     *
     * @param userId 用户ID
     * @return Token值
     */
    public String getCachedToken(Long userId) {
        String key = CacheConstants.TOKEN_PREFIX + userId;
        Object value = get(key);
        return value != null ? value.toString() : null;
    }

    /**
     * 删除Token缓存
     *
     * @param userId 用户ID
     */
    public void evictToken(Long userId) {
        String key = CacheConstants.TOKEN_PREFIX + userId;
        delete(key);
    }

    // ==================== 分类树缓存 ====================

    /**
     * 缓存商品分类树
     *
     * @param treeData 分类树数据
     */
    public void cacheCategoryTree(Object treeData) {
        set(CacheConstants.CATEGORY_TREE, treeData, CacheConstants.CATEGORY_TREE_EXPIRE);
    }

    /**
     * 获取缓存的商品分类树
     *
     * @param clazz 目标类型
     * @param <T>   泛型
     * @return 分类树数据
     */
    public <T> T getCachedCategoryTree(Class<T> clazz) {
        Object value = get(CacheConstants.CATEGORY_TREE);
        if (value == null) {
            return null;
        }
        return convertValue(value, clazz);
    }

    /**
     * 清除分类树缓存
     */
    public void evictCategoryTree() {
        delete(CacheConstants.CATEGORY_TREE);
        log.debug("清除分类树缓存");
    }

    // ==================== 物流公司列表缓存 ====================

    /**
     * 缓存物流公司列表
     *
     * @param listData 物流公司列表数据
     */
    public void cacheExpressList(Object listData) {
        set(CacheConstants.EXPRESS_LIST, listData, CacheConstants.EXPRESS_LIST_EXPIRE);
    }

    /**
     * 获取缓存的物流公司列表
     *
     * @param clazz 目标类型
     * @param <T>   泛型
     * @return 物流公司列表
     */
    public <T> T getCachedExpressList(Class<T> clazz) {
        Object value = get(CacheConstants.EXPRESS_LIST);
        if (value == null) {
            return null;
        }
        return convertValue(value, clazz);
    }

    /**
     * 清除物流公司列表缓存
     */
    public void evictExpressList() {
        delete(CacheConstants.EXPRESS_LIST);
        log.debug("清除物流公司列表缓存");
    }

    // ==================== 配置分类缓存 ====================

    /**
     * 缓存配置分类
     *
     * @param categoryId 分类ID
     * @param category   分类数据
     */
    public void cacheConfigCategory(Long categoryId, Object category) {
        String key = CacheConstants.CONFIG_CATEGORY_PREFIX + categoryId;
        set(key, category, CacheConstants.CONFIG_CATEGORY_EXPIRE);
    }

    /**
     * 获取缓存的配置分类
     *
     * @param categoryId 分类ID
     * @param clazz      目标类型
     * @param <T>        泛型
     * @return 分类数据
     */
    public <T> T getCachedConfigCategory(Long categoryId, Class<T> clazz) {
        String key = CacheConstants.CONFIG_CATEGORY_PREFIX + categoryId;
        Object value = get(key);
        if (value == null) {
            return null;
        }
        return convertValue(value, clazz);
    }

    /**
     * 删除配置分类缓存
     *
     * @param categoryId 分类ID
     */
    public void evictConfigCategory(Long categoryId) {
        String key = CacheConstants.CONFIG_CATEGORY_PREFIX + categoryId;
        delete(key);
    }

    /**
     * 清除所有配置分类缓存
     */
    public void evictAllConfigCategory() {
        Collection<String> keys = redisTemplate.keys(CacheConstants.CONFIG_CATEGORY_PREFIX + "*");
        if (keys != null && !keys.isEmpty()) {
            delete(keys);
            log.debug("清除所有配置分类缓存，共{}条", keys.size());
        }
    }

    // ==================== 组合数据缓存 ====================

    /**
     * 缓存组合数据
     *
     * @param groupId 组合数据ID
     * @param group   组合数据内容
     */
    public void cacheConfigGroup(Long groupId, Object group) {
        String key = CacheConstants.CONFIG_GROUP_PREFIX + groupId;
        set(key, group, CacheConstants.CONFIG_GROUP_EXPIRE);
    }

    /**
     * 获取缓存的组合数据
     *
     * @param groupId 组合数据ID
     * @param clazz   目标类型
     * @param <T>     泛型
     * @return 组合数据
     */
    public <T> T getCachedConfigGroup(Long groupId, Class<T> clazz) {
        String key = CacheConstants.CONFIG_GROUP_PREFIX + groupId;
        Object value = get(key);
        if (value == null) {
            return null;
        }
        return convertValue(value, clazz);
    }

    /**
     * 删除组合数据缓存
     *
     * @param groupId 组合数据ID
     */
    public void evictConfigGroup(Long groupId) {
        String key = CacheConstants.CONFIG_GROUP_PREFIX + groupId;
        delete(key);
    }

    // ==================== 内部工具方法 ====================

    /**
     * 类型转换
     */
    private <T> T convertValue(Object value, Class<T> clazz) {
        try {
            String json = objectMapper.writeValueAsString(value);
            return objectMapper.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            log.error("Redis缓存值类型转换失败", e);
            return null;
        }
    }

    /**
     * 类型转换（泛型类型）
     */
    public <T> T convertValue(Object value, TypeReference<T> typeRef) {
        try {
            String json = objectMapper.writeValueAsString(value);
            return objectMapper.readValue(json, typeRef);
        } catch (JsonProcessingException e) {
            log.error("Redis缓存值类型转换失败", e);
            return null;
        }
    }
}