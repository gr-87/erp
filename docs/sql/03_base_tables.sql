-- =============================================
-- Day 5: 商品分类与商品管理相关表
-- =============================================

-- 商品分类表
CREATE TABLE `base_category` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `parent_id` BIGINT DEFAULT 0 COMMENT '父分类ID',
    `category_name` VARCHAR(50) NOT NULL COMMENT '分类名称',
    `category_code` VARCHAR(50) DEFAULT NULL COMMENT '分类编码',
    `level` TINYINT DEFAULT NULL COMMENT '层级(1/2/3)',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `status` TINYINT DEFAULT 1 COMMENT '状态',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_category_code` (`category_code`),
    KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- 商品表
CREATE TABLE `base_goods` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `category_id` BIGINT DEFAULT NULL COMMENT '分类ID',
    `goods_code` VARCHAR(50) NOT NULL COMMENT '商品编码',
    `goods_name` VARCHAR(100) NOT NULL COMMENT '商品名称',
    `short_name` VARCHAR(50) DEFAULT NULL COMMENT '简称',
    `spec` VARCHAR(100) DEFAULT NULL COMMENT '规格型号',
    `unit_id` BIGINT DEFAULT NULL COMMENT '计量单位ID',
    `cost_price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '成本价',
    `sale_price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '销售价',
    `min_price` DECIMAL(10,2) DEFAULT 0.00 COMMENT '最低售价',
    `image_url` VARCHAR(255) DEFAULT NULL COMMENT '主图URL',
    `images` TEXT COMMENT '图片列表(JSON)',
    `safe_stock` INT DEFAULT 0 COMMENT '安全库存',
    `max_stock` INT DEFAULT 0 COMMENT '最大库存',
    `status` TINYINT DEFAULT 1 COMMENT '状态(0停用 1上架 2下架)',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建人ID',
    `deleted` TINYINT DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_goods_code` (`goods_code`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_goods_name` (`goods_name`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 商品条码表
CREATE TABLE `base_goods_barcode` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `goods_id` BIGINT NOT NULL COMMENT '商品ID',
    `barcode` VARCHAR(50) NOT NULL COMMENT '条码',
    `is_default` TINYINT DEFAULT 0 COMMENT '是否默认条码',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_barcode` (`barcode`),
    KEY `idx_goods_id` (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品条码表';

-- 计量单位表
CREATE TABLE `base_unit` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `unit_name` VARCHAR(20) NOT NULL COMMENT '单位名称',
    `unit_symbol` VARCHAR(10) DEFAULT NULL COMMENT '单位符号',
    `group_id` BIGINT DEFAULT NULL COMMENT '单位组ID',
    `rate` DECIMAL(10,4) DEFAULT 1.0000 COMMENT '换算比例',
    `status` TINYINT DEFAULT 1 COMMENT '状态',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='计量单位表';

-- =============================================
-- 初始化数据
-- =============================================

-- 初始化商品分类数据
INSERT INTO `base_category` (`parent_id`, `category_name`, `category_code`, `level`, `sort`) VALUES
(0, '电子产品', 'ELEC', 1, 1),
(1, '手机', 'ELEC-PHONE', 2, 1),
(1, '电脑', 'ELEC-PC', 2, 2),
(1, '平板', 'ELEC-PAD', 2, 3),
(0, '办公用品', 'OFFICE', 1, 2),
(5, '文具', 'OFFICE-STATIONERY', 2, 1),
(5, '耗材', 'OFFICE-CONSUMABLE', 2, 2),
(0, '食品饮料', 'FOOD', 1, 3),
(8, '饮料', 'FOOD-DRINK', 2, 1),
(8, '零食', 'FOOD-SNACK', 2, 2);

-- 初始化计量单位数据
INSERT INTO `base_unit` (`unit_name`, `unit_symbol`, `rate`) VALUES
('个', '个', 1),
('台', '台', 1),
('件', '件', 1),
('箱', '箱', 12),
('盒', '盒', 1),
('瓶', '瓶', 1),
('包', '包', 1),
('千克', 'kg', 1),
('克', 'g', 0.001);

-- 初始化商品数据
INSERT INTO `base_goods` (`category_id`, `goods_code`, `goods_name`, `spec`, `unit_id`, 
                          `cost_price`, `sale_price`, `min_price`, `safe_stock`, `status`) VALUES
(2, 'SP001', 'iPhone 15', '128GB 黑色', 2, 5000.00, 6999.00, 6500.00, 10, 1),
(2, 'SP002', 'iPhone 15 Pro', '256GB 钛金属', 2, 7000.00, 9999.00, 9500.00, 5, 1),
(3, 'SP003', 'MacBook Pro 14', 'M3 Pro 18GB', 2, 12000.00, 16999.00, 16000.00, 3, 1),
(9, 'SP004', '可口可乐', '500ml', 6, 2.00, 3.50, 3.00, 100, 1),
(10, 'SP005', '乐事薯片', '原味 75g', 5, 3.00, 5.00, 4.50, 50, 1);

-- 初始化商品条码
INSERT INTO `base_goods_barcode` (`goods_id`, `barcode`, `is_default`) VALUES
(1, '6901234567890', 1),
(2, '6901234567891', 1),
(3, '6901234567892', 1),
(4, '6901234567893', 1),
(5, '6901234567894', 1);

-- =============================================
-- 添加基础资料相关权限
-- 注意：请根据实际数据库中已有的权限ID调整parent_id
-- 假设执行此脚本前sys_permission表中最大ID为N，则基础资料菜单ID为N+1
-- =============================================

-- 基础资料菜单 (目录)
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(0, '基础资料', NULL, 1, '/base', 'Folder', 3, 1);

-- 商品分类管理 (菜单)
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`) VALUES
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '基础资料') t), '商品分类', NULL, 2, '/base/category', 'base/category/index', 'List', 1, 1);

-- 商品分类按钮权限
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`) VALUES
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '商品分类') t), '查看分类', 'base:category:list', 3, 1, 1),
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '商品分类') t), '新增分类', 'base:category:add', 3, 2, 1),
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '商品分类') t), '编辑分类', 'base:category:edit', 3, 3, 1),
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '商品分类') t), '删除分类', 'base:category:delete', 3, 4, 1);

-- 商品管理 (菜单)
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`) VALUES
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '基础资料') t), '商品管理', NULL, 2, '/base/goods', 'base/goods/index', 'ShoppingCart', 2, 1);

-- 商品管理按钮权限
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`) VALUES
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '商品管理') t), '查看商品', 'base:goods:list', 3, 1, 1),
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '商品管理') t), '新增商品', 'base:goods:add', 3, 2, 1),
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '商品管理') t), '编辑商品', 'base:goods:edit', 3, 3, 1),
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '商品管理') t), '删除商品', 'base:goods:delete', 3, 4, 1);

-- 计量单位管理 (菜单)
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`) VALUES
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '基础资料') t), '计量单位', NULL, 2, '/base/unit', 'base/unit/index', 'Scale', 3, 1);

-- 计量单位按钮权限
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`) VALUES
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '计量单位') t), '查看单位', 'base:unit:list', 3, 1, 1),
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '计量单位') t), '新增单位', 'base:unit:add', 3, 2, 1),
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '计量单位') t), '编辑单位', 'base:unit:edit', 3, 3, 1),
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '计量单位') t), '删除单位', 'base:unit:delete', 3, 4, 1);
