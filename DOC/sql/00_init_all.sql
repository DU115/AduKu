-- ================================================================
-- 聚商盈一体化电商系统 - 数据库一键初始化脚本
-- 数据库：MySQL 8.0+
-- 字符集：utf8mb4
-- 排序规则：utf8mb4_general_ci
-- 存储引擎：InnoDB
--
-- 使用方式：
--   方式1（命令行）：
--     mysql -u root -p < DOC/sql/00_init_all.sql
--
--   方式2（MySQL客户端内）：
--     source DOC/sql/00_init_all.sql
--
--   方式3（Python脚本）：
--     python run_sql.py DOC/sql/00_init_all.sql
--
-- 执行顺序：建库 → 建表（按模块） → 初始数据
-- 总计：42张表，13个业务模块，覆盖287个API接口
-- ================================================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS `union_biz` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `union_biz`;

-- ================================================================
-- 第一部分：建表（按模块顺序）
-- ================================================================

-- 模块1：系统管理（7张表）
-- sys_role, sys_admin, sys_menu, sys_role_menu, sys_config, sys_oper_log, notification_config
source DOC/sql/01_system.sql;

-- 模块2：用户管理（7张表）
-- user, user_group, user_level, user_tag, user_tag_relation, user_address, user_favorite
source DOC/sql/02_user.sql;

-- 模块3：商品管理（7张表）
-- product_category, product, product_sku, product_comment, brand, brand_category, product_guarantee
source DOC/sql/03_product.sql;

-- 模块4：订单管理（2张表）
-- order_info, order_product
source DOC/sql/04_order.sql;

-- 模块5：购物车（1张表）
-- cart
source DOC/sql/05_cart.sql;

-- 模块6：营销管理（11张表）
-- coupon, coupon_record, integral_log, seckill_activity, seckill_product,
-- bargain_activity, bargain_record, bargain_help_record,
-- combination_activity, combination_record, combination_member
source DOC/sql/06_marketing.sql;

-- 模块7：内容管理（2张表）
-- article_category, article
source DOC/sql/07_content.sql;

-- 模块8：财务管理（2张表）
-- user_balance_log, withdraw_apply
source DOC/sql/08_finance.sql;

-- 模块9：分销管理（2张表）
-- distribution_config, distribution_user
source DOC/sql/09_distribution.sql;

-- 模块10：装修管理（5张表）
-- page_template, material_category, material, activity_atmosphere, activity_frame
source DOC/sql/10_decoration.sql;

-- 模块11：物流配送（5张表）
-- freight_template, freight_template_region, pickup_point, verifier, verify_order
source DOC/sql/11_delivery.sql;

-- 模块12：维护管理（4张表）
-- express_company, config_category, config_group, form_config
source DOC/sql/12_maintenance.sql;

-- 模块13：数据统计（2张表）
-- daily_statistics, product_sales_rank
source DOC/sql/13_statistics.sql;

-- ================================================================
-- 第二部分：初始数据
-- ================================================================

source DOC/sql/14_init_data.sql;

-- ================================================================
-- 完成
-- ================================================================
SELECT '================================================' AS '';
SELECT '聚商盈一体化电商系统数据库初始化完成！' AS result;
SELECT '共创建 42 张表，覆盖 13 个业务模块' AS info;
SELECT '默认管理员：admin / 123456' AS admin_info;
SELECT '默认测试用户：13800000000 / 123456' AS user_info;
SELECT '================================================' AS '';