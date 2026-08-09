-- ============================================================
-- 高校实验室设备共享与预约系统 数据库脚本
-- 数据库：MySQL 8.x    库名：lab_device    字符集：utf8mb4
-- 说明：用户表初始账号（管理员/教师/学生）由后端程序启动时
--       自动初始化（BCrypt 加密），不在 SQL 中写死密码哈希。
-- ============================================================

CREATE DATABASE IF NOT EXISTS lab_device DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE lab_device;

-- ------------------------------------------------------------
-- 1. 用户表 user
-- role: 0-学生 1-教师 2-管理员
-- status: 0-禁用 1-正常
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username`    VARCHAR(50)  NOT NULL COMMENT '登录用户名',
  `password`    VARCHAR(100) NOT NULL COMMENT '密码(BCrypt加密)',
  `name`        VARCHAR(50)  NOT NULL COMMENT '真实姓名',
  `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
  `role`        TINYINT      NOT NULL DEFAULT 0 COMMENT '角色：0学生 1教师 2管理员',
  `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：0禁用 1正常',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ------------------------------------------------------------
-- 2. 实验室表 laboratory
-- teacher_id 关联 user.id（负责教师）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `laboratory`;
CREATE TABLE `laboratory` (
  `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `laboratory_name` VARCHAR(100) NOT NULL COMMENT '实验室名称',
  `location`       VARCHAR(200) DEFAULT NULL COMMENT '实验室位置',
  `teacher_id`     BIGINT       DEFAULT NULL COMMENT '负责教师ID(关联user.id)',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实验室表';

-- ------------------------------------------------------------
-- 3. 设备分类表 equipment_category
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `equipment_category`;
CREATE TABLE `equipment_category` (
  `id`            BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `category_name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备分类表';

-- ------------------------------------------------------------
-- 4. 设备表 equipment
-- status: 0-空闲 1-使用中 2-维修中 3-报废
-- reserve_start_time / reserve_end_time：教师设置的可预约时间段(每日)
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `equipment`;
CREATE TABLE `equipment` (
  `id`                 BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name`               VARCHAR(100) NOT NULL COMMENT '设备名称',
  `category_id`        BIGINT       DEFAULT NULL COMMENT '设备分类ID',
  `laboratory_id`      BIGINT       DEFAULT NULL COMMENT '所属实验室ID',
  `number`             INT          NOT NULL DEFAULT 1 COMMENT '设备数量',
  `status`             TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0空闲 1使用中 2维修中 3报废',
  `description`        VARCHAR(500) DEFAULT NULL COMMENT '设备描述',
  `reserve_start_time` TIME         DEFAULT NULL COMMENT '每日可预约开始时间',
  `reserve_end_time`   TIME         DEFAULT NULL COMMENT '每日可预约结束时间',
  `create_time`        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category_id`),
  KEY `idx_laboratory` (`laboratory_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备表';

-- ------------------------------------------------------------
-- 5. 预约表 appointment
-- status: 0-待审核 1-审核通过 2-审核拒绝 3-已取消
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `appointment`;
CREATE TABLE `appointment` (
  `id`           BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id`      BIGINT   NOT NULL COMMENT '预约用户ID',
  `equipment_id` BIGINT   NOT NULL COMMENT '预约设备ID',
  `start_time`   DATETIME NOT NULL COMMENT '预约开始时间',
  `end_time`     DATETIME NOT NULL COMMENT '预约结束时间',
  `status`       TINYINT  NOT NULL DEFAULT 0 COMMENT '状态：0待审核 1审核通过 2审核拒绝 3已取消',
  `remark`       VARCHAR(500) DEFAULT NULL COMMENT '申请备注/审核意见',
  `create_time`  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  PRIMARY KEY (`id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_equipment` (`equipment_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- ------------------------------------------------------------
-- 6. 公告表 notice
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice` (
  `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title`       VARCHAR(200) NOT NULL COMMENT '公告标题',
  `content`     TEXT         DEFAULT NULL COMMENT '公告内容',
  `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- ------------------------------------------------------------
-- 7. 维修记录表 repair_record
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `repair_record`;
CREATE TABLE `repair_record` (
  `id`           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `equipment_id` BIGINT       NOT NULL COMMENT '设备ID',
  `content`      VARCHAR(500) DEFAULT NULL COMMENT '维修内容描述',
  `repair_time`  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '维修时间',
  PRIMARY KEY (`id`),
  KEY `idx_equipment` (`equipment_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='维修记录表';

-- ============================================================
-- 初始演示数据
-- 用户账号由后端 DataInitializer 启动时自动写入：
--   admin / 123456  (管理员)
--   teacher1 / 123456 (教师)
--   student1 / 123456 (学生)
-- 以下数据中 teacher_id=2 对应 teacher1
-- ============================================================

-- 设备分类
INSERT INTO `equipment_category` (`id`, `category_name`) VALUES
(1, '光学仪器'),
(2, '电子测量'),
(3, '计算机设备'),
(4, '机械工具');

-- 实验室
INSERT INTO `laboratory` (`id`, `laboratory_name`, `location`, `teacher_id`) VALUES
(1, '物理光学实验室', '理工楼 A301', 2),
(2, '电子电路实验室', '理工楼 B202', 2);

-- 设备
INSERT INTO `equipment` (`id`, `name`, `category_id`, `laboratory_id`, `number`, `status`, `description`, `reserve_start_time`, `reserve_end_time`) VALUES
(1, '双目生物显微镜', 1, 1, 5, 0, '放大倍数40-1000倍，用于生物样本观察', '08:00:00', '20:00:00'),
(2, '数字示波器',     2, 2, 3, 0, '100MHz带宽，双通道数字示波器',       '08:30:00', '21:00:00'),
(3, '函数信号发生器', 2, 2, 4, 0, '可输出正弦波/方波/三角波信号',       '08:30:00', '21:00:00'),
(4, '高性能工作站',   3, 1, 10, 0, '用于数据处理与仿真实验',           '09:00:00', '18:00:00'),
(5, '激光干涉仪',     1, 1, 1, 2, '高精度光学测量仪器，定期维护中',     '08:00:00', '20:00:00'),
(6, '台式钻床',       4, 2, 2, 0, '小型工件打孔加工',                 '09:00:00', '17:30:00');

-- 公告
INSERT INTO `notice` (`id`, `title`, `content`, `create_time`) VALUES
(1, '欢迎使用实验室设备共享预约系统', '本系统面向全校师生开放，学生可在线预约实验室设备，教师审核后使用。请大家爱护设备，按时归还。', NOW()),
(2, '关于暑期实验室开放时间调整的通知', '暑假期间实验室开放时间调整为每日 9:00-17:30，请合理安排预约时间。', NOW());

-- 维修记录
INSERT INTO `repair_record` (`id`, `equipment_id`, `content`, `repair_time`) VALUES
(1, 5, '激光器功率衰减，返厂检修中', NOW());
