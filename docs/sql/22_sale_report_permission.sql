-- =============================================
-- 销售报表权限配置
-- =============================================

USE `erp`;

-- 检查是否已存在销售报表权限，如果存在则先删除
DELETE FROM `sys_role_permission` WHERE `permission_id` = 850 OR `permission_id` = 851;
DELETE FROM `sys_permission` WHERE `id` = 850 OR `id` = 851;

-- 添加销售报表菜单权限
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `type`, `code`, `path`, `component`, `icon`, `sort`, `status`, `create_time`) 
VALUES (850, 800, '销售报表', 2, NULL, '/sale/report', 'sale/report/index', 'TrendCharts', 5, 1, NOW());

-- 添加查看报表权限
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `type`, `code`, `path`, `component`, `icon`, `sort`, `status`, `create_time`) 
VALUES (851, 850, '查看报表', 3, 'sale:report:view', NULL, NULL, NULL, 1, 1, NOW());

-- 为管理员角色（role_id=1）分配权限
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES 
(1, 850),
(1, 851);

-- 验证权限是否添加成功
SELECT 
    p.id,
    p.parent_id,
    p.name,
    p.type,
    p.code,
    p.path,
    p.icon,
    p.sort,
    p.status
FROM `sys_permission` p
WHERE p.id IN (850, 851)
ORDER BY p.id;

-- 验证角色权限关联
SELECT 
    rp.role_id,
    r.role_name,
    rp.permission_id,
    p.name AS permission_name
FROM `sys_role_permission` rp
LEFT JOIN `sys_role` r ON rp.role_id = r.id
LEFT JOIN `sys_permission` p ON rp.permission_id = p.id
WHERE rp.permission_id IN (850, 851);
