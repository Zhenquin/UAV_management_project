<template>
  <div class="home-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div>
        <h1 class="page-title">欢迎回来，{{ username }}！</h1>
        <p class="page-desc">实时监控无人机状态，管理任务与空域</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" size="large" @click="handleQuickMission">
          <el-icon><Plus /></el-icon>
          创建任务
        </el-button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card" v-for="stat in statistics" :key="stat.label">
        <div class="stat-icon" :style="{ background: stat.bgColor }">
          <el-icon :size="28" :color="stat.color">
            <component :is="stat.icon" />
          </el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stat.value }}</div>
          <div class="stat-label">{{ stat.label }}</div>
        </div>
        <div class="stat-trend" :class="stat.trend > 0 ? 'up' : 'down'">
          <el-icon v-if="stat.trend > 0"><Top /></el-icon>
          <el-icon v-else><Bottom /></el-icon>
          <span>{{ Math.abs(stat.trend) }}%</span>
        </div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="main-grid">
      <!-- 实时监控 -->
      <div class="card monitor-card">
        <div class="card-header">
          <h3 class="card-title">
            <el-icon><Monitor /></el-icon>
            实时监控
          </h3>
          <el-button type="primary" link @click="goToMonitor">查看详情</el-button>
        </div>
        <div class="monitor-map">
          <div class="map-placeholder">
            <el-icon :size="60" color="#c0c4cc"><Location /></el-icon>
            <p>地图加载区域</p>
            <p class="text-secondary">集成高德/百度地图</p>
          </div>
          <div class="monitor-overlay">
            <div class="uav-list">
              <div class="uav-item" v-for="uav in onlineUavs" :key="uav.id">
                <div class="uav-avatar">
                  <el-icon color="#67c23a"><Cpu /></el-icon>
                </div>
                <div class="uav-info">
                  <div class="uav-name">{{ uav.name }}</div>
                  <div class="uav-status">
                    <span class="status-dot online"></span>
                    在线
                  </div>
                </div>
                <el-tag size="small" type="success">{{ uav.battery }}%</el-tag>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 任务概览 -->
      <div class="card mission-card">
        <div class="card-header">
          <h3 class="card-title">
            <el-icon><Guide /></el-icon>
            今日任务
          </h3>
          <el-button type="primary" link @click="goToMission">查看全部</el-button>
        </div>
        <div class="mission-list">
          <div class="mission-item" v-for="mission in todayMissions" :key="mission.id">
            <div class="mission-icon" :style="{ background: mission.color }">
              <el-icon color="#fff"><component :is="mission.icon" /></el-icon>
            </div>
            <div class="mission-content">
              <div class="mission-name">{{ mission.name }}</div>
              <div class="mission-time">{{ mission.time }}</div>
            </div>
            <el-tag :type="mission.statusType" size="small">{{ mission.status }}</el-tag>
          </div>
        </div>
      </div>

      <!-- 系统状态 -->
      <div class="card status-card">
        <div class="card-header">
          <h3 class="card-title">
            <el-icon><Setting /></el-icon>
            系统状态
          </h3>
        </div>
        <div class="status-list">
          <div class="status-item">
            <span class="status-label">服务器状态</span>
            <div class="status-value">
              <span class="status-dot online"></span>
              <el-tag type="success" size="small">正常</el-tag>
            </div>
          </div>
          <div class="status-item">
            <span class="status-label">MQTT连接</span>
            <div class="status-value">
              <span class="status-dot online"></span>
              <el-tag type="success" size="small">已连接</el-tag>
            </div>
          </div>
          <div class="status-item">
            <span class="status-label">数据库</span>
            <div class="status-value">
              <span class="status-dot online"></span>
              <el-tag type="success" size="small">正常</el-tag>
            </div>
          </div>
          <div class="status-item">
            <span class="status-label">在线设备</span>
            <div class="status-value">
              <el-tag type="primary" size="small">{{ onlineCount }}/{{ totalCount }}</el-tag>
            </div>
          </div>
        </div>
      </div>

      <!-- 最近活动 -->
      <div class="card activity-card">
        <div class="card-header">
          <h3 class="card-title">
            <el-icon><Clock /></el-icon>
            最近活动
          </h3>
        </div>
        <div class="activity-timeline">
          <div class="timeline-item" v-for="activity in recentActivities" :key="activity.id">
            <div class="timeline-marker" :style="{ background: activity.color }"></div>
            <div class="timeline-content">
              <div class="activity-text">{{ activity.text }}</div>
              <div class="activity-time">{{ activity.time }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Cpu,
  User,
  Guide,
  Monitor,
  Timer,
  Location,
  Clock,
  Setting,
  Top,
  Bottom,
  Plus,
  DataLine
} from '@element-plus/icons-vue'

