-- ================================================================
-- 模块13：数据统计
-- 表：daily_statistics, product_sales_rank
-- ================================================================

USE `union_biz`;

-- ----------------------------------------------------------------
-- 13.1 每日数据统计汇总表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `daily_statistics`;
CREATE TABLE `daily_statistics` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `stat_date` DATE NOT NULL COMMENT '统计日期',
    `total_sales` DECIMAL(12,2) DEFAULT 0.00 COMMENT '当日销售总额',
    `order_count` INT DEFAULT 0 COMMENT '当日订单总数',
    `paid_order_count` INT DEFAULT 0 COMMENT '当日已支付订单数',
    `refund_order_count` INT DEFAULT 0 COMMENT '当日退款订单数',
    `refund_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '当日退款总金额',
    `pay_price_avg` DECIMAL(10,2) DEFAULT 0.00 COMMENT '当日客单价',
    `new_user_count` INT DEFAULT 0 COMMENT '当日新增用户数',
    `total_user_count` INT DEFAULT 0 COMMENT '累计用户总数',
    `active_user_count` INT DEFAULT 0 COMMENT '当日活跃用户数',
    `new_product_count` INT DEFAULT 0 COMMENT '当日新上架商品数',
    `total_product_count` INT DEFAULT 0 COMMENT '累计商品总数',
    `sales_growth_rate` DECIMAL(8,4) DEFAULT 0.0000 COMMENT '销售额环比增长率（%）',
    `user_growth_rate` DECIMAL(8,4) DEFAULT 0.0000 COMMENT '用户增长率（%）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    UNIQUE KEY `uk_stat_date` (`stat_date`),
    INDEX `idx_stat_date` (`stat_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='每日数据统计汇总表';

-- ----------------------------------------------------------------
-- 13.2 商品销量排行统计表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `product_sales_rank`;
CREATE TABLE `product_sales_rank` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `stat_date` DATE NOT NULL COMMENT '统计日期',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `product_name` VARCHAR(200) COMMENT '商品名称',
    `product_image` VARCHAR(500) COMMENT '商品主图',
    `category_id` BIGINT COMMENT '分类ID',
    `category_name` VARCHAR(100) COMMENT '分类名称',
    `sales_count` INT DEFAULT 0 COMMENT '当日销量',
    `sales_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '当日销售额',
    `total_sales_count` INT DEFAULT 0 COMMENT '累计总销量',
    `rank_no` INT DEFAULT 0 COMMENT '当日排名',
    `rank_change` INT DEFAULT 0 COMMENT '排名变化（正数上升，负数下降，0不变）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    UNIQUE KEY `uk_date_product` (`stat_date`, `product_id`),
    INDEX `idx_stat_date` (`stat_date`),
    INDEX `idx_product_id` (`product_id`),
    INDEX `idx_date_rank` (`stat_date`, `rank_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='商品销量排行统计表';