-- =============================================
-- Day 8: 销售管理权限数据
-- =============================================

USE `erp`;

-- 先删除已有的销售管理权限数据（如果存在）
DELETE FROM `sys_role_permission` WHERE `permission_id` >= 800 AND `permission_id` < 900;
DELETE FROM `sys_permission` WHERE `id` >= 800 AND `id` < 900;

-- 销售管理菜单
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `type`, `code`, `path`, `icon`, `sort`, `status`) VALUES
(800, 0, '销售管理', 1, NULL, '/sale', 'ShoppingCart', 80, 1);

-- 销售报价
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `type`, `code`, `path`, `icon`, `sort`, `status`) VALUES
(810, 800, '销售报价', 2, NULL, '/sale/quotation', NULL, 1, 1),
(811, 810, '查询报价', 3, 'sale:quotation:list', NULL, NULL, 1, 1),
(812, 810, '新增报价', 3, 'sale:quotation:add', NULL, NULL, 2, 1),
(813, 810, '编辑报价', 3, 'sale:quotation:edit', NULL, NULL, 3, 1),
(814, 810, '删除报价', 3, 'sale:quotation:delete', NULL, NULL, 4, 1);

-- 销售订单
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `type`, `code`, `path`, `icon`, `sort`, `status`) VALUES
(820, 800, '销售订单', 2, NULL, '/sale/order', NULL, 2, 1),
(821, 820, '查询订单', 3, 'sale:order:list', NULL, NULL, 1, 1),
(822, 820, '新增订单', 3, 'sale:order:add', NULL, NULL, 2, 1),
(823, 820, '编辑订单', 3, 'sale:order:edit', NULL, NULL, 3, 1),
(824, 820, '删除订单', 3, 'sale:order:delete', NULL, NULL, 4, 1),
(825, 820, '审核订单', 3, 'sale:order:audit', NULL, NULL, 5, 1);

-- 销售发货
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `type`, `code`, `path`, `icon`, `sort`, `status`) VALUES
(830, 800, '销售发货', 2, NULL, '/sale/delivery', NULL, 3, 1),
(831, 830, '查询发货', 3, 'sale:delivery:list', NULL, NULL, 1, 1),
(832, 830, '新增发货', 3, 'sale:delivery:add', NULL, NULL, 2, 1),
(833, 830, '确认发货', 3, 'sale:delivery:confirm', NULL, NULL, 3, 1),
(834, 830, '删除发货', 3, 'sale:delivery:delete', NULL, NULL, 4, 1);

-- 销售退货
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `type`, `code`, `path`, `icon`, `sort`, `status`) VALUES
(840, 800, '销售退货', 2, NULL, '/sale/return', NULL, 4, 1),
(841, 840, '查询退货', 3, 'sale:return:list', NULL, NULL, 1, 1),
(842, 840, '新增退货', 3, 'sale:return:add', NULL, NULL, 2, 1),
(843, 840, '确认退货', 3, 'sale:return:confirm', NULL, NULL, 3, 1),
(844, 840, '删除退货', 3, 'sale:return:delete', NULL, NULL, 4, 1);

-- 为管理员角色分配销售管理权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(1, 800),
(1, 810), (1, 811), (1, 812), (1, 813), (1, 814),
(1, 820), (1, 821), (1, 822), (1, 823), (1, 824), (1, 825),
(1, 830), (1, 831), (1, 832), (1, 833), (1, 834),
(1, 840), (1, 841), (1, 842), (1, 843), (1, 844);
