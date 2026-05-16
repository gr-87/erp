-- =============================================
-- 修复用户头像数据
-- =============================================

USE `erp`;

-- 为所有没有头像的用户设置默认头像
UPDATE `sys_user` 
SET `avatar` = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'
WHERE `avatar` IS NULL OR `avatar` = '';

-- 提示
SELECT '用户头像数据已修复' AS message;
SELECT id, username, nickname, avatar FROM `sys_user`;
