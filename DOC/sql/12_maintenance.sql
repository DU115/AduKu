-- ================================================================
-- 模块12：维护管理（物流公司/配置分类/组合数据/表单配置）
-- 表：express_company, config_category, config_group, form_config
-- ================================================================

USE `union_biz`;

-- ----------------------------------------------------------------
-- 12.1 物流公司表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `express_company`;
CREATE TABLE `express_company` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '物流公司ID',
    `name` VARCHAR(100) NOT NULL COMMENT '物流公司名称',
    `code` VARCHAR(50) COMMENT '物流公司编码',
    `logo` VARCHAR(500) COMMENT '物流公司logo',
    `url` VARCHAR(500) COMMENT '物流查询URL',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    INDEX `idx_code` (`code`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='物流公司表';

-- ----------------------------------------------------------------
-- 12.2 配置分类表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `config_category`;
CREATE TABLE `config_category` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    `name` VARCHAR(100) NOT NULL COMMENT '分类名称',
    `type` VARCHAR(50) COMMENT '分类类型标识',
    `description` VARCHAR(500) COMMENT '分类描述',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    INDEX `idx_type` (`type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='配置分类表';

-- ----------------------------------------------------------------
-- 12.3 组合数据表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `config_group`;
CREATE TABLE `config_group` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '组合数据ID',
    `category_id` BIGINT COMMENT '所属配置分类ID',
    `name` VARCHAR(100) NOT NULL COMMENT '组合数据名称',
    `code` VARCHAR(100) COMMENT '组合数据编码',
    `content` JSON COMMENT '组合数据内容（JSON格式）',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    INDEX `idx_category_id` (`category_id`),
    INDEX `idx_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='组合数据表';

-- ----------------------------------------------------------------
-- 12.4 表单配置表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `form_config`;
CREATE TABLE `form_config` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '表单配置ID',
    `name` VARCHAR(100) NOT NULL COMMENT '表单名称',
    `code` VARCHAR(100) COMMENT '表单编码',
    `fields` JSON COMMENT '表单字段配置（JSON格式）',
    `description` VARCHAR(500) COMMENT '表单描述',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    INDEX `idx_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='表单配置表';