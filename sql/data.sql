-- ============================================================
-- 校园失物招领与认领平台 (Campus Lost & Found)
-- 初始数据脚本（data.sql）
--
-- 执行顺序：先执行 schema.sql 建库建表，再执行本脚本插入初始数据
-- 初始数据包含：
--   1) 全部物品分类字典
--   2) 管理员账号（密码为 BCrypt 哈希，不存明文）
--   3) 若干测试用户，保证拉取代码后可立即登录演示
--
-- 内置账号（明文密码仅用于演示，见下方注释）：
--   账号：admin / 密码：admin123 / 角色：admin
--   账号：zhangsan / 密码：123456 / 角色：user
--   账号：lisi / 密码：123456 / 角色：user
-- ============================================================

USE `campus_lost`;

-- 1. 物品分类字典
INSERT INTO `category` (`id`, `name`, `sort`, `status`) VALUES
(1, '证件', 1, 1),
(2, '钥匙', 2, 1),
(3, '电子设备', 3, 1),
(4, '书籍', 4, 1),
(5, '衣物', 5, 1),
(6, '其他', 6, 1);

-- 2. 初始用户（管理员 + 测试用户）
INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`, `role`, `status`) VALUES
(1, 'admin', '$2b$10$QSlsB41JmaDYLdy3yp5nu.6Sh17gvp5sxD.Ib1bqfL5UsK9YynJ1.', '系统管理员', 'admin', 1),
(2, 'zhangsan', '$2b$10$VzbQ.QBXYOGJV3LBkBCU/.MZ7bGkITz6JHzk8hmZXLMk2uUZTDcKC', '张三', 'user', 1),
(3, 'lisi', '$2b$10$c3N0rCLvz7aaf8/pMDbaiO2Tx6dkalUizNbBxV81GgO19okbfBedG', '李四', 'user', 1);
