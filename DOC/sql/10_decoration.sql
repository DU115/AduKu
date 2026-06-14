-- ================================================================
-- 模块10：装修管理（页面模板/素材/氛围图/活动边框）
-- 表：page_template, material_category, material,
--      activity_atmosphere, activity_frame
-- ================================================================

USE `union_biz`;

-- ----------------------------------------------------------------
-- 10.1 页面模板表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `page_template`;
CREATE TABLE `page_template` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '模板ID',
    `name` VARCHAR(100) NOT NULL COMMENT '模板名称',
    `type` VARCHAR(20) NOT NULL COMMENT '类型：index/micropage',
    `content` JSON COMMENT '模板内容（JSON）',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-草稿，1-已发布',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='页面模板表';

-- ----------------------------------------------------------------
-- 10.2 素材分类表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `material_category`;
CREATE TABLE `material_category` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    `pid` BIGINT DEFAULT 0 COMMENT '父分类ID',
    `name` VARCHAR(100) NOT NULL COMMENT '分类名称',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='素材分类表';

-- ----------------------------------------------------------------
-- 10.3 素材表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `material`;
CREATE TABLE `material` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '素材ID',
    `category_id` BIGINT COMMENT '素材分类ID',
    `name` VARCHAR(100) COMMENT '素材名称',
    `type` VARCHAR(20) COMMENT '类型：image/video',
    `url` VARCHAR(500) NOT NULL COMMENT '素材URL',
    `size` BIGINT COMMENT '文件大小（字节）',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    INDEX `idx_category_id` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='素材表';

-- ----------------------------------------------------------------
-- 10.4 活动氛围图管理表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `activity_atmosphere`;
CREATE TABLE `activity_atmosphere` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `name` VARCHAR(100) NOT NULL COMMENT '氛围图名称',
    `type` VARCHAR(30) NOT NULL COMMENT '活动类型：seckill-秒杀/bargain-砍价/combination-拼团/coupon-优惠券/general-通用',
    `image` VARCHAR(500) NOT NULL COMMENT '氛围图图片URL',
    `link` VARCHAR(500) COMMENT '跳转链接',
    `sort` INT DEFAULT 0 COMMENT '排序（数值越大越靠前）',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `start_time` DATETIME COMMENT '生效开始时间',
    `end_time` DATETIME COMMENT '生效结束时间',
    `remark` VARCHAR(500) COMMENT '备注说明',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    INDEX `idx_type_status` (`type`, `status`),
    INDEX `idx_sort` (`sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='活动氛围图管理表';

-- ----------------------------------------------------------------
-- 10.5 活动边框管理表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `activity_frame`;
CREATE TABLE `activity_frame` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `name` VARCHAR(100) NOT NULL COMMENT '边框名称',
    `type` VARCHAR(30) NOT NULL COMMENT '活动类型：seckill-秒杀/bargain-砍价/combination-拼团/coupon-优惠券/general-通用',
    `frame_image` VARCHAR(500) COMMENT '边框图片URL（图片边框模式）',
    `border_color` VARCHAR(20) COMMENT '边框颜色（颜色边框模式，如#FF0000）',
    `bg_color` VARCHAR(20) COMMENT '背景颜色',
    `text_color` VARCHAR(20) DEFAULT '#FFFFFF' COMMENT '文字颜色',
    `border_radius` INT DEFAULT 8 COMMENT '圆角大小（px）',
    `border_width` INT DEFAULT 2 COMMENT '边框宽度（px）',
    `style_type` TINYINT DEFAULT 1 COMMENT '边框样式类型：1-颜色边框，2-图片边框',
    `sort` INT DEFAULT 0 COMMENT '排序（数值越大越靠前）',
    `status` TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    `remark` VARCHAR(500) COMMENT '备注说明',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    INDEX `idx_type_status` (`type`, `status`),
    INDEX `idx_sort` (`sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='活动边框管理表';