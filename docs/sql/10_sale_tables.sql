-- =============================================
-- Day 8: 销售管理相关表
-- =============================================

-- 销售报价单表
CREATE TABLE `sale_quotation` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `quotation_no` VARCHAR(50) NOT NULL COMMENT '报价单号',
    `customer_id` BIGINT NOT NULL COMMENT '客户ID',
    `customer_name` VARCHAR(100) DEFAULT NULL COMMENT '客户名称',
    `quotation_date` DATE NOT NULL COMMENT '报价日期',
    `valid_date` DATE DEFAULT NULL COMMENT '有效期至',
    `total_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '总金额',
    `status` TINYINT DEFAULT 0 COMMENT '状态(0草稿 1已发送 2已确认 3已失效 4已转订单)',
    `salesman_id` BIGINT DEFAULT NULL COMMENT '销售员ID',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_quotation_no` (`quotation_no`),
    KEY `idx_customer_id` (`customer_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售报价单表';

-- 销售报价明细表
CREATE TABLE `sale_quotation_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `quotation_id` BIGINT NOT NULL COMMENT '报价单ID',
    `goods_id` BIGINT NOT NULL COMMENT '商品ID',
    `goods_code` VARCHAR(50) DEFAULT NULL COMMENT '商品编码',
    `goods_name` VARCHAR(100) DEFAULT NULL COMMENT '商品名称',
    `spec` VARCHAR(100) DEFAULT NULL COMMENT '规格型号',
    `unit_name` VARCHAR(20) DEFAULT NULL COMMENT '单位名称',
    `qty` DECIMAL(10,2) NOT NULL COMMENT '数量',
    `price` DECIMAL(10,2) NOT NULL COMMENT '报价单价',
    `amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '金额',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    KEY `idx_quotation_id` (`quotation_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售报价明细表';

-- 销售订单表
CREATE TABLE `sale_order` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_no` VARCHAR(50) NOT NULL COMMENT '订单号',
    `quotation_id` BIGINT DEFAULT NULL COMMENT '关联报价单ID',
    `customer_id` BIGINT NOT NULL COMMENT '客户ID',
    `customer_name` VARCHAR(100) DEFAULT NULL COMMENT '客户名称',
    `order_date` DATE NOT NULL COMMENT '订单日期',
    `expect_date` DATE DEFAULT NULL COMMENT '预计发货日期',
    `delivery_address` VARCHAR(255) DEFAULT NULL COMMENT '收货地址',
    `contact` VARCHAR(50) DEFAULT NULL COMMENT '联系人',
    `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `total_qty` DECIMAL(10,2) DEFAULT 0.00 COMMENT '总数量',
    `total_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '总金额',
    `discount_rate` DECIMAL(5,2) DEFAULT 0.00 COMMENT '整单折扣率(%)',
    `discount_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '优惠金额',
    `receivable_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '应收金额',
    `received_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '已收金额',
    `settlement_type` TINYINT DEFAULT 1 COMMENT '结算方式(1现结 2账期)',
    `status` TINYINT DEFAULT 0 COMMENT '状态(0草稿 1待审核 2已审核 3部分发货 4已发货 5已完成 6已关闭)',
    `payment_status` TINYINT DEFAULT 0 COMMENT '付款状态(0未付 1部分付 2已付清)',
    `salesman_id` BIGINT DEFAULT NULL COMMENT '销售员ID',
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
    KEY `idx_customer_id` (`customer_id`),
    KEY `idx_order_date` (`order_date`),
    KEY `idx_status` (`status`),
    KEY `idx_salesman_id` (`salesman_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售订单表';

-- 销售订单明细表
CREATE TABLE `sale_order_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `order_id` BIGINT NOT NULL COMMENT '订单ID',
    `goods_id` BIGINT NOT NULL COMMENT '商品ID',
    `goods_code` VARCHAR(50) DEFAULT NULL COMMENT '商品编码',
    `goods_name` VARCHAR(100) DEFAULT NULL COMMENT '商品名称',
    `spec` VARCHAR(100) DEFAULT NULL COMMENT '规格型号',
    `unit_name` VARCHAR(20) DEFAULT NULL COMMENT '单位名称',
    `order_qty` DECIMAL(10,2) NOT NULL COMMENT '订购数量',
    `delivered_qty` DECIMAL(10,2) DEFAULT 0.00 COMMENT '已发货数量',
    `price` DECIMAL(10,2) NOT NULL COMMENT '单价',
    `discount_rate` DECIMAL(5,2) DEFAULT 0.00 COMMENT '折扣率(%)',
    `amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '金额',
    `cost_price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '成本价',
    `tax_rate` DECIMAL(5,2) DEFAULT 0.00 COMMENT '税率(%)',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_goods_id` (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售订单明细表';

-- 销售发货单表
CREATE TABLE `sale_delivery` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `delivery_no` VARCHAR(50) NOT NULL COMMENT '发货单号',
    `order_id` BIGINT DEFAULT NULL COMMENT '关联销售订单ID',
    `order_no` VARCHAR(50) DEFAULT NULL COMMENT '销售订单号',
    `customer_id` BIGINT DEFAULT NULL COMMENT '客户ID',
    `customer_name` VARCHAR(100) DEFAULT NULL COMMENT '客户名称',
    `warehouse_id` BIGINT NOT NULL COMMENT '发货仓库ID',
    `warehouse_name` VARCHAR(100) DEFAULT NULL COMMENT '仓库名称',
    `delivery_date` DATE NOT NULL COMMENT '发货日期',
    `delivery_address` VARCHAR(255) DEFAULT NULL COMMENT '收货地址',
    `contact` VARCHAR(50) DEFAULT NULL COMMENT '联系人',
    `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `logistics_company` VARCHAR(100) DEFAULT NULL COMMENT '物流公司',
    `logistics_no` VARCHAR(50) DEFAULT NULL COMMENT '物流单号',
    `total_qty` DECIMAL(10,2) DEFAULT 0.00 COMMENT '总数量',
    `total_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '总金额',
    `status` TINYINT DEFAULT 0 COMMENT '状态(0草稿 1已确认)',
    `operator_id` BIGINT DEFAULT NULL COMMENT '发货人ID',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_delivery_no` (`delivery_no`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_delivery_date` (`delivery_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售发货单表';

-- 销售发货明细表
CREATE TABLE `sale_delivery_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `delivery_id` BIGINT NOT NULL COMMENT '发货单ID',
    `order_item_id` BIGINT DEFAULT NULL COMMENT '订单明细ID',
    `goods_id` BIGINT NOT NULL COMMENT '商品ID',
    `goods_code` VARCHAR(50) DEFAULT NULL COMMENT '商品编码',
    `goods_name` VARCHAR(100) DEFAULT NULL COMMENT '商品名称',
    `spec` VARCHAR(100) DEFAULT NULL COMMENT '规格型号',
    `unit_name` VARCHAR(20) DEFAULT NULL COMMENT '单位名称',
    `order_qty` DECIMAL(10,2) DEFAULT 0.00 COMMENT '订购数量',
    `delivery_qty` DECIMAL(10,2) NOT NULL COMMENT '发货数量',
    `price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '单价',
    `amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '金额',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    KEY `idx_delivery_id` (`delivery_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售发货明细表';

-- 销售退货单表
CREATE TABLE `sale_return` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `return_no` VARCHAR(50) NOT NULL COMMENT '退货单号',
    `delivery_id` BIGINT DEFAULT NULL COMMENT '关联发货单ID',
    `customer_id` BIGINT DEFAULT NULL COMMENT '客户ID',
    `customer_name` VARCHAR(100) DEFAULT NULL COMMENT '客户名称',
    `warehouse_id` BIGINT DEFAULT NULL COMMENT '退货入库仓库ID',
    `return_date` DATE NOT NULL COMMENT '退货日期',
    `total_qty` DECIMAL(10,2) DEFAULT 0.00 COMMENT '总数量',
    `total_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '总金额',
    `return_reason` VARCHAR(500) DEFAULT NULL COMMENT '退货原因',
    `quality_status` TINYINT DEFAULT 1 COMMENT '质检结果(1合格 2不合格)',
    `status` TINYINT DEFAULT 0 COMMENT '状态(0草稿 1已确认)',
    `operator_id` BIGINT DEFAULT NULL COMMENT '经办人ID',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_return_no` (`return_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售退货单表';

-- 销售退货明细表
CREATE TABLE `sale_return_item` (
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
    KEY `idx_return_id` (`return_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='销售退货明细表';

-- 应收账款表
CREATE TABLE `fin_receivable` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `receivable_no` VARCHAR(50) NOT NULL COMMENT '应收单号',
    `customer_id` BIGINT NOT NULL COMMENT '客户ID',
    `customer_name` VARCHAR(100) DEFAULT NULL COMMENT '客户名称',
    `bill_type` VARCHAR(20) NOT NULL COMMENT '单据类型(DELIVERY发货 SALE_RETURN退货)',
    `bill_id` BIGINT NOT NULL COMMENT '单据ID',
    `bill_no` VARCHAR(50) NOT NULL COMMENT '单据号',
    `bill_date` DATE NOT NULL COMMENT '单据日期',
    `receivable_amount` DECIMAL(12,2) NOT NULL COMMENT '应收金额',
    `received_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '已收金额',
    `unreceive_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '未收金额',
    `status` TINYINT DEFAULT 0 COMMENT '状态(0未收 1部分收 2已收)',
    `due_date` DATE DEFAULT NULL COMMENT '到期日期',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_receivable_no` (`receivable_no`),
    KEY `idx_customer_id` (`customer_id`),
    KEY `idx_bill_type_id` (`bill_type`, `bill_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='应收账款表';
