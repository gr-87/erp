-- =============================================
-- Day 9: 仓库管理与零售管理相关表
-- =============================================

USE `erp`;

-- =============================================
-- 注意：以下表已在之前的SQL中创建，无需重复创建：
-- wms_stock (07_purchase_tables.sql) - 库存表
-- wms_stock_flow (07_purchase_tables.sql) - 库存流水表
-- =============================================

-- 盘点单表
CREATE TABLE IF NOT EXISTS `wms_inventory` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `inventory_no` VARCHAR(50) NOT NULL COMMENT '盘点单号',
    `warehouse_id` BIGINT NOT NULL COMMENT '盘点仓库ID',
    `warehouse_name` VARCHAR(100) DEFAULT NULL COMMENT '仓库名称',
    `inventory_type` TINYINT DEFAULT 1 COMMENT '盘点类型(1全盘 2抽盘)',
    `inventory_date` DATE NOT NULL COMMENT '盘点日期',
    `total_profit_qty` DECIMAL(10,2) DEFAULT 0.00 COMMENT '盘盈总数量',
    `total_profit_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '盘盈总金额',
    `total_loss_qty` DECIMAL(10,2) DEFAULT 0.00 COMMENT '盘亏总数量',
    `total_loss_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '盘亏总金额',
    `status` TINYINT DEFAULT 0 COMMENT '状态(0草稿 1盘点中 2待审核 3已审核 4已取消)',
    `operator_id` BIGINT DEFAULT NULL COMMENT '制单人ID',
    `operator_name` VARCHAR(50) DEFAULT NULL COMMENT '制单人姓名',
    `audit_user_id` BIGINT DEFAULT NULL COMMENT '审核人ID',
    `audit_user_name` VARCHAR(50) DEFAULT NULL COMMENT '审核人姓名',
    `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
    `audit_remark` VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_inventory_no` (`inventory_no`),
    KEY `idx_warehouse_id` (`warehouse_id`),
    KEY `idx_inventory_date` (`inventory_date`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='盘点单表';

-- 盘点明细表
CREATE TABLE IF NOT EXISTS `wms_inventory_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `inventory_id` BIGINT NOT NULL COMMENT '盘点单ID',
    `goods_id` BIGINT NOT NULL COMMENT '商品ID',
    `goods_code` VARCHAR(50) DEFAULT NULL COMMENT '商品编码',
    `goods_name` VARCHAR(100) DEFAULT NULL COMMENT '商品名称',
    `spec` VARCHAR(100) DEFAULT NULL COMMENT '规格型号',
    `unit_name` VARCHAR(20) DEFAULT NULL COMMENT '单位名称',
    `system_qty` DECIMAL(10,2) DEFAULT 0.00 COMMENT '系统数量',
    `actual_qty` DECIMAL(10,2) DEFAULT NULL COMMENT '实盘数量',
    `diff_qty` DECIMAL(10,2) DEFAULT 0.00 COMMENT '差异数量(实盘-系统)',
    `cost_price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '成本单价',
    `diff_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '差异金额',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    KEY `idx_inventory_id` (`inventory_id`),
    KEY `idx_goods_id` (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='盘点明细表';

-- 调拨单表
CREATE TABLE IF NOT EXISTS `wms_transfer` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `transfer_no` VARCHAR(50) NOT NULL COMMENT '调拨单号',
    `from_warehouse_id` BIGINT NOT NULL COMMENT '调出仓库ID',
    `from_warehouse_name` VARCHAR(100) DEFAULT NULL COMMENT '调出仓库名称',
    `to_warehouse_id` BIGINT NOT NULL COMMENT '调入仓库ID',
    `to_warehouse_name` VARCHAR(100) DEFAULT NULL COMMENT '调入仓库名称',
    `transfer_date` DATE NOT NULL COMMENT '调拨日期',
    `total_qty` DECIMAL(10,2) DEFAULT 0.00 COMMENT '总数量',
    `total_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '总金额',
    `status` TINYINT DEFAULT 0 COMMENT '状态(0草稿 1待审核 2已审核 3调出中 4已完成 5已取消)',
    `transfer_reason` VARCHAR(500) DEFAULT NULL COMMENT '调拨原因',
    `operator_id` BIGINT DEFAULT NULL COMMENT '制单人ID',
    `operator_name` VARCHAR(50) DEFAULT NULL COMMENT '制单人姓名',
    `audit_user_id` BIGINT DEFAULT NULL COMMENT '审核人ID',
    `audit_user_name` VARCHAR(50) DEFAULT NULL COMMENT '审核人姓名',
    `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
    `audit_remark` VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
    `out_time` DATETIME DEFAULT NULL COMMENT '调出时间',
    `out_user_id` BIGINT DEFAULT NULL COMMENT '调出确认人ID',
    `out_user_name` VARCHAR(50) DEFAULT NULL COMMENT '调出确认人姓名',
    `in_time` DATETIME DEFAULT NULL COMMENT '调入时间',
    `in_user_id` BIGINT DEFAULT NULL COMMENT '调入确认人ID',
    `in_user_name` VARCHAR(50) DEFAULT NULL COMMENT '调入确认人姓名',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_transfer_no` (`transfer_no`),
    KEY `idx_from_warehouse_id` (`from_warehouse_id`),
    KEY `idx_to_warehouse_id` (`to_warehouse_id`),
    KEY `idx_transfer_date` (`transfer_date`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='调拨单表';

-- 调拨明细表
CREATE TABLE IF NOT EXISTS `wms_transfer_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `transfer_id` BIGINT NOT NULL COMMENT '调拨单ID',
    `goods_id` BIGINT NOT NULL COMMENT '商品ID',
    `goods_code` VARCHAR(50) DEFAULT NULL COMMENT '商品编码',
    `goods_name` VARCHAR(100) DEFAULT NULL COMMENT '商品名称',
    `spec` VARCHAR(100) DEFAULT NULL COMMENT '规格型号',
    `unit_name` VARCHAR(20) DEFAULT NULL COMMENT '单位名称',
    `transfer_qty` DECIMAL(10,2) NOT NULL COMMENT '调拨数量',
    `actual_out_qty` DECIMAL(10,2) DEFAULT 0.00 COMMENT '实际调出数量',
    `actual_in_qty` DECIMAL(10,2) DEFAULT 0.00 COMMENT '实际调入数量',
    `cost_price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '成本单价',
    `amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '金额',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    KEY `idx_transfer_id` (`transfer_id`),
    KEY `idx_goods_id` (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='调拨明细表';

-- =============================================
-- 零售管理相关表
-- =============================================

-- 零售单表
CREATE TABLE IF NOT EXISTS `pos_sale` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `sale_no` VARCHAR(50) NOT NULL COMMENT '零售单号',
    `warehouse_id` BIGINT DEFAULT NULL COMMENT '门店/仓库ID',
    `warehouse_name` VARCHAR(100) DEFAULT NULL COMMENT '门店/仓库名称',
    `sale_date` DATE NOT NULL COMMENT '销售日期',
    `sale_time` DATETIME NOT NULL COMMENT '销售时间',
    `total_qty` DECIMAL(10,2) DEFAULT 0.00 COMMENT '总数量',
    `total_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '总金额',
    `discount_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '优惠金额',
    `receivable_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '应收金额',
    `received_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '实收金额',
    `change_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '找零金额',
    `member_id` BIGINT DEFAULT NULL COMMENT '会员ID',
    `member_name` VARCHAR(50) DEFAULT NULL COMMENT '会员名称',
    `cashier_id` BIGINT DEFAULT NULL COMMENT '收银员ID',
    `cashier_name` VARCHAR(50) DEFAULT NULL COMMENT '收银员姓名',
    `shift_id` BIGINT DEFAULT NULL COMMENT '班次ID',
    `status` TINYINT DEFAULT 1 COMMENT '状态(0挂单 1已完成 2已退货)',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_sale_no` (`sale_no`),
    KEY `idx_sale_date` (`sale_date`),
    KEY `idx_cashier_id` (`cashier_id`),
    KEY `idx_warehouse_id` (`warehouse_id`),
    KEY `idx_shift_id` (`shift_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='零售单表';

-- 零售明细表
CREATE TABLE IF NOT EXISTS `pos_sale_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `sale_id` BIGINT NOT NULL COMMENT '零售单ID',
    `goods_id` BIGINT NOT NULL COMMENT '商品ID',
    `goods_code` VARCHAR(50) DEFAULT NULL COMMENT '商品编码',
    `goods_name` VARCHAR(100) DEFAULT NULL COMMENT '商品名称',
    `spec` VARCHAR(100) DEFAULT NULL COMMENT '规格型号',
    `unit_name` VARCHAR(20) DEFAULT NULL COMMENT '单位名称',
    `qty` DECIMAL(10,2) NOT NULL COMMENT '数量',
    `price` DECIMAL(10,2) NOT NULL COMMENT '单价',
    `discount_rate` DECIMAL(5,2) DEFAULT 100.00 COMMENT '折扣率(%)',
    `amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '金额',
    `cost_price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '成本价',
    PRIMARY KEY (`id`),
    KEY `idx_sale_id` (`sale_id`),
    KEY `idx_goods_id` (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='零售明细表';

-- 零售支付记录表
CREATE TABLE IF NOT EXISTS `pos_sale_payment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `sale_id` BIGINT NOT NULL COMMENT '零售单ID',
    `payment_method` TINYINT NOT NULL COMMENT '支付方式(1现金 2微信 3支付宝 4银行卡 5会员储值)',
    `amount` DECIMAL(12,2) NOT NULL COMMENT '支付金额',
    `payment_no` VARCHAR(100) DEFAULT NULL COMMENT '支付流水号',
    `payment_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '支付时间',
    PRIMARY KEY (`id`),
    KEY `idx_sale_id` (`sale_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='零售支付记录表';

-- 交班记录表
CREATE TABLE IF NOT EXISTS `pos_shift` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `shift_no` VARCHAR(50) NOT NULL COMMENT '班次号',
    `warehouse_id` BIGINT DEFAULT NULL COMMENT '门店/仓库ID',
    `warehouse_name` VARCHAR(100) DEFAULT NULL COMMENT '门店/仓库名称',
    `cashier_id` BIGINT DEFAULT NULL COMMENT '收银员ID',
    `cashier_name` VARCHAR(50) DEFAULT NULL COMMENT '收银员姓名',
    `start_time` DATETIME NOT NULL COMMENT '开始时间',
    `end_time` DATETIME DEFAULT NULL COMMENT '结束时间',
    `opening_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '期初金额',
    `sale_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '销售金额',
    `return_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '退货金额',
    `cash_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '现金收款',
    `actual_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '实际现金',
    `difference` DECIMAL(12,2) DEFAULT 0.00 COMMENT '差异金额',
    `sale_count` INT DEFAULT 0 COMMENT '销售笔数',
    `return_count` INT DEFAULT 0 COMMENT '退货笔数',
    `status` TINYINT DEFAULT 0 COMMENT '状态(0进行中 1已交班)',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_shift_no` (`shift_no`),
    KEY `idx_cashier_id` (`cashier_id`),
    KEY `idx_warehouse_id` (`warehouse_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='交班记录表';

-- =============================================
-- 说明：
-- 1. wms_stock 表已在 07_purchase_tables.sql 中创建
--    字段: id, warehouse_id, goods_id, goods_code, goods_name, 
--          stock_qty, lock_qty, available_qty, cost_price, cost_amount, update_time
--    Java实体通过 @TableField("stock_qty") 映射到 currentQty 属性
--
-- 2. wms_stock_flow 表已在 07_purchase_tables.sql 中创建
--    用于记录库存变动流水，Day9复用此表
-- =============================================
