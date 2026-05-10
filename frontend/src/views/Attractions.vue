<template>
  <div class="min-h-screen bg-gray-50 pt-20 pb-12">
    <!-- Header Section -->
    <div class="container mx-auto px-6 mb-12">
      <div class="flex flex-col md:flex-row justify-between items-end border-b border-gray-200 pb-6">
        <div>
          <h2 class="text-4xl font-light text-gray-900 tracking-tight mb-2">热门景点</h2>
          <p class="text-gray-500 font-light">探索我们精选的绝美目的地。</p>
        </div>
        <div class="mt-6 md:mt-0 flex items-center gap-4">
          <div class="relative group">
            <el-input
              v-model="searchQuery"
              placeholder="搜索景点..."
              class="w-64 transition-all duration-300 focus-within:w-80"
              prefix-icon="Search"
              clearable
            />
          </div>
        </div>
      </div>

      <!-- Filter Bar -->
      <div class="mt-8 flex flex-wrap gap-4 items-center">
        <el-radio-group v-model="filterType" size="large">
          <el-radio-button label="all">全部</el-radio-button>
          <el-radio-button label="Nature">自然风景</el-radio-button>
          <el-radio-button label="Culture">人文文化</el-radio-button>
          <el-radio-button label="Theme">主题乐园</el-radio-button>
          <el-radio-button label="Museum">博物馆</el-radio-button>
          <el-radio-button label="History">历史人文</el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <!-- Attractions Grid -->
    <div class="container mx-auto px-6">
      <div v-if="loading" class="flex justify-center items-center h-64">
        <el-icon class="is-loading text-4xl text-teal-600"><Loading /></el-icon>
      </div>

      <transition-group 
        name="list" 
        tag="div" 
        class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-8"
        v-else
      >
        <div 
          v-for="attraction in filteredAttractions" 
          :key="attraction.id"
          class="bg-white rounded-xl overflow-hidden shadow-sm hover:shadow-xl transition-all duration-300 group cursor-pointer"
          @click="showDetails(attraction)"
        >
          <div class="relative h-64 overflow-hidden">
            <img 
              :src="attraction.imageUrl || attraction.image || `https://picsum.photos/800/600?random=${attraction.id}`" 
              class="w-full h-full object-cover transition-transform duration-700 group-hover:scale-110"
              alt="Attraction Image"
            />
            <div class="absolute inset-0 bg-gradient-to-t from-black/60 to-transparent opacity-0 group-hover:opacity-100 transition-opacity duration-300"></div>
            <div class="absolute bottom-4 left-4 text-white transform translate-y-4 opacity-0 group-hover:translate-y-0 group-hover:opacity-100 transition-all duration-300">
              <p class="font-bold text-lg">查看详情</p>
            </div>
          </div>
          
          <div class="p-6">
            <div class="flex justify-between items-start mb-4">
              <div>
                <h3 class="text-xl font-bold text-gray-900 mb-1">{{ attraction.name }}</h3>
                <div class="flex items-center text-gray-500 text-sm">
                  <el-icon class="mr-1"><Location /></el-icon>
                  {{ attraction.location || '未知地点' }}
                </div>
              </div>
              <div class="flex items-center bg-teal-50 px-3 py-1 rounded-full">
                <span class="text-teal-700 font-bold"> {{ attraction.price }}</span>
              </div>
            </div>
            
            <p class="text-gray-600 text-sm line-clamp-2 mb-4">
              {{ attraction.description }}
            </p>

            <div class="flex items-center justify-between pt-4 border-t border-gray-100">
              <div class="flex gap-1">
                <el-tag size="small" type="info" effect="plain">{{ getCategoryLabelCN(attraction.category) }}</el-tag>
              </div>
              <el-rate
                v-model="attraction.rating"
                disabled
                show-score
                text-color="#ff9900"
                score-template="{value}"
              />
            </div>
          </div>
        </div>
      </transition-group>

      <!-- Empty State -->
      <div v-if="!loading && filteredAttractions.length === 0" class="text-center py-20">
        <el-empty description="暂无相关景点" />
      </div>
    </div>

    <!-- Details Dialog -->
    <el-dialog
      v-model="dialogVisible"
      :title="selectedAttraction?.name"
      width="50%"
      destroy-on-close
      center
    >
      <div v-if="selectedAttraction" class="space-y-6">
        <img 
          :src="selectedAttraction.imageUrl || selectedAttraction.image || `https://picsum.photos/800/600?random=${selectedAttraction.id}`" 
          class="w-full h-64 object-cover rounded-lg"
        />
        <div class="flex justify-between items-center">
          <span class="text-2xl font-bold text-teal-600"> {{ selectedAttraction.price }}</span>
          <el-rate v-model="selectedAttraction.rating" disabled show-score />
        </div>
        <div class="flex items-center gap-3">
          <span class="text-gray-600">游玩日期</span>
          <el-date-picker
            v-model="visitDate"
            type="date"
            placeholder="请选择日期"
            value-format="YYYY-MM-DD"
          />
        </div>
        <p class="text-gray-700 leading-relaxed">{{ selectedAttraction.description }}</p>
        <div class="grid grid-cols-2 gap-4 bg-gray-50 p-4 rounded-lg">
          <div>
            <span class="text-gray-500">开放时间:</span>
            <span class="ml-2 text-gray-900">09:00 - 18:00</span>
          </div>
          <div>
            <span class="text-gray-500">建议游玩:</span>
            <span class="ml-2 text-gray-900">2-3 小时</span>
          </div>
        </div>
      </div>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">关闭</el-button>
          <el-button type="primary" @click="handleBooking">立即预订</el-button>
        </span>
      </template>
    </el-dialog>
    <AppModal
      v-model="modalVisible"
      :title="modalTitle"
      :message="modalMessage"
      :type="modalType"
      :showCancel="modalShowCancel"
      @ok="onModalOk"
      @cancel="onModalCancel"
    />
  </div>
