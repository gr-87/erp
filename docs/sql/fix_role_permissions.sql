-- 修复销售员和采购员角色的权限缺失问题
USE `erp`;

-- 1. 为销售员 (role_id = 2, salesman/SALES) 分配权限
-- 基础资料查看权限: 2, 201, 202, 203, 204, 205
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(2, 2),   -- 基础资料目录
(2, 201), (2, 2011), -- 商品分类 + 查看
(2, 202), (2, 2021), -- 商品管理 + 查看
(2, 203), (2, 2031), -- 计量单位 + 查看
(2, 204), (2, 2041), -- 供应商 + 查看
(2, 205), (2, 2051), -- 客户管理 + 查看
(2, 206), (2, 2061); -- 仓库管理 + 查看

-- 销售管理所有权限: 4, 800, 810-841 (如果11_sale_permission中定义的ID是800起)
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 2, id FROM `sys_permission` WHERE `code` LIKE 'sale:%' OR `name` LIKE '%销售%';

-- 零售管理所有权限: 5, 900-933
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 2, id FROM `sys_permission` WHERE `code` LIKE 'pos:%' OR `name` LIKE '%零售%';

-- 查看库存权限 (销售需要知道有没有货)
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 2, id FROM `sys_permission` WHERE `code` IN ('wms:stock:list', 'wms:stockflow:list');

-- ====================================================================

-- 2. 为采购员 (role_id = 3, purchaser/PURCHASE) 分配权限
-- 基础资料查看权限
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(3, 2),   -- 基础资料目录
(3, 201), (3, 2011), -- 商品分类 + 查看
(3, 202), (3, 2021), -- 商品管理 + 查看
(3, 203), (3, 2031), -- 计量单位 + 查看
(3, 204), (3, 2041), -- 供应商 + 查看
(3, 205), (3, 2051), -- 客户管理 + 查看
(3, 206), (3, 2061); -- 仓库管理 + 查看

-- 采购管理所有权限
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 3, id FROM `sys_permission` WHERE `code` LIKE 'pur:%' OR `name` LIKE '%采购%';

-- 查看库存权限
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 3, id FROM `sys_permission` WHERE `code` IN ('wms:stock:list', 'wms:stockflow:list');

-- 允许采购员进行基础资料编辑（如新增供应商）
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 3, id FROM `sys_permission` WHERE `code` IN ('base:supplier:add', 'base:supplier:edit', 'base:goods:add', 'base:goods:edit');
