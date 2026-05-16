-- =============================================
-- 财务报表权限配置
-- =============================================

USE `erp`;

-- 确保财务报表菜单存在
-- 如果已存在则更新，不存在则插入
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) 
VALUES (1060, 1000, '财务报表', NULL, 2, '/finance/report', 'finance/report/index', 'DataAnalysis', 6, 1, 1)
ON DUPLICATE KEY UPDATE 
  `name` = '财务报表',
  `path` = '/finance/report',
  `component` = 'finance/report/index',
  `icon` = 'DataAnalysis',
  `sort` = 6,
  `visible` = 1,
  `status` = 1;

-- 财务报表操作权限
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) 
VALUES 
  (1061, 1060, '查看报表', 'fin:report:list', 3, NULL, NULL, 1, 1),
  (1062, 1060, '导出报表', 'fin:report:export', 3, NULL, NULL, 2, 1)
ON DUPLICATE KEY UPDATE 
  `name` = VALUES(`name`),
  `code` = VALUES(`code`),
  `sort` = VALUES(`sort`),
  `status` = VALUES(`status`);

-- 为管理员角色分配财务报表权限
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES
(1, 1060),  -- 财务报表菜单
(1, 1061),  -- 查看报表
(1, 1062);  -- 导出报表

-- 查询验证
SELECT 
  p1.id,
  p1.name AS menu_name,
  p1.path,
  p1.component,
  p1.icon,
  p2.name AS permission_name,
  p2.code AS permission_code
FROM sys_permission p1
LEFT JOIN sys_permission p2 ON p2.parent_id = p1.id
WHERE p1.id = 1060
ORDER BY p2.sort;
