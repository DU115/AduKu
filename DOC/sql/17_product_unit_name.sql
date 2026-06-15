-- ============================================================
-- Day 13-14 联调修复: product 表添加 unit_name 字段
-- 修复 P2 Bug: 前端提交商品时发送 unitName 字段，后端需对应数据库列
-- ============================================================

ALTER TABLE product ADD COLUMN unit_name VARCHAR(20) DEFAULT NULL COMMENT '商品单位（如：件、箱、盒）' AFTER collect_url;