<template>
  <div class="min-h-screen bg-gray-50 flex items-center justify-center px-4">
    <div class="max-w-md w-full text-center">
      <div class="mb-8">
        <h1 class="text-9xl font-black text-teal-600/20">404</h1>
        <div class="mt-[-4rem]">
          <h2 class="text-3xl font-bold text-gray-900 mb-2">页面丢失了</h2>
          <p class="text-gray-500">抱歉，您访问的页面不存在或已被移除。</p>
        </div>
      </div>
      <div class="flex flex-col sm:flex-row gap-4 justify-center">
        <el-button type="primary" size="large" @click="router.push('/')" class="bg-teal-600 border-teal-600">返回首页</el-button>
        <el-button size="large" @click="router.back()">返回上一页</el-button>
      </div>
      <div class="mt-12">
        <img src="https://images.unsplash.com/photo-1578328819058-b69f3a3b0f6b?auto=format&fit=crop&w=400&q=80" alt="Not Found" class="rounded-2xl shadow-lg opacity-80" />
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
const router = useRouter()
</script>
