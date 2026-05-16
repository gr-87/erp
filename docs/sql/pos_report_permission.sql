-- =============================================
-- 零售报表菜单权限配置
-- =============================================

USE `erp`;

-- =============================================
-- 1. 添加零售报表菜单（在零售管理下，parent_id = 5）
-- =============================================

-- 查询零售管理的最大菜单ID
-- 假设零售管理下已有：501(收银台), 502(零售退货), 503(交班管理)
-- 新增零售报表为 504

INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) 
VALUES 
(504, 5, '零售报表', 'pos:report', 2, '/pos/report', 'pos/report/index', 'TrendCharts', 4, 1, 1)
ON DUPLICATE KEY UPDATE 
  `name` = '零售报表',
  `code` = 'pos:report',
  `path` = '/pos/report',
  `component` = 'pos/report/index',
  `icon` = 'TrendCharts',
  `sort` = 4;

-- =============================================
-- 2. 添加零售报表按钮权限
-- =============================================

INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `sort`, `visible`, `status`) 
VALUES 
(5041, 504, '查看报表', 'pos:report:view', 3, 1, 1, 1),
(5042, 504, '导出报表', 'pos:report:export', 3, 2, 1, 1)
ON DUPLICATE KEY UPDATE 
  `name` = VALUES(`name`),
  `code` = VALUES(`code`);

-- =============================================
-- 3. 为管理员角色分配零售报表权限（role_id = 1）
-- =============================================

INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`) 
VALUES 
(1, 504),   -- 零售报表菜单
(1, 5041),  -- 查看报表
(1, 5042);  -- 导出报表

-- =============================================
-- 4. 为其他角色分配权限（可选）
-- =============================================

-- 为销售员角色分配零售报表查看权限（role_id = 3，假设存在）
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`) 
VALUES 
(3, 504),   -- 零售报表菜单
(3, 5041);  -- 查看报表

-- =============================================
-- 5. 验证查询
-- =============================================

-- 查看零售管理下的所有菜单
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
WHERE p.parent_id = 5
ORDER BY p.sort;

-- 查看零售报表的按钮权限
SELECT 
    p.id,
    p.parent_id,
    p.name,
    p.code,
    p.type,
    p.sort,
    p.status
FROM sys_permission p
WHERE p.parent_id = 504
ORDER BY p.sort;

-- 查看管理员角色的零售报表权限
SELECT 
    rp.role_id,
    r.role_name,
    p.id AS permission_id,
    p.name AS permission_name,
    p.code AS permission_code
FROM sys_role_permission rp
JOIN sys_role r ON rp.role_id = r.id
JOIN sys_permission p ON rp.permission_id = p.id
WHERE rp.role_id = 1 
  AND p.id IN (504, 5041, 5042)
ORDER BY p.id;

-- =============================================
-- 说明：
-- 1. 零售报表菜单ID为 504，挂在零售管理(parent_id=5)下
-- 2. 路由路径为 /pos/report，组件路径为 pos/report/index
-- 3. 图标使用 TrendCharts（趋势图表图标）
-- 4. 排序为 4，在收银台、零售退货、交班管理之后
-- 5. 默认为管理员角色分配所有权限
-- =============================================
