-- =============================================
-- 给超级管理员角色分配基础资料权限
-- 如果权限已存在则跳过，只添加角色权限关联
-- =============================================

USE `erp`;

-- 给超级管理员角色(role_id=1)分配基础资料相关的所有权限
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, id FROM `sys_permission` 
WHERE `code` IN (
    'base:category:list', 'base:category:add', 'base:category:edit', 'base:category:delete',
    'base:goods:list', 'base:goods:add', 'base:goods:edit', 'base:goods:delete',
    'base:unit:list', 'base:unit:add', 'base:unit:edit', 'base:unit:delete'
);

-- 同时分配菜单权限（没有code的菜单项）
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, id FROM `sys_permission` 
WHERE `name` IN ('基础资料', '商品分类', '商品管理', '计量单位')
AND `code` IS NULL;

-- 验证权限分配结果
SELECT p.name, p.code, p.type 
FROM sys_permission p 
INNER JOIN sys_role_permission rp ON p.id = rp.permission_id 
WHERE rp.role_id = 1 
AND (p.code LIKE 'base:%' OR p.name = '基础资料')
ORDER BY p.id;
