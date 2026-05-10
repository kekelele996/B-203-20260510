<template>
  <div class="flex flex-col min-h-screen">
    <nav v-if="shouldShowNav" class="bg-white/80 backdrop-blur-md shadow-sm fixed w-full z-50 transition-all duration-300">
      <div class="container mx-auto px-4">
        <div class="flex justify-between h-16 items-center">
          <div class="flex items-center cursor-pointer" @click="$router.push('/')">
            <span class="text-2xl font-bold bg-clip-text text-transparent bg-gradient-to-r from-teal-500 to-emerald-600">
              旅游网站管理系统
            </span>
          </div>
          
          <div class="hidden md:flex space-x-8">
            <router-link to="/" class="nav-link">首页</router-link>
            <router-link to="/attractions" class="nav-link">景点</router-link>
            <router-link to="/hotels" class="nav-link">酒店</router-link>
            <router-link to="/announcements" class="nav-link">公告</router-link>
            <router-link v-if="user" to="/bookings" class="nav-link">我的预订</router-link>
          </div>

          <div class="flex items-center space-x-4">
            <template v-if="user">
              <span class="text-gray-600 font-medium">欢迎, {{ user.username }}</span>
              <a href="javascript:void(0)" class="nav-link" @click="handleLogout">退出</a>
            </template>
            <template v-else>
              <router-link to="/login" class="nav-link">登录</router-link>
              <router-link to="/register" class="nav-link">注册</router-link>
            </template>
          </div>
        </div>
      </div>
    </nav>

    <main class="flex-grow">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <keep-alive>
            <component :is="Component" />
          </keep-alive>
        </transition>
      </router-view>
    </main>

    <footer v-if="shouldShowNav" class="bg-gray-800 text-white py-8">
      <div class="container mx-auto px-4 text-center">
        <p>&copy; 2026 旅游网站管理系统. All rights reserved.</p>
      </div>
    </footer>
    <AppModal
      v-model="modalVisible"
      :title="modalTitle"
      :message="modalMessage"
      :type="modalType"
    />
  </div>
</template>

<script lang="ts" setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUser } from './store/user'
import AppModal from './components/AppModal.vue'

const route = useRoute()
const router = useRouter()
const { user, setUser } = useUser()

const shouldShowNav = computed(() => {
  return !route.meta.hideNav && !['/login', '/register'].includes(route.path)
})

const modalVisible = ref(false)
const modalTitle = ref('提示')
const modalMessage = ref('')
const modalType = ref<'success'|'error'|'warning'|'info'>('info')

const handleLogout = async () => {
  setUser(null)
  await router.replace('/login')
  modalTitle.value = '已退出登录'
  modalMessage.value = '您已安全退出'
  modalType.value = 'success'
  modalVisible.value = true
}
</script>

<style>
.nav-link {
  @apply text-gray-600 hover:text-teal-600 font-medium transition-colors duration-200;
}
.router-link-active {
  @apply text-teal-600 font-bold;
}
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
