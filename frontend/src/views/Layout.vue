<template>
  <div class="layout-container">
    <!-- 侧边栏 -->
    <aside class="sidebar" :class="{ collapsed: isSidebarCollapsed }">
      <div class="logo">
        <el-icon :size="30" color="#409eff"><Cpu /></el-icon>
        <h1>UAVMS</h1>
      </div>
      
      <el-menu
        :default-active="activeMenu"
        class="sidebar-menu"
        :background-color="themeStore.isDark ? '#161b22' : '#304156'"
        text-color="#bfcbd9"
        active-text-color="#409eff"
        :router="true"
      >
        <el-menu-item index="/home/index">
          <el-icon><HomeFilled /></el-icon>
          <span>首页概览</span>
        </el-menu-item>
        
        <el-menu-item index="/home/user">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        
        <el-menu-item index="/home/uav">
          <el-icon><Cpu /></el-icon>
          <span>无人机管理</span>
        </el-menu-item>
        
        <el-sub-menu index="mission">
          <template #title>
            <el-icon><Guide /></el-icon>
            <span>任务管理</span>
          </template>
          <el-menu-item index="/home/mission/list">任务列表</el-menu-item>
          <el-menu-item index="/home/mission/schedule">任务调度</el-menu-item>
        </el-sub-menu>
        
        <el-sub-menu index="airspace">
          <template #title>
            <el-icon><Location /></el-icon>
            <span>空域管理</span>
          </template>
          <el-menu-item index="/home/airspace/zones">空域划分</el-menu-item>
          <el-menu-item index="/home/airspace/restriction">禁飞区管理</el-menu-item>
        </el-sub-menu>
        
        <el-menu-item index="/home/monitor">
          <el-icon><Monitor /></el-icon>
          <span>实时监控</span>
        </el-menu-item>
        
        <el-menu-item index="/home/analysis">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据分析</span>
        </el-menu-item>
        
        <el-menu-item index="/home/settings">
          <el-icon><Setting /></el-icon>
          <span>系统设置</span>
        </el-menu-item>
      </el-menu>
    </aside>
    
    <!-- 主内容区 -->
    <div class="main-content">
      <!-- 顶部导航 -->
      <header class="header">
        <div class="header-left">
          <button class="sidebar-toggle-btn" @click="toggleSidebar">
            <el-icon :size="24" :color="isSidebarCollapsed ? '#409eff' : '#409eff'">
              <ArrowRight v-if="isSidebarCollapsed" />
              <Fold v-else />
            </el-icon>
          </button>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/home/index' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="currentRoute">{{ currentRoute }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        
        <div class="header-right">
          <el-tooltip :content="themeStore.isDark ? '切换到日间模式' : '切换到夜间模式'" placement="bottom">
            <button class="theme-toggle-btn" @click="themeStore.toggleTheme">
              <el-icon :size="20">
                <Sunny v-if="themeStore.isDark" />
                <Moon v-else />
              </el-icon>
            </button>
          </el-tooltip>
          
          <el-dropdown @command="handleCommand">
            <span class="user-dropdown">
              <el-avatar :size="36" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
                {{ username }}
              </el-avatar>
              <span class="username">{{ username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  个人中心
                </el-dropdown-item>
                <el-dropdown-item command="settings">
                  <el-icon><Setting /></el-icon>
                  系统设置
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>
      
      <!-- 页面内容 -->
      <main class="content-wrapper">
        <router-view v-slot="{ Component }">
          <transition name="fade-slide" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useThemeStore } from '@/store/theme'
import {
  Cpu,
  HomeFilled,
  User,
  Guide,
  Location,
  Monitor,
  DataAnalysis,
  Setting,
  Fold,
  ArrowRight,
  ArrowDown,
  SwitchButton,
  Sunny,
  Moon
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const username = ref('Admin')
const themeStore = useThemeStore()
const isSidebarCollapsed = ref(false)

const activeMenu = computed(() => route.path)

const currentRoute = computed(() => {
  const routeMap = {
    '/home/index': '',
    '/home/user': '用户管理',
    '/home/uav': '无人机管理',
    '/home/monitor': '实时监控',
    '/home/analysis': '数据分析',
    '/home/settings': '系统设置'
  }
  return routeMap[route.path] || ''
})

const toggleSidebar = () => {
  isSidebarCollapsed.value = !isSidebarCollapsed.value
}

onMounted(() => {
  const storedUsername = localStorage.getItem('username')
  if (storedUsername) {
    username.value = storedUsername
  }
})

const handleCommand = (command) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      localStorage.removeItem('token')
      localStorage.removeItem('username')
      router.push('/login')
    }).catch(() => {})
  } else if (command === 'profile') {
    ElMessageBox.info('个人中心功能开发中...')
  } else if (command === 'settings') {
    router.push('/home/settings')
  }
}
</script>

