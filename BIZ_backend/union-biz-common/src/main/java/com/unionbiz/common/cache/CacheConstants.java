package com.unionbiz.common.cache;

/**
 * Redis缓存常量定义
 * <p>统一管理所有缓存Key前缀和过期时间</p>
 *
 * @author UnionBiz Team
 */
public final class CacheConstants {

    private CacheConstants() {
    }

    // ==================== Key前缀 ====================

    /** 用户会话Token */
    public static final String TOKEN_PREFIX = "token:";

    /** 用户信息缓存 */
    public static final String USER_PREFIX = "user:";

    /** 管理员信息缓存 */
    public static final String ADMIN_PREFIX = "admin:";

    /** 商品详情缓存 */
    public static final String PRODUCT_PREFIX = "product:";

    /** 商品库存缓存 */
    public static final String STOCK_PREFIX = "stock:";

    /** 系统配置缓存 */
    public static final String CONFIG_PREFIX = "config:";

    /** 配置分类缓存 */
    public static final String CONFIG_CATEGORY_PREFIX = "config_category:";

    /** 组合数据缓存 */
    public static final String CONFIG_GROUP_PREFIX = "config_group:";

    /** 优惠券信息缓存 */
    public static final String COUPON_PREFIX = "coupon:";

    /** 秒杀活动缓存 */
    public static final String SECKILL_PREFIX = "seckill:";

    /** 活动数据缓存 */
    public static final String ACTIVITY_PREFIX = "activity:";

    /** 短信验证码 */
    public static final String SMS_PREFIX = "sms:";

    /** 商品分类树缓存 */
    public static final String CATEGORY_TREE = "category:tree";

    /** 物流公司列表缓存 */
    public static final String EXPRESS_LIST = "express:list";

    /** 购物车Redis Hash前缀 */
    public static final String CART_PREFIX = "cart:user:";

    /** 用户收货地址缓存前缀 */
    public static final String ADDRESS_PREFIX = "address:user:";

    /** 秒杀商品库存前缀 */
    public static final String SECKILL_STOCK_PREFIX = "seckill_stock:";

    /** 秒杀已购用户集合前缀（防重复抢购） */
    public static final String SECKILL_BOUGHT_PREFIX = "seckill_bought:";

    /** 砍价记录缓存前缀 */
    public static final String BARGAIN_PREFIX = "bargain:";

    /** 拼团记录缓存前缀 */
    public static final String COMBINATION_PREFIX = "combination:";

    /** 用户签到记录前缀 */
    public static final String SIGN_PREFIX = "sign:";

    // ==================== 过期时间（秒） ====================

    /** 用户Token过期时间：2小时 */
    public static final long TOKEN_EXPIRE = 7200;

    /** 用户信息过期时间：30分钟 */
    public static final long USER_EXPIRE = 1800;

    /** 管理员信息过期时间：30分钟 */
    public static final long ADMIN_EXPIRE = 1800;

    /** 商品详情过期时间：1小时 */
    public static final long PRODUCT_EXPIRE = 3600;

    /** 系统配置过期时间：24小时 */
    public static final long CONFIG_EXPIRE = 86400;

    /** 配置分类过期时间：24小时 */
    public static final long CONFIG_CATEGORY_EXPIRE = 86400;

    /** 组合数据过期时间：12小时 */
    public static final long CONFIG_GROUP_EXPIRE = 43200;

    /** 优惠券过期时间：1小时 */
    public static final long COUPON_EXPIRE = 3600;

    /** 活动数据过期时间：30分钟 */
    public static final long ACTIVITY_EXPIRE = 1800;

    /** 短信验证码过期时间：5分钟 */
    public static final long SMS_EXPIRE = 300;

    /** 商品分类树过期时间：2小时 */
    public static final long CATEGORY_TREE_EXPIRE = 7200;

    /** 物流公司列表过期时间：24小时 */
    public static final long EXPRESS_LIST_EXPIRE = 86400;

    /** 购物车缓存过期时间：7天 */
    public static final long CART_EXPIRE = 604800;

    /** 用户收货地址缓存过期时间：30分钟 */
    public static final long ADDRESS_EXPIRE = 1800;

    /** 秒杀商品库存过期时间：24小时 */
    public static final long SECKILL_STOCK_EXPIRE = 86400;

    /** 秒杀已购记录过期时间：24小时 */
    public static final long SECKILL_BOUGHT_EXPIRE = 86400;

    /** 砍价记录过期时间：48小时 */
    public static final long BARGAIN_EXPIRE = 172800;

    /** 拼团记录过期时间：24小时 */
    public static final long COMBINATION_EXPIRE = 86400;

    /** 签到记录过期时间：当天23:59:59（用24小时简化） */
    public static final long SIGN_EXPIRE = 86400;
}