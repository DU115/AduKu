-- ================================================================
-- 模块4：订单管理
-- 表：order_info, order_product
-- ================================================================

USE `union_biz`;

-- ----------------------------------------------------------------
-- 4.1 订单主表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `order_info`;
CREATE TABLE `order_info` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    `order_no` VARCHAR(64) NOT NULL UNIQUE COMMENT '订单编号',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `total_price` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '订单总价',
    `pay_price` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '实付金额',
    `freight_price` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '运费',
    `coupon_id` BIGINT COMMENT '优惠券ID',
    `coupon_price` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '优惠券抵扣金额',
    `integral_price` DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '积分抵扣金额',
    `pay_type` VARCHAR(20) COMMENT '支付方式：wechat/alipay/balance',
    `pay_time` DATETIME COMMENT '支付时间',
    `status` TINYINT NOT NULL DEFAULT 0 COMMENT '订单状态：0-待付款，1-待发货，2-待收货，3-待评价，4-交易完成，5-已取消，6-退款中，7-已退款',
    `remark` VARCHAR(500) COMMENT '订单备注',
    `receiver_name` VARCHAR(50) COMMENT '收货人姓名',
    `receiver_phone` VARCHAR(20) COMMENT '收货人电话',
    `receiver_address` VARCHAR(500) COMMENT '收货地址',
    `logistics_company` VARCHAR(50) COMMENT '物流公司',
    `logistics_no` VARCHAR(64) COMMENT '物流单号',
    `delivery_time` DATETIME COMMENT '发货时间',
    `receive_time` DATETIME COMMENT '收货时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_create_time` (`create_time`),
    INDEX `idx_order_user_status` (`user_id`, `status`),
    INDEX `idx_order_status_time` (`status`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='订单主表';

-- ----------------------------------------------------------------
-- 4.2 订单商品关联表
-- ----------------------------------------------------------------
DROP TABLE IF EXISTS `order_product`;
CREATE TABLE `order_product` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `product_id` BIGINT NOT NULL COMMENT '商品ID',
    `product_name` VARCHAR(255) COMMENT '商品名称',
    `product_image` VARCHAR(500) COMMENT '商品图片',
    `price` DECIMAL(10,2) COMMENT '商品单价',
    `pay_price` DECIMAL(10,2) COMMENT '实付单价',
    `quantity` INT DEFAULT 1 COMMENT '购买数量',
    `sku_id` BIGINT COMMENT 'SKU ID',
    `sku_info` VARCHAR(500) COMMENT '规格信息',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标记：0-正常，1-已删除',
    INDEX `idx_order_id` (`order_id`),
    INDEX `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='订单商品关联表';