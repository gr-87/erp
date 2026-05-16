-- ====================================================================
-- ERP 系统 权限与用户一键修复脚本 (Ultimate Fix)
-- 解决 ID 冲突、菜单为空、登录失败等问题
-- ====================================================================

USE `erp`;

-- 1. 确保核心角色存在并获取正确的 ID
INSERT IGNORE INTO `sys_role` (`id`, `role_name`, `role_code`, `description`, `sort`, `status`) VALUES
(1, '超级管理员', 'admin', '拥有系统所有权限', 1, 1),
(3, '销售员', 'salesman', '销售相关权限', 3, 1),
(4, '采购员', 'purchaser', '采购相关权限', 4, 1);

-- 2. 确保核心测试用户存在 (密码统一为: 123456)
-- 密码 hash 为 $2a$10$/bNhxwtpJk1PU129AuX/ReHnqeCNSxl0i8GbP0dT.7CHpRLyP9CAi
INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`, `phone`, `status`, `dept_id`) VALUES
(1, 'admin', '$2a$10$/bNhxwtpJk1PU129AuX/ReHnqeCNSxl0i8GbP0dT.7CHpRLyP9CAi', '超级管理员', '13800000000', 1, 1),
(2, 'zhangsan', '$2a$10$/bNhxwtpJk1PU129AuX/ReHnqeCNSxl0i8GbP0dT.7CHpRLyP9CAi', '张三', '13800000001', 1, 3),
(3, 'lisi', '$2a$10$/bNhxwtpJk1PU129AuX/ReHnqeCNSxl0i8GbP0dT.7CHpRLyP9CAi', '李四', '13800000002', 1, 4)
ON DUPLICATE KEY UPDATE 
    `password` = VALUES(`password`), 
    `status` = 1,
    `phone` = VALUES(`phone`);

-- 3. 重新绑定用户与角色
DELETE FROM `sys_user_role` WHERE `user_id` IN (1, 2, 3);
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(1, 1), -- admin -> 超级管理员
(2, 3), -- zhangsan -> 销售员 (根据 99_init_data.sql, 销售员 ID 是 3)
(3, 4); -- lisi -> 采购员 (根据 99_init_data.sql, 采购员 ID 是 4)

-- 4. 清理旧的权限映射，重新分配 (使用动态匹配，不依赖固定 ID)
DELETE FROM `sys_role_permission` WHERE `role_id` IN (3, 4);

-- 为【销售员 (ID 3)】分配权限：基础资料查看 + 销售管理 + 零售管理 + 库存查看
-- 基础资料查看
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 3, id FROM `sys_permission` WHERE `code` = 'base' OR `code` LIKE 'base:%:list';
-- 销售管理 (全部)
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 3, id FROM `sys_permission` WHERE `code` LIKE 'sale:%' OR `name` LIKE '%销售%';
-- 零售管理 (全部)
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 3, id FROM `sys_permission` WHERE `code` LIKE 'pos:%' OR `name` LIKE '%零售%';
-- 库存查看
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 3, id FROM `sys_permission` WHERE `code` IN ('wms:stock:list', 'wms:stockflow:list');

-- 为【采购员 (ID 4)】分配权限：基础资料查看/编辑 + 采购管理 + 库存查看
-- 基础资料 (查看 + 编辑)
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 4, id FROM `sys_permission` WHERE `code` = 'base' OR `code` LIKE 'base:%:list' OR `code` LIKE 'base:supplier:%';
-- 采购管理 (全部)
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 4, id FROM `sys_permission` WHERE `code` LIKE 'pur:%' OR `name` LIKE '%采购%';
-- 库存查看
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 4, id FROM `sys_permission` WHERE `code` IN ('wms:stock:list', 'wms:stockflow:list');

-- 5. 确保菜单的 parent_id 关联正确（解决左侧菜单不显示的问题）
-- 只要有了子权限，也要把对应的一级目录权限给角色
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT DISTINCT rp.role_id, p.parent_id 
FROM `sys_role_permission` rp
JOIN `sys_permission` p ON rp.permission_id = p.id
WHERE p.parent_id > 0;

-- 验证超级管理员依然拥有所有权限
INSERT IGNORE INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, id FROM `sys_permission`;
