-- ================================================================
-- 营销管理模块 - 增量迁移脚本
-- 为已有表添加新列以适配管理端功能
-- 执行方式: mysql -u用户名 -p密码 union_biz < 15_marketing_alter.sql
-- ================================================================

USE `union_biz`;

-- ----------------------------------------------------------------
-- 秒杀活动表：增加 sort 排序列
-- ----------------------------------------------------------------
ALTER TABLE `seckill_activity`
    ADD COLUMN `sort` INT DEFAULT 0 COMMENT '排序' AFTER `banner`;

-- ----------------------------------------------------------------
-- 砍价活动表：增加 name, start_time, end_time, sort 列
-- ----------------------------------------------------------------
ALTER TABLE `bargain_activity`
    ADD COLUMN `name` VARCHAR(100) NOT NULL DEFAULT '' COMMENT '活动名称' AFTER `id`,
    ADD COLUMN `start_time` DATETIME COMMENT '开始时间' AFTER `stock`,
    ADD COLUMN `end_time` DATETIME COMMENT '结束时间' AFTER `start_time`,
    ADD COLUMN `sort` INT DEFAULT 0 COMMENT '排序' AFTER `end_time`;

-- ----------------------------------------------------------------
-- 拼团活动表：增加 name, start_time, end_time, sort 列
-- ----------------------------------------------------------------
ALTER TABLE `combination_activity`
    ADD COLUMN `name` VARCHAR(100) NOT NULL DEFAULT '' COMMENT '活动名称' AFTER `id`,
    ADD COLUMN `start_time` DATETIME COMMENT '开始时间' AFTER `stock`,
    ADD COLUMN `end_time` DATETIME COMMENT '结束时间' AFTER `start_time`,
    ADD COLUMN `sort` INT DEFAULT 0 COMMENT '排序' AFTER `end_time`;

SELECT '营销管理模块增量迁移完成' AS result;