-- =============================================
-- Day 7: 采购管理权限数据
-- =============================================

USE `erp`;

-- 删除已存在的采购管理权限（级联删除子权限）
DELETE FROM `sys_permission` WHERE `path` = '/purchase' AND `type` = 1;

-- 采购管理菜单 (目录)
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(0, '采购管理', NULL, 1, '/purchase', 'ShoppingCart', 4, 1);

-- 获取采购管理目录ID
SET @purchase_menu_id = LAST_INSERT_ID();

-- 采购申请管理 (菜单)
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`) VALUES
(@purchase_menu_id, '采购申请', NULL, 2, '/purchase/request', 'purchase/request/index', 'Document', 1, 1);

SET @request_menu_id = LAST_INSERT_ID();

-- 采购申请按钮权限
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`) VALUES
(@request_menu_id, '查看申请', 'pur:request:list', 3, 1, 1),
(@request_menu_id, '新增申请', 'pur:request:add', 3, 2, 1),
(@request_menu_id, '编辑申请', 'pur:request:edit', 3, 3, 1),
(@request_menu_id, '删除申请', 'pur:request:delete', 3, 4, 1),
(@request_menu_id, '审核申请', 'pur:request:audit', 3, 5, 1);

-- 采购订单管理 (菜单)
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`) VALUES
(@purchase_menu_id, '采购订单', NULL, 2, '/purchase/order', 'purchase/order/index', 'List', 2, 1);

SET @order_menu_id = LAST_INSERT_ID();

-- 采购订单按钮权限
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`) VALUES
(@order_menu_id, '查看订单', 'pur:order:list', 3, 1, 1),
(@order_menu_id, '新增订单', 'pur:order:add', 3, 2, 1),
(@order_menu_id, '编辑订单', 'pur:order:edit', 3, 3, 1),
(@order_menu_id, '删除订单', 'pur:order:delete', 3, 4, 1),
(@order_menu_id, '审核订单', 'pur:order:audit', 3, 5, 1);

-- 采购入库管理 (菜单)
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`) VALUES
(@purchase_menu_id, '采购入库', NULL, 2, '/purchase/receipt', 'purchase/receipt/index', 'Download', 3, 1);

SET @receipt_menu_id = LAST_INSERT_ID();

-- 采购入库按钮权限
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`) VALUES
(@receipt_menu_id, '查看入库', 'pur:receipt:list', 3, 1, 1),
(@receipt_menu_id, '新增入库', 'pur:receipt:add', 3, 2, 1),
(@receipt_menu_id, '删除入库', 'pur:receipt:delete', 3, 3, 1),
(@receipt_menu_id, '确认入库', 'pur:receipt:confirm', 3, 4, 1);

-- 采购退货管理 (菜单)
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`) VALUES
(@purchase_menu_id, '采购退货', NULL, 2, '/purchase/return', 'purchase/return/index', 'Upload', 4, 1);

SET @return_menu_id = LAST_INSERT_ID();

-- 采购退货按钮权限
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`) VALUES
(@return_menu_id, '查看退货', 'pur:return:list', 3, 1, 1),
(@return_menu_id, '新增退货', 'pur:return:add', 3, 2, 1),
(@return_menu_id, '删除退货', 'pur:return:delete', 3, 3, 1),
(@return_menu_id, '确认退货', 'pur:return:confirm', 3, 4, 1);

-- 为管理员角色分配采购管理权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, id FROM `sys_permission` WHERE `code` LIKE 'pur:%';
