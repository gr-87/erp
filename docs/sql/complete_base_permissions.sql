-- ====================================================================
-- ERP 系统 基础资料权限定义补全脚本 (Base Data Fix)
-- 解决收银台、订单页面无法加载商品/分类等基础数据的问题
-- ====================================================================

USE `erp`;

-- 1. 补全【基础资料】模块的细分权限定义
-- 商品分类
INSERT IGNORE INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`) VALUES
(201, 2, '商品分类', 'base:category', 2, '/base/category', 'base/category/index', 'Menu', 1, 1);
INSERT IGNORE INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`) VALUES
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE code = 'base:category') t), '查询', 'base:category:list', 3, 1, 1),
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE code = 'base:category') t), '新增', 'base:category:add', 3, 2, 1),
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE code = 'base:category') t), '编辑', 'base:category:edit', 3, 3, 1),
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE code = 'base:category') t), '删除', 'base:category:delete', 3, 4, 1);

-- 商品管理
INSERT IGNORE INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`) VALUES
(202, 2, '商品管理', 'base:goods', 2, '/base/goods', 'base/goods/index', 'Goods', 2, 1);
INSERT IGNORE INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`) VALUES
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE code = 'base:goods') t), '查询', 'base:goods:list', 3, 1, 1),
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE code = 'base:goods') t), '新增', 'base:goods:add', 3, 2, 1),
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE code = 'base:goods') t), '编辑', 'base:goods:edit', 3, 3, 1),
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE code = 'base:goods') t), '删除', 'base:goods:delete', 3, 4, 1);

-- 供应商管理
INSERT IGNORE INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`) VALUES
(203, 2, '供应商管理', 'base:supplier', 2, '/base/supplier', 'base/supplier/index', 'OfficeBuilding', 3, 1);
INSERT IGNORE INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`) VALUES
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE code = 'base:supplier') t), '查询', 'base:supplier:list', 3, 1, 1),
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE code = 'base:supplier') t), '新增', 'base:supplier:add', 3, 2, 1);

-- 客户管理
INSERT IGNORE INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`) VALUES
(204, 2, '客户管理', 'base:customer', 2, '/base/customer', 'base/customer/index', 'User', 4, 1);
INSERT IGNORE INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`) VALUES
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE code = 'base:customer') t), '查询', 'base:customer:list', 3, 1, 1);

-- 仓库管理
INSERT IGNORE INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`) VALUES
(205, 2, '仓库管理', 'base:warehouse', 2, '/base/warehouse', 'base/warehouse/index', 'House', 5, 1);

-- 2. 重新为“销售员”和“采购员”分配这些基础资料的查询权限
-- 销售员 (role_id = 3)
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 3, id FROM `sys_permission` WHERE `code` LIKE 'base:%:list' OR `code` IN ('base:category', 'base:goods', 'base:supplier', 'base:customer', 'base:warehouse');

-- 采购员 (role_id = 4)
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 4, id FROM `sys_permission` WHERE `code` LIKE 'base:%:list' OR `code` IN ('base:category', 'base:goods', 'base:supplier', 'base:customer', 'base:warehouse');

-- 3. 特殊补全：为销售员分配 POS 结算所需的权限 (如果之前漏掉了)
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 3, id FROM `sys_permission` WHERE `code` IN ('pos:sale:add', 'pos:sale:list', 'pos:sale:detail', 'pos:shift:list', 'pos:shift:start', 'pos:shift:end');

-- 4. 再次确保父级目录权限（非常重要，否则菜单不显示）
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT DISTINCT rp.role_id, p.parent_id 
FROM `sys_role_permission` rp
JOIN `sys_permission` p ON rp.permission_id = p.id
WHERE p.parent_id > 0 AND rp.role_id IN (3, 4);
