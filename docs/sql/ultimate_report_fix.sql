-- =====================================================================
-- 报表权限及菜单终极修复脚本
-- 适用范围：销售报表、零售报表（POS报表）、财务报表
-- 更新时间：2026-04-22
-- =====================================================================

USE `erp`;

-- 1. 获取各个模块父级菜单的 ID（基于名称匹配，防止 ID 硬编码冲突）
SET @sale_parent_id = (SELECT id FROM sys_permission WHERE name = '销售管理' AND type = 1 LIMIT 1);
SET @pos_parent_id = (SELECT id FROM sys_permission WHERE name = '零售管理' AND type = 1 LIMIT 1);
SET @fin_parent_id = (SELECT id FROM sys_permission WHERE name = '财务管理' AND type = 1 LIMIT 1);

-- 如果获取失败，设置默认值（根据文档推测的常用值）
SET @sale_parent_id = IFNULL(@sale_parent_id, 800);
SET @pos_parent_id = IFNULL(@pos_parent_id, 5);
SET @fin_parent_id = IFNULL(@fin_parent_id, 1100);

-- 2. 插入或更新报表菜单项
-- 销售报表 (ID: 850)
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `type`, `code`, `path`, `component`, `icon`, `sort`, `status`, `visible`) 
VALUES (850, @sale_parent_id, '销售报表', 2, 'sale:report:view', '/sale/report', 'sale/report/index', 'TrendCharts', 5, 1, 1)
ON DUPLICATE KEY UPDATE parent_id = VALUES(parent_id), name = VALUES(name), status = 1, visible = 1, component = VALUES(component), path = VALUES(path);

-- 零售报表 (ID: 504)
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `type`, `code`, `path`, `component`, `icon`, `sort`, `status`, `visible`) 
VALUES (504, @pos_parent_id, '零售报表', 2, 'pos:report:view', '/pos/report', 'pos/report/index', 'TrendCharts', 5, 1, 1)
ON DUPLICATE KEY UPDATE parent_id = VALUES(parent_id), name = VALUES(name), status = 1, visible = 1, component = VALUES(component), path = VALUES(path);

-- 财务报表 (ID: 1104, 确保其可见)
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `type`, `code`, `path`, `component`, `icon`, `sort`, `status`, `visible`) 
VALUES (1104, @fin_parent_id, '财务报表', 2, 'fin:report:list', '/finance/report', 'finance/report/index', 'DataAnalysis', 5, 1, 1)
ON DUPLICATE KEY UPDATE status = 1, visible = 1;

-- 3. 插入按钮级权限（用于 API 鉴权）
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `type`, `code`, `path`, `component`, `icon`, `sort`, `status`, `visible`)
VALUES 
(851, 850, '查看销售报表', 3, 'sale:report:view', NULL, NULL, NULL, 1, 1, 1),
(505, 504, '查看零售报表', 3, 'pos:report:view', NULL, NULL, NULL, 1, 1, 1)
ON DUPLICATE KEY UPDATE status = 1;

-- 4. 为 admin 角色 (role_id=1) 统一分配权限
-- 先删除旧的关联防止冲突
DELETE FROM sys_role_permission WHERE role_id = 1 AND permission_id IN (850, 851, 504, 505, 1104);

-- 插入关联
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`) VALUES 
(1, 850), (1, 851), -- 销售报表
(1, 504), (1, 505), -- 零售报表
(1, 1104);          -- 财务报表

-- 5. 最终检查
SELECT id, parent_id, name, path, component, status, visible FROM sys_permission WHERE id IN (850, 504, 1104);
