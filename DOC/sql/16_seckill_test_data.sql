-- 秒杀活动测试数据
-- 插入一个当前正在进行的秒杀活动（时间覆盖当前时间）

-- 1. 插入秒杀活动
INSERT INTO `seckill_activity` (`name`, `start_time`, `end_time`, `banner`, `sort`, `status`, `create_time`, `update_time`, `del_flag`)
VALUES
('年中大促秒杀', '2026-06-01 00:00:00', '2026-12-31 23:59:59', NULL, 1, 1, NOW(), NOW(), 0),
('新品限时秒杀', '2026-06-15 00:00:00', '2026-06-30 23:59:59', NULL, 2, 1, NOW(), NOW(), 0);

-- 2. 插入秒杀商品（关联现有商品 id=19, id=20）
INSERT INTO `seckill_product` (`activity_id`, `product_id`, `seckill_price`, `seckill_stock`, `sort`, `status`, `create_time`, `update_time`, `del_flag`)
VALUES
(1, 19, 59.00, 100, 1, 1, NOW(), NOW(), 0),
(1, 20, 49.00, 50, 2, 1, NOW(), NOW(), 0),
(2, 19, 79.00, 200, 1, 1, NOW(), NOW(), 0);
