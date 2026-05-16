-- =============================================
-- 修复脚本：补充零售管理下的"收银台"菜单
-- 先诊断当前状态，再执行修复
-- =============================================

USE `erp`;

-- =============================================
-- 第一步：诊断当前零售菜单状态
-- =============================================
SELECT '=== 当前一级目录中的 零售管理 ===' as '';
SELECT id, parent_id, name, path, icon, sort
FROM sys_permission
WHERE parent_id = 0 AND (name = '零售管理' OR path = '/pos');

SELECT '=== 零售管理(parent_id=5)下的所有子菜单 ===' as '';
SELECT id, parent_id, name, code, type, path, icon, sort, status
FROM sys_permission
WHERE parent_id = 5
ORDER BY sort;

SELECT '=== 零售管理(parent_id=900)下的所有子菜单(如果存在) ===' as '';
SELECT id, parent_id, name, code, type, path, icon, sort, status
FROM sys_permission
WHERE parent_id = 900
ORDER BY sort;

SELECT '=== 所有路径为/pos/cashier的记录 ===' as '';
SELECT id, parent_id, name, code, type, path, status
FROM sys_permission
WHERE path = '/pos/cashier';

-- =============================================
-- 第二步：如果存在两个"零售管理"目录(一个id=5,一个id=900)
-- 把id=900下的子菜单迁移到id=5下，再删除id=900
-- =============================================

-- 检查 id=900 是否存在
SET @has_dup_parent = (SELECT COUNT(*) FROM sys_permission WHERE id = 900 AND parent_id = 0);

-- 如果存在重复的零售管理目录(id=900)
-- 把其子菜单的 parent_id 改为 5
UPDATE sys_permission
SET parent_id = 5
WHERE parent_id = 900 AND @has_dup_parent > 0;

-- 删除 id=900 的重复目录
DELETE FROM sys_permission
WHERE id = 900 AND @has_dup_parent > 0;

-- 清理角色权限表中指向 id=900 的旧记录
DELETE FROM sys_role_permission
WHERE permission_id IN (910, 911, 920, 921, 922, 930, 931, 932, 933)
  AND @has_dup_parent > 0;

DELETE FROM sys_role_permission
WHERE permission_id = 900 AND @has_dup_parent > 0;

-- =============================================
-- 第三步：检查收银台是否已存在，不存在则新增
-- =============================================

SET @cashier_exists = (SELECT COUNT(*) FROM sys_permission WHERE path = '/pos/cashier' AND type = 2 AND status = 1);

-- 如果收银台不存在，插入 id=505
INSERT IGNORE INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`)
SELECT 505, 5, '收银台', 'pos:cashier', 2, '/pos/cashier', 'pos/cashier/index', 'Money', 1, 1, 1
WHERE @cashier_exists = 0;

-- 同时插入按钮权限(收银操作)
INSERT IGNORE INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `sort`, `visible`, `status`)
SELECT 5051, 505, '收银操作', 'pos:sale:add', 3, 1, 1, 1
WHERE @cashier_exists = 0;

-- =============================================
-- 第四步：确保管理员角色拥有收银台权限
-- =============================================

-- 给管理员分配收银台菜单权限
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, id FROM sys_permission WHERE path = '/pos/cashier' AND type = 2;

-- 给管理员分配收银台的按钮权限
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, id FROM sys_permission WHERE parent_id IN (
    SELECT id FROM sys_permission WHERE path = '/pos/cashier' AND type = 2
) AND type = 3;

-- 给销售员角色也分配收银台权限（如果销售员角色存在）
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 3, id FROM sys_permission WHERE path = '/pos/cashier' AND type = 2
AND EXISTS (SELECT 1 FROM sys_role WHERE id = 3);

-- =============================================
-- 第五步：验证修复结果
-- =============================================
SELECT '=== 修复后：零售管理下的所有菜单 ===' as '';
SELECT id, parent_id, name, code, type, path, icon, sort, status
FROM sys_permission
WHERE parent_id = 5
ORDER BY sort;

SELECT '=== 修复后：管理员角色拥有收银台权限 ===' as '';
SELECT rp.role_id, p.name, p.path, p.code
FROM sys_role_permission rp
JOIN sys_permission p ON rp.permission_id = p.id
WHERE rp.role_id = 1 AND (p.path = '/pos/cashier' OR p.parent_id IN (
    SELECT id FROM sys_permission WHERE path = '/pos/cashier'
));
