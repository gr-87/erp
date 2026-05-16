-- 测试用户数据
-- 用于手机号登录测试

USE erp;

-- 插入测试部门
INSERT INTO `sys_dept` (`id`, `dept_name`, `parent_id`, `sort`, `status`) VALUES
(1, '销售部', 0, 1, 1),
(2, '采购部', 0, 2, 1),
(3, '仓储部', 0, 3, 1),
(4, '财务部', 0, 4, 1);

-- 插入测试角色
INSERT INTO `sys_role` (`id`, `role_name`, `role_code`, `sort`, `status`) VALUES
(1, '系统管理员', 'ADMIN', 1, 1),
(2, '销售员', 'SALES', 2, 1),
(3, '采购员', 'PURCHASE', 3, 1),
(4, '仓库管理员', 'WAREHOUSE', 4, 1),
(5, '财务人员', 'FINANCE', 5, 1);

-- 插入测试用户
-- 注意：密码字段使用 BCrypt 加密，这里使用明文 "123456" 的加密结果
-- 实际使用时需要用 BCrypt 加密工具生成
INSERT INTO `sys_user` 
  (`id`, `username`, `password`, `nickname`, `phone`, `email`, `avatar`, `dept_id`, `status`, `first_login`, `deleted`) 
VALUES
  -- 管理员
  (1, 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '系统管理员', '13800138000', 'admin@erp.com', NULL, 1, 1, 0, 0),
  
  -- 销售员
  (2, 'zhangsan', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '张三', '13800138001', 'zhangsan@erp.com', NULL, 1, 1, 0, 0),
  (3, 'lisi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '李四', '13800138002', 'lisi@erp.com', NULL, 1, 1, 0, 0),
  
  -- 采购员
  (4, 'wangwu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '王五', '13800138003', 'wangwu@erp.com', NULL, 2, 1, 0, 0),
  (5, 'zhaoliu', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '赵六', '13800138004', 'zhaoliu@erp.com', NULL, 2, 1, 0, 0),
  
  -- 仓库管理员
  (6, 'sunqi', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '孙七', '13800138005', 'sunqi@erp.com', NULL, 3, 1, 0, 0),
  
  -- 财务人员
  (7, 'zhouba', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '周八', '13800138006', 'zhouba@erp.com', NULL, 4, 1, 0, 0);

-- 插入用户角色关联
INSERT INTO `sys_user_role` (`user_id`, `role_id`) VALUES
(1, 1),  -- admin -> 系统管理员
(2, 2),  -- zhangsan -> 销售员
(3, 2),  -- lisi -> 销售员
(4, 3),  -- wangwu -> 采购员
(5, 3),  -- zhaoliu -> 采购员
(6, 4),  -- sunqi -> 仓库管理员
(7, 5);  -- zhouba -> 财务人员

-- 查询验证
SELECT 
    u.id,
    u.username,
    u.nickname,
    u.phone,
    u.email,
    d.dept_name,
    r.role_name,
    u.status
FROM sys_user u
LEFT JOIN sys_dept d ON u.dept_id = d.id
LEFT JOIN sys_user_role ur ON u.id = ur.user_id
LEFT JOIN sys_role r ON ur.role_id = r.id
WHERE u.deleted = 0
ORDER BY u.id;

-- 测试手机号登录查询
SELECT 
    u.id,
    u.username,
    u.nickname,
    u.phone,
    u.email,
    u.avatar,
    u.dept_id,
    u.status,
    d.dept_name,
    r.role_name
FROM sys_user u
LEFT JOIN sys_dept d ON u.dept_id = d.id
LEFT JOIN sys_user_role ur ON u.id = ur.user_id
LEFT JOIN sys_role r ON ur.role_id = r.id
WHERE u.phone = '13800138001'
  AND u.status = 1
  AND u.deleted = 0
LIMIT 1;

-- 测试账号说明
-- ==========================================
-- 所有测试账号密码均为: 123456
-- ==========================================
-- 
-- 管理员账号:
-- 手机号: 13800138000
-- 用户名: admin
-- 昵称: 系统管理员
-- 部门: 销售部
-- 角色: 系统管理员
-- 
-- 销售员账号:
-- 手机号: 13800138001
-- 用户名: zhangsan
-- 昵称: 张三
-- 部门: 销售部
-- 角色: 销售员
-- 
-- 手机号: 13800138002
-- 用户名: lisi
-- 昵称: 李四
-- 部门: 销售部
-- 角色: 销售员
-- 
-- 采购员账号:
-- 手机号: 13800138003
-- 用户名: wangwu
-- 昵称: 王五
-- 部门: 采购部
-- 角色: 采购员
-- 
-- 手机号: 13800138004
-- 用户名: zhaoliu
-- 昵称: 赵六
-- 部门: 采购部
-- 角色: 采购员
-- 
-- 仓库管理员账号:
-- 手机号: 13800138005
-- 用户名: sunqi
-- 昵称: 孙七
-- 部门: 仓储部
-- 角色: 仓库管理员
-- 
-- 财务人员账号:
-- 手机号: 13800138006
-- 用户名: zhouba
-- 昵称: 周八
-- 部门: 财务部
-- 角色: 财务人员
