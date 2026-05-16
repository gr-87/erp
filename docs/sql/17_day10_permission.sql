-- =============================================
-- Day 10: 财务管理与AI权限数据
-- =============================================

USE `erp`;

-- 先删除可能存在的旧数据（角色权限关联）
DELETE FROM `sys_role_permission` WHERE `permission_id` >= 1000 AND `permission_id` < 1200;

-- 删除可能存在的旧权限数据
DELETE FROM `sys_permission` WHERE `id` >= 1000 AND `id` < 1200;

-- =============================================
-- 财务管理菜单
-- =============================================
-- 财务管理目录
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(1000, 0, '财务管理', NULL, 1, '/finance', 'Money', 100, 1);

-- 应付账款菜单
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(1010, 1000, '应付账款', NULL, 2, '/finance/payable', 'Wallet', 1, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(1011, 1010, '查询应付', 'fin:payable:list', 3, NULL, NULL, 1, 1);

-- 付款管理菜单
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(1020, 1000, '付款管理', NULL, 2, '/finance/payment', 'CreditCard', 2, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(1021, 1020, '查询付款', 'fin:payment:list', 3, NULL, NULL, 1, 1),
(1022, 1020, '新增付款', 'fin:payment:add', 3, NULL, NULL, 2, 1),
(1023, 1020, '审核付款', 'fin:payment:audit', 3, NULL, NULL, 3, 1);

-- 应收账款菜单
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(1030, 1000, '应收账款', NULL, 2, '/finance/receivable', 'Coin', 3, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(1031, 1030, '查询应收', 'fin:receivable:list', 3, NULL, NULL, 1, 1);

-- 收款管理菜单
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(1040, 1000, '收款管理', NULL, 2, '/finance/receipt', 'Tickets', 4, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(1041, 1040, '查询收款', 'fin:receipt:list', 3, NULL, NULL, 1, 1),
(1042, 1040, '新增收款', 'fin:receipt:add', 3, NULL, NULL, 2, 1),
(1043, 1040, '审核收款', 'fin:receipt:audit', 3, NULL, NULL, 3, 1);

-- 费用管理菜单
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(1050, 1000, '费用管理', NULL, 2, '/finance/expense', 'PriceTag', 5, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(1051, 1050, '查询费用', 'fin:expense:list', 3, NULL, NULL, 1, 1),
(1052, 1050, '新增费用', 'fin:expense:add', 3, NULL, NULL, 2, 1),
(1053, 1050, '编辑费用', 'fin:expense:edit', 3, NULL, NULL, 3, 1),
(1054, 1050, '删除费用', 'fin:expense:delete', 3, NULL, NULL, 4, 1),
(1055, 1050, '审核费用', 'fin:expense:audit', 3, NULL, NULL, 5, 1),
(1056, 1050, '支付费用', 'fin:expense:pay', 3, NULL, NULL, 6, 1);

-- 财务报表菜单
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(1060, 1000, '财务报表', NULL, 2, '/finance/report', 'DataAnalysis', 6, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(1061, 1060, '查看报表', 'fin:report:list', 3, NULL, NULL, 1, 1);

-- =============================================
-- 为管理员角色(role_id=1)分配权限
-- =============================================
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
-- 财务管理
(1, 1000), 
(1, 1010), (1, 1011),
(1, 1020), (1, 1021), (1, 1022), (1, 1023),
(1, 1030), (1, 1031),
(1, 1040), (1, 1041), (1, 1042), (1, 1043),
(1, 1050), (1, 1051), (1, 1052), (1, 1053), (1, 1054), (1, 1055), (1, 1056),
(1, 1060), (1, 1061);
