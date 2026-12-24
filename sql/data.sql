-- ============================================================
-- 校园失物招领与认领平台 (Campus Lost & Found)
-- 初始数据脚本（data.sql）
--
-- 执行顺序：先执行 schema.sql 建库建表，再执行本脚本插入初始数据
--   mysql -uroot -p < sql/schema.sql
--   mysql -uroot -p < sql/data.sql
--
-- 初始数据包含：
--   1) 全部物品分类字典
--   2) 管理员账号（写入 sys_admin，id 固定 100001，密码为 BCrypt 哈希）
--   3) 若干测试用户（写入 sys_user，密码为 BCrypt 哈希）
--
-- 内置账号（明文密码仅用于本地演示，请上线前修改；已用 BCrypt 实测与下方哈希一一对应）：
--   账号：admin    / 密码：admin123 / 角色：admin（sys_admin，id=100001）
--   账号：zhangsan / 密码：123456   / 角色：user  （sys_user，id=2）
--   账号：lisi     / 密码：123456   / 角色：user  （sys_user，id=3）
--
-- 说明：管理员与普通用户分表存储，后端登录接口会依次在 sys_user、sys_admin 中
--       查找同一用户名，因此前端无需区分登录入口。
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

-- 2. 管理员账号（sys_admin，id 从 100001 起，与普通用户 id 空间不重叠）
INSERT INTO `sys_admin` (`id`, `username`, `password`, `nickname`, `status`, `created_at`) VALUES
(100001, 'admin', '$2b$10$QSlsB41JmaDYLdy3yp5nu.6Sh17gvp5sxD.Ib1bqfL5UsK9YynJ1.', '系统管理员', 1, NOW());

-- 3. 测试用户（sys_user）
INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`, `status`, `created_at`) VALUES
(2, 'zhangsan', '$2b$10$VzbQ.QBXYOGJV3LBkBCU/.MZ7bGkITz6JHzk8hmZXLMk2uUZTDcKC', '张三', 1, NOW()),
(3, 'lisi', '$2b$10$c3N0rCLvz7aaf8/pMDbaiO2Tx6dkalUizNbBxV81GgO19okbfBedG', '李四', 1, NOW());
