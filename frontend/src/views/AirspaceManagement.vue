<template>
  <div class="airspace-management">
    <div class="page-header">
      <div>
        <h1 class="page-title">空域信息</h1>
        <p class="page-desc">管理空域区域，使用地图进行可视化划分</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" size="large" @click="handleDrawPolygon">
          <el-icon><Guide /></el-icon>
          绘制空域
        </el-button>
        <el-button size="large" @click="handleClearSelection">
          <el-icon><Delete /></el-icon>
          清除选择
        </el-button>
      </div>
    </div>

    <div class="main-content">
      <div class="panel-container">
        <div class="panel-header">
          <h3>空域列表</h3>
          <el-input 
            v-model="searchQuery" 
            placeholder="搜索空域名称..." 
            class="search-input"
            prefix-icon="Search"
          />
        </div>
        <div class="zone-list">
          <div 
            v-for="zone in filteredZones" 
            :key="zone.id"
            class="zone-item"
            :class="{ selected: selectedZone?.id === zone.id }"
            @click="selectZone(zone)"
          >
            <div class="zone-info">
              <h4>{{ zone.name }}</h4>
              <p>高度范围: {{ zone.minAlt }}m - {{ zone.maxAlt }}m</p>
            </div>
            <el-tag :type="getStatusTagType(zone.applicationStatus)">
              {{ getStatusText(zone.applicationStatus) }}
            </el-tag>
          </div>
          <div v-if="filteredZones.length === 0" class="empty-state">
            <el-icon size="48" color="#909399"><Monitor /></el-icon>
            <p>暂无空域数据</p>
          </div>
        </div>
      </div>

      <div class="map-container">
        <div ref="mapRef" class="leaflet-map"></div>
        
        <div class="map-toolbar">
          <el-button 
            type="primary" 
            :class="{ active: drawMode }"
            @click="toggleDrawMode"
          >
            <el-icon><Cpu /></el-icon>
            {{ drawMode ? '取消绘制' : '绘制多边形' }}
          </el-button>
          <el-button @click="handleZoomIn">
            <el-icon><ZoomIn /></el-icon>
            放大
          </el-button>
          <el-button @click="handleZoomOut">
            <el-icon><ArrowDown /></el-icon>
            缩小
          </el-button>
          <el-button @click="handleResetView">
            <el-icon><Location /></el-icon>
            重置视图
          </el-button>
        </div>

        <div class="map-legend">
          <div class="legend-item">
            <span class="legend-color approved"></span>
            <span>已批准</span>
          </div>
          <div class="legend-item">
            <span class="legend-color pending"></span>
            <span>待审核</span>
          </div>
          <div class="legend-item">
            <span class="legend-color rejected"></span>
            <span>已拒绝</span>
          </div>
        </div>
      </div>
    </div>

    <el-dialog 
      v-model="dialogVisible" 
      :title="dialogType === 'add' ? '新增空域' : '编辑空域'"
      width="500px"
    >
      <el-form :model="airspaceForm" :rules="airspaceRules" ref="airspaceFormRef">
        <el-form-item label="空域名称" prop="name">
          <el-input v-model="airspaceForm.name" placeholder="请输入空域名称" />
        </el-form-item>
        <el-form-item label="最低高度(m)" prop="minAlt">
          <el-input type="number" v-model="airspaceForm.minAlt" placeholder="请输入最低高度" />
        </el-form-item>
        <el-form-item label="最高高度(m)" prop="maxAlt">
          <el-input type="number" v-model="airspaceForm.maxAlt" placeholder="请输入最高高度" />
        </el-form-item>
        <el-form-item label="申请状态" prop="applicationStatus">
          <el-select v-model="airspaceForm.applicationStatus">
            <el-option label="待审核" value="PENDING" />
            <el-option label="已批准" value="APPROVED" />
            <el-option label="已拒绝" value="REJECTED" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSave">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, reactive, onMounted, onUnmounted, markRaw } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'
import L from 'leaflet'
import 'leaflet/dist/leaflet.css'
import {
  Guide,
  Delete,
  Cpu,
  ZoomIn,
  ArrowDown,
  Location,
  Monitor,
  Check,
  CircleCheck,
  Close
} from '@element-plus/icons-vue'

const searchQuery = ref('')
const dialogVisible = ref(false)
const dialogType = ref('add')
const airspaceFormRef = ref(null)
const selectedZone = ref(null)
const drawMode = ref(false)
const mapRef = ref(null)
let map = null
let drawnPolygon = null
let polygonLayer = null
let zoneLayers = {}

