-- ================================================================
-- 模块14：初始数据
-- 包含：角色、管理员、菜单、配置、分类、品牌、等级、标签、
--       分组、通知、分销、运费、物流、保障、氛围图、边框、
--       统计、测试用户等基础数据
-- ================================================================

USE `union_biz`;

-- ================================================================
-- 14.1 角色初始数据
-- ================================================================
INSERT INTO `sys_role` (`id`, `name`, `code`, `status`, `remark`) VALUES
(1, '超级管理员', 'super_admin', 1, '拥有系统所有权限'),
(2, '运营管理员', 'operator', 1, '负责日常运营与数据监控'),
(3, '商家用户', 'merchant', 1, '负责店铺运营与订单处理');
ALTER TABLE `sys_role` AUTO_INCREMENT = 10;

-- ================================================================
-- 14.2 管理员初始数据（密码: 123456，BCrypt加密）
-- ================================================================
INSERT INTO `sys_admin` (`id`, `username`, `password`, `real_name`, `role_id`, `status`) VALUES
(1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', 1, 1);

-- ================================================================
-- 14.3 菜单权限初始数据
-- ================================================================
INSERT INTO `sys_menu` (`id`, `pid`, `name`, `icon`, `sort`, `permission`, `component`, `type`) VALUES
-- 一级目录
(1, 0, '首页', 'dashboard', 1, NULL, NULL, 0),
(2, 0, '商品', 'shopping', 2, NULL, NULL, 0),
(3, 0, '订单', 'order', 3, NULL, NULL, 0),
(4, 0, '用户', 'user', 4, NULL, NULL, 0),
(5, 0, '营销', 'marketing', 5, NULL, NULL, 0),
(6, 0, '内容', 'content', 6, NULL, NULL, 0),
(7, 0, '财务', 'finance', 7, NULL, NULL, 0),
(8, 0, '分销', 'distribution', 8, NULL, NULL, 0),
(9, 0, '装修', 'decoration', 9, NULL, NULL, 0),
(10, 0, '设置', 'setting', 10, NULL, NULL, 0),
(11, 0, '维护', 'maintenance', 11, NULL, NULL, 0),
-- 首页子菜单
(101, 1, '控制台', 'console', 1, 'dashboard:console', 'dashboard/index', 1),
-- 商品子菜单
(201, 2, '商品管理', 'product', 1, 'product:list', 'product/list', 1),
(202, 2, '商品分类', 'category', 2, 'product:category', 'product/category', 1),
(203, 2, '品牌管理', 'brand', 3, 'product:brand', 'product/brand', 1),
(204, 2, '评论管理', 'comment', 4, 'product:comment', 'product/comment', 1),
-- 订单子菜单
(301, 3, '订单管理', 'order-list', 1, 'order:list', 'order/list', 1),
-- 用户子菜单
(401, 4, '用户管理', 'user-list', 1, 'user:list', 'user/list', 1),
(402, 4, '分组管理', 'group', 2, 'user:group', 'user/group', 1),
(403, 4, '标签管理', 'tag', 3, 'user:tag', 'user/tag', 1),
(404, 4, '等级管理', 'level', 4, 'user:level', 'user/level', 1),
-- 营销子菜单
(501, 5, '秒杀管理', 'seckill', 1, 'marketing:seckill', 'marketing/seckill', 1),
(502, 5, '砍价管理', 'bargain', 2, 'marketing:bargain', 'marketing/bargain', 1),
(503, 5, '拼团管理', 'combination', 3, 'marketing:combination', 'marketing/combination', 1),
(504, 5, '优惠券管理', 'coupon', 4, 'marketing:coupon', 'marketing/coupon', 1),
(505, 5, '积分管理', 'integral', 5, 'marketing:integral', 'marketing/integral', 1),
-- 内容子菜单
(601, 6, '文章管理', 'article', 1, 'content:article', 'content/article', 1),
(602, 6, '文章分类', 'article-category', 2, 'content:category', 'content/category', 1),
-- 财务子菜单
(701, 7, '提现管理', 'withdraw', 1, 'finance:withdraw', 'finance/withdraw', 1),
(702, 7, '资金监控', 'balance', 2, 'finance:balance', 'finance/balance', 1),
-- 分销子菜单
(801, 8, '分销配置', 'distribution-config', 1, 'distribution:config', 'distribution/config', 1),
(802, 8, '分销员管理', 'distributor', 2, 'distribution:user', 'distribution/user', 1),
-- 装修子菜单
(901, 9, '页面装修', 'page', 1, 'decoration:page', 'decoration/page', 1),
(902, 9, '素材管理', 'material', 2, 'decoration:material', 'decoration/material', 1),
-- 设置子菜单
(1001, 10, '商城配置', 'shop-config', 1, 'setting:shop', 'setting/shop', 1),
(1002, 10, '角色管理', 'role', 2, 'setting:role', 'setting/role', 1),
(1003, 10, '管理员管理', 'admin', 3, 'setting:admin', 'setting/admin', 1),
(1004, 10, '权限规则', 'permission', 4, 'setting:menu', 'setting/menu', 1),
(1005, 10, '通知配置', 'notification', 5, 'setting:notification', 'setting/notification', 1),
(1006, 10, '运费模板', 'freight', 6, 'setting:freight', 'setting/freight', 1),
(1007, 10, '提货点管理', 'pickup', 7, 'setting:pickup', 'setting/pickup', 1),
(1008, 10, '核销员管理', 'verifier', 8, 'setting:verifier', 'setting/verifier', 1),
-- 维护子菜单
(1101, 11, '操作日志', 'log', 1, 'maintenance:log', 'maintenance/log', 1),
(1102, 11, '物流公司', 'truck', 2, 'maintenance:express', 'maintenance/express', 1),
(1103, 11, '配置分类', 'folder', 3, 'maintenance:configCategory', 'maintenance/configCategory', 1),
(1104, 11, '组合数据', 'data-board', 4, 'maintenance:configGroup', 'maintenance/configGroup', 1),
(1105, 11, '表单配置', 'document', 5, 'maintenance:formConfig', 'maintenance/formConfig', 1);

-- 超级管理员拥有所有菜单权限
INSERT INTO `sys_role_menu` (`role_id`, `menu_id`)
SELECT 1, `id` FROM `sys_menu` WHERE `del_flag` = 0;

-- ================================================================
-- 14.4 系统配置参数
-- ================================================================
INSERT INTO `sys_config` (`config_key`, `config_value`, `description`) VALUES
-- 商城基础信息
('site_name', '聚商盈', '商城名称'),
('site_logo', '/static/images/logo.png', '商城Logo'),
('site_description', '聚商盈一体化电商系统 - 您的一站式购物平台', '商城描述'),
('site_keywords', '聚商盈,电商,购物,商城', '商城关键词'),
('site_icp', '', 'ICP备案号'),
('site_phone', '400-888-8888', '客服电话'),
('site_email', 'service@unionbiz.com', '客服邮箱'),
('site_wechat', '', '客服微信'),
('site_copyright', '© 2026 聚商盈 All Rights Reserved', '版权信息'),
-- 交易配置
('order_auto_cancel_time', '30', '未付款订单自动取消时间（分钟）'),
('order_auto_receive_time', '15', '未确认收货自动确认时间（天）'),
('order_auto_comment_time', '7', '未评价自动好评时间（天）'),
('order_refund_time', '7', '售后退款期限（天）'),
('free_shipping_amount', '99.00', '满额包邮金额（元）'),
('order_min_amount', '0.01', '订单最低金额（元）'),
-- 积分配置
('integral_name', '积分', '积分名称'),
('integral_exchange_rate', '100', '积分抵扣比例（多少积分抵1元）'),
('integral_max_deduct_rate', '50', '积分最大抵扣比例（%）'),
('sign_integral', '10', '每日签到赠送积分'),
('sign_integral_continued', '20', '连续签到赠送积分'),
('order_integral_rate', '1', '下单赠送积分比例（消费1元赠送多少积分）'),
('register_integral', '100', '新用户注册赠送积分'),
-- 上传配置
('upload_image_size', '5', '图片上传大小限制（MB）'),
('upload_video_size', '50', '视频上传大小限制（MB）'),
('upload_image_ext', 'jpg,jpeg,png,gif,webp', '允许上传的图片格式'),
('upload_video_ext', 'mp4,avi,mov', '允许上传的视频格式'),
-- 支付配置
('pay_wechat_open', '0', '微信支付开关：0-关闭，1-开启'),
('pay_alipay_open', '0', '支付宝支付开关：0-关闭，1-开启'),
('pay_balance_open', '1', '余额支付开关：0-关闭，1-开启'),
-- 用户配置
('user_reg_open', '1', '用户注册开关：0-关闭，1-开启'),
('user_default_avatar', '/static/images/default_avatar.png', '用户默认头像'),
('user_default_nickname', '用户', '用户默认昵称前缀'),
-- 主题配置
('theme_name', '经典蓝', '主题名称'),
('theme_primary_color', '#1677FF', '主题主色调'),
('theme_secondary_color', '#4096FF', '主题辅色调'),
('theme_background_color', '#F5F8FF', '主题背景色'),
('theme_text_color', '#333333', '主题文字色'),
('theme_price_color', '#FF4D4F', '主题价格色'),
('theme_tabbar_bg_color', '#FFFFFF', '底部导航背景色'),
('theme_tabbar_active_color', '#1677FF', '底部导航选中色'),
('theme_tabbar_inactive_color', '#999999', '底部导航未选中色'),
('theme_preset_key', 'classic_blue', '当前预设主题标识');

-- ================================================================
-- 14.5 通知配置
-- ================================================================
INSERT INTO `notification_config` (`notify_type`, `notify_name`, `scene_desc`, `wechat_template`, `mini_subscribe`, `sms_notify`) VALUES
('order_create', '订单创建通知', '用户下单成功后通知商家', 1, 1, 1),
('order_pay', '订单支付通知', '用户支付成功后通知商家', 1, 1, 1),
('order_ship', '订单发货通知', '商家发货后通知用户', 1, 1, 1),
('order_confirm', '订单确认通知', '用户确认收货后通知商家', 1, 0, 0),
('refund_apply', '退款申请通知', '用户申请退款后通知商家', 1, 1, 1),
('refund_complete', '退款完成通知', '退款成功后通知用户', 1, 1, 1),
('user_register', '用户注册通知', '新用户注册通知', 0, 1, 0),
('withdraw_apply', '提现申请通知', '分销员申请提现后通知管理员', 1, 0, 1);

-- ================================================================
-- 14.6 用户等级
-- ================================================================
INSERT INTO `user_level` (`id`, `name`, `icon`, `experience`, `discount`, `sort`) VALUES
(1, '普通会员', NULL, 0, 1.00, 1),
(2, '银卡会员', NULL, 1000, 0.98, 2),
(3, '金卡会员', NULL, 5000, 0.95, 3),
(4, '钻石会员', NULL, 20000, 0.90, 4);

-- ================================================================
-- 14.7 用户分组
-- ================================================================
INSERT INTO `user_group` (`name`, `description`, `sort`, `is_show`) VALUES
('普通用户', '普通注册用户', 1, 1),
('VIP用户', 'VIP会员用户', 2, 1),
('新用户', '新注册30天内用户', 3, 1),
('活跃用户', '近30天有购买行为的用户', 4, 1),
('沉睡用户', '超过30天未登录的用户', 5, 1);

-- ================================================================
-- 14.8 用户标签
-- ================================================================
INSERT INTO `user_tag` (`name`) VALUES
('新品达人'),
('价格敏感'),
('高消费'),
('高频购买'),
('收藏达人'),
('评价活跃'),
('秒杀常客'),
('拼团爱好者');

-- ================================================================
-- 14.9 商品分类（三级分类体系）
-- ================================================================

-- 一级分类
INSERT INTO `product_category` (`id`, `pid`, `name`, `icon`, `level`, `sort`, `is_show`) VALUES
(1, 0, '家用电器', '/static/images/category/appliance.png', 1, 1, 1),
(2, 0, '数码产品', '/static/images/category/digital.png', 1, 2, 1),
(3, 0, '食品饮料', '/static/images/category/food.png', 1, 3, 1),
(4, 0, '美妆个护', '/static/images/category/beauty.png', 1, 4, 1),
(5, 0, '母婴用品', '/static/images/category/baby.png', 1, 5, 1),
(6, 0, '服饰鞋包', '/static/images/category/clothing.png', 1, 6, 1),
(7, 0, '家居日用', '/static/images/category/home.png', 1, 7, 1),
(8, 0, '运动户外', '/static/images/category/sports.png', 1, 8, 1);

-- 二级分类
INSERT INTO `product_category` (`id`, `pid`, `name`, `icon`, `level`, `sort`, `is_show`) VALUES
(101, 1, '厨房电器', '/static/images/category/kitchen.png', 2, 1, 1),
(102, 1, '生活电器', '/static/images/category/life.png', 2, 2, 1),
(103, 1, '个护健康', '/static/images/category/health.png', 2, 3, 1),
(201, 2, '手机通讯', '/static/images/category/phone.png', 2, 1, 1),
(202, 2, '电脑办公', '/static/images/category/computer.png', 2, 2, 1),
(203, 2, '智能设备', '/static/images/category/smart.png', 2, 3, 1),
(301, 3, '休闲零食', '/static/images/category/snack.png', 2, 1, 1),
(302, 3, '酒水饮料', '/static/images/category/drink.png', 2, 2, 1),
(303, 3, '生鲜水果', '/static/images/category/fresh.png', 2, 3, 1),
(401, 4, '面部护肤', '/static/images/category/skincare.png', 2, 1, 1),
(402, 4, '彩妆香水', '/static/images/category/makeup.png', 2, 2, 1),
(403, 4, '洗护用品', '/static/images/category/wash.png', 2, 3, 1),
(501, 5, '奶粉辅食', '/static/images/category/milk.png', 2, 1, 1),
(502, 5, '婴儿服饰', '/static/images/category/babycloth.png', 2, 2, 1),
(503, 5, '婴儿洗护', '/static/images/category/babywash.png', 2, 3, 1),
(601, 6, '女装', '/static/images/category/women.png', 2, 1, 1),
(602, 6, '男装', '/static/images/category/men.png', 2, 2, 1),
(603, 6, '鞋靴箱包', '/static/images/category/shoes.png', 2, 3, 1),
(701, 7, '家纺寝具', '/static/images/category/bedding.png', 2, 1, 1),
(702, 7, '收纳整理', '/static/images/category/storage.png', 2, 2, 1),
(703, 7, '清洁工具', '/static/images/category/clean.png', 2, 3, 1),
(801, 8, '运动服饰', '/static/images/category/sportcloth.png', 2, 1, 1),
(802, 8, '运动器材', '/static/images/category/equipment.png', 2, 2, 1),
(803, 8, '户外装备', '/static/images/category/outdoor.png', 2, 3, 1);

-- 三级分类
INSERT INTO `product_category` (`pid`, `name`, `icon`, `level`, `sort`, `is_show`) VALUES
(101, '电饭煲', '', 3, 1, 1),
(101, '微波炉', '', 3, 2, 1),
(101, '榨汁机', '', 3, 3, 1),
(101, '空气炸锅', '', 3, 4, 1),
(102, '洗衣机', '', 3, 1, 1),
(102, '空调', '', 3, 2, 1),
(102, '冰箱', '', 3, 3, 1),
(102, '吸尘器', '', 3, 4, 1),
(103, '电动牙刷', '', 3, 1, 1),
(103, '剃须刀', '', 3, 2, 1),
(103, '吹风机', '', 3, 3, 1),
(201, '智能手机', '', 3, 1, 1),
(201, '手机壳', '', 3, 2, 1),
(201, '充电器/数据线', '', 3, 3, 1),
(202, '笔记本电脑', '', 3, 1, 1),
(202, '台式电脑', '', 3, 2, 1),
(202, '键盘鼠标', '', 3, 3, 1),
(203, '智能手表', '', 3, 1, 1),
(203, '智能音箱', '', 3, 2, 1),
(203, '智能摄像头', '', 3, 3, 1),
(301, '坚果炒货', '', 3, 1, 1),
(301, '饼干糕点', '', 3, 2, 1),
(301, '膨化食品', '', 3, 3, 1),
(302, '白酒', '', 3, 1, 1),
(302, '红酒', '', 3, 2, 1),
(302, '茶饮料', '', 3, 3, 1),
(303, '时令水果', '', 3, 1, 1),
(303, '新鲜蔬菜', '', 3, 2, 1),
(303, '肉禽蛋类', '', 3, 3, 1),
(401, '面膜', '', 3, 1, 1),
(401, '精华液', '', 3, 2, 1),
(401, '防晒霜', '', 3, 3, 1),
(402, '口红', '', 3, 1, 1),
(402, '粉底液', '', 3, 2, 1),
(402, '香水', '', 3, 3, 1),
(403, '洗发水', '', 3, 1, 1),
(403, '沐浴露', '', 3, 2, 1),
(403, '护手霜', '', 3, 3, 1),
(501, '婴幼儿奶粉', '', 3, 1, 1),
(501, '儿童奶粉', '', 3, 2, 1),
(501, '辅食', '', 3, 3, 1),
(502, '婴儿连体衣', '', 3, 1, 1),
(502, '婴儿套装', '', 3, 2, 1),
(503, '婴儿洗发沐浴', '', 3, 1, 1),
(503, '婴儿润肤乳', '', 3, 2, 1),
(601, '连衣裙', '', 3, 1, 1),
(601, 'T恤', '', 3, 2, 1),
(601, '外套', '', 3, 3, 1),
(602, 'T恤', '', 3, 1, 1),
(602, '衬衫', '', 3, 2, 1),
(602, '夹克', '', 3, 3, 1),
(603, '运动鞋', '', 3, 1, 1),
(603, '休闲鞋', '', 3, 2, 1),
(603, '双肩包', '', 3, 3, 1),
(701, '床单被套', '', 3, 1, 1),
(701, '枕头', '', 3, 2, 1),
(701, '毛巾浴巾', '', 3, 3, 1),
(702, '收纳箱', '', 3, 1, 1),
(702, '衣架', '', 3, 2, 1),
(703, '拖把', '', 3, 1, 1),
(703, '垃圾袋', '', 3, 2, 1),
(801, '运动裤', '', 3, 1, 1),
(801, '运动T恤', '', 3, 2, 1),
(802, '瑜伽垫', '', 3, 1, 1),
(802, '哑铃', '', 3, 2, 1),
(803, '帐篷', '', 3, 1, 1),
(803, '登山杖', '', 3, 2, 1);

-- ================================================================
-- 14.10 品牌数据
-- ================================================================
INSERT INTO `brand` (`name`, `logo`, `sort`, `is_show`) VALUES
('华为', '', 1, 1),
('小米', '', 2, 1),
('苹果', '', 3, 1),
('三星', '', 4, 1),
('耐克', '', 5, 1),
('阿迪达斯', '', 6, 1),
('美的', '', 7, 1),
('格力', '', 8, 1);

-- 品牌分类关联
INSERT INTO `brand_category` (`brand_id`, `category_id`) VALUES
(1, 201), (2, 201), (3, 201), (4, 201),
(1, 203), (2, 203),
(7, 101), (8, 101), (7, 102), (8, 102),
(5, 603), (6, 603), (5, 801), (6, 801);

-- ================================================================
-- 14.11 文章分类
-- ================================================================
INSERT INTO `article_category` (`name`, `icon`, `sort`, `is_show`) VALUES
('平台公告', '/static/images/category/notice.png', 1, 1),
('行业资讯', '/static/images/category/news.png', 2, 1),
('使用指南', '/static/images/category/guide.png', 3, 1),
('活动资讯', '/static/images/category/activity.png', 4, 1);

-- ================================================================
-- 14.12 分销配置
-- ================================================================
INSERT INTO `distribution_config` (`config_key`, `config_value`, `description`) VALUES
('distribution_open', '1', '是否开启分销：0-关闭，1-开启'),
('first_commission_rate', '10', '一级佣金比例（%）'),
('second_commission_rate', '5', '二级佣金比例（%）'),
('withdraw_min_amount', '10', '最低提现金额（元）'),
('frozen_days', '7', '佣金冻结天数'),
('is_self_brokerage', '0', '自购佣金：0-不给自己佣金，1-给自己佣金');

-- ================================================================
-- 14.13 运费模板
-- ================================================================
INSERT INTO `freight_template` (`name`, `type`, `first_amount`, `first_price`, `additional_amount`, `additional_price`, `is_free`, `free_amount`, `sort`, `status`) VALUES
('默认运费模板', 1, 1, 8.00, 1, 2.00, 0, 99.00, 1, 1),
('全场包邮模板', 1, 1, 0.00, 1, 0.00, 1, 0.00, 2, 1);

-- ================================================================
-- 14.14 物流公司
-- ================================================================
INSERT INTO `express_company` (`name`, `code`, `sort`, `status`) VALUES
('顺丰速运', 'SF', 1, 1),
('中通快递', 'ZTO', 2, 1),
('圆通速递', 'YTO', 3, 1),
('韵达快递', 'YD', 4, 1),
('申通快递', 'STO', 5, 1),
('百世快递', 'HTKY', 6, 1),
('EMS', 'EMS', 7, 1),
('京东物流', 'JD', 8, 1),
('极兔速递', 'JTSD', 9, 1),
('德邦快递', 'DBL', 10, 1);

-- ================================================================
-- 14.15 商品保障服务
-- ================================================================
INSERT INTO `product_guarantee` (`name`, `icon`, `description`, `sort`, `status`) VALUES
('正品保障', '/uploads/guarantee/zhengpin.png', '所有商品均为正品保证', 1, 1),
('七天退换', '/uploads/guarantee/tuihuan.png', '7天无理由退换货', 2, 1),
('急速发货', '/uploads/guarantee/fahuo.png', '下单后24小时内发货', 3, 1),
('售后无忧', '/uploads/guarantee/shouhou.png', '专业售后团队全程服务', 4, 1);

-- ================================================================
-- 14.16 配置分类与组合数据（轮播图等）
-- ================================================================
INSERT IGNORE INTO `config_category` (`id`, `name`, `type`, `description`, `sort`, `status`) VALUES
(1, '首页配置', 'index', '首页展示相关配置', 1, 1),
(2, '商城配置', 'shop', '商城基础参数配置', 2, 1),
(3, '交易配置', 'trade', '交易相关参数配置', 3, 1);

INSERT INTO `config_group` (`category_id`, `name`, `code`, `content`, `sort`, `status`) VALUES
(1, '首页轮播图', 'index_banner', JSON_ARRAY(
    JSON_OBJECT('title', '新品首发 限时特惠', 'image', '/static/images/banner/banner1.png', 'link', '/pages/product/list?sort=new', 'linkType', 'page', 'sort', 1, 'status', 1),
    JSON_OBJECT('title', '会员专享 低至5折', 'image', '/static/images/banner/banner2.png', 'link', '/pages/marketing/coupon', 'linkType', 'page', 'sort', 2, 'status', 1),
    JSON_OBJECT('title', '限时秒杀 每日10点开抢', 'image', '/static/images/banner/banner3.png', 'link', '/pages/marketing/seckill', 'linkType', 'page', 'sort', 3, 'status', 1)
), 1, 1),
(1, '首页快捷导航', 'index_nav', JSON_ARRAY(
    JSON_OBJECT('name', '商品分类', 'icon', 'category', 'link', '/pages/product/category', 'sort', 1),
    JSON_OBJECT('name', '每日签到', 'icon', 'sign', 'link', '/pages/user/sign', 'sort', 2),
    JSON_OBJECT('name', '限时秒杀', 'icon', 'seckill', 'link', '/pages/marketing/seckill', 'sort', 3),
    JSON_OBJECT('name', '砍价活动', 'icon', 'bargain', 'link', '/pages/marketing/bargain', 'sort', 4),
    JSON_OBJECT('name', '拼团活动', 'icon', 'combination', 'link', '/pages/marketing/combination', 'sort', 5),
    JSON_OBJECT('name', '领优惠券', 'icon', 'coupon', 'link', '/pages/marketing/coupon', 'sort', 6),
    JSON_OBJECT('name', '我的收藏', 'icon', 'collect', 'link', '/pages/user/favorite', 'sort', 7),
    JSON_OBJECT('name', '行业资讯', 'icon', 'article', 'link', '/pages/article/list', 'sort', 8)
), 2, 1);

-- ================================================================
-- 14.17 氛围图初始数据
-- ================================================================
INSERT INTO `activity_atmosphere` (`name`, `type`, `image`, `link`, `sort`, `status`, `remark`) VALUES
('秒杀活动氛围图', 'seckill', '/static/images/atmosphere/seckill_bg.png', '/pages/marketing/seckill', 100, 1, '限时秒杀活动页面顶部氛围图'),
('砍价活动氛围图', 'bargain', '/static/images/atmosphere/bargain_bg.png', '/pages/marketing/bargain', 90, 1, '砍价活动页面顶部氛围图'),
('拼团活动氛围图', 'combination', '/static/images/atmosphere/combination_bg.png', '/pages/marketing/combination', 80, 1, '拼团活动页面顶部氛围图'),
('优惠券氛围图', 'coupon', '/static/images/atmosphere/coupon_bg.png', '/pages/marketing/coupon', 70, 1, '优惠券领取页面氛围图'),
('首页通用氛围图', 'general', '/static/images/atmosphere/general_bg.png', '/pages/index', 60, 1, '首页通用活动氛围图');

-- ================================================================
-- 14.18 活动边框初始数据
-- ================================================================
INSERT INTO `activity_frame` (`name`, `type`, `frame_image`, `border_color`, `bg_color`, `text_color`, `border_radius`, `border_width`, `style_type`, `sort`, `status`, `remark`) VALUES
('秒杀活动边框-红色', 'seckill', NULL, '#FF4444', '#FFF5F5', '#FF4444', 12, 2, 1, 100, 1, '秒杀商品卡片红色边框'),
('秒杀活动边框-金色', 'seckill', '/static/images/frame/seckill_gold.png', NULL, NULL, '#DAA520', 12, 0, 2, 90, 1, '秒杀商品卡片金色图片边框'),
('砍价活动边框', 'bargain', NULL, '#FF6B35', '#FFF8F0', '#FF6B35', 12, 2, 1, 80, 1, '砍价商品卡片橙色边框'),
('拼团活动边框', 'combination', NULL, '#7C3AED', '#F5F0FF', '#7C3AED', 12, 2, 1, 70, 1, '拼团商品卡片紫色边框'),
('优惠券边框', 'coupon', NULL, '#10B981', '#F0FFF4', '#10B981', 8, 2, 1, 60, 1, '优惠券卡片绿色边框'),
('通用活动边框', 'general', NULL, '#3B82F6', '#EFF6FF', '#3B82F6', 12, 2, 1, 50, 1, '通用活动商品卡片蓝色边框');

-- ================================================================
-- 14.19 前台测试用户（密码: 123456）
-- ================================================================
INSERT INTO `user` (`phone`, `nickname`, `password`, `status`, `del_flag`)
VALUES ('13800000000', '测试用户', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 1, 0)
ON DUPLICATE KEY UPDATE `phone` = `phone`;

-- ================================================================
-- 完成
-- ================================================================
SELECT '全部初始数据导入完成！' AS result;