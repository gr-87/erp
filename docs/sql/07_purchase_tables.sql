-- =============================================
-- Day 7: 采购管理相关表
-- =============================================

USE `erp`;

-- 采购申请单表
CREATE TABLE IF NOT EXISTS `pur_request` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `request_no` VARCHAR(50) NOT NULL COMMENT '申请单号',
    `request_date` DATE NOT NULL COMMENT '申请日期',
    `expect_date` DATE DEFAULT NULL COMMENT '期望到货日期',
    `applicant_id` BIGINT DEFAULT NULL COMMENT '申请人ID',
    `dept_id` BIGINT DEFAULT NULL COMMENT '申请部门ID',
    `total_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '申请总金额',
    `status` TINYINT DEFAULT 0 COMMENT '状态(0草稿 1待审核 2已审核 3已驳回 4已转订单)',
    `audit_user_id` BIGINT DEFAULT NULL COMMENT '审核人ID',
    `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
    `audit_remark` VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '申请备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_request_no` (`request_no`),
    KEY `idx_status` (`status`),
    KEY `idx_request_date` (`request_date`),
    KEY `idx_applicant_id` (`applicant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购申请单表';

-- 采购申请明细表
CREATE TABLE IF NOT EXISTS `pur_request_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `request_id` BIGINT NOT NULL COMMENT '申请单ID',
    `goods_id` BIGINT NOT NULL COMMENT '商品ID',
    `goods_code` VARCHAR(50) DEFAULT NULL COMMENT '商品编码',
    `goods_name` VARCHAR(100) DEFAULT NULL COMMENT '商品名称',
    `spec` VARCHAR(100) DEFAULT NULL COMMENT '规格型号',
    `unit_id` BIGINT DEFAULT NULL COMMENT '单位ID',
    `unit_name` VARCHAR(20) DEFAULT NULL COMMENT '单位名称',
    `request_qty` DECIMAL(10,2) NOT NULL COMMENT '申请数量',
    `reference_price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '参考单价',
    `amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '金额',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    KEY `idx_request_id` (`request_id`),
    KEY `idx_goods_id` (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购申请明细表';

-- 采购订单表
CREATE TABLE IF NOT EXISTS `pur_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_no` VARCHAR(50) NOT NULL COMMENT '订单号',
    `request_id` BIGINT DEFAULT NULL COMMENT '关联申请单ID',
    `supplier_id` BIGINT NOT NULL COMMENT '供应商ID',
    `supplier_name` VARCHAR(100) DEFAULT NULL COMMENT '供应商名称',
    `order_date` DATE NOT NULL COMMENT '订单日期',
    `expect_date` DATE DEFAULT NULL COMMENT '预计到货日期',
    `warehouse_id` BIGINT DEFAULT NULL COMMENT '收货仓库ID',
    `total_qty` DECIMAL(10,2) DEFAULT 0.00 COMMENT '总数量',
    `total_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '总金额',
    `discount_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '优惠金额',
    `payable_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '应付金额',
    `paid_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '已付金额',
    `status` TINYINT DEFAULT 0 COMMENT '状态(0草稿 1待审核 2已审核 3部分入库 4已完成 5已关闭)',
    `operator_id` BIGINT DEFAULT NULL COMMENT '制单人ID',
    `audit_user_id` BIGINT DEFAULT NULL COMMENT '审核人ID',
    `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
    `audit_remark` VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_supplier_id` (`supplier_id`),
    KEY `idx_order_date` (`order_date`),
    KEY `idx_status` (`status`),
    KEY `idx_request_id` (`request_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购订单表';

-- 采购订单明细表
CREATE TABLE IF NOT EXISTS `pur_order_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `goods_id` BIGINT NOT NULL COMMENT '商品ID',
    `goods_code` VARCHAR(50) DEFAULT NULL COMMENT '商品编码',
    `goods_name` VARCHAR(100) DEFAULT NULL COMMENT '商品名称',
    `spec` VARCHAR(100) DEFAULT NULL COMMENT '规格型号',
    `unit_id` BIGINT DEFAULT NULL COMMENT '单位ID',
    `unit_name` VARCHAR(20) DEFAULT NULL COMMENT '单位名称',
    `order_qty` DECIMAL(10,2) NOT NULL COMMENT '订购数量',
    `received_qty` DECIMAL(10,2) DEFAULT 0.00 COMMENT '已入库数量',
    `price` DECIMAL(10,2) NOT NULL COMMENT '单价',
    `amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '金额',
    `tax_rate` DECIMAL(5,2) DEFAULT 0.00 COMMENT '税率(%)',
    `tax_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '税额',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_goods_id` (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购订单明细表';

-- 采购入库单表
CREATE TABLE IF NOT EXISTS `pur_receipt` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `receipt_no` VARCHAR(50) NOT NULL COMMENT '入库单号',
    `order_id` BIGINT DEFAULT NULL COMMENT '关联采购订单ID',
    `order_no` VARCHAR(50) DEFAULT NULL COMMENT '采购订单号',
    `supplier_id` BIGINT DEFAULT NULL COMMENT '供应商ID',
    `supplier_name` VARCHAR(100) DEFAULT NULL COMMENT '供应商名称',
    `warehouse_id` BIGINT NOT NULL COMMENT '入库仓库ID',
    `warehouse_name` VARCHAR(100) DEFAULT NULL COMMENT '仓库名称',
    `receipt_date` DATE NOT NULL COMMENT '入库日期',
    `total_qty` DECIMAL(10,2) DEFAULT 0.00 COMMENT '总数量',
    `total_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '总金额',
    `status` TINYINT DEFAULT 0 COMMENT '状态(0草稿 1已确认)',
    `operator_id` BIGINT DEFAULT NULL COMMENT '经办人ID',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_receipt_no` (`receipt_no`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_receipt_date` (`receipt_date`),
    KEY `idx_warehouse_id` (`warehouse_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购入库单表';

-- 采购入库明细表
CREATE TABLE IF NOT EXISTS `pur_receipt_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `receipt_id` BIGINT NOT NULL COMMENT '入库单ID',
    `order_item_id` BIGINT DEFAULT NULL COMMENT '订单明细ID',
    `goods_id` BIGINT NOT NULL COMMENT '商品ID',
    `goods_code` VARCHAR(50) DEFAULT NULL COMMENT '商品编码',
    `goods_name` VARCHAR(100) DEFAULT NULL COMMENT '商品名称',
    `spec` VARCHAR(100) DEFAULT NULL COMMENT '规格型号',
    `unit_name` VARCHAR(20) DEFAULT NULL COMMENT '单位名称',
    `order_qty` DECIMAL(10,2) DEFAULT 0.00 COMMENT '订购数量',
    `receipt_qty` DECIMAL(10,2) NOT NULL COMMENT '入库数量',
    `price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '单价',
    `amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '金额',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    KEY `idx_receipt_id` (`receipt_id`),
    KEY `idx_goods_id` (`goods_id`),
    KEY `idx_order_item_id` (`order_item_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购入库明细表';

-- 采购退货单表
CREATE TABLE IF NOT EXISTS `pur_return` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `return_no` VARCHAR(50) NOT NULL COMMENT '退货单号',
    `receipt_id` BIGINT DEFAULT NULL COMMENT '关联入库单ID',
    `supplier_id` BIGINT DEFAULT NULL COMMENT '供应商ID',
    `supplier_name` VARCHAR(100) DEFAULT NULL COMMENT '供应商名称',
    `warehouse_id` BIGINT DEFAULT NULL COMMENT '退货仓库ID',
    `warehouse_name` VARCHAR(100) DEFAULT NULL COMMENT '仓库名称',
    `return_date` DATE NOT NULL COMMENT '退货日期',
    `total_qty` DECIMAL(10,2) DEFAULT 0.00 COMMENT '总数量',
    `total_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '总金额',
    `return_reason` VARCHAR(500) DEFAULT NULL COMMENT '退货原因',
    `status` TINYINT DEFAULT 0 COMMENT '状态(0草稿 1已确认)',
    `operator_id` BIGINT DEFAULT NULL COMMENT '经办人ID',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_return_no` (`return_no`),
    KEY `idx_receipt_id` (`receipt_id`),
    KEY `idx_return_date` (`return_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购退货单表';

-- 采购退货明细表
CREATE TABLE IF NOT EXISTS `pur_return_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `return_id` BIGINT NOT NULL COMMENT '退货单ID',
    `goods_id` BIGINT NOT NULL COMMENT '商品ID',
    `goods_code` VARCHAR(50) DEFAULT NULL COMMENT '商品编码',
    `goods_name` VARCHAR(100) DEFAULT NULL COMMENT '商品名称',
    `spec` VARCHAR(100) DEFAULT NULL COMMENT '规格型号',
    `unit_name` VARCHAR(20) DEFAULT NULL COMMENT '单位名称',
    `return_qty` DECIMAL(10,2) NOT NULL COMMENT '退货数量',
    `price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '单价',
    `amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '金额',
    `return_reason` VARCHAR(255) DEFAULT NULL COMMENT '退货原因',
    PRIMARY KEY (`id`),
    KEY `idx_return_id` (`return_id`),
    KEY `idx_goods_id` (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采购退货明细表';

-- 库存表（用于库存联动）
CREATE TABLE IF NOT EXISTS `wms_stock` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `warehouse_id` BIGINT NOT NULL COMMENT '仓库ID',
    `goods_id` BIGINT NOT NULL COMMENT '商品ID',
    `goods_code` VARCHAR(50) DEFAULT NULL COMMENT '商品编码',
    `goods_name` VARCHAR(100) DEFAULT NULL COMMENT '商品名称',
    `stock_qty` DECIMAL(10,2) DEFAULT 0.00 COMMENT '库存数量',
    `lock_qty` DECIMAL(10,2) DEFAULT 0.00 COMMENT '锁定数量',
    `available_qty` DECIMAL(10,2) DEFAULT 0.00 COMMENT '可用数量',
    `cost_price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '成本单价',
    `cost_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '成本金额',
    `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_warehouse_goods` (`warehouse_id`, `goods_id`),
    KEY `idx_goods_id` (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存表';

-- 库存流水表
CREATE TABLE IF NOT EXISTS `wms_stock_flow` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `warehouse_id` BIGINT NOT NULL COMMENT '仓库ID',
    `goods_id` BIGINT NOT NULL COMMENT '商品ID',
    `goods_code` VARCHAR(50) DEFAULT NULL COMMENT '商品编码',
    `goods_name` VARCHAR(100) DEFAULT NULL COMMENT '商品名称',
    `flow_type` TINYINT NOT NULL COMMENT '流水类型(1采购入库 2采购退货 3销售出库 4销售退货 5调拨入 6调拨出 7盘盈 8盘亏)',
    `flow_qty` DECIMAL(10,2) NOT NULL COMMENT '流水数量(正入负出)',
    `before_qty` DECIMAL(10,2) DEFAULT 0.00 COMMENT '变动前数量',
    `after_qty` DECIMAL(10,2) DEFAULT 0.00 COMMENT '变动后数量',
    `bill_type` VARCHAR(20) DEFAULT NULL COMMENT '单据类型',
    `bill_id` BIGINT DEFAULT NULL COMMENT '单据ID',
    `bill_no` VARCHAR(50) DEFAULT NULL COMMENT '单据号',
    `operator_id` BIGINT DEFAULT NULL COMMENT '操作人ID',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_warehouse_goods` (`warehouse_id`, `goods_id`),
    KEY `idx_bill` (`bill_type`, `bill_id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存流水表';

-- 应付账款表（用于财务联动）
CREATE TABLE IF NOT EXISTS `fin_payable` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `payable_no` VARCHAR(50) NOT NULL COMMENT '应付单号',
    `supplier_id` BIGINT NOT NULL COMMENT '供应商ID',
    `supplier_name` VARCHAR(100) DEFAULT NULL COMMENT '供应商名称',
    `bill_type` VARCHAR(20) NOT NULL COMMENT '单据类型(RECEIPT入库 RETURN退货)',
    `bill_id` BIGINT NOT NULL COMMENT '单据ID',
    `bill_no` VARCHAR(50) DEFAULT NULL COMMENT '单据号',
    `bill_date` DATE NOT NULL COMMENT '单据日期',
    `payable_amount` DECIMAL(12,2) NOT NULL COMMENT '应付金额',
    `paid_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '已付金额',
    `unpaid_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '未付金额',
    `status` TINYINT DEFAULT 0 COMMENT '状态(0未付 1部分付 2已付)',
    `due_date` DATE DEFAULT NULL COMMENT '到期日期',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_payable_no` (`payable_no`),
    KEY `idx_supplier_id` (`supplier_id`),
    KEY `idx_bill` (`bill_type`, `bill_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='应付账款表';
