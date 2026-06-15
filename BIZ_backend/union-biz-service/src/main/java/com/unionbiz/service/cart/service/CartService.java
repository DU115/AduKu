package com.unionbiz.service.cart.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.unionbiz.common.cache.CacheConstants;
import com.unionbiz.common.cache.CacheService;
import com.unionbiz.common.exception.BusinessException;
import com.unionbiz.service.cart.entity.Cart;
import com.unionbiz.service.cart.mapper.CartMapper;
import com.unionbiz.service.product.entity.Product;
import com.unionbiz.service.product.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal ;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 购物车业务服务层
 * <p>使用Redis Hash + MySQL双重存储，提升读取性能</p>
 *
 * @author UnionBiz Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CartService {

    private final CartMapper cartMapper;
    private final ProductMapper productMapper;
    private final CacheService cacheService;
    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * 获取购物车列表
     *
     * @param userId 用户ID
     * @return 购物车列表
     */
    public List<Cart> getCartList(Long userId) {
        List<Cart> cartList = cartMapper.selectList(
                new LambdaQueryWrapper<Cart>()
                        .eq(Cart::getUserId, userId)
                        .orderByDesc(Cart::getCreateTime));

        // 刷新商品最新价格和库存状态
        for (Cart cart : cartList) {
            Product product = productMapper.selectById(cart.getProductId());
            if (product != null && product.getIsShow() == 1 && product.getDelFlag() == 0) {
                cart.setPrice(product.getPrice());
                cart.setProductName(product.getName());
            }
        }
        return cartList;
    }

    /**
     * 添加购物车
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @param skuId     SKU ID（可选）
     * @param num       数量
     */
    @Transactional(rollbackFor = Exception.class)
    public void addToCart(Long userId, Long productId, Long skuId, Integer num) {
        if (num == null || num < 1) {
            throw new BusinessException("购买数量不能小于1");
        }

        // 查询商品
        Product product = productMapper.selectById(productId);
        if (product == null || product.getDelFlag() == 1) {
            throw new BusinessException("商品不存在");
        }
        if (product.getIsShow() != 1) {
            throw new BusinessException("商品已下架");
        }
        if (product.getStock() < num) {
            throw new BusinessException("商品库存不足");
        }

        // 检查购物车是否已有该商品（同SKU）
        Cart existing = cartMapper.selectOne(
                new LambdaQueryWrapper<Cart>()
                        .eq(Cart::getUserId, userId)
                        .eq(Cart::getProductId, productId)
                        .eq(skuId != null, Cart::getProductSkuId, skuId)
                        .last("LIMIT 1"));

        if (existing != null) {
            // 合并数量
            int newNum = existing.getNum() + num;
            if (newNum > product.getStock()) {
                throw new BusinessException("超出商品库存限制");
            }
            existing.setNum(newNum);
            existing.setPrice(product.getPrice());
            cartMapper.updateById(existing);
            log.info("购物车合并数量，cartId: {}, newNum: {}", existing.getId(), newNum);
        } else {
            // 新增购物车项
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setProductId(productId);
            cart.setProductSkuId(skuId);
            cart.setProductName(product.getName());
            cart.setProductImage(product.getImage());
            cart.setSkuInfo(skuId != null ? "SKU:" + skuId : null);
            cart.setPrice(product.getPrice());
            cart.setNum(num);
            cart.setChecked(1); // 默认选中
            cartMapper.insert(cart);
            log.info("添加购物车，userId: {}, productId: {}, cartId: {}", userId, productId, cart.getId());
        }

        // 更新Redis缓存
        syncCartToRedis(userId);
    }

    /**
     * 修改购物车商品数量
     *
     * @param userId 用户ID
     * @param cartId 购物车ID
     * @param num    新数量
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateNum(Long userId, Long cartId, Integer num) {
        if (num == null || num < 0) {
            throw new BusinessException("购买数量不能小于0");
        }

        // 数量为0时，直接删除该购物车项
        if (num == 0) {
            getCartByIdAndUser(cartId, userId);
            cartMapper.deleteById(cartId);
            log.info("购物车数量减为0，自动删除，cartId: {}", cartId);
            syncCartToRedis(userId);
            return;
        }

        Cart cart = getCartByIdAndUser(cartId, userId);
        Product product = productMapper.selectById(cart.getProductId());
        if (product == null || product.getIsShow() != 1) {
            throw new BusinessException("商品已下架或不存在");
        }
        if (num > product.getStock()) {
            throw new BusinessException("超出商品库存限制");
        }

        cart.setNum(num);
        cart.setPrice(product.getPrice());
        cartMapper.updateById(cart);
        log.info("修改购物车数量，cartId: {}, num: {}", cartId, num);

        syncCartToRedis(userId);
    }

    /**
     * 删除购物车项
     *
     * @param userId 用户ID
     * @param cartId 购物车ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteCart(Long userId, Long cartId) {
        getCartByIdAndUser(cartId, userId);
        cartMapper.deleteById(cartId);
        log.info("删除购物车项，cartId: {}", cartId);

        syncCartToRedis(userId);
    }

    /**
     * 勾选/取消勾选购物车项
     *
     * @param userId  用户ID
     * @param cartIds 购物车ID列表（为空则全选/取消全选）
     * @param checked 勾选状态：0-取消，1-选中
     */
    @Transactional(rollbackFor = Exception.class)
    public void checkCart(Long userId, List<Long> cartIds, Integer checked) {
        if (cartIds != null && !cartIds.isEmpty()) {
            // 批量勾选/取消指定项
            cartMapper.update(null,
                    new LambdaUpdateWrapper<Cart>()
                            .eq(Cart::getUserId, userId)
                            .in(Cart::getId, cartIds)
                            .set(Cart::getChecked, checked));
        } else {
            // 全选/取消全选
            cartMapper.update(null,
                    new LambdaUpdateWrapper<Cart>()
                            .eq(Cart::getUserId, userId)
                            .set(Cart::getChecked, checked));
        }
        log.info("购物车勾选操作，userId: {}, cartIds: {}, checked: {}", userId, cartIds, checked);

        syncCartToRedis(userId);
    }

    /**
     * 获取购物车商品总数（用于TabBar角标）
     *
     * @param userId 用户ID
     * @return 商品总数（数量之和）
     */
    public int getCartCount(Long userId) {
        List<Cart> cartList = cartMapper.selectList(
                new LambdaQueryWrapper<Cart>()
                        .eq(Cart::getUserId, userId));
        return cartList.stream().mapToInt(Cart::getNum).sum();
    }

    /**
     * 获取用户购物车中已勾选的商品列表（用于下单）
     *
     * @param userId 用户ID
     * @return 已勾选的购物车项
     */
    public List<Cart> getCheckedCartList(Long userId) {
        return cartMapper.selectList(
                new LambdaQueryWrapper<Cart>()
                        .eq(Cart::getUserId, userId)
                        .eq(Cart::getChecked, 1));
    }

    /**
     * 清理已下单的购物车项
     *
     * @param userId  用户ID
     * @param cartIds 购物车ID列表
     */
    @Transactional(rollbackFor = Exception.class)
    public void clearCheckedCarts(Long userId, List<Long> cartIds) {
        if (cartIds != null && !cartIds.isEmpty()) {
            cartMapper.deleteBatchIds(cartIds);
            log.info("清理购物车已下单项，userId: {}, count: {}", userId, cartIds.size());
            syncCartToRedis(userId);
        }
    }

    /**
     * 清空用户全部购物车
     *
     * @param userId 用户ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void clearAllCarts(Long userId) {
        cartMapper.delete(
                new LambdaQueryWrapper<Cart>()
                        .eq(Cart::getUserId, userId));
        log.info("清空用户购物车，userId: {}", userId);
        syncCartToRedis(userId);
    }

    /**
     * 根据ID和用户ID获取购物车项
     */
    private Cart getCartByIdAndUser(Long cartId, Long userId) {
        Cart cart = cartMapper.selectById(cartId);
        if (cart == null || cart.getDelFlag() == 1) {
            throw new BusinessException("购物车项不存在");
        }
        if (!cart.getUserId().equals(userId)) {
            throw new BusinessException("无权操作该购物车项");
        }
        return cart;
    }

    /**
     * 同步购物车到Redis Hash
     */
    private void syncCartToRedis(Long userId) {
        try {
            String redisKey = CacheConstants.CART_PREFIX + userId;
            List<Cart> cartList = cartMapper.selectList(
                    new LambdaQueryWrapper<Cart>()
                            .eq(Cart::getUserId, userId));

            // 清空旧缓存
            redisTemplate.delete(redisKey);

            // 写入新数据：Hash field = cartId, value = Cart对象
            if (!cartList.isEmpty()) {
                Map<String, Object> cartMap = cartList.stream()
                        .collect(Collectors.toMap(
                                c -> String.valueOf(c.getId()),
                                c -> c));
                redisTemplate.opsForHash().putAll(redisKey, cartMap);
                redisTemplate.expire(redisKey, CacheConstants.CART_EXPIRE, TimeUnit.SECONDS);
            }
            log.debug("同步购物车到Redis，userId: {}, count: {}", userId, cartList.size());
        } catch (Exception e) {
            log.warn("同步购物车到Redis失败，userId: {}", userId, e);
        }
    }
}