<template>
  <div class="login-container">
    <div class="login-box">
      <div class="login-header">
        <div class="login-logo">
          <el-icon :size="40" :color="isDark ? '#409eff' : '#409eff'"><Cpu /></el-icon>
        </div>
        <h1 class="login-title">无人机管控系统</h1>
        <p class="login-subtitle">UAV Management System</p>
      </div>

      <div class="login-tabs">
        <div 
          class="tab-item" 
          :class="{ active: isLoginMode }"
          @click="isLoginMode = true"
        >
          登录
        </div>
        <div 
          class="tab-item" 
          :class="{ active: !isLoginMode }"
          @click="isLoginMode = false"
        >
          注册
        </div>
      </div>
      
      <el-form
        ref="loginFormRef"
        :model="loginForm"
        :rules="isLoginMode ? loginRulesForLogin : loginRulesForRegister"
        class="login-form"
      >
        <template v-if="!isLoginMode">
          <el-form-item prop="username">
            <el-input
              v-model="loginForm.username"
              placeholder="请输入用户名"
              size="large"
              prefix-icon="User"
              clearable
            />
          </el-form-item>
          
          <el-form-item prop="email">
            <el-input
              v-model="loginForm.email"
              placeholder="请输入邮箱"
              size="large"
              prefix-icon="Message"
              clearable
            />
          </el-form-item>
          
          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              size="large"
              prefix-icon="Lock"
              show-password
              clearable
            />
          </el-form-item>
          
          <el-form-item prop="confirmPassword">
            <el-input
              v-model="loginForm.confirmPassword"
              type="password"
              placeholder="请确认密码"
              size="large"
              prefix-icon="Lock"
              show-password
              clearable
            />
          </el-form-item>
        </template>
        
        <template v-else>
          <el-form-item prop="username">
            <el-input
              v-model="loginForm.username"
              placeholder="请输入用户名"
              size="large"
              prefix-icon="User"
              clearable
            />
          </el-form-item>
          
          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              size="large"
              prefix-icon="Lock"
              show-password
              clearable
            />
          </el-form-item>
          
          <el-form-item>
            <el-checkbox v-model="loginForm.remember">记住密码</el-checkbox>
          </el-form-item>
        </template>
        
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            :loading="loading"
            class="login-button"
            @click="handleSubmit"
            native-type="button"
          >
            {{ loading ? (isLoginMode ? '登录中...' : '注册中...') : (isLoginMode ? '登 录' : '注 册') }}
          </el-button>
        </el-form-item>
      </el-form>
      
      <div class="login-footer">
        <p v-if="isLoginMode">默认账号：admin / admin123</p>
        <p v-else>注册后请使用新账号登录</p>
      </div>
    </div>
    
    <div class="login-decoration">
      <div class="decoration-circle circle-1"></div>
      <div class="decoration-circle circle-2"></div>
      <div class="decoration-circle circle-3"></div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Cpu } from '@element-plus/icons-vue'
import axios from 'axios'

const router = useRouter()
const loginFormRef = ref(null)
const loading = ref(false)
const isLoginMode = ref(true)

const isDark = computed(() => {
  return document.documentElement.classList.contains('dark')
})

const loginForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  email: '',
  remember: false
})

const loginRulesForLogin = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为3-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ]
}

const loginRulesForRegister = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为3-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { 
      validator: (rule, value, callback) => {
        if (value !== loginForm.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入有效的邮箱地址', trigger: 'blur' }
  ]
}

const handleSubmit = async () => {
  console.log('handleSubmit called')
  console.log('Form ref:', loginFormRef.value)
  
  if (!loginFormRef.value) {
    console.error('Form reference is null')
    ElMessage.error('表单初始化失败，请刷新页面')
    return
  }
  
  loginFormRef.value.validate(async (valid) => {
    console.log('Validation result:', valid)
    if (valid) {
      loading.value = true
      
      try {
        if (isLoginMode.value) {
          await handleLogin()
        } else {
          await handleRegister()
        }
      } catch (error) {
        console.error('Submit error:', error)
        ElMessage.error('操作失败，请稍后重试')
      } finally {
        loading.value = false
      }
    } else {
      console.log('Form validation failed')
    }
  })
}

const handleLogin = async () => {
  console.log('handleLogin called with:', loginForm.username, loginForm.password)
  
  try {
    const response = await axios.post('/api/users/login', {
      username: loginForm.username,
      password: loginForm.password
    })
    
    console.log('Login response:', response)
    
    if (response.data && response.data.code === 200) {
      const data = response.data.data
      localStorage.setItem('token', data.token)
      localStorage.setItem('username', data.username)
      localStorage.setItem('userId', data.id)
      localStorage.setItem('role', data.role)
      
      ElMessage.success('登录成功，欢迎回来！')
      router.push('/home')
    } else {
      ElMessage.error(response.data?.message || '登录失败')
    }
  } catch (error) {
    console.error('Login error:', error)
    ElMessage.error(error.response?.data?.message || '登录失败，请检查网络连接')
  }
}

const handleRegister = async () => {
  console.log('handleRegister called')
  
  try {
    const response = await axios.post('/api/users/register', {
      username: loginForm.username,
      password: loginForm.password,
      email: loginForm.email
    })
    
    console.log('Register response:', response)
    
    if (response.data && response.data.code === 200) {
      ElMessage.success('注册成功，请登录！')
      isLoginMode.value = true
      loginForm.password = ''
      loginForm.confirmPassword = ''
      loginForm.email = ''
    } else {
      ElMessage.error(response.data?.message || '注册失败')
    }
  } catch (error) {
    console.error('Register error:', error)
    ElMessage.error(error.response?.data?.message || '注册失败，请检查网络连接')
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, var(--gradient-start) 0%, var(--gradient-end) 100%);
  position: relative;
  overflow: hidden;
}

.login-decoration {
  position: absolute;
  width: 100%;
  height: 100%;
  top: 0;
  left: 0;
  pointer-events: none;
  overflow: hidden;
}

.decoration-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  animation: float 6s ease-in-out infinite;
}

