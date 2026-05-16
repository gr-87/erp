-- =============================================
-- Day 6: 供应商、客户、仓库相关表
-- =============================================

USE `erp`;

-- 供应商表
CREATE TABLE IF NOT EXISTS `base_supplier` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `supplier_code` VARCHAR(50) NOT NULL COMMENT '供应商编码',
    `supplier_name` VARCHAR(100) NOT NULL COMMENT '供应商名称',
    `short_name` VARCHAR(50) DEFAULT NULL COMMENT '简称',
    `contact` VARCHAR(50) DEFAULT NULL COMMENT '联系人',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `address` VARCHAR(255) DEFAULT NULL COMMENT '地址',
    `bank_name` VARCHAR(100) DEFAULT NULL COMMENT '开户银行',
    `bank_account` VARCHAR(50) DEFAULT NULL COMMENT '银行账号',
    `tax_no` VARCHAR(50) DEFAULT NULL COMMENT '税号',
    `license_url` VARCHAR(255) DEFAULT NULL COMMENT '营业执照URL',
    `credit_limit` DECIMAL(12,2) DEFAULT 0.00 COMMENT '信用额度',
    `payment_days` INT DEFAULT 0 COMMENT '账期天数',
    `cooperation_date` DATE DEFAULT NULL COMMENT '合作开始日期',
    `level` TINYINT DEFAULT 1 COMMENT '等级(1普通 2优质 3战略)',
    `status` TINYINT DEFAULT 1 COMMENT '状态(0冻结 1正常 2黑名单)',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_supplier_code` (`supplier_code`),
    KEY `idx_supplier_name` (`supplier_name`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商表';

-- 客户表
CREATE TABLE IF NOT EXISTS `base_customer` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `customer_code` VARCHAR(50) NOT NULL COMMENT '客户编码',
    `customer_name` VARCHAR(100) NOT NULL COMMENT '客户名称',
    `short_name` VARCHAR(50) DEFAULT NULL COMMENT '简称',
    `customer_type` TINYINT DEFAULT 1 COMMENT '类型(1个人 2企业)',
    `contact` VARCHAR(50) DEFAULT NULL COMMENT '联系人',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `address` VARCHAR(255) DEFAULT NULL COMMENT '地址',
    `credit_limit` DECIMAL(12,2) DEFAULT 0.00 COMMENT '信用额度',
    `payment_days` INT DEFAULT 0 COMMENT '账期天数',
    `tax_no` VARCHAR(50) DEFAULT NULL COMMENT '税号',
    `invoice_title` VARCHAR(100) DEFAULT NULL COMMENT '发票抬头',
    `salesman_id` BIGINT DEFAULT NULL COMMENT '所属销售员ID',
    `level` TINYINT DEFAULT 1 COMMENT '等级(1潜在 2普通 3VIP)',
    `status` TINYINT DEFAULT 1 COMMENT '状态(0冻结 1正常)',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_customer_code` (`customer_code`),
    KEY `idx_customer_name` (`customer_name`),
    KEY `idx_salesman_id` (`salesman_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户表';

-- 仓库表
CREATE TABLE IF NOT EXISTS `base_warehouse` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `warehouse_code` VARCHAR(50) NOT NULL COMMENT '仓库编码',
    `warehouse_name` VARCHAR(100) NOT NULL COMMENT '仓库名称',
    `warehouse_type` TINYINT DEFAULT 1 COMMENT '类型(1主仓 2分仓 3退货仓 4次品仓)',
    `address` VARCHAR(255) DEFAULT NULL COMMENT '地址',
    `manager` VARCHAR(50) DEFAULT NULL COMMENT '负责人',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态(0停用 1启用)',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_warehouse_code` (`warehouse_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='仓库表';

-- =============================================
-- 初始化数据
-- =============================================

-- 初始化供应商数据
INSERT INTO `base_supplier` (`supplier_code`, `supplier_name`, `contact`, `phone`, 
                             `credit_limit`, `payment_days`, `level`, `status`) VALUES
('GYS001', '苹果官方供应商', '张经理', '13800138001', 500000.00, 30, 3, 1),
('GYS002', '华为官方供应商', '李经理', '13800138002', 300000.00, 30, 3, 1),
('GYS003', '食品批发商', '王经理', '13800138003', 100000.00, 15, 2, 1);

-- 初始化客户数据
INSERT INTO `base_customer` (`customer_code`, `customer_name`, `customer_type`, `contact`, 
                             `phone`, `credit_limit`, `payment_days`, `level`, `status`) VALUES
('KH001', '某某科技有限公司', 2, '李总', '13900139001', 50000.00, 15, 3, 1),
('KH002', '某某贸易公司', 2, '王总', '13900139002', 30000.00, 30, 2, 1),
('KH003', '张三', 1, '张三', '13900139003', 0.00, 0, 1, 1);

-- 初始化仓库数据
INSERT INTO `base_warehouse` (`warehouse_code`, `warehouse_name`, `warehouse_type`, 
                              `address`, `manager`, `phone`, `sort`, `status`) VALUES
('WH001', '主仓库', 1, '上海市浦东新区xxx路100号', '赵经理', '13700137001', 1, 1),
('WH002', '分仓库-北京', 2, '北京市朝阳区xxx路200号', '钱经理', '13700137002', 2, 1),
('WH003', '退货仓', 3, '上海市浦东新区xxx路100号', '赵经理', '13700137001', 3, 1),
('WH004', '次品仓', 4, '上海市浦东新区xxx路100号', '赵经理', '13700137001', 4, 1);
