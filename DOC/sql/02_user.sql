-- ================================================================
-- 模块2：用户管理
-- 表：user, user_group, user_level, user_tag, user_tag_relation,
--      user_address, user_favorite
-- ================================================================

USE `union_biz`;

-- ----------------------------------------------------------------
-- 2.1 用户表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    `phone` VARCHAR(20) COMMENT '手机号',
    `nickname` VARCHAR(100) COMMENT '昵称',
    `avatar` VARCHAR(500) COMMENT '头像',
    `password` VARCHAR(255) COMMENT '密码（BCrypt加密）',
    `balance` DECIMAL(10,2) DEFAULT 0.00 COMMENT '余额',
    `integral` INT DEFAULT 0 COMMENT '积分',
    `level_id` BIGINT COMMENT '等级ID',
    `group_id` BIGINT COMMENT '分组ID',
    `spread_uid` BIGINT COMMENT '推广人ID',
    `user_type` VARCHAR(20) DEFAULT 'h5' COMMENT '用户来源：h5/miniapp/wechat',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    UNIQUE KEY `uk_phone` (`phone`),
    INDEX `idx_level_id` (`level_id`),
    INDEX `idx_group_id` (`group_id`),
    INDEX `idx_spread_uid` (`spread_uid`),
    INDEX `idx_user_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户表';

-- ----------------------------------------------------------------
-- 2.2 用户分组表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `user_group`;
CREATE TABLE `user_group` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分组ID',
    `name` VARCHAR(50) NOT NULL COMMENT '分组名称',
    `description` VARCHAR(500) COMMENT '分组描述',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `is_show` TINYINT DEFAULT 1 COMMENT '是否启用：0-禁用，1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户分组表';

-- ----------------------------------------------------------------
-- 2.3 用户等级表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `user_level`;
CREATE TABLE `user_level` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '等级ID',
    `name` VARCHAR(50) NOT NULL COMMENT '等级名称',
    `icon` VARCHAR(500) COMMENT '等级图标',
    `experience` INT DEFAULT 0 COMMENT '所需经验值',
    `discount` DECIMAL(3,2) DEFAULT 1.00 COMMENT '折扣比例',
    `is_show` TINYINT DEFAULT 1 COMMENT '是否启用：0-禁用，1-启用',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户等级表';

-- ----------------------------------------------------------------
-- 2.4 用户标签表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `user_tag`;
CREATE TABLE `user_tag` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '标签ID',
    `name` VARCHAR(50) NOT NULL COMMENT '标签名称',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户标签表';

-- ----------------------------------------------------------------
-- 2.5 用户标签关联表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `user_tag_relation`;
CREATE TABLE `user_tag_relation` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `tag_id` BIGINT NOT NULL COMMENT '标签ID',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    UNIQUE KEY `uk_user_tag` (`user_id`, `tag_id`),
    INDEX `idx_tag_id` (`tag_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户标签关联表';

-- ----------------------------------------------------------------
-- 2.6 用户收货地址表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `user_address`;
CREATE TABLE `user_address` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '地址ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `real_name` VARCHAR(50) NOT NULL COMMENT '收货人姓名',
    `phone` VARCHAR(20) NOT NULL COMMENT '收货人电话',
    `province` VARCHAR(50) COMMENT '省',
    `city` VARCHAR(50) COMMENT '市',
    `district` VARCHAR(50) COMMENT '区/县',
    `detail` VARCHAR(255) NOT NULL COMMENT '详细地址',
    `is_default` TINYINT DEFAULT 0 COMMENT '是否默认地址：0-否，1-是',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    INDEX `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户收货地址表';

-- ----------------------------------------------------------------
-- 2.7 用户商品收藏表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `user_favorite`;
CREATE TABLE `user_favorite` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `product_name` VARCHAR(255) COMMENT '商品名称（冗余）',
    `product_image` VARCHAR(500) COMMENT '商品图片（冗余）',
    `product_price` DECIMAL(10,2) COMMENT '商品价格（冗余）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    UNIQUE KEY `uk_user_product` (`user_id`, `product_id`),
    INDEX `idx_favorite_user_product` (`user_id`, `product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户商品收藏表';