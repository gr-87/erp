-- =============================================
-- Day 6: 供应商、客户、仓库权限配置
-- 使用存储过程安全插入，避免重复
-- =============================================

USE `erp`;

-- 获取基础资料菜单的ID
SET @base_parent_id = (SELECT id FROM sys_permission WHERE name = '基础资料' AND type = 1 LIMIT 1);

-- 供应商管理 (菜单) - 先检查是否存在
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`)
SELECT @base_parent_id, '供应商管理', NULL, 2, '/base/supplier', 'base/supplier/index', 'OfficeBuilding', 4, 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE name = '供应商管理' AND type = 2);

SET @supplier_menu_id = (SELECT id FROM sys_permission WHERE name = '供应商管理' AND type = 2 LIMIT 1);

-- 供应商按钮权限
INSERT IGNORE INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`) VALUES
(@supplier_menu_id, '查看供应商', 'base:supplier:list', 3, 1, 1),
(@supplier_menu_id, '新增供应商', 'base:supplier:add', 3, 2, 1),
(@supplier_menu_id, '编辑供应商', 'base:supplier:edit', 3, 3, 1),
(@supplier_menu_id, '删除供应商', 'base:supplier:delete', 3, 4, 1);

-- 客户管理 (菜单)
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`)
SELECT @base_parent_id, '客户管理', NULL, 2, '/base/customer', 'base/customer/index', 'User', 5, 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE name = '客户管理' AND type = 2);

SET @customer_menu_id = (SELECT id FROM sys_permission WHERE name = '客户管理' AND type = 2 LIMIT 1);

-- 客户按钮权限
INSERT IGNORE INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`) VALUES
(@customer_menu_id, '查看客户', 'base:customer:list', 3, 1, 1),
(@customer_menu_id, '新增客户', 'base:customer:add', 3, 2, 1),
(@customer_menu_id, '编辑客户', 'base:customer:edit', 3, 3, 1),
(@customer_menu_id, '删除客户', 'base:customer:delete', 3, 4, 1);

-- 仓库管理 (菜单)
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`)
SELECT @base_parent_id, '仓库管理', NULL, 2, '/base/warehouse', 'base/warehouse/index', 'House', 6, 1
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM sys_permission WHERE name = '仓库管理' AND type = 2);

SET @warehouse_menu_id = (SELECT id FROM sys_permission WHERE name = '仓库管理' AND type = 2 LIMIT 1);

-- 仓库按钮权限
INSERT IGNORE INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`) VALUES
(@warehouse_menu_id, '查看仓库', 'base:warehouse:list', 3, 1, 1),
(@warehouse_menu_id, '新增仓库', 'base:warehouse:add', 3, 2, 1),
(@warehouse_menu_id, '编辑仓库', 'base:warehouse:edit', 3, 3, 1),
(@warehouse_menu_id, '删除仓库', 'base:warehouse:delete', 3, 4, 1);

-- =============================================
-- 给超级管理员角色分配权限
-- =============================================

-- 给超级管理员角色(role_id=1)分配供应商、客户、仓库相关的所有权限
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, id FROM `sys_permission` 
WHERE `code` IN (
    'base:supplier:list', 'base:supplier:add', 'base:supplier:edit', 'base:supplier:delete',
    'base:customer:list', 'base:customer:add', 'base:customer:edit', 'base:customer:delete',
    'base:warehouse:list', 'base:warehouse:add', 'base:warehouse:edit', 'base:warehouse:delete'
);

-- 同时分配菜单权限（没有code的菜单项）
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, id FROM `sys_permission` 
WHERE `name` IN ('供应商管理', '客户管理', '仓库管理')
AND `code` IS NULL;

-- 验证权限分配结果
SELECT p.name, p.code, p.type 
FROM sys_permission p 
INNER JOIN sys_role_permission rp ON p.id = rp.permission_id 
WHERE rp.role_id = 1 
AND (p.code LIKE 'base:supplier:%' OR p.code LIKE 'base:customer:%' OR p.code LIKE 'base:warehouse:%'
     OR p.name IN ('供应商管理', '客户管理', '仓库管理'))
ORDER BY p.id;
