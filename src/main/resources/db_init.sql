-- 创建数据库
CREATE DATABASE IF NOT EXISTS uav_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE uav_management;

-- 禁用外键检查
SET FOREIGN_KEY_CHECKS = 0;

-- 删除现有表（如果存在）
DROP TABLE IF EXISTS security_event;
DROP TABLE IF EXISTS flight_statistics;
DROP TABLE IF EXISTS flight_trajectory;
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

-- 7. 飞行轨迹历史表 (flight_trajectory)
CREATE TABLE `flight_trajectory` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `schedule_id` BIGINT COMMENT '关联的任务排班ID',
  `uav_sn` VARCHAR(50) NOT NULL COMMENT '无人机序列号',
  `record_time` DATETIME NOT NULL COMMENT '记录时间',
  `latitude` DOUBLE NOT NULL COMMENT '纬度',
  `longitude` DOUBLE NOT NULL COMMENT '经度',
  `altitude` DOUBLE COMMENT '高度(米)',
  `speed` DOUBLE COMMENT '速度(m/s)',
  `heading` DOUBLE COMMENT '航向角',
  `battery` INT COMMENT '电池电量(%)',
  `flight_status` VARCHAR(20) DEFAULT 'NORMAL' COMMENT '飞行状态(NORMAL/WARNING/ALARM)',
  INDEX `idx_schedule` (`schedule_id`),
  INDEX `idx_uav_sn` (`uav_sn`),
  INDEX `idx_record_time` (`record_time`),
  CONSTRAINT `fk_trajectory_schedule` FOREIGN KEY (`schedule_id`) REFERENCES `flight_schedule` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='飞行轨迹历史表';

-- 8. 飞行统计汇总表 (flight_statistics)
CREATE TABLE `flight_statistics` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `stat_date` DATE NOT NULL COMMENT '统计日期',
  `stat_type` ENUM('DAILY', 'WEEKLY', 'MONTHLY') NOT NULL COMMENT '统计类型',
  `total_flights` INT DEFAULT 0 COMMENT '总飞行次数',
  `total_flight_time` INT DEFAULT 0 COMMENT '总飞行时长(分钟)',
  `completed_missions` INT DEFAULT 0 COMMENT '完成任务数',
  `cancelled_missions` INT DEFAULT 0 COMMENT '取消任务数',
  `avg_battery_usage` DECIMAL(5,2) COMMENT '平均电池消耗(%)',
  `total_uavs_used` INT DEFAULT 0 COMMENT '使用的无人机数量',
  `total_pilots_active` INT DEFAULT 0 COMMENT '活跃飞行员数',
  UNIQUE KEY `uk_stat_date_type` (`stat_date`, `stat_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='飞行统计汇总表';

-- 9. 安全事件记录表 (security_event)
CREATE TABLE `security_event` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `schedule_id` BIGINT COMMENT '关联的任务排班ID',
  `uav_sn` VARCHAR(50) NOT NULL COMMENT '无人机序列号',
  `event_time` DATETIME NOT NULL COMMENT '事件时间',
  `event_type` ENUM('LOW_BATTERY', 'FLIGHT_ZONE_VIOLATION', 'SPEED_EXCEEDED', 'ALTITUDE_EXCEEDED', 'CONNECTION_LOST', 'OTHER') NOT NULL COMMENT '事件类型',
  `event_level` ENUM('WARNING', 'ALERT', 'CRITICAL') NOT NULL COMMENT '事件级别',
  `description` TEXT COMMENT '事件描述',
  `latitude` DOUBLE COMMENT '发生位置-纬度',
  `longitude` DOUBLE COMMENT '发生位置-经度',
  `handled` BOOLEAN DEFAULT FALSE COMMENT '是否已处理',
  `handle_note` TEXT COMMENT '处理备注',
  INDEX `idx_schedule` (`schedule_id`),
  INDEX `idx_uav_sn` (`uav_sn`),
  INDEX `idx_event_time` (`event_time`),
  INDEX `idx_event_type` (`event_type`),
  CONSTRAINT `fk_event_schedule` FOREIGN KEY (`schedule_id`) REFERENCES `flight_schedule` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='安全事件记录表';

-- 注意：密码使用明文，生产环境请使用加密存储