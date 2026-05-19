# 无人机综合空域申请与任务监管平台

## 项目简介

本项目是一个基于Spring Boot和Vue 3的无人机综合空域申请与任务监管平台，实现了空域管理、无人机管理、用户管理、飞行任务调度、实时监控等功能。系统支持通过MQTT协议接收无人机实时数据，并通过WebSocket进行前端展示。

**当前开发状态**：已完成核心功能开发，包含完整的前后端代码、数据库结构和无人机模拟模块。

## 技术栈

### 后端
- Spring Boot 3.2.5
- MySQL 8.0+
- MyBatis 3.0.3
- Lombok
- WebSocket
- MQTT (mqtt-spring-boot-starter 2.0.1)
- JTS (Location Tech JTS Core 1.19.0)

### 前端
- Vue 3 (Composition API)
- Element Plus 2.6.1
- Vue Router 4.3.0
- Pinia 3.0.4
- Axios 1.6.7
- Vite 5.1.6
- Leaflet 1.9.4

### 无人机模拟
- Python 3.7+
- paho-mqtt

## 功能模块

| 模块 | 功能描述 | 状态 |
|------|----------|------|
| **用户管理** | 用户登录注册、用户信息管理、角色权限(ADMIN/PILOT/ENTERPRISE) | ✅ 已完成 |
| **无人机管理** | 无人机设备管理、电子档案、实时数据监控 | ✅ 已完成 |
| **空域管理** | 空域区域管理、空域申请审批、空间几何边界定义 | ✅ 已完成 |
| **飞行任务管理** | 任务模板管理、航点规划、任务排班调度 | ✅ 已完成 |
| **实时监控** | MQTT数据接收、WebSocket实时推送、GIS地图可视化 | ✅ 已完成 |
| **轨迹记录** | 飞行轨迹历史存储、轨迹回放 | ✅ 已完成 |
| **安全事件** | 低电量告警、空域违规检测、事件记录与处理 | ✅ 已完成 |
| **统计分析** | 每日/周/月飞行统计、任务完成率、电池消耗统计 | ✅ 已完成 |

## 数据库结构

系统包含9个核心数据表：

| 表名 | 描述 | 关键字段 |
|------|------|----------|
| `sys_user` | 用户表 | id, username, password, role |
| `uav_device` | 无人机设备表 | uav_sn, model, owner_id, status |
| `airspace_zone` | 空域定义表 | name, geom(空间几何), min_alt, max_alt |
| `flight_mission` | 任务模板表 | mission_name, waypoints(JSON), creator_id |
| `mission_airspace` | 任务-空域关联表 | mission_id, airspace_id |
| `flight_schedule` | 任务排班表 | mission_id, uav_id, pilot_id, start_time, status |
| `flight_trajectory` | 飞行轨迹历史表 | uav_sn, record_time, latitude, longitude, altitude |
| `flight_statistics` | 飞行统计汇总表 | stat_date, stat_type, total_flights |
| `security_event` | 安全事件记录表 | uav_sn, event_type, event_level, handled |

## 快速开始

### 环境要求
- JDK 17
- MySQL 8.0+
- Node.js 16+
- npm 8+
- Python 3.7+
- MQTT Broker (推荐 Mosquitto)

### 部署步骤

**1. 数据库配置**
```bash
# 创建数据库并初始化
mysql -u root -p < src/main/resources/db_init.sql

# 可选：填充示例数据
mysql -u root -p < src/main/resources/db_fill_data.sql
```

**2. 修改配置文件**

编辑 `src/main/resources/application.properties`：
- 配置数据库连接信息
- 配置MQTT Broker地址

**3. 启动后端服务**
```bash
cd UAV_management_project
mvnw spring-boot:run
# 或直接运行 UavManagementApplication.java
```

**4. 启动前端服务**
```bash
cd frontend
npm install
npm run dev
```

**5. 启动无人机模拟**
```bash
pip install -r requirements.txt
python drone_simulation.py
```

### 访问地址
- 前端页面: http://localhost:5173
- 后端API: http://localhost:8080
- 默认登录账号: admin / 123456

