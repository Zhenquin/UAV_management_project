<template>
  <div class="user-management">
    <div class="page-header">
      <div>
        <h1 class="page-title">用户管理</h1>
        <p class="page-desc">管理系统用户，分配角色和权限</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" size="large" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          添加用户
        </el-button>
        <el-button size="large" @click="handleExport">
          <el-icon><Download /></el-icon>
          导出数据
        </el-button>
      </div>
    </div>

    <div class="stats-row">
      <div class="stat-mini-card" v-for="stat in userStats" :key="stat.label">
        <div class="stat-mini-icon" :style="{ color: stat.color }">
          <el-icon :size="24"><component :is="stat.icon" /></el-icon>
        </div>
        <div class="stat-mini-info">
          <div class="stat-mini-value">{{ stat.value }}</div>
          <div class="stat-mini-label">{{ stat.label }}</div>
        </div>
      </div>
    </div>

    <div class="filter-container">
      <div class="filter-left">
        <el-input
          v-model="searchQuery"
          placeholder="搜索用户名或邮箱..."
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
          v-model="filterRole"
          placeholder="选择角色"
          size="large"
          style="width: 180px"
          clearable
        >
          <el-option label="全部角色" value="" />
          <el-option label="管理员" value="ADMIN" />
          <el-option label="企业用户" value="ENTERPRISE" />
        </el-select>
      </div>
      <div class="filter-right">
        <el-button size="large" @click="handleRefresh">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
    </div>

    <div class="table-container">
      <el-table
        :data="filteredUsers"
        stripe
        style="width: 100%"
        v-loading="tableLoading"
      >
        <el-table-column type="selection" width="50" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" min-width="120">
          <template #default="{ row }">
            <div class="user-cell">
              <el-avatar :size="40" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
                {{ row.username.charAt(0).toUpperCase() }}
              </el-avatar>
              <div class="user-info">
                <div class="username">{{ row.username }}</div>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="180" />
        <el-table-column prop="role" label="角色" width="120">
          <template #default="{ row }">
            <el-tag :type="getRoleTagType(row.role)" size="small">
              {{ getRoleLabel(row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleView(row)">
              <el-icon><View /></el-icon>
              查看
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
          :total="totalUsers"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogType === 'add' ? '添加用户' : '编辑用户'"
      width="500px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="userFormRef"
        :model="userForm"
        :rules="userRules"
        label-width="100px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="userForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="userForm.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="userForm.role" placeholder="请选择角色" style="width: 100%">
            <el-option label="管理员" value="ADMIN" />
            <el-option label="企业用户" value="ENTERPRISE" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="dialogType === 'add'" label="密码" prop="password">
          <el-input v-model="userForm.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="viewDialogVisible"
      title="用户详情"
      width="450px"
    >
      <div class="user-detail" v-if="currentUser">
        <div class="detail-header">
          <el-avatar :size="80" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); font-size: 32px;">
            {{ currentUser.username.charAt(0).toUpperCase() }}
          </el-avatar>
          <div class="detail-info">
            <h2>{{ currentUser.username }}</h2>
            <el-tag :type="getRoleTagType(currentUser.role)" size="small">
              {{ getRoleLabel(currentUser.role) }}
            </el-tag>
          </div>
        </div>
        <div class="detail-list">
          <div class="detail-item">
            <span class="detail-label">用户ID</span>
            <span class="detail-value">{{ currentUser.id }}</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">用户名</span>
            <span class="detail-value">{{ currentUser.username }}</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">邮箱</span>
            <span class="detail-value">{{ currentUser.email }}</span>
          </div>
          <div class="detail-item">
            <span class="detail-label">角色</span>
            <el-tag :type="getRoleTagType(currentUser.role)" size="small">
              {{ getRoleLabel(currentUser.role) }}
            </el-tag>
          </div>
          <div class="detail-item">
            <span class="detail-label">创建时间</span>
            <span class="detail-value">{{ currentUser.createTime }}</span>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import axios from 'axios'
import {
  Plus,
  Download,
  Search,
  Refresh,
  View,
  Edit,
  Delete,
  User,
  UserFilled,
  Avatar
} from '@element-plus/icons-vue'

const searchQuery = ref('')
const filterRole = ref('')
const tableLoading = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const totalUsers = ref(0)
const dialogVisible = ref(false)
const viewDialogVisible = ref(false)
const dialogType = ref('add')
const userFormRef = ref(null)
const currentUser = ref(null)

const userForm = reactive({
  id: null,
  username: '',
  email: '',
  role: '',
  password: ''
})

const userRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为3-20个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择角色', trigger: 'change' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少为6个字符', trigger: 'blur' }
  ]
}

const users = ref([])