.circle-1 {
  width: 300px;
  height: 300px;
  top: -100px;
  right: -100px;
  animation-delay: 0s;
}

.circle-2 {
  width: 200px;
  height: 200px;
  bottom: -50px;
  left: -50px;
  animation-delay: 2s;
}

.circle-3 {
  width: 150px;
  height: 150px;
  top: 50%;
  left: 50%;
  animation-delay: 4s;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0) rotate(0deg);
  }
  50% {
    transform: translateY(-20px) rotate(180deg);
  }
}

.login-box {
  width: 440px;
  padding: 50px 40px;
  background: var(--card-bg);
  border-radius: 20px;
  box-shadow: 0 25px 80px rgba(0, 0, 0, 0.4);
  backdrop-filter: blur(10px);
  position: relative;
  z-index: 1;
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.login-logo {
  width: 80px;
  height: 80px;
  margin: 0 auto 20px;
  background: linear-gradient(135deg, var(--gradient-start) 0%, var(--gradient-end) 100%);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 10px 30px rgba(102, 126, 234, 0.4);
}

.login-title {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
  margin: 0 0 8px 0;
  letter-spacing: 2px;
}

.login-subtitle {
  font-size: 14px;
  color: var(--text-secondary);
  margin: 0;
  letter-spacing: 1px;
}

.login-tabs {
  display: flex;
  margin-bottom: 30px;
  border-bottom: 1px solid var(--border-color);
}

.tab-item {
  flex: 1;
  text-align: center;
  padding: 12px 0;
  font-size: 16px;
  font-weight: 500;
  color: var(--text-secondary);
  cursor: pointer;
  position: relative;
  transition: all 0.3s ease;
}

.tab-item:hover {
  color: var(--primary-color);
}

.tab-item.active {
  color: var(--primary-color);
}

.tab-item.active::after {
  content: '';
  position: absolute;
  bottom: -1px;
  left: 50%;
  transform: translateX(-50%);
  width: 60px;
  height: 3px;
  background: linear-gradient(135deg, var(--gradient-start) 0%, var(--gradient-end) 100%);
  border-radius: 2px;
}

.login-form {
  margin-top: 10px;
}

:deep(.el-input__wrapper) {
  padding: 12px 15px;
  border-radius: 8px;
  background: var(--bg-color-secondary);
  box-shadow: 0 0 0 1px var(--border-color);
  transition: all 0.3s ease;
}

:deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 1px var(--primary-color);
}

:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

:deep(.el-input__inner) {
  color: var(--text-primary);
  background: transparent;
}

:deep(.el-input__inner::placeholder) {
  color: var(--text-placeholder);
}

:deep(.el-input__prefix) {
  color: var(--text-secondary);
}

:deep(.el-form-item) {
  margin-bottom: 24px;
}

:deep(.el-checkbox__label) {
  color: var(--text-primary);
}

:deep(.el-checkbox__inner) {
  background: var(--bg-color-secondary);
  border-color: var(--border-color);
}

:deep(.el-checkbox.is-checked .el-checkbox__inner) {
  background: var(--primary-color);
  border-color: var(--primary-color);
}

.login-button {
  width: 100%;
  height: 48px;
  font-size: 16px;
  font-weight: 600;
  border-radius: 8px;
  background: linear-gradient(135deg, var(--gradient-start) 0%, var(--gradient-end) 100%);
  border: none;
  transition: all 0.3s ease;
}

.login-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 10px 30px rgba(102, 126, 234, 0.5);
}

.login-button:active {
  transform: translateY(0);
}

.login-footer {
  text-align: center;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid var(--border-color);
}

.login-footer p {
  font-size: 12px;
  color: var(--text-secondary);
  margin: 0;
}
</style>