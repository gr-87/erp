-- =============================================
-- 修复菜单以匹配前端左侧边栏 (src/constants/menu.ts)
-- =============================================

USE `erp`;

-- 1. 更新一级菜单 (id 1-7)
-- 插入工作台 (如果不存在)
INSERT IGNORE INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(8, 0, '工作台', 'dashboard', 2, '/dashboard', 'dashboard/index', 'Odometer', 1, 1, 1);

UPDATE `sys_permission` SET `name`='系统管理', `icon`='Setting', `sort`=2 WHERE `id`=1;
UPDATE `sys_permission` SET `name`='基础资料', `icon`='Coin', `sort`=3 WHERE `id`=2;
UPDATE `sys_permission` SET `name`='采购管理', `icon`='ShoppingCart', `sort`=4 WHERE `id`=3;
UPDATE `sys_permission` SET `name`='销售管理', `icon`='Sell', `sort`=5 WHERE `id`=4;
UPDATE `sys_permission` SET `name`='零售管理', `icon`='Goods', `sort`=6 WHERE `id`=5;
UPDATE `sys_permission` SET `name`='库存管理', `icon`='Files', `sort`=7 WHERE `id`=6;
UPDATE `sys_permission` SET `name`='财务管理', `icon`='Wallet', `sort`=8 WHERE `id`=7;

-- 2. 基础资料 (parent_id = 2)
UPDATE `sys_permission` SET `name`='商品管理', `icon`='Box', `sort`=1 WHERE `id`=202;
UPDATE `sys_permission` SET `name`='供应商管理', `icon`='Van', `sort`=2 WHERE `id`=204;
UPDATE `sys_permission` SET `name`='客户管理', `icon`='Avatar', `sort`=3 WHERE `id`=205;
UPDATE `sys_permission` SET `name`='仓库管理', `icon`='House', `sort`=4 WHERE `id`=206;
UPDATE `sys_permission` SET `name`='计量单位', `icon`='ScaleToOriginal', `sort`=5 WHERE `id`=203;
-- 删除未在侧边栏显示的“商品分类”
DELETE FROM `sys_permission` WHERE `id`=201 OR `parent_id`=201;

-- 3. 采购管理 (parent_id = 3)
UPDATE `sys_permission` SET `name`='采购申请', `icon`='DocumentAdd', `sort`=1 WHERE `id`=301;
UPDATE `sys_permission` SET `name`='采购订单', `icon`='Tickets', `sort`=2 WHERE `id`=302;
UPDATE `sys_permission` SET `name`='采购入库', `icon`='Download', `sort`=3 WHERE `id`=303;
UPDATE `sys_permission` SET `name`='采购退货', `icon`='RefreshLeft', `sort`=4 WHERE `id`=304;
-- 新增“采购报表”
INSERT IGNORE INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(305, 3, '采购报表', 'purchase:report', 2, '/purchase/report', 'purchase/report/index', 'DataAnalysis', 5, 1, 1);

-- 4. 销售管理 (parent_id = 4)
UPDATE `sys_permission` SET `name`='销售报价', `icon`='PriceTag', `sort`=1 WHERE `id`=401;
UPDATE `sys_permission` SET `name`='销售订单', `icon`='List', `sort`=2 WHERE `id`=402;
UPDATE `sys_permission` SET `name`='销售发货', `path`='/sale/delivery', `component`='sale/delivery/index', `icon`='Van', `sort`=3 WHERE `id`=403;
UPDATE `sys_permission` SET `name`='销售退货', `icon`='RefreshRight', `sort`=4 WHERE `id`=404;
UPDATE `sys_permission` SET `name`='销售报表', `icon`='TrendCharts', `sort`=5 WHERE `id`=405;

-- 5. 零售管理 (parent_id = 5)
-- 新增“收银台”
INSERT IGNORE INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(504, 5, '收银台', 'pos:cashier', 2, '/pos/cashier', 'pos/cashier/index', 'Money', 1, 1, 1);
UPDATE `sys_permission` SET `name`='零售退货', `icon`='RefreshLeft', `sort`=2 WHERE `id`=502;
UPDATE `sys_permission` SET `name`='交班管理', `icon`='Clock', `sort`=3 WHERE `id`=503;
UPDATE `sys_permission` SET `name`='零售报表', `icon`='Histogram', `sort`=4 WHERE `id`=501;

-- 6. 库存管理 (parent_id = 6)
UPDATE `sys_permission` SET `name`='库存查询', `icon`='Search', `sort`=1 WHERE `id`=601;
UPDATE `sys_permission` SET `name`='库存盘点', `path`='/wms/inventory', `component`='wms/inventory/index', `icon`='Finished', `sort`=2 WHERE `id`=603;
UPDATE `sys_permission` SET `name`='库存调拨', `icon`='Sort', `sort`=3 WHERE `id`=604;
UPDATE `sys_permission` SET `name`='库存流水', `path`='/wms/flow', `component`='wms/flow/index', `icon`='Tickets', `sort`=4 WHERE `id`=602;

-- 7. 财务管理 (parent_id = 7)
UPDATE `sys_permission` SET `name`='应付账款', `icon`='CreditCard', `sort`=1 WHERE `id`=701;
UPDATE `sys_permission` SET `name`='应收账款', `icon`='Coin', `sort`=2 WHERE `id`=703;
UPDATE `sys_permission` SET `name`='费用管理', `icon`='Ticket', `sort`=3 WHERE `id`=705;
UPDATE `sys_permission` SET `name`='财务报表', `icon`='PieChart', `sort`=4 WHERE `id`=706;
-- 删除未在侧边栏显示的“付款单”和“收款单”
DELETE FROM `sys_permission` WHERE `id` IN (702, 704) OR `parent_id` IN (702, 704);

-- 8. 确保超级管理员(role_id=1)拥有所有权限
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, id FROM `sys_permission`;
