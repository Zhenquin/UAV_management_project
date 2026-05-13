-- 使用数据库
USE uav_management;

-- 插入用户数据（30个用户，包括PILOT和ENTERPRISE角色）
INSERT INTO sys_user (username, password, email, role) VALUES
-- 飞行员用户（PILOT）
('pilot_wang', '123456', 'wang@example.com', 'PILOT'),
('pilot_li', '123456', 'li@example.com', 'PILOT'),
('pilot_zhang', '123456', 'zhang@example.com', 'PILOT'),
('pilot_chen', '123456', 'chen@example.com', 'PILOT'),
('pilot_yang', '123456', 'yang@example.com', 'PILOT'),
('pilot_huang', '123456', 'huang@example.com', 'PILOT'),
('pilot_zhao', '123456', 'zhao@example.com', 'PILOT'),
('pilot_wu', '123456', 'wu@example.com', 'PILOT'),
('pilot_zhou', '123456', 'zhou@example.com', 'PILOT'),
('pilot_xu', '123456', 'xu@example.com', 'PILOT'),
('pilot_sun', '123456', 'sun@example.com', 'PILOT'),
('pilot_ma', '123456', 'ma@example.com', 'PILOT'),
('pilot_zhu', '123456', 'zhu@example.com', 'PILOT'),
('pilot_hu', '123456', 'hu@example.com', 'PILOT'),
('pilot_guo', '123456', 'guo@example.com', 'PILOT'),
-- 企业用户（ENTERPRISE）
('enterprise_tech', '123456', 'tech@company.com', 'ENTERPRISE'),
('enterprise_drone', '123456', 'drone@company.com', 'ENTERPRISE'),
('enterprise_vision', '123456', 'vision@company.com', 'ENTERPRISE'),
('enterprise_sky', '123456', 'sky@company.com', 'ENTERPRISE'),
('enterprise_flight', '123456', 'flight@company.com', 'ENTERPRISE'),
('enterprise_cloud', '123456', 'cloud@company.com', 'ENTERPRISE'),
('enterprise_air', '123456', 'air@company.com', 'ENTERPRISE'),
('enterprise_wing', '123456', 'wing@company.com', 'ENTERPRISE'),
('enterprise_star', '123456', 'star@company.com', 'ENTERPRISE'),
('enterprise_nav', '123456', 'nav@company.com', 'ENTERPRISE'),
('enterprise_aero', '123456', 'aero@company.com', 'ENTERPRISE'),
('enterprise_geo', '123456', 'geo@company.com', 'ENTERPRISE'),
('enterprise_survey', '123456', 'survey@company.com', 'ENTERPRISE'),
('enterprise_map', '123456', 'map@company.com', 'ENTERPRISE'),
('enterprise_photo', '123456', 'photo@company.com', 'ENTERPRISE');

-- 插入无人机数据（30个无人机，分配给不同的用户，所有状态初始为IDLE）
INSERT INTO uav_device (uav_sn, model, owner_id, status) VALUES
-- 大疆系列
('UAV-DJI-001', 'DJI-Mavic-3', 4, 'IDLE'),
('UAV-DJI-002', 'DJI-Mavic-3-Classic', 5, 'IDLE'),
('UAV-DJI-003', 'DJI-Air-2S', 6, 'IDLE'),
('UAV-DJI-004', 'DJI-Mini-3-Pro', 7, 'IDLE'),
('UAV-DJI-005', 'DJI-Phantom-4-RTK', 8, 'IDLE'),
('UAV-DJI-006', 'DJI-M300-RTK', 9, 'IDLE'),
('UAV-DJI-007', 'DJI-M30-T', 10, 'IDLE'),
('UAV-DJI-008', 'DJI-Inspire-3', 11, 'IDLE'),
('UAV-DJI-009', 'DJI-FPV', 12, 'IDLE'),
('UAV-DJI-010', 'DJI-Avata', 13, 'IDLE'),
-- 其他品牌
('UAV-AUTEL-001', 'Autel-EVO-II-PRO', 14, 'IDLE'),
('UAV-AUTEL-002', 'Autel-EVO-Nano+', 15, 'IDLE'),
('UAV-AUTEL-003', 'Autel-EVO-Lite+', 16, 'IDLE'),
('UAV-SKYDIO-001', 'Skydio-2+', 17, 'IDLE'),
('UAV-SKYDIO-002', 'Skydio-X2', 18, 'IDLE'),
('UAV-PARROT-001', 'Parrot-Anafi', 19, 'IDLE'),
('UAV-PARROT-002', 'Parrot-Anafi-USA', 20, 'IDLE'),
('UAV-YUNEEC-001', 'Yuneec-H520', 21, 'IDLE'),
('UAV-YUNEEC-002', 'Yuneec-Typhoon-H', 22, 'IDLE'),
('UAV-HOLYSTONE-001', 'HolyStone-HS720', 23, 'IDLE'),
-- 自定义型号
('UAV-CUSTOM-001', 'CUSTOM-X1-Pro', 24, 'IDLE'),
('UAV-CUSTOM-002', 'CUSTOM-X2-Elite', 25, 'IDLE'),
('UAV-CUSTOM-003', 'CUSTOM-Scout-V1', 26, 'IDLE'),
('UAV-CUSTOM-004', 'CUSTOM-Mapper-X', 27, 'IDLE'),
('UAV-CUSTOM-005', 'CUSTOM-Survey-MK1', 28, 'IDLE'),
('UAV-PRO-001', 'PRO-Phantom-X', 29, 'IDLE'),
('UAV-PRO-002', 'PRO-Inspire-Z', 30, 'IDLE'),
('UAV-PRO-003', 'PRO-Matrix-R', 31, 'IDLE'),
('UAV-PRO-004', 'PRO-Vortex-S', 32, 'IDLE'),
('UAV-PRO-005', 'PRO-Aura-T', 33, 'IDLE');
