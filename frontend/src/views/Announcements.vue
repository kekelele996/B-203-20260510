<template>
  <div class="min-h-screen bg-gray-50 pt-20 pb-12">
    <!-- Header with Stats -->
    <div class="bg-white border-b border-gray-200 mb-12">
      <div class="container mx-auto px-6 py-12">
        <div class="flex flex-col md:flex-row justify-between items-center gap-8">
          <div>
            <h2 class="text-4xl font-bold text-gray-900 mb-4">最新公告</h2>
            <p class="text-gray-500 text-lg">实时获取景区最新动态、活动预告及重要通知</p>
          </div>
          <div class="flex gap-8">
            <div class="text-center px-6 border-r border-gray-100">
              <div class="text-3xl font-bold text-teal-600 mb-1">{{ stats.weeklyUpdates ?? 0 }}</div>
              <div class="text-xs text-gray-400 uppercase tracking-wider">本周新增</div>
            </div>
            <div class="text-center px-6 border-r border-gray-100">
              <div class="text-3xl font-bold text-blue-600 mb-1">{{ stats.upcomingActivities ?? 0 }}</div>
              <div class="text-xs text-gray-400 uppercase tracking-wider">活动进行中</div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Main Content -->
    <div class="container mx-auto px-6">
      <div v-if="loading" class="flex justify-center items-center h-64">
        <el-icon class="is-loading text-4xl text-teal-600"><Loading /></el-icon>
      </div>

      <div class="grid grid-cols-1 lg:grid-cols-4 gap-8" v-else>
        <!-- Categories Sidebar -->
        <div class="lg:col-span-1">
          <div class="bg-white rounded-xl shadow-sm p-6 sticky top-24">
            <h3 class="font-bold text-gray-900 mb-4 px-2">公告分类</h3>
            <div class="space-y-1">
              <button 
                v-for="cat in ['all', 'news', 'activity', 'maintenance']" 
                :key="cat"
                @click="filterType = cat"
                class="w-full text-left px-4 py-3 rounded-lg transition-colors duration-200 flex justify-between items-center"
                :class="filterType === cat ? 'bg-teal-50 text-teal-700 font-medium' : 'text-gray-600 hover:bg-gray-50'"
              >
                <span>{{ getCategoryLabel(cat) }}</span>
                <span class="text-xs bg-gray-100 text-gray-500 py-0.5 px-2 rounded-full" v-if="filterType !== cat">
                  {{ getCategoryCount(cat) }}
                </span>
              </button>
            </div>
          </div>
        </div>

        <!-- Announcements List -->
        <div class="lg:col-span-3 space-y-6">
          <transition-group name="list">
            <div 
              v-for="item in filteredAnnouncements" 
              :key="item.id"
              class="bg-white rounded-xl p-6 shadow-sm hover:shadow-md transition-shadow duration-300 border border-gray-100 cursor-pointer group"
              @click="showDetails(item)"
            >
              <div class="flex items-start justify-between mb-4">
                <div class="flex items-center gap-3">
                  <el-tag :type="getCategoryType(item.type)" effect="light" class="!rounded-full">
                    {{ getCategoryLabel(item.type) }}
                  </el-tag>
                  <span class="text-sm text-gray-400">{{ formatDate(item.date) }}</span>
                </div>
                <el-icon class="text-gray-300 group-hover:text-teal-600 transition-colors"><ArrowRight /></el-icon>
              </div>
              
              <h3 class="text-xl font-bold text-gray-900 mb-2 group-hover:text-teal-700 transition-colors">
                {{ item.title }}
              </h3>
              <p class="text-gray-600 line-clamp-2 leading-relaxed">
                {{ item.content }}
              </p>
            </div>
          </transition-group>

          <div v-if="filteredAnnouncements.length === 0" class="text-center py-20 bg-white rounded-xl shadow-sm">
            <el-empty description="暂无相关公告" />
          </div>
        </div>
      </div>
    </div>

    <!-- Details Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="selectedItem?.title"
      width="60%"
      destroy-on-close
      center
      class="rounded-2xl"
    >
      <div v-if="selectedItem" class="space-y-6">
        <div class="flex items-center gap-4 text-sm text-gray-500 border-b border-gray-100 pb-4">
          <el-tag :type="getCategoryType(selectedItem.type)" effect="dark" round>
            {{ getCategoryLabel(selectedItem.type) }}
          </el-tag>
          <span>发布于 {{ formatDate(selectedItem.date) }}</span>
        </div>
        <div class="prose prose-teal max-w-none text-gray-700 leading-loose">
          {{ selectedItem.content }}
        </div>
        <div v-if="selectedItem.image" class="rounded-xl overflow-hidden shadow-lg mt-6">
          <img :src="selectedItem.image" class="w-full object-cover" />
        </div>
      </div>
    </el-dialog>
    <AppModal
      v-model="modalVisible"
      :title="modalTitle"
      :message="modalMessage"
      :type="modalType"
    />
  </div>
