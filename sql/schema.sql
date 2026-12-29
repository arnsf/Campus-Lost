-- ============================================================
-- 校园失物招领与认领平台 (Campus Lost & Found)
-- 数据库初始化脚本：建库 + 建表（schema.sql）
--
-- 执行顺序：先执行本脚本，再执行 data.sql
--   mysql -uroot -p < sql/schema.sql
--   mysql -uroot -p < sql/data.sql
--
-- 设计约定：
--   1) 存储引擎 InnoDB，字符集 utf8mb4（支持中文与表情符号）
--   2) 主键统一为 id（BIGINT 自增）
--   3) 表间用逻辑关联字段（xxx_id），不建物理外键
--   4) 字段 snake_case，Java 属性驼峰，由 MyBatis Plus 自动映射
--   5) 删除采用逻辑删除（deleted 标记），不物理删除
--   6) 管理员与普通用户分表存储（sys_admin / sys_user），
--      管理员 id 从 100001 起（高位段），与普通用户 id 空间不重叠，
--      业务表里的 user_id / audit_user_id 存数字 id 即可，无需额外区分字段。
--
-- 核心 8 张表：sys_user / sys_admin / category / lost_item / item_image / claim / comment
-- ============================================================

-- 1. 建库
CREATE DATABASE IF NOT EXISTS `campus_lost`
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_0900_ai_ci;

USE `campus_lost`;

-- ============================================================
-- 表 1：sys_user 普通用户表
-- ============================================================
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username`    VARCHAR(50)  NOT NULL COMMENT '登录名（唯一）',
  `password`    VARCHAR(100) NOT NULL COMMENT 'BCrypt 哈希，永不存明文',
  `nickname`    VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
  `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1 正常 / 0 禁用',
  `avatar`      VARCHAR(255) DEFAULT NULL COMMENT '头像路径',
  `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='普通用户表';

-- ============================================================
-- 表 2：sys_admin 管理员表
--   id 从 100001 起（高位段），与 sys_user 的 id 空间不重叠
-- ============================================================
DROP TABLE IF EXISTS `sys_admin`;
CREATE TABLE `sys_admin` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '管理员ID（100001 起，避免与用户ID冲突）',
  `username`    VARCHAR(50)  NOT NULL COMMENT '登录名（唯一）',
  `password`    VARCHAR(100) NOT NULL COMMENT 'BCrypt 哈希，永不存明文',
  `nickname`    VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
  `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1 正常 / 0 禁用',
  `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='管理员表' AUTO_INCREMENT = 100001;

-- ============================================================
-- 表 3：category 物品分类表
-- ============================================================
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
  `id`     BIGINT      NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name`   VARCHAR(50) NOT NULL COMMENT '分类名（证件/钥匙/电子设备/书籍/衣物/其他等）',
  `sort`   INT         NOT NULL DEFAULT 0 COMMENT '展示排序',
  `status` TINYINT     NOT NULL DEFAULT 1 COMMENT '状态：1 启用 / 0 停用',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='物品分类表';

