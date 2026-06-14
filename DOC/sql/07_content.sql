-- ================================================================
-- 模块7：内容管理
-- 表：article_category, article
-- ================================================================

USE `union_biz`;

-- ----------------------------------------------------------------
-- 7.1 文章分类表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `article_category`;
CREATE TABLE `article_category` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    `name` VARCHAR(100) NOT NULL COMMENT '分类名称',
    `icon` VARCHAR(500) COMMENT '分类图标',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `is_show` TINYINT DEFAULT 1 COMMENT '是否显示：0-隐藏，1-显示',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='文章分类表';

-- ----------------------------------------------------------------
-- 7.2 文章表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `article`;
CREATE TABLE `article` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '文章ID',
    `category_id` BIGINT COMMENT '文章分类ID',
    `title` VARCHAR(255) NOT NULL COMMENT '文章标题',
    `image` VARCHAR(500) COMMENT '文章封面图',
    `content` TEXT COMMENT '文章内容（富文本）',
    `description` VARCHAR(500) COMMENT '文章简介',
    `author` VARCHAR(50) COMMENT '作者',
    `read_count` INT DEFAULT 0 COMMENT '浏览量',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `is_show` TINYINT DEFAULT 1 COMMENT '是否显示：0-隐藏，1-显示',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    INDEX `idx_category_id` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='文章表';