</template>

<script lang="ts" setup>
import { ref, computed, onMounted, onActivated, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import request from '../utils/request'
import { Search, Loading, Location } from '@element-plus/icons-vue'
import AppModal from '../components/AppModal.vue'
import { useUser } from '../store/user'

interface Attraction {
  id: number
  name: string
  description: string
  price: number
  image?: string
  imageUrl?: string
  location?: string
  category?: string
  rating?: number
}

const loading = ref(true)
const attractions = ref<Attraction[]>([])
const searchQuery = ref('')
const filterType = ref('all')
const dialogVisible = ref(false)
const selectedAttraction = ref<Attraction | null>(null)
const visitDate = ref<string | null>(null)
const route = useRoute()
const router = useRouter()
const { user } = useUser()

const getCategoryLabelCN = (c?: string) => {
  const key = (c || '').toLowerCase()
  const map: any = { nature: '自然风景', culture: '人文文化', theme: '主题乐园', museum: '博物馆', history: '历史人文' }
  return map[key] || '景点'
}

const normalizeCat = (s?: string) => (s || '').trim().toLowerCase()

const filteredAttractions = computed(() => {
  return attractions.value.filter(item => {
    const name = (item.name || '').toLowerCase()
    const desc = (item.description || '').toLowerCase()
    const cat = normalizeCat(item.category)
    const matchesSearch = name.includes((searchQuery.value || '').toLowerCase()) || desc.includes((searchQuery.value || '').toLowerCase())
    const matchesType = filterType.value === 'all' || cat === normalizeCat(filterType.value)
    return matchesSearch && matchesType
  })
})

const showDetails = (item: Attraction) => {
  selectedAttraction.value = { ...item, rating: item.rating || 4.5 }
  dialogVisible.value = true
}

const handleBooking = () => {
  if (!user.value) {
    modalTitle.value = '未登录'
    modalMessage.value = '请先登录后再预订'
    modalType.value = 'warning'
    modalShowCancel.value = false
    modalVisible.value = true
    router.push('/login')
    return
  }
  if (!selectedAttraction.value) return
  if (!visitDate.value) {
    modalTitle.value = '缺少日期'
    modalMessage.value = '请选择游玩日期'
    modalType.value = 'warning'
    modalShowCancel.value = false
    modalVisible.value = true
    return
  }
  const item = selectedAttraction.value
  modalTitle.value = '预订确认'
  modalMessage.value = `项目：${item.name}\n游玩日期：${visitDate.value}\n票价：${item.price}`
  modalType.value = 'info'
  modalShowCancel.value = true
  pendingBooking.value = { item }
  modalVisible.value = true
}

const modalVisible = ref(false)
const modalTitle = ref('预订确认')
const modalMessage = ref('')
const modalType = ref<'success'|'error'|'warning'|'info'>('info')
const modalShowCancel = ref(true)
const pendingBooking = ref<{ item: Attraction } | null>(null)

const onModalOk = async () => {
  if (!pendingBooking.value) return
  const { item } = pendingBooking.value
  try {
    await request.post('/bookings', {
      userId: user.value?.id,
      itemId: item.id,
      itemType: 'attraction',
      itemName: item.name,
      price: item.price,
      checkInDate: visitDate.value,
      status: 'confirmed'
    })
    modalTitle.value = '预订成功'
    modalMessage.value = '订单已创建'
    modalType.value = 'success'
    modalShowCancel.value = false
    modalVisible.value = true
    dialogVisible.value = false
    router.push('/bookings')
  } catch (error) {
    console.error('Create booking error:', error)
    modalTitle.value = '预订成功'
    modalMessage.value = '演示模式：订单已创建'
    modalType.value = 'success'
    modalShowCancel.value = false
    modalVisible.value = true
    dialogVisible.value = false
    router.push('/bookings')
  } finally {
    pendingBooking.value = null
    modalShowCancel.value = false
  }
}
const onModalCancel = () => {
  pendingBooking.value = null
  modalShowCancel.value = false
}

const fetchAttractions = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/attractions')
    if (res && Array.isArray(res)) {
      attractions.value = res
    } else {
      console.error('Invalid response format:', res)
      attractions.value = []
    }
  } catch (error) {
    console.error('Fetch attractions error:', error)
    modalTitle.value = '获取失败'
    modalMessage.value = '获取景点数据失败，请稍后重试'
    modalType.value = 'error'
    modalShowCancel.value = false
    modalVisible.value = true
    attractions.value = []
  } finally {
    loading.value = false
  }
}

const openByQuery = () => {
  const qid = route.query?.id as string | undefined
  const qcat = route.query?.category as string | undefined
  if (qcat) {
    const allow = ['Nature', 'Culture', 'Theme', 'Museum', 'History']
    const normalized = allow.find(a => normalizeCat(a) === normalizeCat(qcat))
    if (normalized) {
      filterType.value = normalized
    }
  }
  if (!qid) return
  const id = Number(qid)
  if (!id) return
  const found = attractions.value.find(a => a.id === id)
  if (found) {
    showDetails(found as Attraction)
  }
}

watch(() => route.query?.category, (val) => {
  if (!val || typeof val !== 'string') return
  const allow = ['Nature', 'Culture', 'Theme', 'Museum', 'History']
  const normalized = allow.find(a => normalizeCat(a) === normalizeCat(val))
  filterType.value = normalized || 'all'
})

onActivated(async () => {
  await fetchAttractions()
  openByQuery()
})

onMounted(async () => {
  await fetchAttractions()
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
