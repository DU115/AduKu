-- ============================================================
-- Day 13-14 联调测试数据初始化
-- 创建联调测试用户 + 统计表（如不存在）
-- ============================================================

-- 创建测试用户（如果不存在）
INSERT IGNORE INTO `user` (`id`, `phone`, `nickname`, `password`, `avatar`, `status`, `create_time`, `update_time`)
VALUES (999, '13800000000', '联调测试用户', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '', 1, NOW(), NOW());
-- 密码: 123456 (BCrypt加密)

-- 创建 daily_statistics 表（如果不存在）
CREATE TABLE IF NOT EXISTS `daily_statistics` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `stat_date` DATE NOT NULL COMMENT '统计日期',
  `total_sales` DECIMAL(12,2) DEFAULT 0 COMMENT '总销售额',
  `total_orders` INT DEFAULT 0 COMMENT '总订单数',
  `total_users` INT DEFAULT 0 COMMENT '总用户数',
  `new_users` INT DEFAULT 0 COMMENT '新增用户数',
  `total_products` INT DEFAULT 0 COMMENT '总商品数',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_stat_date` (`stat_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='每日统计数据表';

-- 创建 product_sales_rank 表（如果不存在）
CREATE TABLE IF NOT EXISTS `product_sales_rank` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `product_id` BIGINT NOT NULL COMMENT '商品ID',
  `product_name` VARCHAR(200) DEFAULT '' COMMENT '商品名称',
  `total_sales` INT DEFAULT 0 COMMENT '总销量',
  `total_amount` DECIMAL(12,2) DEFAULT 0 COMMENT '总销售额',
  `rank_position` INT DEFAULT 0 COMMENT '排名',
  `stat_date` DATE NOT NULL COMMENT '统计日期',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_stat_date` (`stat_date`),
  KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品销量排行表';

-- 插入一条测试统计数据（使用实体类对应的列名）
INSERT IGNORE INTO `daily_statistics` (`stat_date`, `total_sales`, `order_count`, `paid_order_count`, `refund_order_count`, `refund_amount`, `pay_price_avg`, `new_user_count`, `total_user_count`, `active_user_count`, `new_product_count`, `total_product_count`, `sales_growth_rate`, `user_growth_rate`)
VALUES (CURDATE(), 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);
