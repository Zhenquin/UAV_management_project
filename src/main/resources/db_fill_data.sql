USE uav_management;

-- 禁用外键检查，方便重复执行覆盖数据
SET FOREIGN_KEY_CHECKS = 0;

-- 清空表数据 (按外键依赖倒序)
TRUNCATE TABLE security_event;
TRUNCATE TABLE flight_statistics;
TRUNCATE TABLE flight_trajectory;
TRUNCATE TABLE flight_schedule;
TRUNCATE TABLE mission_airspace;
TRUNCATE TABLE flight_mission;
TRUNCATE TABLE airspace_zone;
TRUNCATE TABLE uav_device;
TRUNCATE TABLE sys_user;

SET FOREIGN_KEY_CHECKS = 1;

-- 1. 填充用户数据 (sys_user)
-- 包含系统管理员、两家无人机运营企业和两名专业飞手
INSERT INTO sys_user (id, username, password, email, role, create_time) VALUES
(1, 'admin', '123456', 'admin@example.com', 'ADMIN', NOW()),
(2, 'enterprise_a', '123456', 'ent_a@example.com', 'ENTERPRISE', NOW()),
(3, 'enterprise_b', '123456', 'ent_b@example.com', 'ENTERPRISE', NOW()),
(4, 'pilot_wang', '123456', 'wang@example.com', 'PILOT', NOW()),
(5, 'pilot_li', '123456', 'li@example.com', 'PILOT', NOW()),
(6, 'pilot_zhang', '123456', 'zhang@example.com', 'PILOT', NOW()),
(7, 'pilot_chen', '123456', 'chen@example.com', 'PILOT', NOW()),
(8, 'pilot_yang', '123456', 'yang@example.com', 'PILOT', NOW()),
(9, 'pilot_huang', '123456', 'huang@example.com', 'PILOT', NOW()),
(10, 'pilot_zhao', '123456', 'zhao@example.com', 'PILOT', NOW()),
(11, 'pilot_wu', '123456', 'wu@example.com', 'PILOT', NOW()),
(12, 'pilot_zhou', '123456', 'zhou@example.com', 'PILOT', NOW()),
(13, 'pilot_xu', '123456', 'xu@example.com', 'PILOT', NOW()),
(14, 'pilot_sun', '123456', 'sun@example.com', 'PILOT', NOW()),
(15, 'pilot_ma', '123456', 'ma@example.com', 'PILOT', NOW()),
(16, 'pilot_zhu', '123456', 'zhu@example.com', 'PILOT', NOW()),
(17, 'pilot_hu', '123456', 'hu@example.com', 'PILOT', NOW()),
(18, 'pilot_guo', '123456', 'guo@example.com', 'PILOT', NOW()),
(19, 'enterprise_tech', '123456', 'tech@company.com', 'ENTERPRISE', NOW()),
(20, 'enterprise_drone', '123456', 'drone@company.com', 'ENTERPRISE', NOW()),
(21, 'enterprise_vision', '123456', 'vision@company.com', 'ENTERPRISE', NOW()),
(22, 'enterprise_sky', '123456', 'sky@company.com', 'ENTERPRISE', NOW()),
(23, 'enterprise_flight', '123456', 'flight@company.com', 'ENTERPRISE', NOW()),
(24, 'enterprise_cloud', '123456', 'cloud@company.com', 'ENTERPRISE', NOW()),
(25, 'enterprise_air', '123456', 'air@company.com', 'ENTERPRISE', NOW()),
(26, 'enterprise_wing', '123456', 'wing@company.com', 'ENTERPRISE', NOW()),
(27, 'enterprise_star', '123456', 'star@company.com', 'ENTERPRISE', NOW()),
(28, 'enterprise_nav', '123456', 'nav@company.com', 'ENTERPRISE', NOW()),
(29, 'enterprise_aero', '123456', 'aero@company.com', 'ENTERPRISE', NOW()),
(30, 'enterprise_geo', '123456', 'geo@company.com', 'ENTERPRISE', NOW()),
(31, 'enterprise_survey', '123456', 'survey@company.com', 'ENTERPRISE', NOW()),
(32, 'enterprise_map', '123456', 'map@company.com', 'ENTERPRISE', NOW()),
(33, 'enterprise_photo', '123456', 'photo@company.com', 'ENTERPRISE', NOW());

