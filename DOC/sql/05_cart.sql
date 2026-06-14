-- ================================================================
-- 模块5：购物车
-- 表：cart
-- ================================================================

USE `union_biz`;

-- ----------------------------------------------------------------
-- 5.1 购物车表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `cart`;
CREATE TABLE `cart` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '购物车ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `product_sku_id` BIGINT COMMENT '商品SKU ID',
    `product_name` VARCHAR(200) COMMENT '商品名称',
    `product_image` VARCHAR(500) COMMENT '商品图片',
    `sku_info` VARCHAR(500) COMMENT 'SKU规格描述',
    `price` DECIMAL(10,2) NOT NULL COMMENT '商品单价',
    `num` INT NOT NULL DEFAULT 1 COMMENT '购买数量',
    `checked` TINYINT NOT NULL DEFAULT 1 COMMENT '是否选中：0-未选中，1-已选中',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_product_id` (`product_id`),
    INDEX `idx_cart_user_checked` (`user_id`, `checked`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='购物车表';