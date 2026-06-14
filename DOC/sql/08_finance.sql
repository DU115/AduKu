-- ================================================================
-- 模块8：财务管理
-- 表：user_balance_log, withdraw_apply
-- ================================================================

USE `union_biz`;

-- ----------------------------------------------------------------
-- 8.1 资金变动日志表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `user_balance_log`;
CREATE TABLE `user_balance_log` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '变动金额（正为收入，负为支出）',
    `balance` DECIMAL(10,2) NOT NULL COMMENT '变动后余额',
    `type` VARCHAR(30) NOT NULL COMMENT '明细类型：recharge/pay/refund/withdraw/commission',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_type` (`type`),
    INDEX `idx_balance_log_user_type` (`user_id`, `type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='资金变动日志表';

-- ----------------------------------------------------------------
-- 8.2 提现申请表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `withdraw_apply`;
CREATE TABLE `withdraw_apply` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `amount` DECIMAL(10,2) NOT NULL COMMENT '提现金额',
    `pay_type` VARCHAR(20) COMMENT '提现方式：wechat/alipay/bank',
    `account_info` JSON COMMENT '收款账户信息（JSON）',
    `status` TINYINT DEFAULT 0 COMMENT '状态：0-待审核，1-已通过，2-已拒绝',
    `audit_time` DATETIME COMMENT '审核时间',
    `audit_remark` VARCHAR(500) COMMENT '审核备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='提现申请表';