const userStats = computed(() => {
  const adminCount = users.value.filter(u => u.role === 'ADMIN').length
  const enterpriseCount = users.value.filter(u => u.role === 'ENTERPRISE').length
  return [
    { label: '总用户数', value: users.value.length, icon: User, color: '#409eff' },
    { label: '管理员', value: adminCount, icon: UserFilled, color: '#f56c6c' },
    { label: '企业用户', value: enterpriseCount, icon: User, color: '#67c23a' },
    { label: '活跃用户', value: users.value.length, icon: Avatar, color: '#e6a23c' }
  ]
})

const filteredUsers = computed(() => {
  let result = users.value
  
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(user => 
      user.username.toLowerCase().includes(query) ||
      user.email.toLowerCase().includes(query)
    )
  }
  
  if (filterRole.value) {
    result = result.filter(user => user.role === filterRole.value)
  }
  
  return result
})

const getRoleLabel = (role) => {
  const labels = {
    ADMIN: '管理员',
    ENTERPRISE: '企业用户'
  }
  return labels[role] || role
}

const getRoleTagType = (role) => {
  const types = {
    ADMIN: 'danger',
    ENTERPRISE: 'success'
  }
  return types[role] || ''
}

const fetchUsers = async () => {
  tableLoading.value = true
  try {
    const response = await axios.get('/api/users', {
      params: {
        page: currentPage.value,
        size: pageSize.value
      }
    })
    if (response.data && response.data.code === 200) {
      users.value = response.data.data || []
      totalUsers.value = response.data.total || users.value.length
    }
  } catch (error) {
    console.error('获取用户列表失败:', error)
    ElMessage.error('获取用户列表失败')
  } finally {
    tableLoading.value = false
  }
}

const handleSearch = () => {
  currentPage.value = 1
}

const handleAdd = () => {
  dialogType.value = 'add'
  Object.keys(userForm).forEach(key => {
    userForm[key] = ''
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogType.value = 'edit'
  Object.assign(userForm, row)
  dialogVisible.value = true
}

const handleView = (row) => {
  currentUser.value = row
  viewDialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除用户 "${row.username}" 吗？此操作不可恢复。`,
      '删除确认',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    await axios.delete(`/api/users/${row.id}`)
    ElMessage.success('用户删除成功')
    await fetchUsers()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const handleSubmit = async () => {
  if (!userFormRef.value) return
  
  await userFormRef.value.validate(async (valid) => {
    if (valid) {
      try {
        if (dialogType.value === 'add') {
          await axios.post('/api/users/register', {
            username: userForm.username,
            password: userForm.password,
            email: userForm.email,
            role: userForm.role
          })
          ElMessage.success('用户添加成功')
        } else {
          await axios.put(`/api/users/${userForm.id}`, {
            username: userForm.username,
            email: userForm.email,
            role: userForm.role
          })
          ElMessage.success('用户信息更新成功')
        }
        dialogVisible.value = false
        await fetchUsers()
      } catch (error) {
        ElMessage.error(error.response?.data?.message || '操作失败')
      }
    }
  })
}

const handleExport = () => {
  ElMessage.info('数据导出功能开发中...')
}

const handleRefresh = () => {
  currentPage.value = 1
  fetchUsers()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
}

const handleCurrentChange = (val) => {
  currentPage.value = val
}

onMounted(() => {
  fetchUsers()
})
</script>

<style scoped>
.user-management {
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

.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 25px;
}

.stat-mini-card {
  background: var(--card-bg);
  padding: 20px;
  border-radius: 12px;
  box-shadow: var(--shadow);
  display: flex;
  align-items: center;
  gap: 16px;
  transition: all 0.3s ease;
}

.stat-mini-card:hover {
  transform: translateY(-3px);
  box-shadow: var(--shadow-dark);
}

.stat-mini-icon {
  width: 50px;
  height: 50px;
  background: rgba(64, 158, 255, 0.1);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-mini-value {
  font-size: 24px;
  font-weight: 700;
  color: var(--text-primary);
}

.stat-mini-label {
  font-size: 13px;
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

.table-container {
  background: var(--card-bg);
  padding: 24px;
  border-radius: 12px;
  box-shadow: var(--shadow);
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-info {
  display: flex;
  flex-direction: column;
}

.username {
  font-weight: 600;
  color: var(--text-primary);
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.user-detail {
  padding: 10px 0;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid var(--border-color);
  margin-bottom: 20px;
}

.detail-info h2 {
  margin: 0 0 10px 0;
  font-size: 20px;
  color: var(--text-primary);
}

.detail-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.detail-item {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px dashed var(--border-color-light);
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

@media (max-width: 1200px) {
  .stats-row {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .filter-container {
    flex-direction: column;
    gap: 15px;
  }
  
  .filter-left {
    flex-wrap: wrap;
  }
}
</style>