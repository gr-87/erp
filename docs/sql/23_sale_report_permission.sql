USE `erp`;

-- 1. 强制删除可能存在的旧数据
DELETE FROM sys_role_permission WHERE permission_id IN (850, 851);
DELETE FROM sys_permission WHERE id IN (851, 850);

-- 2. 重新插入（注意：第二行已补全 icon 字段的 NULL）
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `type`, `code`, `path`, `component`, `icon`, `sort`, `status`) VALUES
(850, 800, '销售报表', 2, NULL, '/sale/report', 'sale/report/index', 'TrendCharts', 5, 1),
(851, 850, '查看报表', 3, 'sale:report:view', NULL, NULL, NULL, 1, 1);

-- 3. 插入关联
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(1, 850), (1, 851);

-- 查询验证
SELECT 
    p.id,
    p.parent_id,
    p.name,
    p.code,
    p.type,
    p.path,
    p.component,
    p.icon,
    p.sort,
    p.status
FROM sys_permission p
WHERE p.id >= 850 AND p.id < 860
ORDER BY p.id;