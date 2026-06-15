-- 插入测试统计数据
INSERT IGNORE INTO `daily_statistics` (`stat_date`, `total_sales`, `order_count`, `paid_order_count`, `refund_order_count`, `refund_amount`, `pay_price_avg`, `new_user_count`, `total_user_count`, `active_user_count`, `new_product_count`, `total_product_count`, `sales_growth_rate`, `user_growth_rate`)
VALUES (CURDATE(), 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);

-- 创建测试用户（如果不存在）
INSERT IGNORE INTO `user` (`id`, `phone`, `nickname`, `password`, `avatar`, `status`, `create_time`, `update_time`)
VALUES (999, '13800000000', '联调测试用户', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '', 1, NOW(), NOW());