<style scoped>
.layout-container {
  min-height: 100vh;
  display: flex;
}

.sidebar {
  width: 240px;
  background: var(--sidebar-bg);
  position: fixed;
  height: 100vh;
  left: 0;
  top: 0;
  z-index: 1001;
  display: flex;
  flex-direction: column;
  box-shadow: 2px 0 10px rgba(0, 0, 0, 0.1);
  transition: width 0.3s ease;
}

.sidebar.collapsed {
  width: 64px;
}

.logo {
  height: 70px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  background: rgba(255, 255, 255, 0.05);
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  transition: all 0.3s ease;
}

.sidebar.collapsed .logo {
  gap: 0;
}

.logo h1 {
  color: #fff;
  font-size: 22px;
  font-weight: 700;
  letter-spacing: 3px;
  margin: 0;
  transition: opacity 0.3s ease;
}

.sidebar.collapsed .logo h1 {
  opacity: 0;
  width: 0;
  overflow: hidden;
}

.sidebar-menu {
  border-right: none;
  flex: 1;
  overflow-y: auto;
}

:deep(.el-menu-item),
:deep(.el-sub-menu__title) {
  height: 56px;
  line-height: 56px;
  padding-left: 20px !important;
  transition: all 0.3s ease;
}

.sidebar.collapsed :deep(.el-menu-item),
.sidebar.collapsed :deep(.el-sub-menu__title) {
  padding-left: 16px !important;
  justify-content: center;
}

.sidebar.collapsed :deep(.el-menu-item span),
.sidebar.collapsed :deep(.el-sub-menu__title span) {
  display: none;
}

.sidebar.collapsed :deep(.el-sub-menu .el-menu-item) {
  padding-left: 16px !important;
}

:deep(.el-menu-item:hover),
:deep(.el-sub-menu__title:hover) {
  background-color: rgba(64, 158, 255, 0.1) !important;
}

:deep(.el-menu-item.is-active) {
  background-color: rgba(64, 158, 255, 0.15) !important;
  border-left: 3px solid #409eff;
}

:deep(.el-sub-menu .el-menu-item) {
  padding-left: 50px !important;
}

.main-content {
  flex: 1;
  margin-left: 240px;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: var(--bg-color);
  transition: margin-left 0.3s ease;
}

.sidebar.collapsed + .main-content {
  margin-left: 64px;
}

.header {
  height: 70px;
  background: var(--header-bg);
  border-bottom: 1px solid var(--border-color);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 30px;
  box-shadow: var(--shadow);
  position: sticky;
  top: 0;
  z-index: 1000;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 15px;
}

.sidebar-toggle-btn {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  border: 1px solid var(--border-color);
  background: var(--bg-color-secondary);
  color: var(--text-primary);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.sidebar-toggle-btn:hover {
  background: var(--bg-color-tertiary);
  border-color: var(--primary-color);
}

:deep(.el-breadcrumb) {
  font-size: 15px;
}

:deep(.el-breadcrumb__item) {
  color: var(--text-secondary);
}

:deep(.el-breadcrumb__item:last-child) {
  color: var(--text-primary);
}

.user-dropdown {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  padding: 5px 10px;
  border-radius: 8px;
  transition: all 0.3s ease;
}

.user-dropdown:hover {
  background: var(--bg-color-tertiary);
}

.username {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
}

.content-wrapper {
  flex: 1;
  padding: 25px;
}

.fade-slide-enter-active {
  transition: all 0.3s ease-out;
}

.fade-slide-leave-active {
  transition: all 0.3s cubic-bezier(1, 0.5, 0.8, 1);
}

.fade-slide-enter-from {
  transform: translateX(20px);
  opacity: 0;
}

.fade-slide-leave-to {
  transform: translateX(-20px);
  opacity: 0;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.theme-toggle-btn {
  width: 40px;
  height: 40px;
  border-radius: 8px;
  border: 1px solid var(--border-color);
  background: var(--bg-color-secondary);
  color: var(--text-primary);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.theme-toggle-btn:hover {
  background: var(--bg-color-tertiary);
  border-color: var(--primary-color);
  transform: rotate(15deg);
}

.dark .user-dropdown:hover {
  background: var(--bg-color-secondary);
}

.username {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
}
</style>