-- ============================================================
-- 表 4：lost_item 失物/招领信息表（核心业务表）
-- ============================================================
DROP TABLE IF EXISTS `lost_item`;
CREATE TABLE `lost_item` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '信息ID',
  `user_id`     BIGINT       NOT NULL COMMENT '发布人，关联 sys_user.id 或 sys_admin.id',
  `type`        TINYINT      NOT NULL COMMENT '类型：1 失物（寻物启事）/ 2 招领（失物招领）',
  `title`       VARCHAR(100) NOT NULL COMMENT '标题（按标题搜索的主字段）',
  `description` TEXT         COMMENT '详细描述',
  `category_id` BIGINT       NOT NULL COMMENT '分类，关联 category.id',
  `location`    VARCHAR(100) NOT NULL COMMENT '丢失 / 拾获地点',
  `event_time`  DATETIME     DEFAULT NULL COMMENT '丢失 / 拾获时间',
  `status`      TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0 待认领 / 1 已认领 / 2 已关闭 / 3 已归还',
  `contact`     VARCHAR(100) DEFAULT NULL COMMENT '联系方式',
  `created_at`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `updated_at`  DATETIME     DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted`     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除：0 未删 / 1 已删',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_status` (`status`),
  KEY `idx_type_status_deleted` (`type`, `status`, `deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='失物/招领信息表';
-- 说明：原 idx_title / idx_location 对 like '%关键词%' 无效（前导通配符用不上 B-tree），已移除。

-- ============================================================
-- 表 5：item_image 图片表
-- ============================================================
DROP TABLE IF EXISTS `item_image`;
CREATE TABLE `item_image` (
  `id`         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '图片ID',
  `item_id`    BIGINT       NOT NULL COMMENT '所属物品，关联 lost_item.id',
  `url`        VARCHAR(255) NOT NULL COMMENT '图片访问路径（相对路径，本地存储目录）',
  `sort`       INT          NOT NULL DEFAULT 0 COMMENT '展示顺序',
  `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  PRIMARY KEY (`id`),
  KEY `idx_item_id` (`item_id`),
  KEY `idx_item_id_sort_id` (`item_id`, `sort`, `id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='图片表';

-- ============================================================
-- 表 6：claim 认领申请表
-- ============================================================
DROP TABLE IF EXISTS `claim`;
CREATE TABLE `claim` (
  `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '申请ID',
  `item_id`       BIGINT       NOT NULL COMMENT '目标物品，关联 lost_item.id',
  `claim_user_id` BIGINT       NOT NULL COMMENT '申请人，关联 sys_user.id',
  `reason`        TEXT         NOT NULL COMMENT '认领理由（颜色、贴纸、内容特征等凭证描述）',
  `status`        TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0 待审核 / 1 通过 / 2 拒绝',
  `audit_user_id` BIGINT       DEFAULT NULL COMMENT '审核人（发布者或管理员）',
  `audit_time`    DATETIME     DEFAULT NULL COMMENT '审核时间',
  `reject_reason` VARCHAR(255) DEFAULT NULL COMMENT '拒绝原因（便于补充凭证后再次申请）',
  `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_item_claim_user` (`item_id`, `claim_user_id`) COMMENT '防重复认领的数据库层唯一约束',
  KEY `idx_claim_user_id` (`claim_user_id`),
  KEY `idx_audit_user_id` (`audit_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='认领申请表';

-- ============================================================
-- 表 7：comment 留言表
-- ============================================================
DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment` (
  `id`         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '留言ID',
  `item_id`    BIGINT       NOT NULL COMMENT '所属物品，关联 lost_item.id',
  `user_id`    BIGINT       NOT NULL COMMENT '留言人，关联 sys_user.id',
  `content`    VARCHAR(500) NOT NULL COMMENT '留言内容',
  `parent_id`  BIGINT       DEFAULT NULL COMMENT '父留言ID，支撑发布者回复（加分项 J3）',
  `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '留言时间',
  PRIMARY KEY (`id`),
  KEY `idx_item_id` (`item_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='留言表';

-- ============================================================
-- 表 8：item_return 归还记录表
--   记录物品确认归还/找回的完整信息，便于管理员追溯与纠纷调解。
--   冗余 item_title / publisher_user_id，即使物品被逻辑删除也能还原当时信息。
--   一件物品最多一条归还记录（uk_item_id）。
-- ============================================================
DROP TABLE IF EXISTS `item_return`;
CREATE TABLE `item_return` (
  `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '归还记录ID',
  `item_id`           BIGINT       NOT NULL COMMENT '物品ID，关联 lost_item.id（唯一）',
  `item_title`        VARCHAR(100) NOT NULL COMMENT '物品标题（冗余，便于物品删除后追溯）',
  `publisher_user_id` BIGINT       NOT NULL COMMENT '发布人用户ID（冗余）',
  `claim_id`          BIGINT       DEFAULT NULL COMMENT '关联认领申请ID（无认领直接找回时为空）',
  `returner_user_id`  BIGINT       DEFAULT NULL COMMENT '归还人用户ID（认领人；自行找回时为空）',
  `confirmer_user_id` BIGINT       NOT NULL COMMENT '确认人用户ID（发布者或管理员）',
  `return_time`       DATETIME     DEFAULT NULL COMMENT '实际归还/找回时间（发布者填写）',
  `confirm_time`      DATETIME     NOT NULL COMMENT '确认入库时间',
  `method`            VARCHAR(50)  DEFAULT NULL COMMENT '归还方式：线下交付/邮寄/其他',
  `remark`            VARCHAR(500) DEFAULT NULL COMMENT '备注/凭证描述',
  `created_at`        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '记录创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_item_id` (`item_id`),
  KEY `idx_returner_user_id` (`returner_user_id`),
  KEY `idx_publisher_user_id` (`publisher_user_id`),
  KEY `idx_confirm_time` (`confirm_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='归还记录表';