// Icon components for UI elements

const router = useRouter()
const username = ref('Admin')

const statistics = ref([
  {
    label: '在线无人机',
    value: 12,
    icon: Cpu,
    bgColor: 'rgba(103, 194, 58, 0.1)',
    color: '#67c23a',
    trend: 8.5
  },
  {
    label: '总任务数',
    value: 156,
    icon: Guide,
    bgColor: 'rgba(64, 158, 255, 0.1)',
    color: '#409eff',
    trend: 12.3
  },
  {
    label: '活跃用户',
    value: 48,
    icon: User,
    bgColor: 'rgba(230, 162, 60, 0.1)',
    color: '#e6a23c',
    trend: 5.2
  },
  {
    label: '飞行时长(h)',
    value: 324.5,
    icon: Timer,
    bgColor: 'rgba(245, 108, 108, 0.1)',
    color: '#f56c6c',
    trend: 15.7
  }
])

const onlineUavs = ref([
  { id: 1, name: 'UAV-001', battery: 85 },
  { id: 2, name: 'UAV-002', battery: 72 },
  { id: 3, name: 'UAV-003', battery: 91 },
  { id: 4, name: 'UAV-004', battery: 65 }
])

const todayMissions = ref([
  {
    id: 1,
    name: '环境监测任务 A',
    time: '09:00 - 11:00',
    status: '执行中',
    statusType: 'warning',
    icon: DataLine,
    color: '#409eff'
  },
  {
    id: 2,
    name: '物资配送任务 B',
    time: '14:00 - 16:00',
    status: '待执行',
    statusType: 'info',
    icon: Guide,
    color: '#67c23a'
  },
  {
    id: 3,
    name: '紧急救援演练',
    time: '18:00 - 20:00',
    status: '已计划',
    statusType: '',
    icon: Monitor,
    color: '#e6a23c'
  }
])

const recentActivities = ref([
  { id: 1, text: 'UAV-002 完成环境监测任务', time: '10分钟前', color: '#67c23a' },
  { id: 2, text: '新用户 "张三" 注册成功', time: '30分钟前', color: '#409eff' },
  { id: 3, text: 'UAV-003 进入禁飞区域预警', time: '1小时前', color: '#f56c6c' },
  { id: 4, text: '系统完成日常备份', time: '2小时前', color: '#909399' },
  { id: 5, text: '新任务 "物资配送" 已创建', time: '3小时前', color: '#e6a23c' }
])

const onlineCount = ref(12)
const totalCount = ref(15)

onMounted(() => {
  const storedUsername = localStorage.getItem('username')
  if (storedUsername) {
    username.value = storedUsername
  }
})

const handleQuickMission = () => {
  ElMessage.info('任务创建功能开发中...')
}

const goToMonitor = () => {
  router.push('/home/monitor')
}

const goToMission = () => {
  router.push('/home/mission/list')
}
</script>

<style scoped>
.home-container {
  animation: fadeIn 0.5s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.page-header {
  background: linear-gradient(135deg, var(--gradient-start) 0%, var(--gradient-end) 100%);
  padding: 30px 30px;
  border-radius: 12px;
  color: #fff;
  margin-bottom: 25px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  box-shadow: 0 10px 30px rgba(102, 126, 234, 0.3);
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  color: #fff;
  margin: 0 0 8px 0;
}

.page-desc {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.9);
  margin: 0;
}

