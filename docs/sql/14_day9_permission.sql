-- =============================================
-- Day 9: 仓库管理与零售管理权限数据
-- =============================================

USE `erp`;

-- 先删除可能存在的旧数据（角色权限关联）
DELETE FROM `sys_role_permission` WHERE `permission_id` >= 800 AND `permission_id` < 1000;

-- 删除可能存在的旧权限数据
DELETE FROM `sys_permission` WHERE `id` >= 800 AND `id` < 1000;

-- =============================================
-- 仓库管理菜单
-- =============================================
-- 仓库管理目录
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(800, 0, '仓库管理', NULL, 1, '/wms', 'Warehouse', 80, 1);

-- 库存查询菜单
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(810, 800, '库存查询', NULL, 2, '/wms/stock', 'Box', 1, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(811, 810, '查询库存', 'wms:stock:list', 3, NULL, NULL, 1, 1);

-- 库存流水菜单
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(820, 800, '库存流水', NULL, 2, '/wms/stock-flow', 'Document', 2, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(821, 820, '查询流水', 'wms:stockflow:list', 3, NULL, NULL, 1, 1);

-- 库存盘点菜单
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(830, 800, '库存盘点', NULL, 2, '/wms/inventory', 'Memo', 3, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(831, 830, '查询盘点', 'wms:inventory:list', 3, NULL, NULL, 1, 1),
(832, 830, '新增盘点', 'wms:inventory:add', 3, NULL, NULL, 2, 1),
(833, 830, '编辑盘点', 'wms:inventory:edit', 3, NULL, NULL, 3, 1),
(834, 830, '删除盘点', 'wms:inventory:delete', 3, NULL, NULL, 4, 1),
(835, 830, '审核盘点', 'wms:inventory:audit', 3, NULL, NULL, 5, 1);

-- 库存调拨菜单
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(840, 800, '库存调拨', NULL, 2, '/wms/transfer', 'Switch', 4, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(841, 840, '查询调拨', 'wms:transfer:list', 3, NULL, NULL, 1, 1),
(842, 840, '新增调拨', 'wms:transfer:add', 3, NULL, NULL, 2, 1),
(843, 840, '编辑调拨', 'wms:transfer:edit', 3, NULL, NULL, 3, 1),
(844, 840, '删除调拨', 'wms:transfer:delete', 3, NULL, NULL, 4, 1),
(845, 840, '审核调拨', 'wms:transfer:audit', 3, NULL, NULL, 5, 1),
(846, 840, '调出确认', 'wms:transfer:out', 3, NULL, NULL, 6, 1),
(847, 840, '调入确认', 'wms:transfer:in', 3, NULL, NULL, 7, 1);

-- =============================================
-- 零售管理菜单
-- =============================================
-- 零售管理目录
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(900, 0, '零售管理', NULL, 1, '/pos', 'ShoppingCart', 90, 1);

-- 收银台菜单
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(910, 900, '收银台', NULL, 2, '/pos/cashier', 'Monitor', 1, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(911, 910, '收银操作', 'pos:sale:add', 3, NULL, NULL, 1, 1);

-- 零售记录菜单
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(920, 900, '零售记录', NULL, 2, '/pos/sales', 'List', 2, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(921, 920, '查询零售', 'pos:sale:list', 3, NULL, NULL, 1, 1),
(922, 920, '查看详情', 'pos:sale:detail', 3, NULL, NULL, 2, 1);

-- 交班管理菜单
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(930, 900, '交班管理', NULL, 2, '/pos/shift', 'Clock', 3, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(931, 930, '查询交班', 'pos:shift:list', 3, NULL, NULL, 1, 1),
(932, 930, '开班操作', 'pos:shift:start', 3, NULL, NULL, 2, 1),
(933, 930, '交班操作', 'pos:shift:end', 3, NULL, NULL, 3, 1);

-- =============================================
-- 为管理员角色(role_id=1)分配权限
-- =============================================
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
-- 仓库管理
(1, 800), (1, 810), (1, 811), (1, 820), (1, 821),
(1, 830), (1, 831), (1, 832), (1, 833), (1, 834), (1, 835),
(1, 840), (1, 841), (1, 842), (1, 843), (1, 844), (1, 845), (1, 846), (1, 847),
-- 零售管理
(1, 900), (1, 910), (1, 911), (1, 920), (1, 921), (1, 922),
(1, 930), (1, 931), (1, 932), (1, 933);
