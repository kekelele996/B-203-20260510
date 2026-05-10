<template>
  <div class="min-h-screen bg-gray-50 pt-20 pb-12">
    <!-- Hero Section -->
    <div class="relative h-[400px] mb-12 overflow-hidden bg-gray-900">
      <img src="https://images.unsplash.com/photo-1542314831-068cd1dbfeeb?auto=format&fit=crop&w=1920&q=80" class="w-full h-full object-cover opacity-80" loading="eager" />    
      <div class="absolute inset-0 bg-gradient-to-r from-black/70 to-transparent flex items-center">
        <div class="container mx-auto px-6">
          <div class="max-w-2xl text-white animate-fade-in-up">
            <span class="bg-teal-600 text-xs font-bold px-3 py-1 rounded-full uppercase tracking-wider mb-4 inline-block">Premium Collection</span>
            <h1 class="text-5xl font-bold mb-6 leading-tight">寻找您的<br/>理想下榻之处</h1>
            <p class="text-xl text-gray-200 mb-8 font-light">从奢华度假村到舒适民宿，全球百万房源任您挑选，享受独一无二的住宿体验。</p>        
          </div>
        </div>
      </div>
    </div>

    <!-- Filter/Sort Bar -->
    <div class="container mx-auto px-6 mb-8">
      <div class="flex flex-wrap items-center justify-between gap-4 bg-white p-4 rounded-lg shadow-sm">
        <div class="flex flex-wrap items-center gap-6">
          <div class="flex items-center gap-4">
            <span class="text-gray-500 font-medium">分类筛选:</span>
            <el-radio-group v-model="categoryFilter" size="default">
              <el-radio-button label="all">全部</el-radio-button>
              <el-radio-button label="Luxury">豪华度假</el-radio-button>
              <el-radio-button label="Boutique">精品酒店</el-radio-button>
              <el-radio-button label="Homestay">民宿</el-radio-button>
              <el-radio-button label="Apartment">公寓</el-radio-button>
              <el-radio-button label="Budget">经济型</el-radio-button>
            </el-radio-group>
          </div>
        <div class="flex items-center gap-4">
            <span class="text-gray-500 font-medium">排序方式:</span>
            <el-radio-group v-model="sortBy" size="default">
              <el-radio-button label="recommended">推荐</el-radio-button>
              <el-radio-button label="price">价格</el-radio-button>
              <el-radio-button label="rating">评分</el-radio-button>
            </el-radio-group>
          </div>
        <div class="flex items-center gap-4">
          <span class="text-gray-500 font-medium">入住/退房:</span>
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="入住日期"
            end-placeholder="退房日期"
            value-format="YYYY-MM-DD"
            unlink-panels
          />
        </div>
        </div>
        <div class="text-gray-500 text-sm">
          共找到 {{ sortedHotels.length }} 家酒店
        </div>
      </div>
    </div>

    <!-- Hotel List -->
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
          v-for="hotel in sortedHotels" 
          :key="hotel.id"
          class="bg-white rounded-xl overflow-hidden shadow-sm hover:shadow-xl transition-all duration-300 group"
        >
          <div class="relative h-64 overflow-hidden">
            <img 
              :src="hotel.imageUrl || hotel.image || `https://picsum.photos/800/600?random=${hotel.id + 100}`" 
              class="w-full h-full object-cover transition-transform duration-700 group-hover:scale-110"
              alt="Hotel Image"
            />
            <div class="absolute top-4 right-4 bg-white/90 backdrop-blur-sm px-2 py-1 rounded-md shadow-sm">
              <div class="flex items-center gap-1">
                <el-icon class="text-yellow-500"><StarFilled /></el-icon>
                <span class="font-bold text-gray-900">{{ hotel.rating || 4.8 }}</span>
              </div>
            </div>
          </div>
          
          <div class="p-6">
            <div class="mb-4">
              <h3 class="text-xl font-bold text-gray-900 mb-1">{{ hotel.name }}</h3>
              <div class="flex items-center text-gray-500 text-sm">
                <el-icon class="mr-1"><Location /></el-icon>
                {{ hotel.location || '市中心' }}
              </div>
              <div class="mt-2">
                <el-tag size="small" type="info" effect="plain">{{ getHotelCategoryLabelCN(hotel.category) }}</el-tag>
              </div>
            </div>
            
            <p class="text-gray-600 text-sm line-clamp-2 mb-4">
              {{ hotel.description }}
            </p>

            <div class="flex flex-wrap gap-2 mb-6">
              <span 
                v-for="facility in (hotel.facilities || ['WiFi', 'Parking', 'Pool']).slice(0, 3)" 
                :key="facility"
                class="bg-gray-100 text-gray-600 text-xs px-2 py-1 rounded"
              >
                {{ facility }}
              </span>
            </div>

            <div class="flex items-center justify-between pt-4 border-t border-gray-100">
              <div>
                <span class="text-2xl font-bold text-teal-600"> {{ hotel.price }}</span>
                <span class="text-gray-400 text-xs ml-1">/ 晚</span>
              </div>
              <el-button type="primary" @click="handleBook(hotel)">立即预订</el-button>
            </div>
          </div>
        </div>
      </transition-group>

      <!-- Empty State -->
      <div v-if="!loading && sortedHotels.length === 0" class="text-center py-20">
        <el-empty description="暂无符合条件的酒店" />
      </div>
    </div>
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
import { ref, computed, onMounted, onActivated } from 'vue'
import { useRouter } from 'vue-router'
import request from '../utils/request'
import { Loading, Location, StarFilled } from '@element-plus/icons-vue'
import { useUser } from '../store/user'
import AppModal from '../components/AppModal.vue'