const airspaceForm = reactive({
  id: null,
  name: '',
  minAlt: 0,
  maxAlt: 500,
  applicationStatus: 'PENDING',
  coordinates: []
})

const airspaceRules = {
  name: [
    { required: true, message: '请输入空域名称', trigger: 'blur' }
  ],
  minAlt: [
    { required: true, message: '请输入最低高度', trigger: 'blur' }
  ],
  maxAlt: [
    { required: true, message: '请输入最高高度', trigger: 'blur' }
  ]
}

const zones = ref([])

const filteredZones = computed(() => {
  if (!searchQuery.value) return zones.value
  const query = searchQuery.value.toLowerCase()
  return zones.value.filter(z => z.name.toLowerCase().includes(query))
})

const getStatusText = (status) => {
  const texts = {
    PENDING: '待审核',
    APPROVED: '已批准',
    REJECTED: '已拒绝'
  }
  return texts[status] || status
}

const getStatusTagType = (status) => {
  const types = {
    PENDING: 'warning',
    APPROVED: 'success',
    REJECTED: 'danger'
  }
  return types[status] || ''
}

const getStatusColor = (status) => {
  const colors = {
    PENDING: '#e6a23c',
    APPROVED: '#67c23a',
    REJECTED: '#f56c6c'
  }
  return colors[status] || '#909399'
}

const initMap = () => {
  if (!mapRef.value) {
    console.error('地图容器不存在')
    return
  }
  
  try {
    map = L.map(mapRef.value, {
      center: [39.9042, 116.4074],
      zoom: 12,
      layers: [
        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
          attribution: '© OpenStreetMap'
        })
      ]
    })

    map.on('click', handleMapClick)
    
    loadZones()
    console.log('地图初始化成功')
  } catch (error) {
    console.error('地图初始化失败:', error)
  }
}

const handleMapClick = (e) => {
  if (!drawMode.value) return
  
  if (!drawnPolygon) {
    drawnPolygon = L.polygon([], {
      color: '#409eff',
      fillColor: 'rgba(64, 158, 255, 0.3)',
      weight: 2,
      dashArray: '5,5'
    }).addTo(map)
  }
  
  const latlng = e.latlng
  const latlngs = drawnPolygon.getLatLngs()[0] || []
  latlngs.push(latlng)
  drawnPolygon.setLatLngs([latlngs])
  
  airspaceForm.coordinates = latlngs.map(l => [l.lng, l.lat])
}

const toggleDrawMode = () => {
  drawMode.value = !drawMode.value
  
  if (!drawMode.value && drawnPolygon) {
    const latlngs = drawnPolygon.getLatLngs()[0] || []
    if (latlngs.length < 3) {
      map.removeLayer(drawnPolygon)
      drawnPolygon = null
      airspaceForm.coordinates = []
      ElMessage.warning('请至少绘制3个点形成区域')
    } else {
      dialogType.value = 'add'
      dialogVisible.value = true
    }
  }
}

const handleDrawPolygon = () => {
  drawMode.value = true
  ElMessage.info('请在地图上点击绘制空域区域（至少3个点），完成后再次点击绘制按钮')
}

const handleClearSelection = () => {
  selectedZone.value = null
  if (polygonLayer) {
    map.removeLayer(polygonLayer)
    polygonLayer = null
  }
}

const handleZoomIn = () => {
  if (map) map.zoomIn()
}

const handleZoomOut = () => {
  if (map) map.zoomOut()
}

const handleResetView = () => {
  if (map) map.setView([39.9042, 116.4074], 12)
}

const loadZones = async () => {
  try {
    const response = await axios.get('/api/airspace')
    if (response.data && response.data.code === 200) {
      zones.value = response.data.data || []
      renderZones()
    }
  } catch (error) {
    console.error('加载空域数据失败:', error)
  }
}

const renderZones = () => {
  if (!map) return
  
  Object.values(zoneLayers).forEach(layer => {
    map.removeLayer(layer)
  })
  zoneLayers = {}

  zones.value.forEach(zone => {
    if (zone.geojson) {
      try {
        const geojson = typeof zone.geojson === 'string' ? JSON.parse(zone.geojson) : zone.geojson
        const color = getStatusColor(zone.applicationStatus)
        
        const layer = L.geoJSON(geojson, {
          style: {
            color: color,
            fillColor: color,
            fillOpacity: 0.3,
            weight: 2
          }
        }).addTo(map)
        
        layer.on('click', () => {
          selectZone(zone)
        })
        
        zoneLayers[zone.id] = layer
      } catch (e) {
        console.error('解析GeoJSON失败:', e)
      }
    }
  })
}