</template>

<script lang="ts" setup>
import { ref, computed, onMounted, onActivated } from 'vue'
import { useRoute } from 'vue-router'
import request from '../utils/request'
import { Loading, ArrowRight } from '@element-plus/icons-vue'
import AppModal from '../components/AppModal.vue'

interface Announcement {
  id: number
  title: string
  content: string
  date: string
  type: string
  image?: string
}

const loading = ref(true)
const announcements = ref<Announcement[]>([])
const filterType = ref('all')
const dialogVisible = ref(false)
const selectedItem = ref<Announcement | null>(null)
const stats = ref<{weeklyUpdates?: number, upcomingActivities?: number, importantNotices?: number}>({})
const route = useRoute()
const modalVisible = ref(false)
const modalTitle = ref('提示')
const modalMessage = ref('')
const modalType = ref<'success'|'error'|'warning'|'info'>('error')

const getCategoryLabel = (type: string) => {
  const map: Record<string, string> = {
    all: '全部公告',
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

const getCategoryCount = (type: string) => {
  return announcements.value.filter(i => i.type === type).length
}

const formatDate = (dateStr: string) => {
  return new Date(dateStr).toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  })
}

const filteredAnnouncements = computed(() => {
  if (filterType.value === 'all') return announcements.value
  return announcements.value.filter(item => item.type === filterType.value)
})

const showDetails = (item: Announcement) => {
  selectedItem.value = item
  dialogVisible.value = true
}

const openByQuery = () => {
  const id = route.query?.id as string | undefined
  if (!id) return
  const found = announcements.value.find(a => String(a.id) === String(id))
  if (found) {
    showDetails(found)
  }
}

const fetchAnnouncements = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/announcements')
    if (res && Array.isArray(res)) {
      announcements.value = res.map((a: any) => ({
        id: a.id,
        title: a.title,
        content: a.content,
        date: a.publishTime || a.date || new Date().toISOString(),
        type: a.category === 'News' ? 'news' : a.category === 'Activity' ? 'activity' : 'maintenance',
        image: a.image || undefined
      }))
    } else {
      announcements.value = []
    }
  } catch (error) {
    console.error('Fetch announcements error:', error)
    modalTitle.value = '获取失败'
    modalMessage.value = '获取公告数据失败，请稍后重试'
    modalType.value = 'error'
    modalShowCancel.value = false
    modalVisible.value = true
    announcements.value = []
  } finally {
    loading.value = false
  }
}

const fetchStats = async () => {
  try {
    const res: any = await request.get('/stats/announcement-summary')
    if (res && typeof res === 'object') {
      stats.value = res
    }
  } catch (e) {
    // ignore
  }
}

onActivated(() => {
  fetchAnnouncements()
  openByQuery()
})

onMounted(() => {
  fetchAnnouncements()
  fetchStats()
  openByQuery()
})
</script>

*** End of File
<style scoped>
.list-move,
.list-enter-active,
.list-leave-active {
  transition: all 0.5s ease;
}

.list-enter-from,
.list-leave-to {
  opacity: 0;
  transform: translateY(30px);
}

.list-leave-active {
  position: absolute;
}
</style>