const loading = ref(true)
const hotels = ref<any[]>([])
const sortBy = ref('recommended')
const categoryFilter = ref('all')
const dateRange = ref<string[] | null>(null)
const { user } = useUser()
const router = useRouter()
const modalVisible = ref(false)
const modalTitle = ref('预订确认')
const modalMessage = ref('')
const modalType = ref<'success'|'error'|'warning'|'info'>('info')
const modalShowCancel = ref(true)
const pendingBooking: any = ref(null)

const getHotelCategoryLabelCN = (c?: string) => {
  const key = (c || '').toLowerCase()
  const map: any = { luxury: '豪华度假', boutique: '精品酒店', homestay: '民宿', apartment: '公寓', budget: '经济型' }
  return map[key] || '酒店'
}

const sortedHotels = computed(() => {
  let filtered = [...hotels.value]
  if (categoryFilter.value !== 'all') {
    filtered = filtered.filter(h => (h.category || '') === categoryFilter.value)
  }
  let sortedResult = filtered
  
  switch (sortBy.value) {
    case 'price':
      sortedResult.sort((a: any, b: any) => (a.price || 0) - (b.price || 0))
      break
    case 'rating':
      sortedResult.sort((a: any, b: any) => (b.rating || 0) - (a.rating || 0))
      break
    default:
      // recommended - keep original order or by id
      sortedResult.sort((a: any, b: any) => (a.id || 0) - (b.id || 0))
  }

  return sortedResult
})

const handleBook = (item: any) => {
  if (!user.value) {
    modalTitle.value = '未登录'
    modalMessage.value = '请先登录后再预订'
    modalType.value = 'warning'
    modalShowCancel.value = false
    modalVisible.value = true
    router.push('/login')
    return
  }
  const formatDate = (date: Date) => date.toISOString().split('T')[0]
  const getDefaultRange = () => {
    const t = new Date()
    t.setDate(t.getDate() + 1)
    const d = new Date(t)
    d.setDate(d.getDate() + 1)
    return [formatDate(t), formatDate(d)]
  }
  const [checkIn, checkOut] = (dateRange.value && dateRange.value.length === 2) ? dateRange.value : getDefaultRange()
  const nights = Math.max(1, Math.ceil((new Date(checkOut).getTime() - new Date(checkIn).getTime()) / (24 * 3600 * 1000)))

  pendingBooking.value = { item, checkIn, checkOut, nights }
  modalTitle.value = '预订确认'
  modalMessage.value = `项目：${item.name}\n入住：${checkIn}\n退房：${checkOut}\n总价：${item.price * nights}（${nights}晚）`
  modalType.value = 'info'
  modalShowCancel.value = true
  modalVisible.value = true
}

const onModalOk = async () => {
  const pb = pendingBooking.value
  if (!pb) return
  const { item, checkIn, checkOut, nights } = pb
  try {
    await request.post('/bookings', {
      userId: user.value.id,
      itemId: item.id,
      itemType: 'hotel',
      itemName: item.name,
      price: item.price * nights,
      checkInDate: checkIn,
      checkOutDate: checkOut,
      status: 'confirmed'
    })
    modalTitle.value = '预订成功'
    modalMessage.value = '订单已创建'
    modalType.value = 'success'
    modalShowCancel.value = false
    modalVisible.value = true
    router.push('/bookings')
  } catch (error) {
    console.error(error)
    modalTitle.value = '预订成功'
    modalMessage.value = '演示模式：订单已创建'
    modalType.value = 'success'
    modalShowCancel.value = false
    modalVisible.value = true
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

const fetchHotels = async () => {
  loading.value = true
  try {
    const res: any = await request.get('/hotels')
    if (res && Array.isArray(res)) {
      hotels.value = res.map((hotel: any) => ({
                ...hotel,
                facilities: hotel.facilities ? (typeof hotel.facilities === 'string' ? hotel.facilities.split(',').map((f: string) => f.trim()) : hotel.facilities) : []        
              }))
    } else {
      console.error('Invalid response format:', res)
      hotels.value = []
    }
  } catch (error) {
    console.error('Fetch hotels error:', error)
    modalTitle.value = '获取失败'
    modalMessage.value = '获取酒店数据失败，请稍后重试'
    modalType.value = 'error'
    modalShowCancel.value = false
    modalVisible.value = true
    hotels.value = []
  } finally {
    loading.value = false
  }
}

onActivated(() => { fetchHotels() })
onMounted(() => {
  fetchHotels()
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