## 项目结构

### 后端结构
```
src/main/java/com/uav/uav_management/
├── common/              # 公共类(异常处理、响应封装)
│   ├── BusinessException.java
│   ├── ErrorCode.java
│   ├── GlobalExceptionHandler.java
│   ├── PageResult.java
│   └── Result.java
├── config/              # 配置类
│   ├── DataInitializer.java
│   ├── UavWebSocketHandler.java
│   └── WebSocketConfig.java
├── controller/          # REST API控制器
│   ├── AirspaceZoneController.java
│   ├── FlightMissionController.java
│   ├── FlightScheduleController.java
│   ├── FlightStatisticsController.java
│   ├── FlightTrajectoryController.java
│   ├── SecurityEventController.java
│   ├── SysUserController.java
│   └── UavDeviceController.java
├── dto/                 # 数据传输对象
│   ├── AirspaceZoneDTO.java
│   ├── LoginDTO.java
│   ├── LoginResultDTO.java
│   └── RegisterDTO.java
├── entity/              # 数据库实体类
├── listener/            # MQTT消息监听器
│   └── UavMqttListener.java
├── manager/             # 数据管理器
│   └── UavDataManager.java
├── mapper/              # MyBatis映射器接口
├── service/             # 服务层
│   └── impl/            # 服务实现
├── typehandler/         # MyBatis类型处理器
│   ├── GeometryTypeHandler.java
│   └── WaypointListTypeHandler.java
└── UavManagementApplication.java  # 应用入口
```

### 前端结构
```
frontend/src/
├── assets/              # 资源文件
│   └── styles/
│       └── global.css
├── router/              # 路由配置
│   └── index.js
├── store/               # Pinia状态管理
│   ├── index.js
│   └── theme.js
├── utils/               # 工具函数
│   └── request.js
├── views/               # 页面组件
│   ├── AirspaceManagement.vue  # 空域管理
│   ├── Home.vue               # 首页仪表盘
│   ├── Layout.vue             # 布局组件
│   ├── Login.vue              # 登录页面
│   ├── UavManagement.vue      # 无人机管理
│   └── UserManagement.vue     # 用户管理
├── App.vue              # 应用主组件
└── main.js              # 应用入口
```

## API接口概览

| 模块 | API路径 | 方法 | 描述 |
|------|---------|------|------|
| 用户 | /api/user/login | POST | 用户登录 |
| 用户 | /api/user/register | POST | 用户注册 |
| 用户 | /api/user/list | GET | 获取用户列表 |
| 无人机 | /api/uav | GET/POST | 无人机列表/新增 |
| 无人机 | /api/uav/{id} | GET/PUT/DELETE | 无人机详情/更新/删除 |
| 空域 | /api/airspace | GET/POST | 空域列表/新增 |
| 空域 | /api/airspace/{id} | GET/PUT/DELETE | 空域详情/更新/删除 |
| 任务 | /api/mission | GET/POST | 任务列表/新增 |
| 排班 | /api/schedule | GET/POST | 排班列表/新增 |
| 轨迹 | /api/trajectory | GET | 轨迹查询 |
| 统计 | /api/statistics | GET | 统计数据 |
| 事件 | /api/event | GET/POST | 事件列表/新增 |

## WebSocket连接

前端通过WebSocket接收无人机实时数据：
- 连接地址: `ws://localhost:8080/ws/uav`
- 消息格式: JSON格式，包含无人机位置、状态等信息

## MQTT配置

系统通过MQTT协议接收无人机模拟数据：
- Broker地址: `tcp://192.168.64.61:1883`
- 订阅主题: `uav/data/#`
- 客户端ID: `uav-management-server`

## 注意事项

1. 确保MySQL服务已启动并运行在默认端口3306
2. 确保MQTT Broker已启动并可访问（配置在application.properties中）
3. 前端开发服务器默认运行在5173端口
4. 后端服务默认运行在8080端口
5. 无人机模拟脚本需要先启动MQTT Broker
6. 默认用户密码使用明文存储，生产环境请使用BCrypt加密

## 许可证

本项目采用MIT许可证。
