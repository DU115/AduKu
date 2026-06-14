-- ================================================================
-- 模块9：分销管理
-- 表：distribution_config, distribution_user
-- ================================================================

USE `union_biz`;

-- ----------------------------------------------------------------
-- 9.1 分销配置表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `distribution_config`;
CREATE TABLE `distribution_config` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `config_key` VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
    `config_value` VARCHAR(500) COMMENT '配置值',
    `description` VARCHAR(500) COMMENT '配置说明',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='分销配置表';

-- ----------------------------------------------------------------
-- 9.2 分销员表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `distribution_user`;
CREATE TABLE `distribution_user` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `spread_count` INT DEFAULT 0 COMMENT '推广用户数量',
    `order_count` INT DEFAULT 0 COMMENT '推广订单数量',
    `order_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '推广订单金额',
    `total_commission` DECIMAL(12,2) DEFAULT 0.00 COMMENT '佣金总金额',
    `withdraw_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '已提现金额',
    `frozen_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '冻结金额',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='分销员表';