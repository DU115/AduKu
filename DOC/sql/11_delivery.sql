-- ================================================================
-- 模块11：物流配送（运费模板/提货点/核销员）
-- 表：freight_template, freight_template_region,
--      pickup_point, verifier, verify_order
-- ================================================================

USE `union_biz`;

-- ----------------------------------------------------------------
-- 11.1 运费模板表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `freight_template`;
CREATE TABLE `freight_template` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '模板ID',
    `name` VARCHAR(100) NOT NULL COMMENT '模板名称',
    `type` TINYINT NOT NULL DEFAULT 1 COMMENT '计费方式：1-按件，2-按重量，3-按体积',
    `first_amount` DECIMAL(10,2) DEFAULT 1.00 COMMENT '首件/首重/首体积',
    `first_price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '首费（元）',
    `additional_amount` DECIMAL(10,2) DEFAULT 1.00 COMMENT '续件/续重/续体积',
    `additional_price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '续费（元）',
    `is_free` TINYINT DEFAULT 0 COMMENT '是否全场包邮：0-否，1-是',
    `free_amount` DECIMAL(10,2) DEFAULT 0.00 COMMENT '满X元包邮（0表示不启用）',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='运费模板表';

-- ----------------------------------------------------------------
-- 11.2 运费模板地区运费表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `freight_template_region`;
CREATE TABLE `freight_template_region` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `template_id` BIGINT NOT NULL COMMENT '运费模板ID',
    `region_names` TEXT COMMENT '地区名称列表（JSON数组）',
    `first_amount` DECIMAL(10,2) DEFAULT 1.00 COMMENT '首件/首重/首体积',
    `first_price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '首费（元）',
    `additional_amount` DECIMAL(10,2) DEFAULT 1.00 COMMENT '续件/续重/续体积',
    `additional_price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '续费（元）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='运费模板地区运费表';

-- ----------------------------------------------------------------
-- 11.3 提货点表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `pickup_point`;
CREATE TABLE `pickup_point` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '提货点ID',
    `name` VARCHAR(100) NOT NULL COMMENT '提货点名称',
    `address` VARCHAR(500) NOT NULL COMMENT '详细地址',
    `phone` VARCHAR(20) COMMENT '联系电话',
    `province` VARCHAR(50) COMMENT '省',
    `city` VARCHAR(50) COMMENT '市',
    `district` VARCHAR(50) COMMENT '区/县',
    `longitude` DECIMAL(10,7) COMMENT '经度',
    `latitude` DECIMAL(10,7) COMMENT '纬度',
    `work_time` VARCHAR(100) COMMENT '营业时间（如：09:00-21:00）',
    `description` VARCHAR(500) COMMENT '提货点说明',
    `is_default` TINYINT DEFAULT 0 COMMENT '是否默认：0-否，1-是',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='提货点表';

-- ----------------------------------------------------------------
-- 11.4 核销员表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `verifier`;
CREATE TABLE `verifier` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '核销员ID',
    `name` VARCHAR(50) NOT NULL COMMENT '核销员姓名',
    `phone` VARCHAR(20) COMMENT '手机号',
    `avatar` VARCHAR(500) COMMENT '头像',
    `pickup_point_id` BIGINT COMMENT '所属提货点ID',
    `admin_id` BIGINT COMMENT '关联管理员ID',
    `verify_count` INT DEFAULT 0 COMMENT '核销次数',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='核销员表';

-- ----------------------------------------------------------------
-- 11.5 核销订单记录表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `verify_order`;
CREATE TABLE `verify_order` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `order_no` VARCHAR(64) COMMENT '订单编号',
    `verifier_id` BIGINT NOT NULL COMMENT '核销员ID',
    `verifier_name` VARCHAR(50) COMMENT '核销员姓名',
    `pickup_point_id` BIGINT COMMENT '提货点ID',
    `verify_code` VARCHAR(32) COMMENT '核销码',
    `verify_time` DATETIME COMMENT '核销时间',
    `status` TINYINT DEFAULT 0 COMMENT '状态：0-待核销，1-已核销',
    `remark` VARCHAR(500) COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='核销订单记录表';