-- 校园实验室预约管理系统 完整初始化脚本（供 Navicat / MySQL 命令行手动执行）
-- 应用启动时也会执行 src/main/resources/schema.sql 建表，并由 DataInitializer 写入管理员账号与演示实验室

CREATE DATABASE IF NOT EXISTS lab_reserve_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE lab_reserve_system;

-- 表7 user 用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户编号',
  `username` VARCHAR(32) NOT NULL COMMENT '登录账号',
  `password` CHAR(60) NOT NULL COMMENT 'BCrypt 加密后的密文',
  `real_name` VARCHAR(32) DEFAULT NULL COMMENT '真实姓名',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  `role` TINYINT NOT NULL DEFAULT 0 COMMENT '0 学生，1 管理员',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '0 禁用，1 启用',
  `create_time` DATETIME NOT NULL COMMENT '注册时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 表8 lab 实验室表
CREATE TABLE IF NOT EXISTS `lab` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '实验室编号',
  `lab_name` VARCHAR(64) NOT NULL COMMENT '实验室名称',
  `location` VARCHAR(64) NOT NULL COMMENT '所在楼栋与房间号',
  `capacity` INT NOT NULL COMMENT '最大容纳人数',
  `device_info` VARCHAR(255) DEFAULT NULL COMMENT '主要设备说明',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '0 停用，1 启用',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '0 正常，1 已删除',
  `create_time` DATETIME NOT NULL COMMENT '录入时间',
  PRIMARY KEY (`id`),
  KEY `idx_lab_name` (`lab_name`),
  KEY `idx_lab_deleted_status` (`deleted`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实验室表';

-- 表9 reserve 预约表
CREATE TABLE IF NOT EXISTS `reserve` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '预约编号',
  `user_id` BIGINT NOT NULL COMMENT '提交预约的学生',
  `lab_id` BIGINT NOT NULL COMMENT '被预约的实验室',
  `start_time` DATETIME NOT NULL COMMENT '预约开始时间',
  `end_time` DATETIME NOT NULL COMMENT '预约结束时间',
  `reason` VARCHAR(255) DEFAULT NULL COMMENT '使用用途与人数说明',
  `audit_status` TINYINT NOT NULL DEFAULT 0 COMMENT '0 待审核，1 已通过，2 已驳回，3 已取消，4 已完成',
  `remark` VARCHAR(255) DEFAULT NULL COMMENT '管理员驳回原因',
  `create_time` DATETIME NOT NULL COMMENT '提交时间',
  PRIMARY KEY (`id`),
  KEY `idx_lab_time` (`lab_id`, `start_time`, `end_time`),
  KEY `idx_user_lab` (`user_id`, `lab_id`),
  KEY `idx_status_end_time` (`audit_status`, `end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- 表10 operate_log 操作日志表
CREATE TABLE IF NOT EXISTS `operate_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志编号',
  `user_id` BIGINT NOT NULL COMMENT '操作人',
  `operate_type` VARCHAR(32) NOT NULL COMMENT '操作类型',
  `content` VARCHAR(255) DEFAULT NULL COMMENT '操作内容摘要',
  `create_time` DATETIME NOT NULL COMMENT '操作时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_type` (`user_id`, `operate_type`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- 初始化管理员账号（admin / 123456，BCrypt 密文；如需修改密码请同步改 application.yml 的 app.admin-password）
INSERT INTO `user` (`username`, `password`, `real_name`, `phone`, `role`, `status`, `create_time`)
SELECT 'admin', '$2a$10$woBgIpt3rabUcHCMRUB7UeIZuhUNsdNcco44GGLzkC3EEV7sqP44i', '系统管理员', NULL, 1, 1, NOW()
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `user` WHERE `username` = 'admin');
