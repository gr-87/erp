-- ====================================================================
-- ERP 系统 权限定义与分配补全脚本 (Total Fix)
-- 解决 sys_permission 表数据不完整以及普通角色权限缺失问题
-- ====================================================================

USE `erp`;

-- 1. 确保所有业务模块的顶级目录和菜单存在 (防止 99_init_data.sql 缺失)
INSERT IGNORE INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(3, 0, '采购管理', 'purchase', 1, '/purchase', 'ShoppingCart', 3, 1),
(4, 0, '销售管理', 'sale', 1, '/sale', 'Sell', 4, 1),
(5, 0, '零售管理', 'pos', 1, '/pos', 'Shop', 5, 1),
(6, 0, '仓库管理', 'wms', 1, '/wms', 'Box', 6, 1),
(7, 0, '财务管理', 'finance', 1, '/finance', 'Money', 7, 1);

-- 2. 补全【采购管理】细分权限
INSERT IGNORE INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`) VALUES
(301, 3, '采购申请', 'pur:request', 2, '/purchase/request', 'purchase/request/index', 'Document', 1, 1),
(302, 3, '采购订单', 'pur:order', 2, '/purchase/order', 'purchase/order/index', 'List', 2, 1),
(303, 3, '采购入库', 'pur:receipt', 2, '/purchase/receipt', 'purchase/receipt/index', 'Download', 3, 1),
(304, 3, '采购退货', 'pur:return', 2, '/purchase/return', 'purchase/return/index', 'Upload', 4, 1);

INSERT IGNORE INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`) VALUES
(301, '查询', 'pur:request:list', 3, 1, 1), (301, '新增', 'pur:request:add', 3, 2, 1), (301, '编辑', 'pur:request:edit', 3, 3, 1), (301, '删除', 'pur:request:delete', 3, 4, 1), (301, '审核', 'pur:request:audit', 3, 5, 1),
(302, '查询', 'pur:order:list', 3, 1, 1), (302, '新增', 'pur:order:add', 3, 2, 1), (302, '编辑', 'pur:order:edit', 3, 3, 1), (302, '删除', 'pur:order:delete', 3, 4, 1), (302, '审核', 'pur:order:audit', 3, 5, 1),
(303, '查询', 'pur:receipt:list', 3, 1, 1), (303, '新增', 'pur:receipt:add', 3, 2, 1), (303, '确认', 'pur:receipt:confirm', 3, 3, 1),
(304, '查询', 'pur:return:list', 3, 1, 1), (304, '新增', 'pur:return:add', 3, 2, 1);

-- 3. 补全【销售管理】细分权限
INSERT IGNORE INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`) VALUES
(401, 4, '销售报价', 'sale:quotation', 2, '/sale/quotation', 'sale/quotation/index', 'Document', 1, 1),
(402, 4, '销售订单', 'sale:order', 2, '/sale/order', 'sale/order/index', 'List', 2, 1),
(403, 4, '销售发货', 'sale:delivery', 2, '/sale/delivery', 'sale/delivery/index', 'Download', 3, 1),
(404, 4, '销售退货', 'sale:return', 2, '/sale/return', 'sale/return/index', 'Upload', 4, 1);

INSERT IGNORE INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`) VALUES
(401, '查询', 'sale:quotation:list', 3, 1, 1), (401, '新增', 'sale:quotation:add', 3, 2, 1), (401, '编辑', 'sale:quotation:edit', 3, 3, 1),
(402, '查询', 'sale:order:list', 3, 1, 1), (402, '新增', 'sale:order:add', 3, 2, 1), (402, '审核', 'sale:order:audit', 3, 3, 1),
(403, '查询', 'sale:delivery:list', 3, 1, 1), (403, '确认', 'sale:delivery:confirm', 3, 2, 1),
(404, '查询', 'sale:return:list', 3, 1, 1), (404, '确认', 'sale:return:confirm', 3, 2, 1);

-- 4. 补全【零售管理】细分权限
INSERT IGNORE INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`) VALUES
(501, 5, '收银台', 'pos:cashier', 2, '/pos/cashier', 'pos/cashier/index', 'Monitor', 1, 1),
(502, 5, '零售记录', 'pos:sales', 2, '/pos/sales', 'pos/sales/index', 'List', 2, 1),
(503, 5, '交班管理', 'pos:shift', 2, '/pos/shift', 'pos/shift/index', 'Clock', 3, 1);

INSERT IGNORE INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`) VALUES
(501, '收银操作', 'pos:sale:add', 3, 1, 1),
(502, '查询零售', 'pos:sale:list', 3, 1, 1), (502, '查看详情', 'pos:sale:detail', 3, 2, 1),
(503, '查询交班', 'pos:shift:list', 3, 1, 1), (503, '开班操作', 'pos:shift:start', 3, 2, 1), (503, '结班操作', 'pos:shift:end', 3, 3, 1);

-- 5. 为角色分配权限
-- 清理旧关联
DELETE FROM `sys_role_permission` WHERE `role_id` IN (1, 3, 4);

-- 超级管理员 (ID 1) 拥有所有权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, id FROM `sys_permission`;

-- 销售员 (ID 3)
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 3, id FROM `sys_permission` WHERE `code` LIKE 'sale:%' OR `code` LIKE 'pos:%' OR `code` LIKE 'base:%:list' OR `code` = 'base';

-- 采购员 (ID 4)
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 4, id FROM `sys_permission` WHERE `code` LIKE 'pur:%' OR `code` LIKE 'base:supplier:%' OR `code` LIKE 'base:%:list' OR `code` = 'base';

-- 补全父级目录权限
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT DISTINCT rp.role_id, p.parent_id 
FROM `sys_role_permission` rp
JOIN `sys_permission` p ON rp.permission_id = p.id
WHERE p.parent_id > 0;