-- 2. 填充无人机数据 (uav_device)
-- 归属给企业和飞行员用户
INSERT INTO uav_device (id, uav_sn, model, owner_id, status, create_time) VALUES
(1, 'UAV-ALPHA-001', 'DJI-M300-RTK', 2, 'IDLE', NOW()),
(2, 'UAV-ALPHA-002', 'DJI-Mavic-3E', 2, 'IDLE', NOW()),
(3, 'UAV-BETA-001', 'FPV-CUSTOM-X', 3, 'IDLE', NOW()),
(4, 'UAV-DJI-001', 'DJI-Mavic-3', 4, 'IDLE', NOW()),
(5, 'UAV-DJI-002', 'DJI-Mavic-3-Classic', 5, 'IDLE', NOW()),
(6, 'UAV-DJI-003', 'DJI-Air-2S', 6, 'IDLE', NOW()),
(7, 'UAV-DJI-004', 'DJI-Mini-3-Pro', 7, 'IDLE', NOW()),
(8, 'UAV-DJI-005', 'DJI-Phantom-4-RTK', 8, 'IDLE', NOW()),
(9, 'UAV-DJI-006', 'DJI-M300-RTK', 9, 'IDLE', NOW()),
(10, 'UAV-DJI-007', 'DJI-M30-T', 10, 'IDLE', NOW()),
(11, 'UAV-DJI-008', 'DJI-Inspire-3', 11, 'IDLE', NOW()),
(12, 'UAV-DJI-009', 'DJI-FPV', 12, 'IDLE', NOW()),
(13, 'UAV-DJI-010', 'DJI-Avata', 13, 'IDLE', NOW()),
(14, 'UAV-AUTEL-001', 'Autel-EVO-II-PRO', 14, 'IDLE', NOW()),
(15, 'UAV-AUTEL-002', 'Autel-EVO-Nano+', 15, 'IDLE', NOW()),
(16, 'UAV-AUTEL-003', 'Autel-EVO-Lite+', 16, 'IDLE', NOW()),
(17, 'UAV-SKYDIO-001', 'Skydio-2+', 17, 'IDLE', NOW()),
(18, 'UAV-SKYDIO-002', 'Skydio-X2', 18, 'IDLE', NOW()),
(19, 'UAV-PARROT-001', 'Parrot-Anafi', 19, 'IDLE', NOW()),
(20, 'UAV-PARROT-002', 'Parrot-Anafi-USA', 20, 'IDLE', NOW()),
(21, 'UAV-YUNEEC-001', 'Yuneec-H520', 21, 'IDLE', NOW()),
(22, 'UAV-YUNEEC-002', 'Yuneec-Typhoon-H', 22, 'IDLE', NOW()),
(23, 'UAV-HOLYSTONE-001', 'HolyStone-HS720', 23, 'IDLE', NOW()),
(24, 'UAV-CUSTOM-001', 'CUSTOM-X1-Pro', 24, 'IDLE', NOW()),
(25, 'UAV-CUSTOM-002', 'CUSTOM-X2-Elite', 25, 'IDLE', NOW()),
(26, 'UAV-CUSTOM-003', 'CUSTOM-Scout-V1', 26, 'IDLE', NOW()),
(27, 'UAV-CUSTOM-004', 'CUSTOM-Mapper-X', 27, 'IDLE', NOW()),
(28, 'UAV-CUSTOM-005', 'CUSTOM-Survey-MK1', 28, 'IDLE', NOW()),
(29, 'UAV-PRO-001', 'PRO-Phantom-X', 29, 'IDLE', NOW()),
(30, 'UAV-PRO-002', 'PRO-Inspire-Z', 30, 'IDLE', NOW()),
(31, 'UAV-PRO-003', 'PRO-Matrix-R', 31, 'IDLE', NOW()),
(32, 'UAV-PRO-004', 'PRO-Vortex-S', 32, 'IDLE', NOW()),
(33, 'UAV-PRO-005', 'PRO-Aura-T', 33, 'IDLE', NOW());

-- 3. 填充空域定义数据 (airspace_zone)
-- 注意：使用 ST_GeomFromText 插入 POLYGON 数据。这里模拟了南昌周边区域。
INSERT INTO airspace_zone (id, name, geom, min_alt, max_alt, application_status, create_time) VALUES
(1, '卧龙湖安防巡检空域', ST_GeomFromText('POLYGON((115.820 28.650, 115.830 28.650, 115.830 28.660, 115.820 28.660, 115.820 28.650))'), 0, 120, 'APPROVED', NOW()),
(2, '前湖公园航拍空域', ST_GeomFromText('POLYGON((115.790 28.660, 115.810 28.660, 115.810 28.680, 115.790 28.680, 115.790 28.660))'), 0, 300, 'PENDING', NOW()),
(3, '南昌西站禁飞区', ST_GeomFromText('POLYGON((115.760 28.620, 115.780 28.620, 115.780 28.640, 115.760 28.640, 115.760 28.620))'), 0, 1000, 'REJECTED', NOW());

