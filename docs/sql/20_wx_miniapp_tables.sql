-- =============================================
-- 微信小程序用户端数据库表
-- 说明：本脚本用于创建微信小程序相关的数据库表
-- 这些表与现有 ERP 系统表进行关联，共享同一数据库
-- =============================================

USE `erp`;

-- ----------------------------
-- 1. 微信用户表（与 ERP 用户绑定）
-- ----------------------------
DROP TABLE IF EXISTS `wx_user`;
CREATE TABLE `wx_user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `openid` VARCHAR(100) NOT NULL COMMENT '微信 OpenID',
    `unionid` VARCHAR(100) DEFAULT NULL COMMENT '微信 UnionID',
    `user_id` BIGINT DEFAULT NULL COMMENT '关联 ERP 用户ID',
    `nickname` VARCHAR(50) DEFAULT NULL COMMENT '微信昵称',
    `avatar_url` VARCHAR(255) DEFAULT NULL COMMENT '微信头像URL',
    `phone` VARCHAR(20) DEFAULT NULL COMMENT '绑定手机号',
    `session_key` VARCHAR(100) DEFAULT NULL COMMENT '微信会话密钥',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态(0禁用 1启用)',
    `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
    `last_login_ip` VARCHAR(50) DEFAULT NULL COMMENT '最后登录IP',
    `device_info` VARCHAR(200) DEFAULT NULL COMMENT '设备信息',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_openid` (`openid`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_phone` (`phone`),
    KEY `idx_unionid` (`unionid`),
    CONSTRAINT `fk_wx_user_sys_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='微信用户表';

-- ----------------------------
-- 2. 消息通知表
-- ----------------------------
DROP TABLE IF EXISTS `wx_message`;
CREATE TABLE `wx_message` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '接收用户ID',
    `title` VARCHAR(100) NOT NULL COMMENT '消息标题',
    `content` VARCHAR(500) DEFAULT NULL COMMENT '消息内容',
    `type` TINYINT NOT NULL COMMENT '消息类型(1待办 2审批 3系统通知 4预警)',
    `biz_type` VARCHAR(20) DEFAULT NULL COMMENT '业务类型(ORDER/PURCHASE/APPROVAL/STOCK)',
    `biz_id` BIGINT DEFAULT NULL COMMENT '业务单据ID',
    `biz_no` VARCHAR(50) DEFAULT NULL COMMENT '业务单号',
    `jump_url` VARCHAR(255) DEFAULT NULL COMMENT '跳转页面路径',
    `is_read` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已读(0否 1是)',
    `read_time` DATETIME DEFAULT NULL COMMENT '阅读时间',
    `priority` TINYINT DEFAULT 0 COMMENT '优先级(0普通 1重要 2紧急)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_is_read` (`is_read`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_biz` (`biz_type`, `biz_id`),
    CONSTRAINT `fk_wx_message_sys_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息通知表';


-- ----------------------------
-- 3. 审批流程配置表
-- ----------------------------
DROP TABLE IF EXISTS `wx_approval_flow`;
CREATE TABLE `wx_approval_flow` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `flow_name` VARCHAR(50) NOT NULL COMMENT '流程名称',
    `flow_code` VARCHAR(50) NOT NULL COMMENT '流程编码',
    `biz_type` VARCHAR(20) NOT NULL COMMENT '业务类型(PURCHASE_REQUEST/SALE_ORDER/EXPENSE/PUR_ORDER)',
    `flow_config` TEXT COMMENT '流程配置(JSON格式)',
    `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态(0禁用 1启用)',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `create_by` BIGINT DEFAULT NULL COMMENT '创建人ID',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_flow_code` (`flow_code`),
    KEY `idx_biz_type` (`biz_type`),
    KEY `idx_status` (`status`),
    CONSTRAINT `fk_wx_approval_flow_create_by` FOREIGN KEY (`create_by`) REFERENCES `sys_user` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批流程配置表';

-- ----------------------------
-- 4. 审批记录表
-- ----------------------------
DROP TABLE IF EXISTS `wx_approval_record`;
CREATE TABLE `wx_approval_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `flow_id` BIGINT DEFAULT NULL COMMENT '流程ID',
    `biz_type` VARCHAR(20) NOT NULL COMMENT '业务类型',
    `biz_id` BIGINT NOT NULL COMMENT '业务单据ID',
    `biz_no` VARCHAR(50) DEFAULT NULL COMMENT '业务单号',
    `applicant_id` BIGINT DEFAULT NULL COMMENT '申请人ID',
    `applicant_name` VARCHAR(50) DEFAULT NULL COMMENT '申请人姓名',
    `node_id` INT DEFAULT NULL COMMENT '当前节点ID',
    `node_name` VARCHAR(50) DEFAULT NULL COMMENT '节点名称',
    `approver_id` BIGINT DEFAULT NULL COMMENT '审批人ID',
    `approver_name` VARCHAR(50) DEFAULT NULL COMMENT '审批人姓名',
    `action` TINYINT DEFAULT NULL COMMENT '审批动作(1通过 2驳回 3转审 4撤回)',
    `opinion` VARCHAR(500) DEFAULT NULL COMMENT '审批意见',
    `next_approver_id` BIGINT DEFAULT NULL COMMENT '下一审批人ID(转审时)',
    `next_approver_name` VARCHAR(50) DEFAULT NULL COMMENT '下一审批人姓名',
    `approval_time` DATETIME DEFAULT NULL COMMENT '审批时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_biz` (`biz_type`, `biz_id`),
    KEY `idx_approver_id` (`approver_id`),
    KEY `idx_applicant_id` (`applicant_id`),
    KEY `idx_approval_time` (`approval_time`),
    KEY `idx_flow_id` (`flow_id`),
    CONSTRAINT `fk_wx_approval_record_flow` FOREIGN KEY (`flow_id`) REFERENCES `wx_approval_flow` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_wx_approval_record_approver` FOREIGN KEY (`approver_id`) REFERENCES `sys_user` (`id`) ON DELETE SET NULL,
    CONSTRAINT `fk_wx_approval_record_applicant` FOREIGN KEY (`applicant_id`) REFERENCES `sys_user` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审批记录表';

-- ----------------------------
-- 5. 用户收藏表
-- ----------------------------
DROP TABLE IF EXISTS `wx_user_favorite`;
CREATE TABLE `wx_user_favorite` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `favorite_type` VARCHAR(20) NOT NULL COMMENT '收藏类型(GOODS/CUSTOMER/SUPPLIER)',
    `favorite_id` BIGINT NOT NULL COMMENT '收藏对象ID',
    `favorite_name` VARCHAR(100) DEFAULT NULL COMMENT '收藏对象名称',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_favorite` (`user_id`, `favorite_type`, `favorite_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_favorite_type` (`favorite_type`),
    CONSTRAINT `fk_wx_user_favorite_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户收藏表';


-- ----------------------------
-- 6. 小程序操作日志表
-- ----------------------------
DROP TABLE IF EXISTS `wx_operation_log`;
CREATE TABLE `wx_operation_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID',
    `username` VARCHAR(50) DEFAULT NULL COMMENT '用户名',
    `module` VARCHAR(50) DEFAULT NULL COMMENT '操作模块',
    `operation` VARCHAR(50) DEFAULT NULL COMMENT '操作类型',
    `biz_type` VARCHAR(20) DEFAULT NULL COMMENT '业务类型',
    `biz_id` BIGINT DEFAULT NULL COMMENT '业务ID',
    `params` TEXT COMMENT '请求参数',
    `ip` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
    `device_info` VARCHAR(200) DEFAULT NULL COMMENT '设备信息(机型/系统版本)',
    `wx_version` VARCHAR(20) DEFAULT NULL COMMENT '微信版本',
    `status` TINYINT DEFAULT NULL COMMENT '操作状态(0失败 1成功)',
    `error_msg` TEXT COMMENT '错误信息',
    `operation_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_operation_time` (`operation_time`),
    KEY `idx_biz` (`biz_type`, `biz_id`),
    CONSTRAINT `fk_wx_operation_log_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小程序操作日志表';

-- ----------------------------
-- 7. 快捷功能配置表（用户自定义工作台）
-- ----------------------------
DROP TABLE IF EXISTS `wx_quick_function`;
CREATE TABLE `wx_quick_function` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `function_code` VARCHAR(50) NOT NULL COMMENT '功能编码',
    `function_name` VARCHAR(50) NOT NULL COMMENT '功能名称',
    `icon` VARCHAR(50) DEFAULT NULL COMMENT '图标',
    `jump_url` VARCHAR(255) DEFAULT NULL COMMENT '跳转路径',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_sort` (`sort`),
    CONSTRAINT `fk_wx_quick_function_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='快捷功能配置表';

-- ----------------------------
-- 8. 用户最近访问记录表
-- ----------------------------
DROP TABLE IF EXISTS `wx_user_recent`;
CREATE TABLE `wx_user_recent` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `recent_type` VARCHAR(20) NOT NULL COMMENT '访问类型(GOODS/CUSTOMER/SUPPLIER/ORDER)',
    `recent_id` BIGINT NOT NULL COMMENT '访问对象ID',
    `recent_name` VARCHAR(100) DEFAULT NULL COMMENT '访问对象名称',
    `visit_count` INT DEFAULT 1 COMMENT '访问次数',
    `last_visit_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '最后访问时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_recent` (`user_id`, `recent_type`, `recent_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_last_visit_time` (`last_visit_time`),
    CONSTRAINT `fk_wx_user_recent_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户最近访问记录表';

-- ----------------------------
-- 9. 小程序版本管理表
-- ----------------------------
DROP TABLE IF EXISTS `wx_version`;
CREATE TABLE `wx_version` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `version_no` VARCHAR(20) NOT NULL COMMENT '版本号',
    `version_name` VARCHAR(50) NOT NULL COMMENT '版本名称',
    `update_content` TEXT COMMENT '更新内容',
    `force_update` TINYINT DEFAULT 0 COMMENT '是否强制更新(0否 1是)',
    `download_url` VARCHAR(255) DEFAULT NULL COMMENT '下载地址',
    `status` TINYINT DEFAULT 1 COMMENT '状态(0下线 1上线)',
    `publish_time` DATETIME DEFAULT NULL COMMENT '发布时间',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_version_no` (`version_no`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小程序版本管理表';


-- ----------------------------
-- 初始化数据
-- ----------------------------

-- 初始化审批流程配置
INSERT INTO `wx_approval_flow` (`flow_name`, `flow_code`, `biz_type`, `flow_config`, `status`, `sort`) VALUES
('采购申请审批', 'PURCHASE_REQUEST_FLOW', 'PURCHASE_REQUEST', 
'{"nodes":[{"nodeId":1,"nodeName":"部门主管审批","approverType":"ROLE","approverIds":[2],"condition":"amount <= 10000"},{"nodeId":2,"nodeName":"总经理审批","approverType":"USER","approverIds":[1],"condition":"amount > 10000"}]}', 
1, 1),
('销售订单审批', 'SALE_ORDER_FLOW', 'SALE_ORDER', 
'{"nodes":[{"nodeId":1,"nodeName":"销售主管审批","approverType":"ROLE","approverIds":[3],"condition":"amount <= 50000"},{"nodeId":2,"nodeName":"总经理审批","approverType":"USER","approverIds":[1],"condition":"amount > 50000"}]}', 
1, 2),
('费用报销审批', 'EXPENSE_FLOW', 'EXPENSE', 
'{"nodes":[{"nodeId":1,"nodeName":"部门主管审批","approverType":"ROLE","approverIds":[2],"condition":"amount <= 5000"},{"nodeId":2,"nodeName":"财务审批","approverType":"ROLE","approverIds":[4],"condition":"amount > 5000"},{"nodeId":3,"nodeName":"总经理审批","approverType":"USER","approverIds":[1],"condition":"amount > 10000"}]}', 
1, 3),
('采购订单审批', 'PUR_ORDER_FLOW', 'PUR_ORDER', 
'{"nodes":[{"nodeId":1,"nodeName":"采购主管审批","approverType":"ROLE","approverIds":[5],"condition":"amount <= 100000"},{"nodeId":2,"nodeName":"总经理审批","approverType":"USER","approverIds":[1],"condition":"amount > 100000"}]}', 
1, 4);

-- 初始化小程序版本
INSERT INTO `wx_version` (`version_no`, `version_name`, `update_content`, `force_update`, `status`, `publish_time`) VALUES
('1.0.0', '初始版本', '1. 基础功能上线\n2. 支持商品管理\n3. 支持销售订单\n4. 支持采购管理\n5. 支持库存查询\n6. 支持审批功能', 0, 1, NOW());

-- ----------------------------
-- 创建视图：待审批统计
-- ----------------------------
CREATE OR REPLACE VIEW `v_wx_pending_approval` AS
SELECT 
    u.id AS user_id,
    COUNT(DISTINCT CASE WHEN pr.status = 1 THEN pr.id END) AS pending_purchase_request,
    COUNT(DISTINCT CASE WHEN so.status = 1 THEN so.id END) AS pending_sale_order,
    COUNT(DISTINCT CASE WHEN po.status = 1 THEN po.id END) AS pending_purchase_order,
    COUNT(DISTINCT CASE WHEN pr.status = 1 THEN pr.id END) + 
    COUNT(DISTINCT CASE WHEN so.status = 1 THEN so.id END) + 
    COUNT(DISTINCT CASE WHEN po.status = 1 THEN po.id END) AS total_pending
FROM sys_user u
LEFT JOIN pur_request pr ON pr.status = 1
LEFT JOIN sale_order so ON so.status = 1
LEFT JOIN pur_order po ON po.status = 1
GROUP BY u.id;

-- ----------------------------
-- 创建视图：库存预警统计
-- ----------------------------
CREATE OR REPLACE VIEW `v_wx_stock_warning` AS
SELECT 
    g.id AS goods_id,
    g.goods_code,
    g.goods_name,
    g.safe_stock,
    COALESCE(SUM(s.stock_qty), 0) AS total_stock,
    COALESCE(SUM(s.available_qty), 0) AS total_available
FROM base_goods g
LEFT JOIN wms_stock s ON g.id = s.goods_id
WHERE g.status = 1 AND g.deleted = 0
GROUP BY g.id, g.goods_code, g.goods_name, g.safe_stock
HAVING total_stock < g.safe_stock OR total_stock = 0;


-- ----------------------------
-- 创建存储过程：发送消息通知
-- ----------------------------
DELIMITER $$

DROP PROCEDURE IF EXISTS `sp_send_wx_message`$$

CREATE PROCEDURE `sp_send_wx_message`(
    IN p_user_id BIGINT,
    IN p_title VARCHAR(100),
    IN p_content VARCHAR(500),
    IN p_type TINYINT,
    IN p_biz_type VARCHAR(20),
    IN p_biz_id BIGINT,
    IN p_biz_no VARCHAR(50),
    IN p_jump_url VARCHAR(255),
    IN p_priority TINYINT
)
BEGIN
    INSERT INTO wx_message (
        user_id, title, content, type, biz_type, biz_id, biz_no, jump_url, priority
    ) VALUES (
        p_user_id, p_title, p_content, p_type, p_biz_type, p_biz_id, p_biz_no, p_jump_url, p_priority
    );
END$$

DELIMITER ;

-- ----------------------------
-- 创建存储过程：批量发送消息通知
-- ----------------------------
DELIMITER $$

DROP PROCEDURE IF EXISTS `sp_batch_send_wx_message`$$

CREATE PROCEDURE `sp_batch_send_wx_message`(
    IN p_user_ids TEXT,
    IN p_title VARCHAR(100),
    IN p_content VARCHAR(500),
    IN p_type TINYINT,
    IN p_biz_type VARCHAR(20),
    IN p_biz_id BIGINT,
    IN p_biz_no VARCHAR(50),
    IN p_jump_url VARCHAR(255),
    IN p_priority TINYINT
)
BEGIN
    DECLARE v_user_id BIGINT;
    DECLARE v_finished INT DEFAULT 0;
    DECLARE cur_user CURSOR FOR 
        SELECT CAST(SUBSTRING_INDEX(SUBSTRING_INDEX(p_user_ids, ',', numbers.n), ',', -1) AS UNSIGNED) AS user_id
        FROM (
            SELECT 1 n UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5
            UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9 UNION ALL SELECT 10
        ) numbers
        WHERE numbers.n <= 1 + (LENGTH(p_user_ids) - LENGTH(REPLACE(p_user_ids, ',', '')));
    
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_finished = 1;
    
    OPEN cur_user;
    
    read_loop: LOOP
        FETCH cur_user INTO v_user_id;
        IF v_finished = 1 THEN
            LEAVE read_loop;
        END IF;
        
        INSERT INTO wx_message (
            user_id, title, content, type, biz_type, biz_id, biz_no, jump_url, priority
        ) VALUES (
            v_user_id, p_title, p_content, p_type, p_biz_type, p_biz_id, p_biz_no, p_jump_url, p_priority
        );
    END LOOP;
    
    CLOSE cur_user;
END$$

DELIMITER ;

-- ----------------------------
-- 创建触发器：采购申请提交后发送通知
-- ----------------------------
DELIMITER $$

DROP TRIGGER IF EXISTS `tr_pur_request_after_insert`$$

CREATE TRIGGER `tr_pur_request_after_insert`
AFTER INSERT ON `pur_request`
FOR EACH ROW
BEGIN
    -- 发送消息给审批人（这里简化为发给所有管理员，实际应根据审批流程配置）
    INSERT INTO wx_message (user_id, title, content, type, biz_type, biz_id, biz_no, jump_url, priority)
    SELECT 
        u.id,
        '采购申请待审批',
        CONCAT('申请单号：', NEW.request_no, '，金额：', NEW.total_amount, '元'),
        2,
        'PURCHASE_REQUEST',
        NEW.id,
        NEW.request_no,
        '/pages/approval/detail',
        1
    FROM sys_user u
    INNER JOIN sys_user_role ur ON u.id = ur.user_id
    INNER JOIN sys_role r ON ur.role_id = r.id
    WHERE r.role_code IN ('ADMIN', 'PURCHASE_MANAGER') AND u.status = 1 AND u.deleted = 0;
END$$

DELIMITER ;

-- ----------------------------
-- 创建触发器：销售订单提交后发送通知
-- ----------------------------
DELIMITER $$

DROP TRIGGER IF EXISTS `tr_sale_order_after_insert`$$

CREATE TRIGGER `tr_sale_order_after_insert`
AFTER INSERT ON `sale_order`
FOR EACH ROW
BEGIN
    -- 发送消息给审批人
    INSERT INTO wx_message (user_id, title, content, type, biz_type, biz_id, biz_no, jump_url, priority)
    SELECT 
        u.id,
        '销售订单待审批',
        CONCAT('订单号：', NEW.order_no, '，客户：', NEW.customer_name, '，金额：', NEW.receivable_amount, '元'),
        2,
        'SALE_ORDER',
        NEW.id,
        NEW.order_no,
        '/pages/approval/detail',
        1
    FROM sys_user u
    INNER JOIN sys_user_role ur ON u.id = ur.user_id
    INNER JOIN sys_role r ON ur.role_id = r.id
    WHERE r.role_code IN ('ADMIN', 'SALE_MANAGER') AND u.status = 1 AND u.deleted = 0;
END$$

DELIMITER ;


-- ----------------------------
-- 创建触发器：库存低于安全库存时发送预警
-- ----------------------------
DELIMITER $$

DROP TRIGGER IF EXISTS `tr_wms_stock_after_update`$$

CREATE TRIGGER `tr_wms_stock_after_update`
AFTER UPDATE ON `wms_stock`
FOR EACH ROW
BEGIN
    DECLARE v_safe_stock INT;
    
    -- 获取商品安全库存
    SELECT safe_stock INTO v_safe_stock
    FROM base_goods
    WHERE id = NEW.goods_id;
    
    -- 如果库存低于安全库存，发送预警消息
    IF NEW.stock_qty < v_safe_stock AND NEW.stock_qty < OLD.stock_qty THEN
        INSERT INTO wx_message (user_id, title, content, type, biz_type, biz_id, biz_no, jump_url, priority)
        SELECT 
            u.id,
            '库存预警',
            CONCAT('商品：', NEW.goods_name, '，当前库存：', NEW.stock_qty, '，安全库存：', v_safe_stock),
            4,
            'STOCK',
            NEW.goods_id,
            NEW.goods_code,
            '/pages/stock/warning',
            2
        FROM sys_user u
        INNER JOIN sys_user_role ur ON u.id = ur.user_id
        INNER JOIN sys_role r ON ur.role_id = r.id
        WHERE r.role_code IN ('ADMIN', 'WAREHOUSE_MANAGER', 'PURCHASE_MANAGER') 
        AND u.status = 1 AND u.deleted = 0;
    END IF;
END$$

DELIMITER ;

-- ----------------------------
-- 添加小程序相关权限到权限表
-- ----------------------------

-- 小程序菜单（目录）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `icon`, `sort`, `status`) VALUES
(0, '小程序管理', NULL, 1, '/wx', 'Phone', 10, 1);

-- 微信用户管理（菜单）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`) VALUES
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '小程序管理') t), '微信用户', NULL, 2, '/wx/user', 'wx/user/index', 'User', 1, 1);

-- 微信用户按钮权限
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`) VALUES
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '微信用户') t), '查看用户', 'wx:user:list', 3, 1, 1),
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '微信用户') t), '用户详情', 'wx:user:detail', 3, 2, 1),
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '微信用户') t), '禁用用户', 'wx:user:disable', 3, 3, 1),
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '微信用户') t), '解绑用户', 'wx:user:unbind', 3, 4, 1);