.header-actions :deep(.el-button) {
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: #fff;
  backdrop-filter: blur(10px);
}

.header-actions :deep(.el-button:hover) {
  background: rgba(255, 255, 255, 0.3);
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 25px;
}

.stat-card {
  background: var(--card-bg);
  padding: 24px;
  border-radius: 12px;
  box-shadow: var(--shadow);
  display: flex;
  align-items: center;
  gap: 16px;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 4px;
  height: 100%;
  background: linear-gradient(180deg, var(--gradient-start) 0%, var(--gradient-end) 100%);
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: var(--shadow-dark);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
  line-height: 1.2;
}

.stat-label {
  font-size: 14px;
  color: var(--text-secondary);
  margin-top: 4px;
}

.stat-trend {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  font-weight: 600;
}

.stat-trend.up {
  color: var(--success-color);
}

.stat-trend.down {
  color: var(--danger-color);
}

.main-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
}

.card {
  background: var(--card-bg);
  border-radius: 12px;
  padding: 24px;
  box-shadow: var(--shadow);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid var(--border-color-light);
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0;
}

.monitor-card {
  grid-row: span 2;
}

.monitor-map {
  height: 400px;
  background: var(--bg-color-tertiary);
  border-radius: 8px;
  position: relative;
  overflow: hidden;
}

.map-placeholder {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: var(--text-secondary);
}

.map-placeholder p {
  margin: 10px 0 0 0;
  font-size: 14px;
  color: var(--text-secondary);
}

.text-secondary {
  font-size: 12px !important;
  color: var(--text-placeholder) !important;
}

.monitor-overlay {
  position: absolute;
  top: 15px;
  left: 15px;
  background: var(--card-bg);
  border-radius: 8px;
  padding: 15px;
  box-shadow: var(--shadow);
  max-width: 280px;
}

.uav-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.uav-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.uav-avatar {
  width: 36px;
  height: 36px;
  background: rgba(103, 194, 58, 0.1);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.uav-info {
  flex: 1;
}

.uav-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
}

.uav-status {
  font-size: 12px;
  color: var(--text-secondary);
  display: flex;
  align-items: center;
  gap: 5px;
  margin-top: 2px;
}

.status-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  display: inline-block;
}

.status-dot.online {
  background: var(--success-color);
  box-shadow: 0 0 6px var(--success-color);
}

.mission-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.mission-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: var(--bg-color-tertiary);
  border-radius: 8px;
  transition: all 0.3s ease;
}

.mission-item:hover {
  background: var(--card-bg-hover);
  transform: translateX(5px);
}

.mission-icon {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.mission-content {
  flex: 1;
}

.mission-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 4px;
}

.mission-time {
  font-size: 12px;
  color: var(--text-secondary);
}

.status-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.status-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 15px;
  background: var(--bg-color-tertiary);
  border-radius: 8px;
}

.status-label {
  font-size: 14px;
  color: var(--text-regular);
}

.status-value {
  display: flex;
  align-items: center;
  gap: 8px;
}

.activity-timeline {
  position: relative;
  padding-left: 20px;
}

.activity-timeline::before {
  content: '';
  position: absolute;
  left: 5px;
  top: 10px;
  bottom: 10px;
  width: 2px;
  background: var(--border-color);
}

.timeline-item {
  position: relative;
  padding: 12px 0;
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.timeline-marker {
  position: absolute;
  left: -18px;
  top: 18px;
  width: 10px;
  height: 10px;
  border-radius: 50%;
  border: 2px solid var(--card-bg);
  box-shadow: 0 0 0 2px currentColor;
}

.activity-text {
  font-size: 14px;
  color: var(--text-primary);
  line-height: 1.5;
}

.activity-time {
  font-size: 12px;
  color: var(--text-secondary);
}

@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .main-grid {
    grid-template-columns: 1fr;
  }
  
  .monitor-card {
    grid-row: auto;
  }
}
</style>
