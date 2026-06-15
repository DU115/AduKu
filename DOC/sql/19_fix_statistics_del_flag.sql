-- ================================================================
-- 模块19：修复统计表缺少 del_flag 列
-- 原因：DailyStatistics 和 ProductSalesRank 继承 BaseEntity，
--       BaseEntity 有 @TableLogic(delFlag)，MyBatis-Plus 自动添加
--       WHERE del_flag = 0，但建表 DDL 中漏了该列，导致查询500
-- ================================================================

USE `union_biz`;

-- 19.1 daily_statistics 添加 del_flag
ALTER TABLE `daily_statistics`
    ADD COLUMN `del_flag` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除' AFTER `update_time`;

-- 19.2 product_sales_rank 添加 del_flag
ALTER TABLE `product_sales_rank`
    ADD COLUMN `del_flag` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除' AFTER `update_time`;

-- 同时修复 13_statistics.sql 中的建表脚本（后续重新建表时包含该列）