-- 消息管理（菜单）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`) VALUES
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '小程序管理') t), '消息管理', NULL, 2, '/wx/message', 'wx/message/index', 'Message', 2, 1);

-- 消息管理按钮权限
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`) VALUES
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '消息管理') t), '查看消息', 'wx:message:list', 3, 1, 1),
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '消息管理') t), '发送消息', 'wx:message:send', 3, 2, 1),
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '消息管理') t), '删除消息', 'wx:message:delete', 3, 3, 1);

-- 审批流程管理（菜单）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`) VALUES
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '小程序管理') t), '审批流程', NULL, 2, '/wx/approval-flow', 'wx/approval-flow/index', 'Flow', 3, 1);

-- 审批流程按钮权限
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`) VALUES
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '审批流程') t), '查看流程', 'wx:flow:list', 3, 1, 1),
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '审批流程') t), '新增流程', 'wx:flow:add', 3, 2, 1),
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '审批流程') t), '编辑流程', 'wx:flow:edit', 3, 3, 1),
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '审批流程') t), '删除流程', 'wx:flow:delete', 3, 4, 1);

-- 版本管理（菜单）
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `path`, `component`, `icon`, `sort`, `status`) VALUES
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '小程序管理') t), '版本管理', NULL, 2, '/wx/version', 'wx/version/index', 'Version', 4, 1);

