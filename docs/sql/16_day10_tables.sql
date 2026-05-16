-- =============================================
-- Day 10: 财务管理相关表
-- =============================================

USE `erp`;

-- =============================================
-- 注意：以下表已在之前的SQL中创建，无需重复创建：
-- fin_payable (07_purchase_tables.sql) - 应付账款表
-- fin_receivable (10_sale_tables.sql) - 应收账款表
-- =============================================

-- 付款单表
CREATE TABLE IF NOT EXISTS `fin_payment` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `payment_no` VARCHAR(50) NOT NULL COMMENT '付款单号',
    `supplier_id` BIGINT NOT NULL COMMENT '供应商ID',
    `supplier_name` VARCHAR(100) DEFAULT NULL COMMENT '供应商名称',
    `payment_date` DATE NOT NULL COMMENT '付款日期',
    `total_amount` DECIMAL(12,2) NOT NULL COMMENT '付款总金额',
    `payment_method` TINYINT DEFAULT 1 COMMENT '付款方式(1银行转账 2现金 3支票)',
    `bank_account` VARCHAR(100) DEFAULT NULL COMMENT '付款账户',
    `voucher_url` VARCHAR(255) DEFAULT NULL COMMENT '付款凭证URL',
    `status` TINYINT DEFAULT 0 COMMENT '状态(0待审核 1已审核 2已驳回)',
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
    UNIQUE KEY `uk_payment_no` (`payment_no`),
    KEY `idx_supplier_id` (`supplier_id`),
    KEY `idx_payment_date` (`payment_date`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='付款单表';

-- 付款明细表
CREATE TABLE IF NOT EXISTS `fin_payment_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `payment_id` BIGINT NOT NULL COMMENT '付款单ID',
    `payable_id` BIGINT NOT NULL COMMENT '应付单ID',
    `payable_no` VARCHAR(50) DEFAULT NULL COMMENT '应付单号',
    `payable_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '应付金额',
    `unpaid_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '未付金额',
    `this_pay_amount` DECIMAL(12,2) NOT NULL COMMENT '本次付款金额',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    KEY `idx_payment_id` (`payment_id`),
    KEY `idx_payable_id` (`payable_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='付款明细表';

-- 收款单表
CREATE TABLE IF NOT EXISTS `fin_receipt` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `receipt_no` VARCHAR(50) NOT NULL COMMENT '收款单号',
    `customer_id` BIGINT NOT NULL COMMENT '客户ID',
    `customer_name` VARCHAR(100) DEFAULT NULL COMMENT '客户名称',
    `receipt_date` DATE NOT NULL COMMENT '收款日期',
    `total_amount` DECIMAL(12,2) NOT NULL COMMENT '收款总金额',
    `receipt_method` TINYINT DEFAULT 1 COMMENT '收款方式(1银行转账 2现金 3支票 4微信 5支付宝)',
    `bank_account` VARCHAR(100) DEFAULT NULL COMMENT '收款账户',
    `voucher_url` VARCHAR(255) DEFAULT NULL COMMENT '收款凭证URL',
    `status` TINYINT DEFAULT 0 COMMENT '状态(0待审核 1已审核 2已驳回)',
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
    UNIQUE KEY `uk_receipt_no` (`receipt_no`),
    KEY `idx_customer_id` (`customer_id`),
    KEY `idx_receipt_date` (`receipt_date`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收款单表';

-- 收款明细表
CREATE TABLE IF NOT EXISTS `fin_receipt_item` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `receipt_id` BIGINT NOT NULL COMMENT '收款单ID',
    `receivable_id` BIGINT NOT NULL COMMENT '应收单ID',
    `receivable_no` VARCHAR(50) DEFAULT NULL COMMENT '应收单号',
    `receivable_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '应收金额',
    `unreceived_amount` DECIMAL(12,2) DEFAULT 0.00 COMMENT '未收金额',
    `this_receipt_amount` DECIMAL(12,2) NOT NULL COMMENT '本次收款金额',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    PRIMARY KEY (`id`),
    KEY `idx_receipt_id` (`receipt_id`),
    KEY `idx_receivable_id` (`receivable_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收款明细表';

-- 费用类型表
CREATE TABLE IF NOT EXISTS `fin_expense_type` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `type_code` VARCHAR(50) NOT NULL COMMENT '类型编码',
    `type_name` VARCHAR(50) NOT NULL COMMENT '类型名称',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父类型ID',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态(0禁用 1启用)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_type_code` (`type_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='费用类型表';

-- 费用单表
CREATE TABLE IF NOT EXISTS `fin_expense` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `expense_no` VARCHAR(50) NOT NULL COMMENT '费用单号',
    `expense_type_id` BIGINT DEFAULT NULL COMMENT '费用类型ID',
    `expense_type_name` VARCHAR(50) DEFAULT NULL COMMENT '费用类型名称',
    `dept_id` BIGINT DEFAULT NULL COMMENT '部门ID',
    `dept_name` VARCHAR(100) DEFAULT NULL COMMENT '部门名称',
    `expense_date` DATE NOT NULL COMMENT '费用日期',
    `amount` DECIMAL(12,2) NOT NULL COMMENT '费用金额',
    `payment_method` TINYINT DEFAULT 1 COMMENT '支付方式(1银行转账 2现金 3支票)',
    `applicant_id` BIGINT DEFAULT NULL COMMENT '申请人ID',
    `applicant_name` VARCHAR(50) DEFAULT NULL COMMENT '申请人姓名',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '费用说明',
    `voucher_url` VARCHAR(255) DEFAULT NULL COMMENT '凭证URL',
    `status` TINYINT DEFAULT 0 COMMENT '状态(0待审核 1已审核 2已驳回 3已支付)',
    `audit_user_id` BIGINT DEFAULT NULL COMMENT '审核人ID',
    `audit_user_name` VARCHAR(50) DEFAULT NULL COMMENT '审核人姓名',
    `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
    `audit_remark` VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
    `pay_time` DATETIME DEFAULT NULL COMMENT '支付时间',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_expense_no` (`expense_no`),
    KEY `idx_expense_type_id` (`expense_type_id`),
    KEY `idx_expense_date` (`expense_date`),
    KEY `idx_status` (`status`),
    KEY `idx_applicant_id` (`applicant_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='费用单表';

-- 初始化费用类型
INSERT INTO `fin_expense_type` (`type_code`, `type_name`, `sort`) VALUES
('FREIGHT', '运费', 1),
('STORAGE', '仓储费', 2),
('OFFICE', '办公费', 3),
('TRAVEL', '差旅费', 4),
('MARKETING', '营销费', 5),
('SALARY', '工资薪酬', 6),
('RENT', '房租水电', 7),
('MAINTENANCE', '维修费', 8),
('OTHER', '其他费用', 99);
