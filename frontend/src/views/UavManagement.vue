<template>
  <div class="uav-management">
    <div class="page-header">
      <div>
        <h1 class="page-title">无人机管理</h1>
        <p class="page-desc">管理无人机设备、监控状态、分配任务</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" size="large" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          添加无人机
        </el-button>
        <el-button size="large" @click="handleBatchImport">
          <el-icon><Upload /></el-icon>
          批量导入
        </el-button>
      </div>
    </div>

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
      </div>
    </div>

    <div class="filter-container">
      <div class="filter-left">
        <el-input
          v-model="searchQuery"
          placeholder="搜索无人机编号..."
          size="large"
          style="width: 320px"
          clearable
          @clear="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select
          v-model="filterStatus"
          placeholder="状态筛选"
          size="large"
          style="width: 160px"
          clearable
        >
          <el-option label="全部状态" value="" />
          <el-option label="闲置中" value="IDLE" />
          <el-option label="使用中" value="IN_USE" />
        </el-select>
      </div>
      <div class="filter-right">
        <el-button-group>
          <el-button :type="viewMode === 'card' ? 'primary' : ''" @click="viewMode = 'card'">
            <el-icon><Grid /></el-icon>
          </el-button>
          <el-button :type="viewMode === 'table' ? 'primary' : ''" @click="viewMode = 'table'">
            <el-icon><List /></el-icon>
          </el-button>
        </el-button-group>
        <el-button size="large" @click="handleRefresh">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
    </div>

    <div v-if="viewMode === 'card'" class="card-grid">
      <div class="uav-card" v-for="uav in filteredUavs" :key="uav.id">
        <div class="card-header">
          <div class="uav-avatar">
            <el-icon :size="40" color="#409eff"><Cpu /></el-icon>
          </div>
          <div class="status-badge" :class="uav.status.toLowerCase()">
            <span class="status-dot"></span>
            {{ getStatusText(uav.status) }}
          </div>
        </div>
        
        <div class="card-body">
          <h3 class="uav-name">{{ uav.model }}</h3>
          <div class="uav-id">编号: {{ uav.uavSn }}</div>
          
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">所有者ID</span>
              <span class="info-value">{{ uav.ownerId || '-' }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">创建时间</span>
              <span class="info-value">{{ formatTime(uav.createTime) }}</span>
            </div>
          </div>
        </div>
        
        <div class="card-footer">
          <el-button link type="primary" @click="handleView(uav)">
            <el-icon><View /></el-icon>
            详情
          </el-button>
          <el-button link type="primary" @click="handleEdit(uav)">
            <el-icon><Edit /></el-icon>
            编辑
          </el-button>
          <el-button link type="danger" @click="handleDelete(uav)">
            <el-icon><Delete /></el-icon>
            删除
          </el-button>
        </div>
      </div>
    </div>

    <div v-else class="table-container">
      <el-table
        :data="filteredUavs"
        stripe
        style="width: 100%"
        v-loading="tableLoading"
      >
        <el-table-column type="selection" width="50" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="uavSn" label="设备编号" width="140">
          <template #default="{ row }">
            <span class="code-text">{{ row.uavSn }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="model" label="型号" min-width="150" />
        <el-table-column prop="ownerId" label="所有者ID" width="100" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <div class="status-cell">
              <span class="status-dot" :class="row.status.toLowerCase()"></span>
              {{ getStatusText(row.status) }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">
              <el-icon><View /></el-icon>
              详情
            </el-button>
            <el-button link type="primary" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>
              编辑
            </el-button>
            <el-button link type="danger" @click="handleDelete(row)">
              <el-icon><Delete /></el-icon>
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-container">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="totalUavs"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '添加无人机' : '编辑无人机'"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="uavFormRef"
        :model="uavForm"
        :rules="uavRules"
        label-width="100px"
      >
        <el-form-item label="设备编号" prop="uavSn">
          <el-input v-model="uavForm.uavSn" placeholder="请输入设备编号" />
        </el-form-item>
        <el-form-item label="型号" prop="model">
          <el-input v-model="uavForm.model" placeholder="请输入型号" />
        </el-form-item>
        <el-form-item label="所有者ID" prop="ownerId">
          <el-input-number v-model="uavForm.ownerId" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="uavForm.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="闲置中" value="IDLE" />
            <el-option label="使用中" value="IN_USE" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="viewDialogVisible"
      title="无人机详情"
      width="700px"
    >
      <div class="uav-detail" v-if="currentUav">
        <div class="detail-header">
          <div class="detail-avatar">
            <el-icon :size="60" color="#409eff"><Cpu /></el-icon>
          </div>
          <div class="detail-info">
            <h2>{{ currentUav.model }}</h2>
            <div class="detail-code">编号: {{ currentUav.uavSn }}</div>
            <div class="status-badge" :class="currentUav.status.toLowerCase()">
              <span class="status-dot"></span>
              {{ getStatusText(currentUav.status) }}
            </div>
          </div>
        </div>
        
        <el-tabs v-model="activeTab">
          <el-tab-pane label="基本信息" name="basic">
            <div class="detail-grid">
              <div class="detail-item">
                <span class="detail-label">设备ID</span>
                <span class="detail-value">{{ currentUav.id }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">设备编号</span>
                <span class="detail-value">{{ currentUav.uavSn }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">型号</span>
                <span class="detail-value">{{ currentUav.model }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">所有者ID</span>
                <span class="detail-value">{{ currentUav.ownerId || '-' }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">状态</span>
                <el-tag :type="getStatusTagType(currentUav.status)" size="small">
                  {{ getStatusText(currentUav.status) }}
                </el-tag>
              </div>
              <div class="detail-item">
                <span class="detail-label">创建时间</span>
                <span class="detail-value">{{ currentUav.createTime }}</span>
              </div>
            </div>
          </el-tab-pane>
          <el-tab-pane label="实时数据" name="realtime">
            <div class="realtime-data">
              <div class="data-item">
                <div class="data-label">连接状态</div>
                <div class="data-status" :class="websocketConnected ? 'connected' : 'disconnected'">
                  {{ websocketConnected ? '已连接' : '未连接' }}
                </div>
              </div>
              <div class="data-item">
                <div class="data-label">电池电量</div>
                <div class="data-value">{{ realtimeData.battery || '--' }} <span>%</span></div>
              </div>
              <div class="data-item">
                <div class="data-label">飞行高度</div>
                <div class="data-value">{{ realtimeData.altitude || '--' }} <span>m</span></div>
              </div>
              <div class="data-item">
                <div class="data-label">飞行速度</div>
                <div class="data-value">{{ realtimeData.speed || '--' }} <span>m/s</span></div>
              </div>
            </div>
          </el-tab-pane>
          <el-tab-pane label="历史轨迹" name="history">
            <div class="history-panel">
              <div class="history-filter">
                <el-date-picker
                  v-model="startDate"
                  type="datetime"
                  placeholder="开始时间"
                  style="width: 200px"
                />
                <el-date-picker
                  v-model="endDate"
                  type="datetime"
                  placeholder="结束时间"
                  style="width: 200px"
                />
                <el-button type="primary" @click="fetchHistory">查询轨迹</el-button>
              </div>
              <div class="trajectory-list">
                <el-timeline>
                  <el-timeline-item
                    v-for="(point, index) in trajectoryPoints"
                    :key="index"
                    :timestamp="point.time"
                  >
                    <el-card>
                      <div class="trajectory-info">
                        <div>位置: {{ point.latitude }}, {{ point.longitude }}</div>
                        <div>高度: {{ point.altitude }}m</div>
                        <div>速度: {{ point.speed }}m/s</div>
                      </div>
                    </el-card>
                  </el-timeline-item>
                </el-timeline>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'
import {
  Plus,
  Upload,
  Search,
  Refresh,
  Grid,
  List,
  View,
  Edit,
  Delete,
  Cpu,
  Timer,
  Setting
} from '@element-plus/icons-vue'

const searchQuery = ref('')
const filterStatus = ref('')
const viewMode = ref('card')
const tableLoading = ref(false)
const dialogVisible = ref(false)
const viewDialogVisible = ref(false)
const dialogType = ref('add')
const uavFormRef = ref(null)
const currentUav = ref(null)
const activeTab = ref('basic')
const currentPage = ref(1)
const pageSize = ref(10)
const totalUavs = ref(0)

const startDate = ref('')
const endDate = ref('')
const trajectoryPoints = ref([])

let websocket = null
const websocketConnected = ref(false)
const realtimeData = reactive({
  battery: null,
  altitude: null,
  speed: null
})

const uavForm = reactive({
  id: null,
  uavSn: '',
  model: '',
  ownerId: null,
  status: 'OFFLINE'
})

const uavRules = {
  uavSn: [
    { required: true, message: '请输入设备编号', trigger: 'blur' }
  ],
  model: [
    { required: true, message: '请输入型号', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

const uavs = ref([])

const statistics = computed(() => {
  const idleCount = uavs.value.filter(u => u.status === 'IDLE').length
  const inUseCount = uavs.value.filter(u => u.status === 'IN_USE').length
  return [
    {
      label: '总设备数',
      value: uavs.value.length,
      icon: Cpu,
      bgColor: 'rgba(64, 158, 255, 0.1)',
      color: '#409eff'
    },
    {
      label: '闲置中',
      value: idleCount,
      icon: Timer,
      bgColor: 'rgba(103, 194, 58, 0.1)',
      color: '#67c23a'
    },
    {
      label: '使用中',
      value: inUseCount,
      icon: Setting,
      bgColor: 'rgba(230, 162, 60, 0.1)',
      color: '#e6a23c'
    },
    {
      label: '使用率',
      value: uavs.value.length > 0 ? Math.round(inUseCount / uavs.value.length * 100) + '%' : '0%',
      icon: Cpu,
      bgColor: 'rgba(144, 147, 153, 0.1)',
      color: '#909399'
    }
  ]
})

const filteredUavs = computed(() => {
  let result = uavs.value
  
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(uav => 
      uav.uavSn.toLowerCase().includes(query) ||
      uav.model.toLowerCase().includes(query)
    )
  }
  
  if (filterStatus.value) {
    result = result.filter(uav => uav.status === filterStatus.value)
  }
  
  return result
})

const getStatusText = (status) => {
  const texts = {
    IDLE: '闲置中',
    IN_USE: '使用中'
  }
  return texts[status] || status
}

const getStatusTagType = (status) => {
  const types = {
    IDLE: 'success',
    IN_USE: 'warning'
  }
  return types[status] || ''
}

const formatTime = (time) => {
  if (!time) return '-'
  return time.replace('T', ' ')
}

const connectWebSocket = () => {
  if (websocket && websocket.readyState === WebSocket.OPEN) return
  
  websocket = new WebSocket('ws://localhost:8080/ws/uav')
  
  websocket.onopen = () => {
    websocketConnected.value = true
    console.log('WebSocket connected')
  }
  
  websocket.onmessage = (event) => {
    try {
      const data = JSON.parse(event.data)
      Object.assign(realtimeData, data)
    } catch (error) {
      console.error('WebSocket message parse error:', error)
    }
  }
  
  websocket.onerror = (error) => {
    console.error('WebSocket error:', error)
  }
  
  websocket.onclose = () => {
    websocketConnected.value = false
    console.log('WebSocket disconnected')
  }
}

const fetchUavs = async () => {
  tableLoading.value = true
  try {
    const response = await axios.get('/api/uavs', {
      params: {
        page: currentPage.value,
        size: pageSize.value
      }
    })
    if (response.data && response.data.code === 200) {
      uavs.value = response.data.data || []
      totalUavs.value = response.data.total || uavs.value.length
    }
  } catch (error) {
    console.error('获取无人机列表失败:', error)
    ElMessage.error('获取无人机列表失败')
  } finally {
    tableLoading.value = false
  }
}

const fetchHistory = async () => {
  if (!currentUav.value) return
  
  try {
    const response = await axios.get(`/api/uavs/${currentUav.value.id}/trajectory`, {
      params: {
        start: startDate.value,
        end: endDate.value
      }
    })
    if (response.data && response.data.code === 200) {
      trajectoryPoints.value = response.data.data || []
    }
  } catch (error) {
    console.error('获取历史轨迹失败:', error)
    ElMessage.error('获取历史轨迹失败')
  }
}

const handleSearch = () => {
  currentPage.value = 1
}

const handleAdd = () => {
  dialogType.value = 'add'
  Object.keys(uavForm).forEach(key => {
    uavForm[key] = key === 'status' ? 'IDLE' : ''
  })
  uavForm.ownerId = null
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogType.value = 'edit'
  Object.assign(uavForm, row)
  dialogVisible.value = true
}

const handleView = (row) => {
  currentUav.value = row
  trajectoryPoints.value = []
  connectWebSocket()
  viewDialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除无人机 "${row.model}" 吗？此操作不可恢复。`,
      '删除确认',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    await axios.delete(`/api/uavs/${row.id}`)
    ElMessage.success('无人机删除成功')
    await fetchUavs()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleSubmit = async () => {
  if (!uavFormRef.value) return
  
  await uavFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (dialogType.value === 'add') {
          await axios.post('/api/uavs', {
            uavSn: uavForm.uavSn,
            model: uavForm.model,
            ownerId: uavForm.ownerId,
            status: uavForm.status
          })
          ElMessage.success('无人机添加成功')
        } else {
          await axios.put(`/api/uavs/${uavForm.id}`, {
            uavSn: uavForm.uavSn,
            model: uavForm.model,
            ownerId: uavForm.ownerId,
            status: uavForm.status
          })
          ElMessage.success('无人机信息更新成功')
        }
        dialogVisible.value = false
        await fetchUavs()
      } catch (error) {
        ElMessage.error(error.response?.data?.message || '操作失败')
      }
    }
  })
}

const handleBatchImport = () => {
  ElMessage.info('批量导入功能开发中...')
}

const handleRefresh = () => {
  currentPage.value = 1
  fetchUavs()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
}

const handleCurrentChange = (val) => {
  currentPage.value = val
}

onMounted(() => {
  fetchUavs()
})

onUnmounted(() => {
  if (websocket) {
    websocket.close()
  }
})
</script>

<style scoped>
.uav-management {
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
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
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
  margin: 0 0 8px 0;
}

.page-desc {
  font-size: 14px;
  opacity: 0.9;
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.header-actions :deep(.el-button) {
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: #fff;
}

.header-actions :deep(.el-button:hover) {
  background: rgba(255, 255, 255, 0.3);
  border-color: rgba(255, 255, 255, 0.5);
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

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: var(--text-primary);
}

.stat-label {
  font-size: 14px;
  color: var(--text-secondary);
  margin-top: 4px;
}

.filter-container {
  background: var(--card-bg);
  padding: 20px;
  border-radius: 12px;
  margin-bottom: 20px;
  box-shadow: var(--shadow);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.filter-left {
  display: flex;
  gap: 15px;
  align-items: center;
}

.filter-right {
  display: flex;
  gap: 12px;
}

.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(340px, 1fr));
  gap: 20px;
}

.uav-card {
  background: var(--card-bg);
  border-radius: 12px;
  padding: 24px;
  box-shadow: var(--shadow);
  transition: all 0.3s ease;
}

.uav-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 35px rgba(0, 0, 0, 0.15);
}

.uav-card .card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.uav-avatar {
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.status-badge {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.status-badge.idle {
  background: rgba(103, 194, 58, 0.15);
  color: var(--success-color);
}

.status-badge.in_use {
  background: rgba(230, 162, 60, 0.15);
  color: var(--warning-color);
}

.status-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
}

.status-dot.idle {
  background: var(--success-color);
  box-shadow: 0 0 6px var(--success-color);
}

.status-dot.in_use {
  background: var(--warning-color);
  box-shadow: 0 0 6px var(--warning-color);
}

.uav-name {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin: 0 0 4px 0;
}

.uav-id {
  font-size: 13px;
  color: var(--text-secondary);
  margin-bottom: 16px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-size: 12px;
  color: var(--text-secondary);
}

.info-value {
  font-size: 14px;
  color: var(--text-primary);
  font-weight: 500;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  margin-top: 20px;
  padding-top: 16px;
  border-top: 1px solid var(--border-color-light);
}

.table-container {
  background: var(--card-bg);
  padding: 24px;
  border-radius: 12px;
  box-shadow: var(--shadow);
}

.status-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.code-text {
  font-family: 'Courier New', monospace;
  font-weight: 600;
  color: var(--primary-color);
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.uav-detail {
  padding: 10px 0;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 24px;
  padding-bottom: 20px;
  border-bottom: 1px solid var(--border-color);
  margin-bottom: 20px;
}

.detail-avatar {
  width: 100px;
  height: 100px;
  background: linear-gradient(135deg, var(--gradient-start) 0%, var(--gradient-end) 100%);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.detail-info h2 {
  margin: 0 0 8px 0;
  font-size: 24px;
  color: var(--text-primary);
}

.detail-code {
  font-size: 14px;
  color: var(--text-secondary);
  margin-bottom: 10px;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.detail-item {
  display: flex;
  justify-content: space-between;
  padding: 12px;
  background: var(--bg-color-tertiary);
  border-radius: 8px;
}

.detail-label {
  font-size: 14px;
  color: var(--text-secondary);
}

.detail-value {
  font-size: 14px;
  color: var(--text-primary);
  font-weight: 500;
}

.realtime-data {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.data-item {
  text-align: center;
  padding: 20px;
  background: var(--bg-color-tertiary);
  border-radius: 12px;
}

.data-label {
  font-size: 14px;
  color: var(--text-secondary);
  margin-bottom: 15px;
}

.data-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
}

.data-value span {
  font-size: 14px;
  color: var(--text-secondary);
  font-weight: 400;
}

.data-status {
  font-size: 20px;
  font-weight: 600;
  padding: 10px 20px;
  border-radius: 8px;
}

.data-status.connected {
  color: var(--success-color);
  background: rgba(103, 194, 58, 0.15);
}

.data-status.disconnected {
  color: var(--danger-color);
  background: rgba(245, 108, 108, 0.15);
}

.history-panel {
  padding: 10px;
}

.history-filter {
  display: flex;
  gap: 15px;
  align-items: center;
  margin-bottom: 20px;
}

.trajectory-list {
  max-height: 400px;
  overflow-y: auto;
}

.trajectory-info {
  font-size: 13px;
  color: var(--text-secondary);
}

@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .filter-container {
    flex-direction: column;
    gap: 15px;
  }
  
  .filter-left {
    flex-wrap: wrap;
    width: 100%;
  }
  
  .realtime-data {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>