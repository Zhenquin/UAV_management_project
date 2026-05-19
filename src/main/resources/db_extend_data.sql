-- ==========================================
-- 无人机管理系统 - 数据扩充脚本
-- 包含：历史排班记录、每日统计、安全事件
-- ==========================================

USE uav_management;

-- 禁用外键检查，方便插入数据
SET FOREIGN_KEY_CHECKS = 0;

-- ==========================================
-- 第一部分：生成过去 30 天的 100 条历史排班记录
-- ==========================================
DELIMITER $$

DROP PROCEDURE IF EXISTS generate_schedule_data$$

CREATE PROCEDURE generate_schedule_data()
BEGIN
    DECLARE i INT DEFAULT 1;
    DECLARE mission_id_var INT;
    DECLARE uav_id_var INT;
    DECLARE pilot_id_var INT;
    DECLARE start_time_var DATETIME;
    DECLARE end_time_var DATETIME;
    DECLARE status_var VARCHAR(20);
    DECLARE flight_duration INT;
    
    WHILE i <= 100 DO
        -- 随机选择任务 (1-2)
        SET mission_id_var = FLOOR(1 + RAND() * 2);
        
        -- 随机选择无人机 (1-33)
        SET uav_id_var = FLOOR(1 + RAND() * 33);
        
        -- 随机选择飞行员 (4-21，PILOT角色)
        SET pilot_id_var = FLOOR(4 + RAND() * 18);
        
        -- 随机选择过去 30 天内的日期
        SET start_time_var = DATE_SUB(NOW(), INTERVAL FLOOR(RAND() * 30) DAY);
        
        -- 随机选择时间 (8:00-18:00)
        SET start_time_var = DATE_ADD(start_time_var, INTERVAL FLOOR(8 + RAND() * 10) HOUR);
        SET start_time_var = DATE_ADD(start_time_var, INTERVAL FLOOR(RAND() * 60) MINUTE);
        
        -- 随机飞行时长 (30-180分钟)
        SET flight_duration = FLOOR(30 + RAND() * 150);
        SET end_time_var = DATE_ADD(start_time_var, INTERVAL flight_duration MINUTE);
        
        -- 随机状态 (80% FINISHED, 20% CANCELLED)
        IF RAND() < 0.8 THEN
            SET status_var = 'FINISHED';
        ELSE
            SET status_var = 'CANCELLED';
        END IF;
        
        -- 插入排班记录
        INSERT INTO flight_schedule (mission_id, uav_id, pilot_id, start_time, end_time, status)
        VALUES (mission_id_var, uav_id_var, pilot_id_var, start_time_var, end_time_var, status_var);
        
        SET i = i + 1;
    END WHILE;
END$$

DELIMITER ;

-- 执行生成排班数据的存储过程
CALL generate_schedule_data();

-- ==========================================
-- 第二部分：按日聚合生成过去 30 天的统计数据
-- ==========================================
DELIMITER $$

DROP PROCEDURE IF EXISTS generate_statistics_data$$

CREATE PROCEDURE generate_statistics_data()
BEGIN
    DECLARE day_offset INT DEFAULT 0;
    DECLARE stat_date_var DATE;
    DECLARE total_flights_var INT;
    DECLARE total_flight_time_var INT;
    DECLARE completed_missions_var INT;
    DECLARE cancelled_missions_var INT;
    DECLARE avg_battery_var DECIMAL(5,2);
    DECLARE total_uavs_var INT;
    DECLARE total_pilots_var INT;
    
    WHILE day_offset < 30 DO
        SET stat_date_var = DATE_SUB(CURRENT_DATE, INTERVAL day_offset DAY);
        
        -- 随机生成统计数据
        SET total_flights_var = FLOOR(5 + RAND() * 20);
        SET total_flight_time_var = FLOOR(100 + RAND() * 800);
        SET completed_missions_var = FLOOR(total_flights_var * (0.7 + RAND() * 0.25));
        SET cancelled_missions_var = total_flights_var - completed_missions_var;
        SET avg_battery_var = 40.0 + RAND() * 20.0;
        SET total_uavs_var = FLOOR(2 + RAND() * 8);
        SET total_pilots_var = FLOOR(1 + RAND() * 5);
        
        -- 插入统计数据
        INSERT INTO flight_statistics (
            stat_date, stat_type, total_flights, total_flight_time, 
            completed_missions, cancelled_missions, avg_battery_usage, 
            total_uavs_used, total_pilots_active
        ) VALUES (
            stat_date_var, 'DAILY', total_flights_var, total_flight_time_var,
            completed_missions_var, cancelled_missions_var, avg_battery_var,
            total_uavs_var, total_pilots_var
        ) ON DUPLICATE KEY UPDATE
            total_flights = total_flights_var,
            total_flight_time = total_flight_time_var,
            completed_missions = completed_missions_var,
            cancelled_missions = cancelled_missions_var,
            avg_battery_usage = avg_battery_var,
            total_uavs_used = total_uavs_var,
            total_pilots_active = total_pilots_var;
        
        SET day_offset = day_offset + 1;
    END WHILE;
END$$

DELIMITER ;

-- 执行生成统计数据的存储过程
CALL generate_statistics_data();

-- ==========================================
-- 第三部分：生成 20 条安全事件告警
-- ==========================================
DELIMITER $$

DROP PROCEDURE IF EXISTS generate_security_events$$