-- 版本管理按钮权限
INSERT INTO `sys_permission` (`parent_id`, `name`, `code`, `type`, `sort`, `status`) VALUES
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '版本管理') t), '查看版本', 'wx:version:list', 3, 1, 1),
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '版本管理') t), '发布版本', 'wx:version:publish', 3, 2, 1),
((SELECT id FROM (SELECT MAX(id) as id FROM sys_permission WHERE name = '版本管理') t), '下线版本', 'wx:version:offline', 3, 3, 1);

-- ----------------------------
-- 说明文档
-- ----------------------------

/*
数据库连接信息：
- 主机：localhost
- 端口：3306
- 数据库：erp
- 用户名：root
- 密码：123456

表关系说明：
1. wx_user.user_id → sys_user.id（微信用户关联 ERP 用户）
2. wx_message.user_id → sys_user.id（消息接收人）
3. wx_approval_record.approver_id → sys_user.id（审批人）
4. wx_approval_record.applicant_id → sys_user.id（申请人）
5. wx_user_favorite.user_id → sys_user.id（收藏用户）
6. wx_operation_log.user_id → sys_user.id（操作用户）
7. wx_quick_function.user_id → sys_user.id（快捷功能用户）
8. wx_user_recent.user_id → sys_user.id（最近访问用户）

业务关联说明：
1. 采购申请（pur_request）提交后自动触发消息通知
2. 销售订单（sale_order）提交后自动触发消息通知
3. 库存（wms_stock）低于安全库存时自动触发预警消息
4. 审批记录（wx_approval_record）关联各业务表（采购申请、销售订单等）

视图说明：
1. v_wx_pending_approval：待审批统计视图，用于工作台展示
2. v_wx_stock_warning：库存预警视图，用于库存预警列表

存储过程说明：
1. sp_send_wx_message：发送单条消息通知
2. sp_batch_send_wx_message：批量发送消息通知

触发器说明：
1. tr_pur_request_after_insert：采购申请提交后自动发送通知
2. tr_sale_order_after_insert：销售订单提交后自动发送通知
3. tr_wms_stock_after_update：库存更新后检查是否需要预警

使用示例：
-- 发送单条消息
CALL sp_send_wx_message(1, '测试消息', '这是一条测试消息', 3, NULL, NULL, NULL, NULL, 0);

-- 批量发送消息
CALL sp_batch_send_wx_message('1,2,3', '系统通知', '系统将于今晚维护', 3, NULL, NULL, NULL, NULL, 1);

-- 查询待审批数量
SELECT * FROM v_wx_pending_approval WHERE user_id = 1;

-- 查询库存预警
SELECT * FROM v_wx_stock_warning;
*/

