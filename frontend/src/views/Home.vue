<template>
  <div class="home">
    <!-- Hero Section -->
    <div class="relative h-[600px] flex items-center justify-center text-white" :style="{ backgroundImage: `url('https://images.unsplash.com/photo-1472214103451-9374bd1c798e?q=80&w=1920&auto=format&fit=crop')`, backgroundSize: 'cover', backgroundPosition: 'center' }">
      <div class="absolute inset-0 bg-black opacity-40"></div>
      <div class="relative z-10 text-center px-4">
        <h1 class="text-5xl md:text-6xl font-bold mb-6 animate-fade-in-down">探索世界的美</h1>
        <p class="text-xl md:text-2xl mb-8 animate-fade-in-up">开启您的梦幻之旅，发现不一样的风景</p>
        <el-button type="primary" size="large" class="animate-bounce" @click="goToAttractions">立即开始</el-button>
      </div>
    </div>

    <!-- Recommendations -->
    <div class="max-w-7xl mx-auto px-4 py-16">
      <h2 class="text-3xl font-bold text-center mb-8 text-gray-800">热门推荐</h2>
      <div class="flex justify-center gap-3 mb-8">
        <el-tag
          v-for="c in categoryOptions"
          :key="c.value"
          type="info"
          effect="plain"
          class="cursor-pointer hover:bg-teal-50 hover:text-teal-700"
          @click="goToCategory(c.value)"
        >
          {{ c.label }}
        </el-tag>
      </div>
      <div class="grid grid-cols-1 md:grid-cols-3 gap-8">
        <el-card v-for="item in displayedRecommendations" :key="item.id" :body-style="{ padding: '0px' }" class="hover:shadow-xl transition-shadow duration-300">
          <div class="relative h-48 bg-gray-200 overflow-hidden group">
            <img :src="item.imageUrl" class="w-full h-full object-cover transition-all duration-700 group-hover:scale-110" />
          </div>
          <div class="p-4">
            <h3 class="text-xl font-bold mb-2">{{ item.name }}</h3>
            <p class="text-gray-600 mb-4 line-clamp-2">{{ item.description }}</p>
            <div class="flex justify-between items-center">
              <span class="text-amber-500 font-bold">{{ item.price }}起</span>
              <el-button text class="text-teal-600 hover:text-teal-800" @click="viewDetails(item)">查看详情</el-button>
            </div>
          </div>
        </el-card>
      </div>
    </div>

    <!-- Latest Announcements -->
    <div class="max-w-7xl mx-auto px-4 pb-16">
      <div class="flex items-center justify-between mb-6">
        <h2 class="text-2xl font-bold text-gray-800">最新公告</h2>
        <el-button link type="primary" @click="router.push('/announcements')">查看全部</el-button>
      </div>
      <div class="grid grid-cols-1 md:grid-cols-3 gap-6">
        <el-card 
          v-for="a in latestAnnouncements" 
          :key="a.id" 
          class="hover:shadow-md transition-shadow duration-300 cursor-pointer"
          @click="openAnnouncement(a)"
        >
          <div class="flex items-center justify-between mb-3">
            <el-tag :type="getCategoryType(a.type)" effect="light">{{ getCategoryLabel(a.type) }}</el-tag>
            <span class="text-xs text-gray-400">{{ formatDate(a.date) }}</span>
          </div>
          <div class="font-bold text-gray-900 mb-2 line-clamp-1">{{ a.title }}</div>
          <div class="text-gray-600 text-sm line-clamp-2">{{ a.content }}</div>
        </el-card>
      </div>
      <div v-if="latestAnnouncements.length === 0" class="bg-white rounded-xl p-8 text-center text-gray-500">
        暂无公告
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
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import request from '../utils/request'
import AppModal from '../components/AppModal.vue'

const router = useRouter()
const recommendations = ref<any[]>([])
const latestAnnouncements = ref<any[]>([])
const modalVisible = ref(false)
const modalTitle = ref('提示')
const modalMessage = ref('')
const modalType = ref<'success'|'error'|'warning'|'info'>('error')
const selectedCategory = ref<string | null>(null)
const categoryOptions = ref([
  { label: '自然风景', value: 'Nature' },
  { label: '人文文化', value: 'Culture' },
  { label: '主题乐园', value: 'Theme' },
  { label: '博物馆', value: 'Museum' },
  { label: '历史人文', value: 'History' }
])

const goToAttractions = () => {
  router.push('/attractions')
}

const viewDetails = (item: any) => {
  if (!item || !item.id) return router.push('/attractions')
  router.push({ path: '/attractions', query: { id: String(item.id) } })
}
const goToCategory = (val: string) => {
  selectedCategory.value = val
  router.push({ path: '/attractions', query: { category: val } })
}

const displayedRecommendations = computed(() => {
  const list = Array.isArray(recommendations.value) ? recommendations.value : []
  if (!selectedCategory.value) return list.slice(0, 3)
  return list.filter((a: any) => (a.category || '').toLowerCase() === selectedCategory.value!.toLowerCase()).slice(0, 3)
})

const fetchRecommendations = async () => {
  try {
    const res: any = await request.get('/attractions')
    if (res && Array.isArray(res)) {
      recommendations.value = res.slice(0, 3)
    }
  } catch (error) {
    console.error('Fetch error:', error)
    modalTitle.value = '获取失败'
    modalMessage.value = '获取推荐数据失败，请稍后重试'
    modalType.value = 'error'
    modalVisible.value = true
  }
}

const getCategoryLabel = (type: string) => {
  const map: Record<string, string> = {
    news: '新闻资讯',
    activity: '景区活动',
    maintenance: '维护通知'
  }
  return map[type] || type
}
const getCategoryType = (type: string) => {
  const map: Record<string, string> = {
    news: 'primary',
    activity: 'success',
    maintenance: 'warning'
  }
  return map[type] || 'info'
}
const formatDate = (dateStr: string) => {
  return new Date(dateStr).toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric' })
}

const fetchAnnouncements = async () => {
  try {
    const res: any = await request.get('/announcements')
    if (Array.isArray(res)) {
      const mapped = res.map((a: any) => ({
        id: a.id,
        title: a.title,
        content: a.content,
        date: a.publishTime || a.date || new Date().toISOString(),
        type: a.category === 'News' ? 'news' : a.category === 'Activity' ? 'activity' : 'maintenance'
      }))
      latestAnnouncements.value = mapped.slice(0, 3)
    } else {
      latestAnnouncements.value = []
    }
  } catch (error) {
    console.error('Fetch announcements error:', error)
    modalTitle.value = '获取失败'
    modalMessage.value = '获取公告数据失败，请稍后重试'
    modalType.value = 'error'
    modalVisible.value = true
    latestAnnouncements.value = []
  }
}

const openAnnouncement = (a: any) => {
  router.push({ path: '/announcements', query: { id: String(a.id) } })
}

onMounted(() => {
  fetchRecommendations()
  fetchAnnouncements()
})
</script>

*** End of File
<style scoped>
.animate-fade-in-down {
  animation: fadeInDown 1s ease-out;
}
.animate-fade-in-up {
  animation: fadeInUp 1s ease-out;
}
@keyframes fadeInDown {
  from { opacity: 0; transform: translateY(-20px); }
  to { opacity: 1; transform: translateY(0); }
}
@keyframes fadeInUp {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}
</style>