CREATE PROCEDURE generate_security_events()
BEGIN
    DECLARE i INT DEFAULT 1;
    DECLARE schedule_id_var INT;
    DECLARE uav_sn_var VARCHAR(50);
    DECLARE event_time_var DATETIME;
    DECLARE event_type_var VARCHAR(30);
    DECLARE event_level_var VARCHAR(20);
    DECLARE description_var TEXT;
    DECLARE latitude_var DOUBLE;
    DECLARE longitude_var DOUBLE;
    DECLARE handled_var BOOLEAN;
    DECLARE handle_note_var TEXT;
    DECLARE uav_count INT;
    DECLARE schedule_count INT;
    
    -- 获取可用的无人机数量
    SELECT COUNT(*) INTO uav_count FROM uav_device;
    
    -- 获取可用的排班记录数量（仅FINISHED状态）
    SELECT COUNT(*) INTO schedule_count FROM flight_schedule WHERE status = 'FINISHED';
    
    WHILE i <= 20 DO
        -- 随机选择一个排班记录
        IF schedule_count > 0 THEN
            SELECT id INTO schedule_id_var FROM flight_schedule 
            WHERE status = 'FINISHED' 
            ORDER BY RAND() LIMIT 1;
            
            -- 获取该排班的无人机序列号
            SELECT ud.uav_sn, fs.start_time 
            INTO uav_sn_var, event_time_var
            FROM flight_schedule fs
            JOIN uav_device ud ON fs.uav_id = ud.id
            WHERE fs.id = schedule_id_var;
            
            -- 事件时间在排班时间基础上随机偏移
            SET event_time_var = DATE_ADD(event_time_var, INTERVAL FLOOR(RAND() * 120) MINUTE);
        ELSE
            -- 如果没有排班记录，直接随机选择无人机
            SELECT uav_sn INTO uav_sn_var FROM uav_device ORDER BY RAND() LIMIT 1;
            SET schedule_id_var = NULL;
            SET event_time_var = DATE_SUB(NOW(), INTERVAL FLOOR(RAND() * 30) DAY);
        END IF;
        
        -- 随机事件类型
        CASE FLOOR(RAND() * 6)
            WHEN 0 THEN SET event_type_var = 'LOW_BATTERY';
            WHEN 1 THEN SET event_type_var = 'FLIGHT_ZONE_VIOLATION';
            WHEN 2 THEN SET event_type_var = 'SPEED_EXCEEDED';
            WHEN 3 THEN SET event_type_var = 'ALTITUDE_EXCEEDED';
            WHEN 4 THEN SET event_type_var = 'CONNECTION_LOST';
            ELSE SET event_type_var = 'OTHER';
        END CASE;
        
        -- 随机事件级别
        CASE FLOOR(RAND() * 3)
            WHEN 0 THEN SET event_level_var = 'WARNING';
            WHEN 1 THEN SET event_level_var = 'ALERT';
            ELSE SET event_level_var = 'CRITICAL';
        END CASE;
        
        -- 随机位置：南昌西站附近 (115.76-115.78, 28.62-28.64) 或 前湖公园附近 (115.79-115.81, 28.66-28.68)
        IF RAND() < 0.5 THEN
            -- 南昌西站附近
            SET latitude_var = 28.62 + RAND() * 0.02;
            SET longitude_var = 115.76 + RAND() * 0.02;
        ELSE
            -- 前湖公园附近
            SET latitude_var = 28.66 + RAND() * 0.02;
            SET longitude_var = 115.79 + RAND() * 0.02;
        END IF;
        
        -- 事件描述
        CASE event_type_var
            WHEN 'LOW_BATTERY' THEN SET description_var = '电池电量低于20%，需要立即返航';
            WHEN 'FLIGHT_ZONE_VIOLATION' THEN SET description_var = '无人机闯入禁飞区或限制空域';
            WHEN 'SPEED_EXCEEDED' THEN SET description_var = '飞行速度超过安全阈值';
            WHEN 'ALTITUDE_EXCEEDED' THEN SET description_var = '飞行高度超过限制高度';
            WHEN 'CONNECTION_LOST' THEN SET description_var = '与无人机失去连接';
            ELSE SET description_var = '其他异常情况';
        END CASE;
        
        -- 随机是否已处理
        SET handled_var = RAND() < 0.6;
        
        -- 处理备注
        IF handled_var THEN
            SET handle_note_var = CASE FLOOR(RAND() * 3)
                WHEN 0 THEN '已手动接管并安全降落'
                WHEN 1 THEN '无人机已自动返航'
                ELSE '问题已排查解决'
            END;
        ELSE
            SET handle_note_var = NULL;
        END IF;
        
        -- 插入安全事件
        INSERT INTO security_event (
            schedule_id, uav_sn, event_time, event_type, event_level,
            description, latitude, longitude, handled, handle_note
        ) VALUES (
            schedule_id_var, uav_sn_var, event_time_var, event_type_var, event_level_var,
            description_var, latitude_var, longitude_var, handled_var, handle_note_var
        );
        
        SET i = i + 1;
    END WHILE;
END$$

DELIMITER ;

-- 执行生成安全事件的存储过程
CALL generate_security_events();

-- ==========================================
-- 清理临时存储过程
-- ==========================================
DROP PROCEDURE IF EXISTS generate_schedule_data;
DROP PROCEDURE IF EXISTS generate_statistics_data;
DROP PROCEDURE IF EXISTS generate_security_events;

-- 重新启用外键检查
SET FOREIGN_KEY_CHECKS = 1;

-- ==========================================
-- 数据扩充完成！
-- ==========================================
