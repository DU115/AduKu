-- ================================================================
-- 模块3：商品管理
-- 表：product_category, product, product_sku, product_comment,
--      brand, brand_category, product_guarantee
-- ================================================================

USE `union_biz`;

-- ----------------------------------------------------------------
-- 3.1 商品分类表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `product_category`;
CREATE TABLE `product_category` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    `pid` BIGINT DEFAULT 0 COMMENT '父分类ID，0为顶级分类',
    `name` VARCHAR(100) NOT NULL COMMENT '分类名称',
    `icon` VARCHAR(500) COMMENT '分类图标URL',
    `level` TINYINT NOT NULL COMMENT '分类层级：1-一级，2-二级，3-三级',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `is_show` TINYINT DEFAULT 1 COMMENT '是否显示：0-隐藏，1-显示',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    INDEX `idx_pid` (`pid`),
    INDEX `idx_level` (`level`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='商品分类表';

-- ----------------------------------------------------------------
-- 3.2 商品主表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `product`;
CREATE TABLE `product` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商品ID',
    `mer_id` BIGINT COMMENT '商家ID',
    `category_id` BIGINT NOT NULL COMMENT '分类ID',
    `brand_id` BIGINT COMMENT '品牌ID',
    `name` VARCHAR(255) NOT NULL COMMENT '商品名称',
    `image` VARCHAR(500) COMMENT '商品主图',
    `images` JSON COMMENT '商品图片集（JSON数组）',
    `price` DECIMAL(10,2) NOT NULL COMMENT '商品价格',
    `ot_price` DECIMAL(10,2) COMMENT '原价',
    `stock` INT DEFAULT 0 COMMENT '库存',
    `sales` INT DEFAULT 0 COMMENT '线上销量',
    `ficti` INT DEFAULT 0 COMMENT '虚拟销量（线下已售）',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `is_show` TINYINT DEFAULT 1 COMMENT '是否上架：0-下架，1-上架',
    `description` TEXT COMMENT '商品详情（富文本）',
    `tag` VARCHAR(500) COMMENT '商品标签（逗号分隔）',
    `guarantee_id` BIGINT COMMENT '保障服务ID',
    `collect_url` VARCHAR(500) COMMENT '采集来源URL',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    INDEX `idx_category_id` (`category_id`),
    INDEX `idx_brand_id` (`brand_id`),
    INDEX `idx_mer_id` (`mer_id`),
    INDEX `idx_is_show` (`is_show`),
    INDEX `idx_sales` (`sales`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='商品主表';

-- ----------------------------------------------------------------
-- 3.3 商品SKU表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `product_sku`;
CREATE TABLE `product_sku` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'SKU ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `sku_name` VARCHAR(500) COMMENT '规格名称（如：红色/XL）',
    `image` VARCHAR(500) COMMENT '规格图片',
    `price` DECIMAL(10,2) NOT NULL COMMENT 'SKU价格',
    `stock` INT DEFAULT 0 COMMENT 'SKU库存',
    `sales` INT DEFAULT 0 COMMENT 'SKU销量',
    `bar_code` VARCHAR(100) COMMENT '条码',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    INDEX `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='商品SKU表';

-- ----------------------------------------------------------------
-- 3.4 商品评论表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `product_comment`;
CREATE TABLE `product_comment` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '评论ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `order_id` BIGINT COMMENT '关联订单ID',
    `reply_content` TEXT COMMENT '商家回复内容',
    `star` TINYINT DEFAULT 5 COMMENT '评分（1-5）',
    `content` TEXT COMMENT '评论内容',
    `pictures` JSON COMMENT '评论图片（JSON数组）',
    `is_show` TINYINT DEFAULT 1 COMMENT '是否显示：0-隐藏，1-显示',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    INDEX `idx_product_id` (`product_id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='商品评论表';

-- ----------------------------------------------------------------
-- 3.5 品牌表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `brand`;
CREATE TABLE `brand` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '品牌ID',
    `name` VARCHAR(100) NOT NULL COMMENT '品牌名称',
    `logo` VARCHAR(500) COMMENT '品牌Logo',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `is_show` TINYINT DEFAULT 1 COMMENT '是否显示：0-隐藏，1-显示',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='品牌表';

-- ----------------------------------------------------------------
-- 3.6 品牌分类关联表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `brand_category`;
CREATE TABLE `brand_category` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `brand_id` BIGINT NOT NULL COMMENT '品牌ID',
    `category_id` BIGINT NOT NULL COMMENT '分类ID',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    UNIQUE KEY `uk_brand_category` (`brand_id`, `category_id`),
    INDEX `idx_category_id` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='品牌分类关联表';

-- ----------------------------------------------------------------
-- 3.7 商品保障服务表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `product_guarantee`;
CREATE TABLE `product_guarantee` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `name` VARCHAR(200) NOT NULL COMMENT '保障名称',
    `icon` VARCHAR(500) COMMENT '图标',
    `description` TEXT COMMENT '描述',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='商品保障服务表';