-- 4. 填充任务模板数据 (flight_mission)
-- 插入 JSON 格式的航点(waypoints)，模拟真实的经纬度、高度和无人机动作
INSERT INTO flight_mission (id, mission_name, creator_id, waypoints, create_time) VALUES
(1, '卧龙湖校区日常巡检', 2, '[
    {"order": 1, "lng": 115.825, "lat": 28.655, "alt": 0, "action": "TAKEOFF"},
    {"order": 2, "lng": 115.825, "lat": 28.655, "alt": 50, "action": "HOVER"},
    {"order": 3, "lng": 115.828, "lat": 28.658, "alt": 50, "action": "PHOTO"},
    {"order": 4, "lng": 115.825, "lat": 28.655, "alt": 0, "action": "LAND"}
]', NOW()),
(2, '前湖公园全景测绘', 3, '[
    {"order": 1, "lng": 115.800, "lat": 28.670, "alt": 0, "action": "TAKEOFF"},
    {"order": 2, "lng": 115.800, "lat": 28.670, "alt": 120, "action": "FLY"},
    {"order": 3, "lng": 115.805, "lat": 28.675, "alt": 120, "action": "VIDEO"},
    {"order": 4, "lng": 115.800, "lat": 28.670, "alt": 0, "action": "LAND"}
]', NOW());

-- 5. 填充 任务-空域 关联表 (mission_airspace)
INSERT INTO mission_airspace (mission_id, airspace_id) VALUES
(1, 1), -- 卧龙湖巡检 关联 卧龙湖空域
(2, 2); -- 前湖测绘 关联 前湖公园空域

-- 6. 填充任务排班表 (flight_schedule)
-- 模拟不同状态的排班记录
INSERT INTO flight_schedule (id, mission_id, uav_id, pilot_id, start_time, end_time, status) VALUES
(1, 1, 1, 4, DATE_ADD(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 25 HOUR), 'SCHEDULED'), -- 计划中
(2, 2, 2, 5, DATE_SUB(NOW(), INTERVAL 1 HOUR), DATE_ADD(NOW(), INTERVAL 1 HOUR), 'EXECUTING'), -- 正在执行
(3, 1, 1, 4, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_SUB(NOW(), INTERVAL 47 HOUR), 'FINISHED'); -- 已完成

-- 7. 填充飞行轨迹历史表 (flight_trajectory)
-- 模拟排班2(正在执行)和排班3(已完成)的轨迹点
INSERT INTO flight_trajectory (schedule_id, uav_sn, record_time, latitude, longitude, altitude, speed, heading, battery, flight_status) VALUES
(3, 'UAV-ALPHA-001', DATE_SUB(NOW(), INTERVAL 47 HOUR), 28.655, 115.825, 50, 5.2, 90, 85, 'NORMAL'),
(3, 'UAV-ALPHA-001', DATE_SUB(NOW(), INTERVAL 47 HOUR), 28.656, 115.826, 50, 5.0, 90, 84, 'NORMAL'),
(2, 'UAV-ALPHA-002', DATE_SUB(NOW(), INTERVAL 10 MINUTE), 28.670, 115.800, 120, 8.5, 45, 60, 'NORMAL'),
(2, 'UAV-ALPHA-002', DATE_SUB(NOW(), INTERVAL 9 MINUTE), 28.672, 115.802, 120, 8.5, 45, 58, 'WARNING'); -- 模拟偏离或异常状态准备

-- 8. 填充飞行统计汇总表 (flight_statistics)
-- 为数据分析大屏提供基础图表数据
INSERT INTO flight_statistics (stat_date, stat_type, total_flights, total_flight_time, completed_missions, cancelled_missions, avg_battery_usage, total_uavs_used, total_pilots_active) VALUES
(CURRENT_DATE, 'DAILY', 12, 450, 10, 2, 45.5, 5, 3),
(DATE_SUB(CURRENT_DATE, INTERVAL 1 DAY), 'DAILY', 8, 320, 8, 0, 42.0, 4, 2),
(DATE_FORMAT(CURRENT_DATE, '%Y-%m-01'), 'MONTHLY', 150, 6800, 142, 8, 46.2, 12, 8);

-- 9. 填充安全事件记录表 (security_event)
-- 为大屏告警和企业行为分析提供数据
INSERT INTO security_event (schedule_id, uav_sn, event_time, event_type, event_level, description, latitude, longitude, handled, handle_note) VALUES
(2, 'UAV-ALPHA-002', DATE_SUB(NOW(), INTERVAL 9 MINUTE), 'SPEED_EXCEEDED', 'WARNING', '巡航速度超过预设阈值', 28.672, 115.802, FALSE, NULL),
(3, 'UAV-ALPHA-001', DATE_SUB(NOW(), INTERVAL 47 HOUR), 'LOW_BATTERY', 'ALERT', '电池电量低于20%', 28.656, 115.826, TRUE, '飞手已手动接管并安全降落');

-- ==========================================
-- 数据扩充部分：生成历史数据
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
-- 数据填充完成！
-- ==========================================
