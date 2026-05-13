<template>
  <div class="uav-management">
    <!-- 页面标题 -->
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
      </div>
    </div>

    <!-- 筛选和搜索 -->
    <div class="filter-container">
      <div class="filter-left">
        <el-input
          v-model="searchQuery"
          placeholder="搜索无人机编号或名称..."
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
          <el-option label="在线" value="online" />
          <el-option label="离线" value="offline" />
          <el-option label="维护中" value="maintenance" />
        </el-select>
        <el-select
          v-model="filterType"
          placeholder="类型筛选"
          size="large"
          style="width: 160px"
          clearable
        >
          <el-option label="全部类型" value="" />
          <el-option label="多旋翼" value="multirotor" />
          <el-option label="固定翼" value="fixedwing" />
          <el-option label="直升机" value="helicopter" />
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

    <!-- 卡片视图 -->
    <div v-if="viewMode === 'card'" class="card-grid">
      <div class="uav-card" v-for="uav in filteredUavs" :key="uav.id">
        <div class="card-header">
          <div class="uav-avatar">
            <el-icon :size="40" color="#409eff"><Cpu /></el-icon>
          </div>
          <div class="status-badge" :class="uav.status">
            <span class="status-dot"></span>
            {{ getStatusText(uav.status) }}
          </div>
        </div>
        
        <div class="card-body">
          <h3 class="uav-name">{{ uav.name }}</h3>
          <div class="uav-id">编号: {{ uav.code }}</div>
          
          <div class="info-grid">
            <div class="info-item">
              <span class="info-label">类型</span>
              <span class="info-value">{{ getTypeText(uav.type) }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">电池</span>
              <el-progress
                :percentage="uav.battery"
                :color="getBatteryColor(uav.battery)"
                :stroke-width="6"
              />
            </div>
            <div class="info-item">
              <span class="info-label">飞行时长</span>
              <span class="info-value">{{ uav.flightHours }}h</span>
            </div>
            <div class="info-item">
              <span class="info-label">最后在线</span>
              <span class="info-value">{{ uav.lastOnline }}</span>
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

    <!-- 表格视图 -->
    <div v-else class="table-container">
      <el-table
        :data="filteredUavs"
        stripe
        style="width: 100%"
        v-loading="tableLoading"
      >
        <el-table-column type="selection" width="50" />
        <el-table-column prop="code" label="设备编号" width="140">
          <template #default="{ row }">
            <span class="code-text">{{ row.code }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="无人机名称" min-width="150" />
        <el-table-column prop="type" label="类型" width="120">
          <template #default="{ row }">
            <el-tag size="small">{{ getTypeText(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <div class="status-cell">
              <span class="status-dot" :class="row.status"></span>
              {{ getStatusText(row.status) }}
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="battery" label="电池" width="120">
          <template #default="{ row }">
            <el-progress
              :percentage="row.battery"
              :color="getBatteryColor(row.battery)"
              :stroke-width="8"
            />
          </template>
        </el-table-column>
        <el-table-column prop="flightHours" label="飞行时长(h)" width="100" />
        <el-table-column prop="location" label="当前位置" min-width="150" />
        <el-table-column prop="lastOnline" label="最后在线" width="160" />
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
    </div>

    <!-- 添加/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '添加无人机' : '编辑无人机'"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="uavFormRef"
        :model="uavForm"
        :rules="uavRules"
        label-width="100px"
      >
        <el-form-item label="设备编号" prop="code">
          <el-input v-model="uavForm.code" placeholder="请输入设备编号" />
        </el-form-item>
        <el-form-item label="名称" prop="name">
          <el-input v-model="uavForm.name" placeholder="请输入无人机名称" />
        </el-form-item>
        <el-form-item label="类型" prop="type">
          <el-select v-model="uavForm.type" placeholder="请选择类型" style="width: 100%">
            <el-option label="多旋翼" value="multirotor" />
            <el-option label="固定翼" value="fixedwing" />
            <el-option label="直升机" value="helicopter" />
          </el-select>
        </el-form-item>
        <el-form-item label="型号" prop="model">
          <el-input v-model="uavForm.model" placeholder="请输入型号" />
        </el-form-item>
        <el-form-item label="制造商" prop="manufacturer">
          <el-input v-model="uavForm.manufacturer" placeholder="请输入制造商" />
        </el-form-item>
        <el-form-item label="最大载荷" prop="maxPayload">
          <el-input-number v-model="uavForm.maxPayload" :min="0" :step="0.1" style="width: 100%" />
          <span style="margin-left: 10px">kg</span>
        </el-form-item>
        <el-form-item label="最大航程" prop="maxRange">
          <el-input-number v-model="uavForm.maxRange" :min="0" :step="1" style="width: 100%" />
          <span style="margin-left: 10px">km</span>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="uavForm.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="在线" value="online" />
            <el-option label="离线" value="offline" />
            <el-option label="维护中" value="maintenance" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="uavForm.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注信息"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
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
            <h2>{{ currentUav.name }}</h2>
            <div class="detail-code">编号: {{ currentUav.code }}</div>
            <div class="status-badge" :class="currentUav.status">
              <span class="status-dot"></span>
              {{ getStatusText(currentUav.status) }}
            </div>
          </div>
        </div>
        
        <el-tabs v-model="activeTab">
          <el-tab-pane label="基本信息" name="basic">
            <div class="detail-grid">
              <div class="detail-item">
                <span class="detail-label">类型</span>
                <span class="detail-value">{{ getTypeText(currentUav.type) }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">型号</span>
                <span class="detail-value">{{ currentUav.model }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">制造商</span>
                <span class="detail-value">{{ currentUav.manufacturer }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">最大载荷</span>
                <span class="detail-value">{{ currentUav.maxPayload }} kg</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">最大航程</span>
                <span class="detail-value">{{ currentUav.maxRange }} km</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">飞行时长</span>
                <span class="detail-value">{{ currentUav.flightHours }} h</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">当前位置</span>
                <span class="detail-value">{{ currentUav.location }}</span>
              </div>
              <div class="detail-item">
                <span class="detail-label">最后在线</span>
                <span class="detail-value">{{ currentUav.lastOnline }}</span>
              </div>
            </div>
          </el-tab-pane>
          <el-tab-pane label="实时数据" name="realtime">
            <div class="realtime-data">
              <div class="data-item">
                <div class="data-label">电池电量</div>
                <el-progress
                  type="circle"
                  :percentage="currentUav.battery"
                  :color="getBatteryColor(currentUav.battery)"
                  :width="100"
                />
              </div>
              <div class="data-item">
                <div class="data-label">飞行高度</div>
                <div class="data-value">{{ currentUav.altitude }} <span>m</span></div>
              </div>
              <div class="data-item">
                <div class="data-label">飞行速度</div>
                <div class="data-value">{{ currentUav.speed }} <span>m/s</span></div>
              </div>
              <div class="data-item">
                <div class="data-label">信号强度</div>
                <div class="data-value">{{ currentUav.signalStrength }} <span>%</span></div>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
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
const filterType = ref('')
const viewMode = ref('card')
const tableLoading = ref(false)
const dialogVisible = ref(false)
const viewDialogVisible = ref(false)
const dialogType = ref('add')
const uavFormRef = ref(null)
const currentUav = ref(null)
const activeTab = ref('basic')

const uavForm = reactive({
  code: '',
  name: '',
  type: '',
  model: '',
  manufacturer: '',
  maxPayload: 0,
  maxRange: 0,
  status: 'offline',
  remark: ''
})

const uavRules = {
  code: [
    { required: true, message: '请输入设备编号', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入无人机名称', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择类型', trigger: 'change' }
  ]
}

const statistics = ref([
  {
    label: '在线无人机',
    value: 12,
    icon: Cpu,
    bgColor: 'rgba(103, 194, 58, 0.1)',
    color: '#67c23a'
  },
  {
    label: '离线设备',
    value: 3,
    icon: Cpu,
    bgColor: 'rgba(245, 108, 108, 0.1)',
    color: '#f56c6c'
  },
  {
    label: '维护中',
    value: 2,
    icon: Setting,
    bgColor: 'rgba(230, 162, 60, 0.1)',
    color: '#e6a23c'
  },
  {
    label: '总飞行时长',
    value: '324.5h',
    icon: Timer,
    bgColor: 'rgba(64, 158, 255, 0.1)',
    color: '#409eff'
  }
])

const uavs = ref([
  {
    id: 1,
    code: 'UAV-001',
    name: '环境监测一号',
    type: 'multirotor',
    model: 'M600 Pro',
    manufacturer: '大疆创新',
    maxPayload: 6.0,
    maxRange: 8,
    status: 'online',
    battery: 85,
    flightHours: 45.5,
    location: '39.9°N, 116.4°E',
    lastOnline: '2024-01-15 10:30:25',
    altitude: 120,
    speed: 15,
    signalStrength: 95
  },
  {
    id: 2,
    code: 'UAV-002',
    name: '物资配送二号',
    type: 'fixedwing',
    model: 'Falcon 8',
    manufacturer: 'Ascending Technologies',
    maxPayload: 3.0,
    maxRange: 15,
    status: 'online',
    battery: 72,
    flightHours: 32.0,
    location: '39.8°N, 116.5°E',
    lastOnline: '2024-01-15 10:28:00',
    altitude: 200,
    speed: 25,
    signalStrength: 88
  },
  {
    id: 3,
    code: 'UAV-003',
    name: '应急救援三号',
    type: 'multirotor',
    model: 'M210 RTK',
    manufacturer: '大疆创新',
    maxPayload: 2.5,
    maxRange: 5,
    status: 'maintenance',
    battery: 0,
    flightHours: 58.2,
    location: '机库 A',
    lastOnline: '2024-01-14 18:00:00',
    altitude: 0,
    speed: 0,
    signalStrength: 0
  },
  {
    id: 4,
    code: 'UAV-004',
    name: '航拍巡查四号',
    type: 'helicopter',
    model: 'S1000+',
    manufacturer: '大疆创新',
    maxPayload: 4.0,
    maxRange: 6,
    status: 'offline',
    battery: 35,
    flightHours: 28.7,
    location: '机库 B',
    lastOnline: '2024-01-13 12:00:00',
    altitude: 0,
    speed: 0,
    signalStrength: 0
  },
  {
    id: 5,
    code: 'UAV-005',
    name: '精准农业五号',
    type: 'fixedwing',
    model: 'eBee X',
    manufacturer: 'senseFly',
    maxPayload: 1.5,
    maxRange: 45,
    status: 'online',
    battery: 91,
    flightHours: 76.3,
    location: '39.7°N, 116.6°E',
    lastOnline: '2024-01-15 10:35:00',
    altitude: 150,
    speed: 20,
    signalStrength: 92
  }
])

const filteredUavs = computed(() => {
  let result = uavs.value
  
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(uav => 
      uav.code.toLowerCase().includes(query) ||
      uav.name.toLowerCase().includes(query)
    )
  }
  
  if (filterStatus.value) {
    result = result.filter(uav => uav.status === filterStatus.value)
  }
  
  if (filterType.value) {
    result = result.filter(uav => uav.type === filterType.value)
  }
  
  return result
})

const getStatusText = (status) => {
  const texts = {
    online: '在线',
    offline: '离线',
    maintenance: '维护中'
  }
  return texts[status] || status
}

const getTypeText = (type) => {
  const texts = {
    multirotor: '多旋翼',
    fixedwing: '固定翼',
    helicopter: '直升机'
  }
  return texts[type] || type
}

const getBatteryColor = (percentage) => {
  if (percentage >= 80) return '#67c23a'
  if (percentage >= 50) return '#e6a23c'
  if (percentage >= 20) return '#f56c6c'
  return '#909399'
}

const handleSearch = () => {
  ElMessage.success('搜索完成')
}

const handleAdd = () => {
  dialogType.value = 'add'
  Object.keys(uavForm).forEach(key => {
    if (key !== 'maxPayload' && key !== 'maxRange') {
      uavForm[key] = key === 'status' ? 'offline' : ''
    } else {
      uavForm[key] = 0
    }
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogType.value = 'edit'
  Object.assign(uavForm, row)
  dialogVisible.value = true
}

const handleView = (row) => {
  currentUav.value = row
  viewDialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除无人机 "${row.name}" 吗？此操作不可恢复。`,
      '删除确认',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    ElMessage.success('无人机删除成功')
  } catch {
    // 用户取消
  }
}

const handleSubmit = async () => {
  if (!uavFormRef.value) return
  
  await uavFormRef.value.validate((valid) => {
    if (valid) {
      if (dialogType.value === 'add') {
        ElMessage.success('无人机添加成功')
      } else {
        ElMessage.success('无人机信息更新成功')
      }
      dialogVisible.value = false
    }
  })
}

const handleBatchImport = () => {
  ElMessage.info('批量导入功能开发中...')
}

const handleRefresh = () => {
  tableLoading.value = true
  setTimeout(() => {
    tableLoading.value = false
    ElMessage.success('数据刷新成功')
  }, 1000)
}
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

.status-badge.online {
  background: rgba(103, 194, 58, 0.15);
  color: var(--success-color);
}

.status-badge.offline {
  background: rgba(245, 108, 108, 0.15);
  color: var(--danger-color);
}

.status-badge.maintenance {
  background: rgba(230, 162, 60, 0.15);
  color: var(--warning-color);
}

.status-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
}

.status-dot.online {
  background: var(--success-color);
  box-shadow: 0 0 6px var(--success-color);
}

.status-dot.offline {
  background: var(--danger-color);
}

.status-dot.maintenance {
  background: var(--warning-color);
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
