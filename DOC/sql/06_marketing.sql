-- ================================================================
-- 模块6：营销管理（优惠券/积分/秒杀/砍价/拼团）
-- 表：coupon, coupon_record, integral_log,
--      seckill_activity, seckill_product,
--      bargain_activity, bargain_record, bargain_help_record,
--      combination_activity, combination_record, combination_member
-- ================================================================

USE `union_biz`;

-- ----------------------------------------------------------------
-- 6.1 优惠券表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `coupon`;
CREATE TABLE `coupon` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '优惠券ID',
    `name` VARCHAR(100) NOT NULL COMMENT '优惠券名称',
    `type` TINYINT NOT NULL COMMENT '类型：1-满减，2-折扣，3-立减',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '面值/折扣比例',
    `min_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '使用门槛',
    `max_amount` DECIMAL(10,2) COMMENT '最大优惠金额（折扣券适用）',
    `total_count` INT DEFAULT 0 COMMENT '发行数量',
    `receive_count` INT DEFAULT 0 COMMENT '已领取数量',
    `use_count` INT DEFAULT 0 COMMENT '已使用数量',
    `receive_type` TINYINT DEFAULT 1 COMMENT '领取方式：1-主动领取，2-定向发放',
    `start_time` DATETIME COMMENT '有效期开始',
    `end_time` DATETIME COMMENT '有效期结束',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='优惠券表';

-- ----------------------------------------------------------------
-- 6.2 优惠券领取记录表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `coupon_record`;
CREATE TABLE `coupon_record` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `coupon_id` BIGINT NOT NULL COMMENT '优惠券ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `order_id` BIGINT COMMENT '使用订单ID',
    `status` TINYINT DEFAULT 0 COMMENT '状态：0-未使用，1-已使用，2-已过期',
    `receive_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '领取时间',
    `use_time` DATETIME COMMENT '使用时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    INDEX `idx_coupon_id` (`coupon_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_order_id` (`order_id`),
    INDEX `idx_coupon_record_user_status` (`user_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='优惠券领取记录表';

-- ----------------------------------------------------------------
-- 6.3 积分变动日志表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `integral_log`;
CREATE TABLE `integral_log` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `title` VARCHAR(255) COMMENT '变动标题',
    `integral` INT NOT NULL COMMENT '变动积分（正为增加，负为扣减）',
    `balance` INT COMMENT '变动后积分余额',
    `type` VARCHAR(50) COMMENT '变动类型：order_pay/order_refund/sign_in/exchange',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_integral_log_user_type` (`user_id`, `type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='积分变动日志表';

-- ----------------------------------------------------------------
-- 6.4 秒杀活动表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `seckill_activity`;
CREATE TABLE `seckill_activity` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '活动ID',
    `name` VARCHAR(100) NOT NULL COMMENT '活动名称',
    `start_time` DATETIME NOT NULL COMMENT '开始时间',
    `end_time` DATETIME NOT NULL COMMENT '结束时间',
    `banner` VARCHAR(500) COMMENT '轮播图',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='秒杀活动表';

-- ----------------------------------------------------------------
-- 6.5 秒杀商品表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `seckill_product`;
CREATE TABLE `seckill_product` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `activity_id` BIGINT NOT NULL COMMENT '活动ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `seckill_price` DECIMAL(10,2) NOT NULL COMMENT '秒杀价',
    `seckill_stock` INT NOT NULL COMMENT '秒杀库存',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '展示状态：0-隐藏，1-显示',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    INDEX `idx_activity_id` (`activity_id`),
    INDEX `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='秒杀商品表';

-- ----------------------------------------------------------------
-- 6.6 砍价活动表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `bargain_activity`;
CREATE TABLE `bargain_activity` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '活动ID',
    `name` VARCHAR(100) NOT NULL DEFAULT '' COMMENT '活动名称',
    `product_id` BIGINT COMMENT '商品ID',
    `original_price` DECIMAL(10,2) COMMENT '原价',
    `min_price` DECIMAL(10,2) COMMENT '最低价',
    `bargain_limit` INT DEFAULT 1 COMMENT '每人砍价上限次数',
    `stock` INT DEFAULT 0 COMMENT '限量',
    `start_time` DATETIME COMMENT '开始时间',
    `end_time` DATETIME COMMENT '结束时间',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='砍价活动表';

-- ----------------------------------------------------------------
-- 6.7 砍价记录表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `bargain_record`;
CREATE TABLE `bargain_record` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `activity_id` BIGINT NOT NULL COMMENT '活动ID',
    `user_id` BIGINT NOT NULL COMMENT '发起用户ID',
    `current_price` DECIMAL(10,2) COMMENT '当前价格',
    `total_count` INT DEFAULT 0 COMMENT '总砍价次数',
    `remain_count` INT DEFAULT 0 COMMENT '剩余砍价次数',
    `status` TINYINT COMMENT '状态：0-进行中，1-已成功，2-已结束',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    INDEX `idx_activity_id` (`activity_id`),
    INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='砍价记录表';

-- ----------------------------------------------------------------
-- 6.8 砍价帮砍记录表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `bargain_help_record`;
CREATE TABLE `bargain_help_record` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `record_id` BIGINT NOT NULL COMMENT '砍价记录ID',
    `help_user_id` BIGINT NOT NULL COMMENT '帮砍用户ID',
    `help_price` DECIMAL(10,2) NOT NULL COMMENT '砍掉金额',
    `after_price` DECIMAL(10,2) NOT NULL COMMENT '砍价后价格',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    INDEX `idx_record_id` (`record_id`),
    INDEX `idx_help_user_id` (`help_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='砍价帮砍记录表';

-- ----------------------------------------------------------------
-- 6.9 拼团活动表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `combination_activity`;
CREATE TABLE `combination_activity` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '活动ID',
    `name` VARCHAR(100) NOT NULL DEFAULT '' COMMENT '活动名称',
    `product_id` BIGINT COMMENT '商品ID',
    `combination_price` DECIMAL(10,2) COMMENT '拼团价',
    `combination_count` INT COMMENT '成团人数',
    `effective_time` INT COMMENT '活动时长（小时）',
    `stock` INT DEFAULT 0 COMMENT '限量',
    `start_time` DATETIME COMMENT '开始时间',
    `end_time` DATETIME COMMENT '结束时间',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='拼团活动表';

-- ----------------------------------------------------------------
-- 6.10 拼团记录表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `combination_record`;
CREATE TABLE `combination_record` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `activity_id` BIGINT NOT NULL COMMENT '活动ID',
    `leader_id` BIGINT NOT NULL COMMENT '团长ID',
    `current_count` INT DEFAULT 1 COMMENT '当前参团人数',
    `required_count` INT NOT NULL COMMENT '所需成团人数',
    `status` TINYINT COMMENT '状态：0-拼团中，1-已成团，2-已失败',
    `end_time` DATETIME COMMENT '结束时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    INDEX `idx_activity_id` (`activity_id`),
    INDEX `idx_leader_id` (`leader_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='拼团记录表';

-- ----------------------------------------------------------------
-- 6.11 拼团成员记录表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `combination_member`;
CREATE TABLE `combination_member` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `record_id` BIGINT NOT NULL COMMENT '拼团记录ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `is_leader` TINYINT DEFAULT 0 COMMENT '是否团长：0-否，1-是',
    `order_id` BIGINT DEFAULT NULL COMMENT '订单ID',
    `status` TINYINT DEFAULT 0 COMMENT '状态：0-正常，1-已退款',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    INDEX `idx_record_id` (`record_id`),
    INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='拼团成员记录表';