const selectZone = (zone) => {
  selectedZone.value = zone
  
  if (polygonLayer) {
    map.removeLayer(polygonLayer)
  }
  
  if (zone.geojson) {
    try {
      const geojson = typeof zone.geojson === 'string' ? JSON.parse(zone.geojson) : zone.geojson
      polygonLayer = L.geoJSON(geojson, {
        style: {
          color: '#409eff',
          fillColor: 'rgba(64, 158, 255, 0.3)',
          fillOpacity: 0.3,
          weight: 3,
          dashArray: '5,5'
        }
      }).addTo(map)
      
      map.fitBounds(polygonLayer.getBounds())
    } catch (e) {
      console.error('解析GeoJSON失败:', e)
    }
  }
}

const handleSave = async () => {
  if (!airspaceFormRef.value) return
  
  await airspaceFormRef.value.validate().then(async () => {
    const data = {
      name: airspaceForm.name,
      minAlt: airspaceForm.minAlt,
      maxAlt: airspaceForm.maxAlt,
      applicationStatus: airspaceForm.applicationStatus
    }
    
    if (airspaceForm.coordinates && airspaceForm.coordinates.length >= 3) {
      data.geojson = JSON.stringify({
        type: 'Polygon',
        coordinates: [airspaceForm.coordinates]
      })
    }
    
    let response
    if (dialogType.value === 'add') {
      response = await axios.post('/api/airspace', data)
    } else {
      response = await axios.put(`/api/airspace/${airspaceForm.id}`, data)
    }
    
    if (response.data && response.data.code === 200) {
      ElMessage.success(dialogType.value === 'add' ? '新增成功' : '修改成功')
      dialogVisible.value = false
      await loadZones()
    }
  }).catch(error => {
    ElMessage.error('表单验证失败')
  })
}

onMounted(() => {
  initMap()
})

onUnmounted(() => {
  if (map) {
    map.off('click', handleMapClick)
    map.remove()
  }
})
</script>

<style scoped>
.airspace-management {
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

.main-content {
  display: flex;
  gap: 20px;
  height: calc(100vh - 200px);
}

.panel-container {
  width: 320px;
  background: var(--card-bg);
  border-radius: 12px;
  box-shadow: var(--shadow);
  display: flex;
  flex-direction: column;
}

.panel-header {
  padding: 20px;
  border-bottom: 1px solid var(--border-color);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.panel-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: var(--text-primary);
}

.search-input {
  width: 150px;
}

.zone-list {
  flex: 1;
  overflow-y: auto;
  padding: 15px;
}

.zone-item {
  padding: 15px;
  background: var(--bg-color-secondary);
  border-radius: 8px;
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
}

.zone-item:hover {
  background: var(--card-bg-hover);
  transform: translateX(5px);
}

.zone-item.selected {
  border-left: 3px solid #409eff;
  background: rgba(64, 158, 255, 0.05);
}

.zone-info h4 {
  margin: 0 0 5px 0;
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
}

.zone-info p {
  margin: 0;
  font-size: 12px;
  color: var(--text-secondary);
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  color: var(--text-secondary);
}

.empty-state p {
  margin-top: 10px;
  font-size: 14px;
}

.map-container {
  flex: 1;
  background: var(--card-bg);
  border-radius: 12px;
  box-shadow: var(--shadow);
  position: relative;
  overflow: hidden;
  min-height: 400px;
}

.leaflet-map {
  width: 100%;
  height: 100%;
}

.map-toolbar {
  position: absolute;
  top: 15px;
  left: 15px;
  display: flex;
  gap: 8px;
  z-index: 100;
}

.map-toolbar :deep(.el-button) {
  background: rgba(255, 255, 255, 0.95);
  border: 1px solid var(--border-color);
  box-shadow: var(--shadow);
}

.map-toolbar :deep(.el-button.active) {
  background: #409eff;
  border-color: #409eff;
  color: #fff;
}

.map-legend {
  position: absolute;
  bottom: 15px;
  left: 15px;
  background: rgba(255, 255, 255, 0.95);
  padding: 12px 16px;
  border-radius: 8px;
  box-shadow: var(--shadow);
  display: flex;
  gap: 20px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #606266;
}

.legend-color {
  width: 12px;
  height: 12px;
  border-radius: 2px;
}

.legend-color.approved {
  background: #67c23a;
}

.legend-color.pending {
  background: #e6a23c;
}

.legend-color.rejected {
  background: #f56c6c;
}

:deep(.el-dialog__body) {
  padding: 20px;
}

:deep(.el-form-item) {
  margin-bottom: 20px;
}
</style>
