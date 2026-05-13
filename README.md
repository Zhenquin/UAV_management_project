# 无人机综合空域申请与任务监管平台

## 项目简介

本项目是一个基于Spring Boot和Vue 3的无人机综合空域申请与任务监管平台，实现了空域申请与审批管理、无人机与驾驶员管理、实时监控大屏、数据分析与报表等功能。

## 技术栈

### 后端
- Spring Boot 4.0.3
- MySQL 8.0
- MyBatis
- Lombok

### 前端
- Vue 3 (Composition API)
- Element Plus
- ECharts
- Leaflet (用于GIS可视化)

## 功能模块

1. **空域申请与审批管理**
   - 申请单提交
   - 自动预审
   - 空域冲突检测
   - 审批决定

2. **无人机与驾驶员管理**
   - 无人机电子档案
   - 驾驶员资质管理

3. **实时监控大屏**
   - 监控数据指标体系
   - GIS地图可视化

4. **数据分析与报表**
   - 空域使用分析
   - 安全事件分析
   - 企业行为分析

## 快速开始

### 环境要求
- JDK 25+
- MySQL 8.0+
- Node.js 16+
- npm 8+

### 后端部署
1. 克隆项目到本地
2. 创建数据库并执行 `src/main/resources/db_init.sql` 初始化表结构
3. 修改 `src/main/resources/application.properties` 中的数据库配置
4. 运行 `mvn spring-boot:run` 启动后端服务

### 前端部署
1. 进入 `frontend` 目录
2. 运行 `npm install` 安装依赖
3. 运行 `npm run dev` 启动前端开发服务器
4. 访问 `http://localhost:3000` 或 `http://localhost:3001` (如果3000端口被占用)

## 项目结构

### 后端结构
```
src/main/java/com/uav/uav_management/
├── controller/          # 控制器
├── entity/              # 实体类
├── mapper/              # MyBatis映射器
├── service/             # 服务层
└── UavManagementApplication.java  # 应用入口
```

### 前端结构
```
frontend/src/
├── components/          # 组件
│   ├── Application.vue     # 空域申请管理
│   ├── Dashboard.vue       # 监控大屏
│   ├── DataAnalysis.vue    # 数据分析
│   ├── MissionManagement.vue # 任务管理
│   ├── PilotManagement.vue   # 驾驶员管理
│   └── UavManagement.vue     # 无人机管理
├── App.vue              # 应用主组件
└── main.js              # 应用入口
```

## 注意事项

1. 确保MySQL服务已启动
2. 确保数据库配置正确
3. 前端开发服务器默认运行在3000端口
4. 后端服务默认运行在8080端口

## 许可证

本项目采用MIT许可证。