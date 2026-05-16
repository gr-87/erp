-- =============================================
-- 初始化数据
-- =============================================

USE `erp`;

-- ----------------------------
-- 清空现有数据
-- ----------------------------
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE `sys_role_permission`;
TRUNCATE TABLE `sys_user_role`;
TRUNCATE TABLE `sys_permission`;
TRUNCATE TABLE `sys_user`;
TRUNCATE TABLE `sys_role`;
TRUNCATE TABLE `sys_dept`;
TRUNCATE TABLE `sys_login_log`;
TRUNCATE TABLE `sys_operation_log`;
SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------
-- 初始化部门数据
-- ----------------------------
INSERT INTO `sys_dept` (`id`, `parent_id`, `dept_name`, `dept_code`, `leader`, `sort`, `status`, `deleted`) VALUES
(1, 0, '总公司', 'HQ', '张总', 1, 1, 0),
(2, 1, '技术部', 'TECH', '李经理', 1, 1, 0),
(3, 1, '销售部', 'SALE', '王经理', 2, 1, 0),
(4, 1, '采购部', 'PUR', '赵经理', 3, 1, 0),
(5, 1, '财务部', 'FIN', '钱经理', 4, 1, 0),
(6, 1, '仓储部', 'WMS', '孙经理', 5, 1, 0);

-- ----------------------------
-- 初始化角色数据
-- ----------------------------
INSERT INTO `sys_role` (`id`, `role_name`, `role_code`, `description`, `sort`, `status`, `deleted`) VALUES
(1, '超级管理员', 'admin', '拥有系统所有权限', 1, 1, 0),
(2, '普通用户', 'user', '普通用户权限', 2, 1, 0),
(3, '销售员', 'salesman', '销售相关权限', 3, 1, 0),
(4, '采购员', 'purchaser', '采购相关权限', 4, 1, 0),
(5, '仓管员', 'warehouse', '仓库管理权限', 5, 1, 0),
(6, '财务人员', 'finance', '财务相关权限', 6, 1, 0),
(7, '收银员', 'cashier', '收银相关权限', 7, 1, 0);

-- ----------------------------
-- 初始化用户数据 (密码: 123456)
-- ----------------------------
INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`, `phone`, `email`, `avatar`, `dept_id`, `status`, `first_login`, `deleted`) VALUES
(1, 'admin', '$2a$10$/bNhxwtpJk1PU129AuX/ReHnqeCNSxl0i8GbP0dT.7CHpRLyP9CAi', '超级管理员', '13800000000', 'admin@erp.com', 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png', 1, 1, 0, 0),
(2, 'zhangsan', '$2a$10$/bNhxwtpJk1PU129AuX/ReHnqeCNSxl0i8GbP0dT.7CHpRLyP9CAi', '张三', '13800000001', 'zhangsan@erp.com', 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png', 3, 1, 1, 0),
(3, 'lisi', '$2a$10$/bNhxwtpJk1PU129AuX/ReHnqeCNSxl0i8GbP0dT.7CHpRLyP9CAi', '李四', '13800000002', 'lisi@erp.com', 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png', 4, 1, 1, 0);

-- ----------------------------
-- 初始化用户角色关联
-- ----------------------------
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(1, 1),
(2, 3),
(3, 4);

-- ----------------------------
-- 初始化权限数据
-- ----------------------------
-- 一级菜单
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(1, 0, '系统管理', 'sys', 1, '/system', NULL, 'Setting', 1, 1, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(2, 0, '基础资料', 'base', 1, '/base', NULL, 'Document', 2, 1, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(3, 0, '采购管理', 'purchase', 1, '/purchase', NULL, 'ShoppingCart', 3, 1, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(4, 0, '销售管理', 'sale', 1, '/sale', NULL, 'Sell', 4, 1, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(5, 0, '零售管理', 'pos', 1, '/pos', NULL, 'Shop', 5, 1, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(6, 0, '仓库管理', 'wms', 1, '/wms', NULL, 'Box', 6, 1, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(7, 0, '财务管理', 'finance', 1, '/finance', NULL, 'Money', 7, 1, 1);

-- 二级菜单
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(101, 1, '用户管理', 'sys:user', 2, '/system/user', 'system/user/index', 'User', 1, 1, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(102, 1, '角色管理', 'sys:role', 2, '/system/role', 'system/role/index', 'UserFilled', 2, 1, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(103, 1, '菜单管理', 'sys:permission', 2, '/system/permission', 'system/permission/index', 'Menu', 3, 1, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(104, 1, '部门管理', 'sys:dept', 2, '/system/dept', 'system/dept/index', 'OfficeBuilding', 4, 1, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(105, 1, '日志管理', 'sys:log', 2, '/system/log', 'system/log/index', 'Document', 5, 1, 1);

-- 用户管理按钮权限
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(1011, 101, '查询', 'sys:user:list', 3, NULL, NULL, NULL, 1, 1, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(1012, 101, '新增', 'sys:user:add', 3, NULL, NULL, NULL, 2, 1, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(1013, 101, '编辑', 'sys:user:edit', 3, NULL, NULL, NULL, 3, 1, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(1014, 101, '删除', 'sys:user:delete', 3, NULL, NULL, NULL, 4, 1, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(1015, 101, '重置密码', 'sys:user:reset', 3, NULL, NULL, NULL, 5, 1, 1);

-- 角色管理按钮权限
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(1021, 102, '查询', 'sys:role:list', 3, NULL, NULL, NULL, 1, 1, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(1022, 102, '新增', 'sys:role:add', 3, NULL, NULL, NULL, 2, 1, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(1023, 102, '编辑', 'sys:role:edit', 3, NULL, NULL, NULL, 3, 1, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(1024, 102, '删除', 'sys:role:delete', 3, NULL, NULL, NULL, 4, 1, 1);

-- 菜单管理按钮权限
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(1031, 103, '查询', 'sys:permission:list', 3, NULL, NULL, NULL, 1, 1, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(1032, 103, '新增', 'sys:permission:add', 3, NULL, NULL, NULL, 2, 1, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(1033, 103, '编辑', 'sys:permission:edit', 3, NULL, NULL, NULL, 3, 1, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(1034, 103, '删除', 'sys:permission:delete', 3, NULL, NULL, NULL, 4, 1, 1);

-- 部门管理按钮权限
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(1041, 104, '查询', 'sys:dept:list', 3, NULL, NULL, NULL, 1, 1, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(1042, 104, '新增', 'sys:dept:add', 3, NULL, NULL, NULL, 2, 1, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(1043, 104, '编辑', 'sys:dept:edit', 3, NULL, NULL, NULL, 3, 1, 1);
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(1044, 104, '删除', 'sys:dept:delete', 3, NULL, NULL, NULL, 4, 1, 1);

-- 日志管理按钮权限
INSERT INTO `sys_permission` (`id`, `parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `visible`, `status`) VALUES
(1051, 105, '查询', 'sys:log:list', 3, NULL, NULL, NULL, 1, 1, 1);

-- ----------------------------
-- 初始化角色权限关联
-- ----------------------------
INSERT INTO `sys_role_permission` (`role_id`, `permission_id`)
SELECT 1, id FROM `sys_permission`;
