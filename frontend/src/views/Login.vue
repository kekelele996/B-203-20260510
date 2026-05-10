<template>
  <div class="min-h-screen flex">
    <!-- Hero Section (Left) -->
    <div class="hidden lg:flex lg:w-1/2 relative bg-teal-900 text-white flex-col justify-center items-center overflow-hidden">
      <!-- Background Image with Overlay -->
      <div class="absolute inset-0 z-0">
        <img src="https://images.unsplash.com/photo-1501785888041-af3ef285b470?q=80&w=1000&auto=format&fit=crop" class="w-full h-full object-cover opacity-60" />
        <div class="absolute inset-0 bg-gradient-to-br from-teal-900/80 to-emerald-900/80 mix-blend-multiply"></div>
      </div>
      
      <!-- Content -->
      <div class="relative z-10 p-12 text-center max-w-lg">
        <div class="mb-8 animate-fade-in-down">
          <el-icon class="text-6xl mb-4"><Promotion /></el-icon>
          <h1 class="text-5xl font-bold mb-4 tracking-wide">探索世界</h1>
          <p class="text-xl text-teal-100 font-light">发现未知的精彩与美好</p>
        </div>
        
        <div class="space-y-6 text-left bg-white/10 backdrop-blur-sm p-8 rounded-xl border border-white/20 animate-fade-in-up">
          <div class="flex items-center space-x-4">
            <div class="bg-teal-500/20 p-2 rounded-lg"><el-icon class="text-2xl text-teal-300"><Compass /></el-icon></div>
            <div>
              <h3 class="font-bold text-lg">智能行程规划</h3>
              <p class="text-sm text-teal-100">为您量身定制的旅行路线</p>
            </div>
          </div>
          <div class="flex items-center space-x-4">
            <div class="bg-teal-500/20 p-2 rounded-lg"><el-icon class="text-2xl text-teal-300"><Picture /></el-icon></div>
            <div>
              <h3 class="font-bold text-lg">沉浸式体验</h3>
              <p class="text-sm text-teal-100">足不出户预览全球美景</p>
            </div>
          </div>
        </div>
      </div>
      
      <!-- Dynamic Decoration -->
      <div class="absolute -bottom-24 -left-24 w-64 h-64 bg-teal-500 rounded-full mix-blend-overlay filter blur-3xl opacity-30 animate-pulse"></div>
      <div class="absolute top-12 right-12 w-32 h-32 bg-emerald-400 rounded-full mix-blend-overlay filter blur-2xl opacity-20 animate-bounce-slow"></div>
    </div>

    <!-- Form Section (Right) -->
    <div class="w-full lg:w-1/2 flex items-center justify-center bg-gray-50 p-8">
      <div class="w-full max-w-md bg-white p-10 rounded-2xl shadow-xl">
        <div class="text-center mb-10">
          <div class="flex justify-center mb-4 lg:hidden">
            <el-icon class="text-4xl text-teal-600"><Promotion /></el-icon>
          </div>
          <h2 class="text-3xl font-bold text-gray-800 mb-2">欢迎回来</h2>
          <p class="text-gray-500">登录您的账号开启旅程</p>
        </div>

        <el-form :model="form" label-position="top" size="large">
          <el-form-item label="用户名">
            <el-input v-model="form.username" placeholder="请输入您的用户名" :prefix-icon="User" data-testid="username-input" />
          </el-form-item>
          
          <el-form-item label="密码">
            <el-input v-model="form.password" type="password" placeholder="请输入您的密码" :prefix-icon="Lock" show-password @keyup.enter="handleLogin" data-testid="password-input" />
          </el-form-item>

          <el-form-item label="登录身份">
             <el-radio-group v-model="form.type" data-testid="login-type-group">
               <el-radio label="user" data-testid="login-type-user">普通用户</el-radio>
               <el-radio label="admin" data-testid="login-type-admin">管理员</el-radio>
             </el-radio-group>
          </el-form-item>

          <div class="flex justify-between items-center mb-6 text-sm">
            <el-checkbox>记住我</el-checkbox>
          </div>

          <el-button type="primary" class="w-full !h-12 !text-lg !rounded-lg bg-gradient-to-r from-teal-500 to-emerald-600 border-none hover:opacity-90 transition-opacity" :loading="loading" @click="handleLogin" data-testid="login-btn">
            登录
          </el-button>
        </el-form>

        <div class="mt-8 text-center text-gray-500">
          还没有账号？ <router-link to="/register" class="text-teal-600 hover:text-teal-700 font-medium hover:underline">立即注册</router-link>
        </div>
      </div>
    </div>
    <AppModal
      v-model="modalVisible"
      :title="modalTitle"
      :message="modalMessage"
      :type="modalType"
    />
  </div>
</template>

<script lang="ts" setup>
import { reactive, ref, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import request from '../utils/request'
import { User, Lock, Promotion, Compass, Picture } from '@element-plus/icons-vue'
import { useUser } from '../store/user'
import AppModal from '../components/AppModal.vue'

const router = useRouter()
const route = useRoute()
const { setUser } = useUser()
const loading = ref(false)
const form = reactive({
  username: '',
  password: '',
  type: 'user'
})
const modalVisible = ref(false)
const modalTitle = ref('登录失败')
const modalMessage = ref('')
const modalType = ref<'success'|'error'|'warning'|'info'>('error')

// Auto-select admin type if username is 'admin'
watch(() => form.username, (newVal) => {
  if (newVal === 'admin') {
    form.type = 'admin'
  }
})

const showQueryMessage = () => {
  const msg = route.query?.msg as string | undefined
  const t = (route.query?.type as string | undefined)?.toLowerCase()
  if (msg) {
    modalTitle.value = t === 'error' ? '错误' : t === 'warning' ? '提示' : '消息'
    modalMessage.value = msg
    modalType.value = (t === 'error' || t === 'warning' || t === 'success' || t === 'info') ? (t as any) : 'info'
    modalVisible.value = true
  }
}

showQueryMessage()

watch(() => route.fullPath, () => {
  showQueryMessage()
})

const handleLogin = async () => {
  console.log('Login attempt:', form.username, form.password, form.type);
  if (!form.username || !form.password) {
    console.log('Validation failed: missing fields');
    modalTitle.value = '信息不完整'
    modalMessage.value = '请填写用户名与密码'
    modalType.value = 'warning'
    modalVisible.value = true
    return
  }
  
  loading.value = true
  try {
    console.log('Sending login request...');
    const res: any = await request.post('/auth/login', {
      username: form.username,
      password: form.password,
      type: form.type
    })
    console.log('Login response:', res);
    
    if (res) {
      // ElMessage.success('登录成功') // Prevent duplicate messages
      // Inject user type into the user object
      const userWithRole = { ...res, type: form.type }
      setUser(userWithRole)
      if (form.type === 'admin') {
        router.push('/admin')
      } else {
        router.push('/')
      }
    } else {
      modalTitle.value = '登录失败'
      modalMessage.value = '用户名或密码错误'
      modalType.value = 'error'
      modalVisible.value = true
    }
  } catch (error) {
    const data = (error as any)?.response?.data
    const msg = typeof data === 'string' ? data : (data?.message || data?.error || '登录失败')
    modalMessage.value = msg
    modalType.value = 'error'
    modalTitle.value = '登录失败'
    modalVisible.value = true
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.animate-bounce-slow {
  animation: bounce 3s infinite;
}
</style>
