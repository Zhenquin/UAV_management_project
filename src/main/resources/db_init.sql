-- 创建数据库
CREATE DATABASE IF NOT EXISTS uav_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE uav_management;

-- 禁用外键检查
SET FOREIGN_KEY_CHECKS = 0;

-- 删除现有表（如果存在）
DROP TABLE IF EXISTS flight_schedule;
DROP TABLE IF EXISTS mission_airspace;
DROP TABLE IF EXISTS flight_mission;
DROP TABLE IF EXISTS airspace_application;
DROP TABLE IF EXISTS airspace_zone;
DROP TABLE IF EXISTS uav_device;
DROP TABLE IF EXISTS sys_user;

-- 重新启用外键检查
SET FOREIGN_KEY_CHECKS = 1;

-- 1. 用户表 (sys_user)
CREATE TABLE `sys_user` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `username` VARCHAR(50) NOT NULL UNIQUE KEY,
  `password` VARCHAR(255) NOT NULL,
  `email` VARCHAR(100) UNIQUE KEY,
  `role` ENUM('ADMIN', 'PILOT', 'ENTERPRISE') NOT NULL,
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 2. 无人机表 (uav_device)
CREATE TABLE `uav_device` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `uav_sn` VARCHAR(50) NOT NULL UNIQUE KEY,
  `model` VARCHAR(50),
  `owner_id` BIGINT NOT NULL,
  `status` ENUM('IDLE', 'IN_USE') DEFAULT 'IDLE',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT `fk_uav_owner` FOREIGN KEY (`owner_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='无人机表';

-- 3. 空域定义表 (airspace_zone)
CREATE TABLE `airspace_zone` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `name` VARCHAR(100) NOT NULL,
  `geom` GEOMETRY NOT NULL COMMENT '空间多边形边界(POLYGON)',
  `min_alt` DOUBLE DEFAULT 0.0,
  `max_alt` DOUBLE,
  `application_status` ENUM('PENDING', 'APPROVED', 'REJECTED') DEFAULT 'PENDING' COMMENT '空域申请状态',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  SPATIAL INDEX `idx_geom` (`geom`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='空域定义表';

-- 4. 任务模板表 (flight_mission)
CREATE TABLE `flight_mission` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `mission_name` VARCHAR(100) NOT NULL COMMENT '任务名称，如: 南昌航空大学校区巡检',
  `creator_id` BIGINT NOT NULL COMMENT '创建该路线的用户ID',
  `waypoints` JSON NOT NULL COMMENT '详细的航点JSON数组(含高度、动作等)',
  `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT `fk_mission_creator` FOREIGN KEY (`creator_id`) REFERENCES `sys_user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务模板表';

-- 5. 任务-空域关联表 (多对多关系)
CREATE TABLE `mission_airspace` (
  `mission_id` BIGINT NOT NULL COMMENT '关联的任务ID',
  `airspace_id` BIGINT NOT NULL COMMENT '关联的空域ID',
  PRIMARY KEY (`mission_id`, `airspace_id`),
  CONSTRAINT `fk_ma_mission` FOREIGN KEY (`mission_id`) REFERENCES `flight_mission` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_ma_airspace` FOREIGN KEY (`airspace_id`) REFERENCES `airspace_zone` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务-空域关联表';

-- 6. 任务排班表 (flight_schedule)
CREATE TABLE `flight_schedule` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `mission_id` BIGINT NOT NULL COMMENT '关联的具体飞行路线模板',
  `uav_id` BIGINT NOT NULL COMMENT '执行无人机',
  `pilot_id` BIGINT NOT NULL COMMENT '负责驾驶员',
  `start_time` DATETIME NOT NULL COMMENT '计划起飞时间',
  `end_time` DATETIME NOT NULL COMMENT '计划结束时间',
  `status` ENUM('SCHEDULED', 'EXECUTING', 'FINISHED', 'CANCELLED') DEFAULT 'SCHEDULED',
  CONSTRAINT `fk_schedule_mission` FOREIGN KEY (`mission_id`) REFERENCES `flight_mission` (`id`),
  CONSTRAINT `fk_schedule_uav` FOREIGN KEY (`uav_id`) REFERENCES `uav_device` (`id`),
  CONSTRAINT `fk_schedule_pilot` FOREIGN KEY (`pilot_id`) REFERENCES `sys_user` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务排班调度表';

-- 插入初始用户数据
INSERT INTO sys_user (username, password, email, role) VALUES
('admin', '123456', 'admin@example.com', 'ADMIN'),
('enterprise', '123456', 'enterprise@example.com', 'ENTERPRISE'),
('pilot', '123456', 'pilot@example.com', 'PILOT');

-- 插入示例无人机数据
INSERT INTO uav_device (uav_sn, model, owner_id, status) VALUES
('UAV-ALPHA-001', 'DJI-M300-RTK', 1, 'IDLE'),
('UAV-BETA-002', 'FPV-CUSTOM-X', 1, 'IDLE');

-- 注意：密码使用明文，生产环境请使用加密存储