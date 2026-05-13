# 无人机管控系统前端

## 项目介绍

这是一个基于 Vue3 + Element Plus 构建的现代化无人机管控系统前端界面。

## 技术栈

- **前端框架**: Vue 3.4+
- **UI 组件库**: Element Plus 2.6+
- **路由管理**: Vue Router 4.3+
- **构建工具**: Vite 5.1+
- **HTTP 客户端**: Axios

## 功能模块

### 已完成
- ✅ 登录页面
- ✅ 首页仪表盘
- ✅ 用户管理
- ✅ 无人机管理

### 待完善
- 🔄 任务管理
- 🔄 空域管理
- 🔄 实时监控
- 🔄 数据分析
- 🔄 系统设置

## 快速开始

### 安装依赖

```bash
cd frontend
npm install
```

### 启动开发服务器

```bash
npm run dev
```

访问 http://localhost:3000/

### 构建生产版本

```bash
npm run build
```

## 默认登录账号

- 用户名: `admin`
- 密码: `admin123`

## 项目结构

```
frontend/
├── src/
│   ├── views/              # 页面组件
│   │   ├── Login.vue       # 登录页
│   │   ├── Layout.vue      # 主布局
│   │   ├── Home.vue        # 首页
│   │   ├── UserManagement.vue    # 用户管理
│   │   └── UavManagement.vue     # 无人机管理
│   ├── router/             # 路由配置
│   │   └── index.js
│   ├── assets/             # 静态资源
│   │   └── styles/
│   │       └── global.css  # 全局样式
│   ├── components/         # 公共组件
│   ├── App.vue            # 根组件
│   └── main.js            # 入口文件
├── index.html
├── package.json
└── vite.config.js
```

## 设计特点

1. **现代化 UI**: 采用渐变色卡片、阴影效果、圆角设计
2. **响应式布局**: 支持多种屏幕尺寸
3. **流畅动画**: 页面切换和交互使用平滑过渡动画
4. **深色侧边栏**: 专业的深色导航菜单
5. **统计卡片**: 实时展示关键数据指标
6. **数据可视化**: 集成图表和进度条展示

## 主题色彩

- 主色调: `#409eff` (Element Plus 蓝)
- 渐变起始: `#667eea`
- 渐变结束: `#764ba2`
- 成功色: `#67c23a`
- 警告色: `#e6a23c`
- 危险色: `#f56c6c`

## 后端对接

项目目前使用模拟数据，后续需要对接真实后端 API:

- 基础 URL: `http://localhost:8080`
- 登录接口: `POST /api/login`
- 用户管理: `/api/users`
- 无人机管理: `/api/uav`

## 开发说明

### 添加新页面

1. 在 `src/views/` 创建页面组件
2. 在 `src/router/index.js` 添加路由配置
3. 在侧边栏 `Layout.vue` 添加菜单项

### 样式规范

- 使用 CSS 变量管理主题色彩
- 遵循 Element Plus 组件命名规范
- 组件样式使用 `scoped` 避免冲突

## 许可证

MIT License
