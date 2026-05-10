<template>
  <div class="min-h-screen flex">
    <!-- Hero Section (Left) -->
    <div class="hidden lg:flex lg:w-1/2 relative bg-teal-900 text-white flex-col justify-center items-center overflow-hidden">
      <!-- Background Image with Overlay -->
      <div class="absolute inset-0 z-0">
        <img src="https://images.unsplash.com/photo-1506744038136-46273834b3fb?q=80&w=1000&auto=format&fit=crop" class="w-full h-full object-cover opacity-60" />
        <div class="absolute inset-0 bg-gradient-to-br from-teal-900/80 to-emerald-900/80 mix-blend-multiply"></div>
      </div>
      
      <!-- Content -->
      <div class="relative z-10 p-12 text-center max-w-lg">
        <div class="mb-8 animate-fade-in-down">
          <el-icon class="text-6xl mb-4"><Promotion /></el-icon>
          <h1 class="text-5xl font-bold mb-4 tracking-wide">加入我们</h1>
          <p class="text-xl text-teal-100 font-light">开启您的专属沉浸式旅程</p>
        </div>
        
        <div class="space-y-6 text-left bg-white/10 backdrop-blur-sm p-8 rounded-xl border border-white/20 animate-fade-in-up">
          <div class="flex items-center space-x-4">
            <div class="bg-teal-500/20 p-2 rounded-lg"><el-icon class="text-2xl text-teal-300"><Star /></el-icon></div>
            <div>
              <h3 class="font-bold text-lg">专属会员权益</h3>
              <p class="text-sm text-teal-100">享受独家折扣与优先预订权</p>
            </div>
          </div>
          <div class="flex items-center space-x-4">
            <div class="bg-teal-500/20 p-2 rounded-lg"><el-icon class="text-2xl text-teal-300"><Collection /></el-icon></div>
            <div>
              <h3 class="font-bold text-lg">个性化行程</h3>
              <p class="text-sm text-teal-100">收藏心仪景点，定制完美计划</p>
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
          <h2 class="text-3xl font-bold text-gray-800 mb-2">创建账号</h2>
          <p class="text-gray-500">已有账号？ <router-link to="/login" class="text-teal-600 hover:text-teal-700 font-medium hover:underline">立即登录</router-link></p>
        </div>

        <el-form :model="form" label-position="top" size="large">
          <el-form-item label="用户名">
            <el-input v-model="form.username" placeholder="请输入您的用户名" :prefix-icon="User" />
          </el-form-item>
          
          <el-form-item label="电子邮箱">
            <el-input v-model="form.email" placeholder="example@domain.com" :prefix-icon="Message" />
          </el-form-item>

          <el-form-item label="密码">
            <el-input v-model="form.password" type="password" placeholder="设置您的密码" :prefix-icon="Lock" show-password />
          </el-form-item>
          
          <el-form-item label="确认密码">
            <el-input v-model="form.confirmPassword" type="password" placeholder="再次输入密码" :prefix-icon="Lock" show-password />
          </el-form-item>

          <el-button type="primary" :loading="loading" class="w-full mt-4 !h-12 !text-lg !rounded-lg bg-gradient-to-r from-teal-500 to-emerald-600 border-none hover:opacity-90 transition-opacity" @click="handleRegister">
            立即注册
          </el-button>
        </el-form>

        <div class="mt-8 text-center text-sm text-gray-400">
          注册即代表您同意我们的 <a href="#" class="text-teal-600">服务条款</a> 和 <a href="#" class="text-teal-600">隐私政策</a>
        </div>
      </div>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { User, Lock, Message, Promotion, Star, Collection } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '../utils/request'

const router = useRouter()
const loading = ref(false)
const form = reactive({
  username: '',
  email: '',
  password: '',
  confirmPassword: ''
})

const handleRegister = async () => {
  if (!form.username || !form.password) {
    ElMessage.warning('请填写完整信息')
    return
  }
  if (form.password !== form.confirmPassword) {
    ElMessage.error('两次输入的密码不一致')
    return
  }
  
  loading.value = true
  try {
    await request.post('/auth/register', {
      username: form.username,
      email: form.email,
      password: form.password
    })
    
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (error) {
    const data = (error as any)?.response?.data
    const msg = typeof data === 'string' ? data : (data?.message || data?.error || '注册失败，请稍后重试')
    ElMessage.error(msg)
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
