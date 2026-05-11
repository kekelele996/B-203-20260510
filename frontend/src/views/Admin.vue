<template>
  <div class="min-h-screen bg-gray-50 flex">
    <!-- Sidebar -->
    <div class="w-64 bg-teal-800 text-white flex-shrink-0 transition-all duration-300">
      <div class="p-6 text-2xl font-bold text-center border-b border-teal-700 flex items-center justify-center gap-2">
        <el-icon><Management /></el-icon>
        <span>管理后台</span>
      </div>
      <nav class="mt-6 px-4 space-y-2">
        <a 
          v-for="item in menuItems" 
          :key="item.key"
          @click="currentView = item.key"
          class="flex items-center gap-3 px-4 py-3 rounded-lg cursor-pointer transition-all duration-200 hover:bg-teal-700 hover:translate-x-1"
          :class="{ 'bg-teal-900 shadow-lg border-l-4 border-teal-400': currentView === item.key }"
        >
          <el-icon class="text-lg"><component :is="item.icon" /></el-icon>
          <span class="font-medium">{{ item.label }}</span>
        </a>
      </nav>
    </div>

    <!-- Main Content -->
    <div class="flex-1 flex flex-col overflow-hidden">
      <!-- Header -->
      <header class="bg-white shadow-sm px-8 py-4 flex justify-between items-center z-10">
        <h2 class="text-xl font-bold text-gray-800">{{ currentTitle }}</h2>
        <div class="flex items-center gap-4">
          <el-button type="primary" link @click="router.push('/?preview=1')">返回前台</el-button>
          <el-dropdown trigger="click">
            <div class="flex items-center gap-2 cursor-pointer hover:bg-gray-50 px-3 py-2 rounded-lg transition-colors">
              <el-avatar :size="36" class="bg-teal-100 text-teal-600">管</el-avatar>
              <span class="text-gray-700 font-medium">管理员</span>
              <el-icon><CaretBottom /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handleLogout" class="text-red-500">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <!-- Dashboard View -->
      <main v-if="currentView === 'dashboard'" class="flex-1 overflow-auto p-8">
        <!-- Stats Cards -->
        <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 mb-8">
          <div v-for="(stat, index) in statsCards" :key="index" class="bg-white rounded-xl p-6 shadow-sm border border-gray-100 hover:shadow-md transition-shadow animate-fade-in-up" :style="{ animationDelay: `${index * 0.1}s` }">
            <div class="flex justify-between items-start mb-4">
              <div class="p-3 rounded-lg" :class="stat.bgColor">
                <el-icon class="text-2xl" :class="stat.iconColor"><component :is="stat.icon" /></el-icon>
              </div>
              <span class="text-2xl font-bold text-gray-800">{{ stat.value }}</span>
            </div>
            <div class="text-gray-500 text-sm font-medium">{{ stat.label }}</div>
          </div>
        </div>

        <!-- Charts -->
        <div class="grid grid-cols-1 lg:grid-cols-2 gap-8 mb-8">
          <div class="bg-white p-6 rounded-xl shadow-sm border border-gray-100">
            <h3 class="text-lg font-bold text-gray-800 mb-6 flex items-center gap-2">
              <el-icon class="text-teal-500"><TrendCharts /></el-icon>
              访问趋势
            </h3>
            <div ref="visitChart" class="h-80 w-full"></div>
          </div>
          <div class="bg-white p-6 rounded-xl shadow-sm border border-gray-100">
            <h3 class="text-lg font-bold text-gray-800 mb-6 flex items-center gap-2">
              <el-icon class="text-orange-500"><PieChart /></el-icon>
              热门景点分布
            </h3>
            <div ref="categoryChart" class="h-80 w-full"></div>
          </div>
        </div>
      </main>

      <!-- Management Views -->
      <main v-else class="flex-1 overflow-auto p-8">
        <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-6 min-h-full flex flex-col">
          <!-- Toolbar -->
          <div class="flex justify-between items-center mb-6">
            <div class="flex gap-4">
              <el-input
                v-model="searchQuery"
                placeholder="搜索..."
                prefix-icon="Search"
                class="w-64"
                clearable
              />
              <el-button type="primary" icon="Plus" class="bg-teal-600 border-teal-600 hover:bg-teal-700" @click="openDialog()">新增</el-button>
            </div>
            <el-button icon="Refresh" circle @click="fetchList(currentType)" />
          </div>

          <!-- Table -->
          <el-table 
            v-loading="loading" 
            :data="filteredList" 
            style="width: 100%" 
            class="flex-1"
            :header-cell-style="{ background: '#f8fafc', color: '#475569', fontWeight: '600' }"
          >
            <!-- Dynamic Columns based on Type -->
            <el-table-column v-if="currentType === 'attractions'" prop="name" label="景点名称" min-width="120" align="center" header-align="center" />
            <el-table-column v-if="currentType === 'attractions'" prop="category" label="分类" width="100" align="center" header-align="center">
              <template #default="{ row }">
                <el-tag :type="getCategoryTag(row.category)" effect="light" round>{{ getCategoryLabelCN(row.category) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column v-if="currentType === 'attractions'" prop="rating" label="评分" width="100" align="center" header-align="center">
              <template #default="{ row }">
                <el-rate v-model="row.rating" disabled show-score text-color="#ff9900" />
              </template>
            </el-table-column>
            
            <el-table-column v-if="currentType === 'hotels'" prop="name" label="酒店名称" min-width="120" align="center" header-align="center" />
            <el-table-column v-if="currentType === 'hotels'" prop="location" label="位置" min-width="150" align="center" header-align="center" />
            <el-table-column v-if="currentType === 'hotels'" prop="category" label="分类" width="100" align="center" header-align="center">
              <template #default="{ row }">
                <el-tag type="info" effect="plain">{{ getHotelCategoryLabelCN(row.category) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column v-if="currentType === 'hotels'" prop="price" label="价格" width="100" align="center" header-align="center">
              <template #default="{ row }">
                <span class="text-orange-500 font-bold">{{ row.price }}</span>
              </template>
            </el-table-column>

            <el-table-column v-if="currentType === 'announcements'" prop="title" label="标题" min-width="200" align="center" header-align="center" />
            <el-table-column v-if="currentType === 'announcements'" prop="type" label="类型" width="100" align="center" header-align="center">
               <template #default="{ row }">
                <el-tag :type="getAnnouncementType(row.type)" effect="plain">{{ getAnnouncementLabelCN(row.type) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column v-if="currentType === 'announcements'" prop="date" label="发布日期" width="120" align="center" header-align="center" />

            <el-table-column v-if="currentType === 'users'" prop="username" label="用户名" min-width="120" align="center" header-align="center" />
            <el-table-column v-if="currentType === 'users'" prop="email" label="邮箱" min-width="180" align="center" header-align="center" />
            <el-table-column v-if="currentType === 'users'" prop="role" label="角色" width="100" align="center" header-align="center">
              <template #default="{ row }">
                <el-tag :type="getRoleType(row.role)">{{ getRoleLabelCN(row.role) }}</el-tag>
              </template>
            </el-table-column>

            <el-table-column v-if="currentType === 'bookings'" prop="id" label="订单号" width="80" align="center" header-align="center" />
            <el-table-column v-if="currentType === 'bookings'" prop="itemTitle" label="预订项目" min-width="150" align="center" header-align="center" />
            <el-table-column v-if="currentType === 'bookings'" prop="username" label="用户" width="120" align="center" header-align="center" />
            <el-table-column v-if="currentType === 'bookings'" prop="price" label="金额" width="100" align="center" header-align="center" />
            <el-table-column v-if="currentType === 'bookings'" prop="checkInDate" label="开始日期" width="120" align="center" header-align="center" />
            <el-table-column v-if="currentType === 'bookings'" prop="checkOutDate" label="结束日期" width="120" align="center" header-align="center" />
            <el-table-column v-if="currentType === 'bookings'" prop="status" label="状态" width="100" align="center" header-align="center">
              <template #default="{ row }">
                <el-tag :type="getStatusType(row.status)">{{ getStatusLabelCN(row.status) }}</el-tag>
              </template>
            </el-table-column>
            
            <el-table-column v-if="currentType === 'bookings'" prop="refundReason" label="退款原因" min-width="150" align="center" header-align="center">
              <template #default="{ row }">
                <span v-if="row.refundReason" class="text-gray-600 text-xs">{{ row.refundReason }}</span>
                <span v-else class="text-gray-400">-</span>
              </template>
            </el-table-column>

            <el-table-column label="操作" :width="currentType === 'bookings' ? 280 : 220" fixed="right" align="center" header-align="center">
              <template #default="scope">
                <div class="flex items-center justify-center gap-2 whitespace-nowrap">
                  <el-button v-if="currentType !== 'bookings'" link type="primary" size="small" @click="openDialog(scope.row)">编辑</el-button>
                  <el-button v-if="currentType === 'bookings' && scope.row.status === 'refund_pending'" link type="success" size="small" @click="openRefundReview(scope.row, 'approve')">通过退款</el-button>
                  <el-button v-if="currentType === 'bookings' && scope.row.status === 'refund_pending'" link type="warning" size="small" @click="openRefundReview(scope.row, 'reject')">拒绝退款</el-button>
                  <el-button link type="danger" size="small" @click="handleDelete(scope.row.id, currentType)">删除</el-button>
                  <el-button v-if="currentType === 'users'" link type="warning" size="small" @click="resetPassword(scope.row.id)">重置为123456</el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>

          <!-- Pagination -->
          <div class="mt-6 flex justify-end">
            <el-pagination background layout="prev, pager, next" :total="filteredList.length" :page-size="10" />
          </div>
        </div>
      </main>
    </div>

    <!-- Edit Dialog -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑' : '新增'" width="500px" destroy-on-close class="rounded-xl">
      <el-form :model="form" label-width="80px" class="mt-4">
        <template v-if="currentType === 'attractions'">
          <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
          <el-form-item label="分类">
            <el-select v-model="form.category" class="w-full">
              <el-option label="自然风景" value="Nature" />
              <el-option label="人文文化" value="Culture" />
              <el-option label="主题乐园" value="Theme" />
              <el-option label="博物馆" value="Museum" />
            </el-select>
          </el-form-item>
          <el-form-item label="描述"><el-input v-model="form.description" type="textarea" :rows="3" /></el-form-item>
          <el-form-item label="图片">
            <div class="flex gap-2 items-center">
              <el-input v-model="form.imageUrl" placeholder="图片URL" class="w-64" />
              <input type="file" @change="onImageChange" />
              <el-image v-if="form.imageUrl" :src="form.imageUrl" fit="cover" style="width:60px;height:40px;border-radius:6px" />
            </div>
          </el-form-item>
          <el-form-item label="价格"><el-input-number v-model="form.price" :min="0" class="w-full" /></el-form-item>
          <el-form-item label="评分"><el-rate v-model="form.rating" allow-half /></el-form-item>
        </template>
        
        <template v-else-if="currentType === 'hotels'">
          <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
          <el-form-item label="位置"><el-input v-model="form.location" /></el-form-item>
          <el-form-item label="分类">
            <el-select v-model="form.category" class="w-full">
              <el-option label="豪华度假" value="Luxury" />
              <el-option label="精品酒店" value="Boutique" />
              <el-option label="民宿" value="Homestay" />
              <el-option label="公寓" value="Apartment" />
              <el-option label="经济型" value="Budget" />
            </el-select>
          </el-form-item>
          <el-form-item label="图片">
            <div class="flex gap-2 items-center">
              <el-input v-model="form.imageUrl" placeholder="图片URL" class="w-64" />
              <input type="file" @change="onImageChange" />
              <el-image v-if="form.imageUrl" :src="form.imageUrl" fit="cover" style="width:60px;height:40px;border-radius:6px" />
            </div>
          </el-form-item>
          <el-form-item label="价格"><el-input-number v-model="form.price" :min="0" class="w-full" /></el-form-item>
          <el-form-item label="评分"><el-rate v-model="form.rating" allow-half /></el-form-item>
        </template>

        <template v-else-if="currentType === 'announcements'">
          <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
          <el-form-item label="类型">
            <el-select v-model="form.type" class="w-full">
              <el-option label="新闻资讯" value="news" />
              <el-option label="景区活动" value="activity" />
              <el-option label="维护通知" value="maintenance" />
            </el-select>
          </el-form-item>
          <el-form-item label="内容"><el-input v-model="form.content" type="textarea" :rows="4" /></el-form-item>
        </template>
        
        <template v-else-if="currentType === 'users'">
          <el-form-item label="用户名"><el-input v-model="form.username" /></el-form-item>
          <el-form-item label="邮箱">
            <div class="flex gap-2">
              <el-input v-model="form.email" />
              <el-button type="warning" plain @click="clearEmail">清空</el-button>
            </div>
          </el-form-item>
          <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
          <el-form-item label="密码"><el-input v-model="form.password" type="password" /></el-form-item>
        </template>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="loading" class="bg-teal-600 border-teal-600">确定</el-button>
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
    
    <el-dialog v-model="refundReviewVisible" :title="refundAction === 'approve' ? '通过退款申请' : '拒绝退款申请'" width="500px">
      <div class="space-y-4">
        <el-descriptions :column="1" border size="small">
          <el-descriptions-item label="订单编号">#{{ 20240000 + (pendingRefundBooking?.id || 0) }}</el-descriptions-item>
          <el-descriptions-item label="预订项目">{{ pendingRefundBooking?.itemTitle }}</el-descriptions-item>
          <el-descriptions-item label="申请用户">{{ pendingRefundBooking?.username }}</el-descriptions-item>
          <el-descriptions-item label="退款金额"><span class="text-orange-500 font-bold">¥ {{ pendingRefundBooking?.price }}</span></el-descriptions-item>
          <el-descriptions-item label="退款原因">{{ pendingRefundBooking?.refundReason }}</el-descriptions-item>
        </el-descriptions>
        <p v-if="refundAction === 'approve'" class="text-sm text-gray-500">
          确认通过该退款申请后，订单状态将变为「已退款」，该金额将从收入中扣除。
        </p>
        <p v-else class="text-sm text-gray-500">
          确认拒绝该退款申请后，订单状态将恢复为「已支付」。
        </p>
      </div>
      <template #footer>
        <el-button @click="refundReviewVisible = false">取消</el-button>
        <el-button :type="refundAction === 'approve' ? 'success' : 'warning'" @click="submitRefundReview">
          {{ refundAction === 'approve' ? '确认通过' : '确认拒绝' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script lang="ts" setup>
import { ref, computed, onMounted, nextTick, watch, shallowRef } from 'vue'
import { useRouter } from 'vue-router'
import { useUser } from '../store/user'
import * as echarts from 'echarts'
import request from '../utils/request'
import AppModal from '../components/AppModal.vue'
import {
  DataLine,
  Location,
  School,
  Bell,
  User,
  List,
  SwitchButton,
  Management,
  TrendCharts,
  PieChart,
  Search,
  Plus,
  Refresh,
  CaretBottom
} from '@element-plus/icons-vue'

// Error message extractor to show precise reasons
const getErrorMsg = (error: any) => {
  try {
    const data = error?.response?.data
    if (typeof data === 'string') return data
    if (data?.message) return data.message
    if (data?.error) return data.error
    const status = error?.response?.status
    const map: any = {
      400: '请求不合法',
      401: '未授权，请先登录',
      403: '无权限执行该操作',
      404: '资源不存在',
      500: '服务器错误，请稍后重试'
    }
    return map[status] || '操作失败'
  } catch {
    return '操作失败'
  }
}

const router = useRouter()
const { setUser } = useUser()
const currentView = ref('dashboard')
const visitChart = ref<HTMLElement | null>(null)
const categoryChart = ref<HTMLElement | null>(null)
const searchQuery = ref('')
const dialogVisible = ref(false)
const loading = ref(false)

watch(currentView, () => {
  searchQuery.value = ''
})
const form = ref<any>({})

// Stats Data
const statsData = ref({
  totalUsers: 0,
  todayOrders: 0,
  todayRevenue: 0,
  totalRevenue: 0,
  pendingRefunds: 0,
  newAttractions: 0
})

const menuItems = [
  { key: 'dashboard', label: '统计分析', icon: DataLine },
  { key: 'attractions', label: '景点管理', icon: Location },
  { key: 'hotels', label: '酒店管理', icon: School },
  { key: 'announcements', label: '公告管理', icon: Bell },
  { key: 'users', label: '用户管理', icon: User },
  { key: 'bookings', label: '订单管理', icon: List }
]

const statsCards = computed(() => [
  { label: '总用户数', value: statsData.value.totalUsers, icon: User, bgColor: 'bg-blue-100', iconColor: 'text-blue-600' },
  { label: '今日订单', value: statsData.value.todayOrders, icon: List, bgColor: 'bg-green-100', iconColor: 'text-green-600' },
  { label: '今日收入', value: `¥${statsData.value.todayRevenue}`, icon: TrendCharts, bgColor: 'bg-emerald-100', iconColor: 'text-emerald-600' },
  { label: '待退款申请', value: statsData.value.pendingRefunds, icon: Bell, bgColor: 'bg-amber-100', iconColor: 'text-amber-600' },
  { label: '总收入', value: `¥${statsData.value.totalRevenue}`, icon: TrendCharts, bgColor: 'bg-orange-100', iconColor: 'text-orange-600' },
  { label: '景点数量', value: statsData.value.newAttractions, icon: Location, bgColor: 'bg-purple-100', iconColor: 'text-purple-600' }
])

const currentTitle = computed(() => {
  return menuItems.find(i => i.key === currentView.value)?.label || 'Dashboard'
})

const currentType = computed(() => currentView.value === 'dashboard' ? 'attractions' : currentView.value)

const listData = ref<any[]>([])
const modalVisible = ref(false)
const modalTitle = ref('提示')
const modalMessage = ref('')
const modalType = ref<'success'|'error'|'warning'|'info'>('info')
const modalShowCancel = ref(false)
const pendingDelete = ref<{ id: number, endpoint: string } | null>(null)
const pendingReset = ref<number | null>(null)

const refundReviewVisible = ref(false)
const pendingRefundBooking = ref<any>(null)
const refundAction = ref<'approve' | 'reject' | null>(null)

const filteredList = computed(() => {
  if (!searchQuery.value) return listData.value
  const q = searchQuery.value.toLowerCase()
  return listData.value.filter(item => 
    JSON.stringify(item).toLowerCase().includes(q)
  )
})

// Auto-load list when switching view
watch(currentView, (v) => {
  const type = v === 'dashboard' ? 'attractions' : v
  fetchList(type)
})

// Helpers
const getCategoryTag = (c: string) => {
  const map: any = { Nature: 'success', Culture: 'warning', Theme: 'danger', Museum: 'info' }
  return map[c] || 'primary'
}

const getCategoryLabelCN = (c: string) => {
  const key = (c || '').toLowerCase()
  const map: any = { nature: '自然风景', culture: '人文文化', theme: '主题乐园', museum: '博物馆', history: '历史人文' }
  return map[key] || '其他'
}

const getAnnouncementType = (t: string) => {
  const map: any = { news: 'primary', activity: 'success', maintenance: 'warning' }
  return map[t] || 'info'
}

const getAnnouncementLabelCN = (t: string) => {
  const key = (t || '').toLowerCase()
  const map: any = { news: '新闻资讯', activity: '景区活动', maintenance: '维护通知' }
  return map[key] || '其他'
}

const getStatusType = (s: string) => {
  const map: any = { paid: 'success', confirmed: 'warning', pending: 'warning', cancelled: 'danger', refund_pending: 'warning', refunded: 'info' }
  return map[s] || 'info'
}
const getStatusLabelCN = (s: string) => {
  const key = (s || '').toLowerCase()
  const map: any = { paid: '已支付', confirmed: '已确认', pending: '待支付', cancelled: '已取消', refund_pending: '退款审核中', refunded: '已退款' }
  return map[key] || s
}

const getRoleType = (r: string) => {
  const key = (r || '').toUpperCase()
  const map: any = { ADMIN: 'danger', USER: 'info' }
  return map[key] || 'info'
}

const getRoleLabelCN = (r: string) => {
  const key = (r || '').toUpperCase()
  const map: any = { ADMIN: '管理员', USER: '用户' }
  return map[key] || '用户'
}
const getHotelCategoryLabelCN = (c: string) => {
  const key = (c || '').toLowerCase()
  const map: any = { luxury: '豪华度假', boutique: '精品酒店', homestay: '民宿', apartment: '公寓', budget: '经济型' }
  return map[key] || '酒店'
}
const normalizeEmail = (e: any) => {
  if (typeof e !== 'string') return null
  const t = e.trim().toLowerCase()
  return t ? t : null
}
const clearEmail = () => {
  form.value.email = ''
}
// Actions
const handleLogout = () => {
  localStorage.removeItem('token')
  setUser(null)
  router.push('/login')
}

const fetchList = async (type: string) => {
  if (type === 'dashboard') return
  loading.value = true
  try {
    const res: any = await request.get(`/${type}`)
    let data = Array.isArray(res) ? res : []
    if (type === 'announcements') {
      data = data.map((a: any) => ({
        id: a.id,
        title: a.title,
        content: a.content,
        type: a.category === 'News' ? 'news' : a.category === 'Activity' ? 'activity' : 'maintenance',
        date: a.publishTime
      }))
    } else if (type === 'bookings') {
      const usersRes: any = await request.get('/users').catch(() => [])
      const users = Array.isArray(usersRes) ? usersRes : []
      const userMap: Record<number, string> = {}
      users.forEach((u: any) => { if (u && typeof u.id === 'number') userMap[u.id] = u.username || `用户${u.id}` })
      data = data.map((b: any) => ({
        id: b.id,
        itemTitle: b.itemName,
        username: userMap[b.userId] || '',
        price: b.price,
        checkInDate: b.checkInDate,
        checkOutDate: b.checkOutDate,
        status: b.status,
        refundReason: b.refundReason,
        refundRequestTime: b.refundRequestTime
      }))
    }
    listData.value = data
  } catch (error) {
    console.error(error)
    listData.value = []
  } finally {
    loading.value = false
  }
}

const openDialog = (row?: any) => {
  if (row) {
    form.value = { ...row }
  } else {
    if (currentType.value === 'announcements') {
      form.value = { title: '', type: 'news', content: '' }
    } else if (currentType.value === 'users') {
      form.value = { username: '', email: '', phone: '', password: '123456' }
    } else if (currentType.value === 'attractions') {
      form.value = { name: '', category: 'Nature', description: '', imageUrl: '', price: 0, rating: 4 }
    } else if (currentType.value === 'hotels') {
      form.value = { name: '', location: '', category: 'Boutique', imageUrl: '', price: 0, rating: 4 }
    } else {
      form.value = {}
    }
  }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const endpoint = currentType.value
  // Basic Validation
  if (endpoint === 'attractions' || endpoint === 'hotels') {
    if (!form.value.name) {
      modalTitle.value = '校验失败'
      modalMessage.value = '名称不能为空'
      modalType.value = 'warning'
      modalVisible.value = true
      return
    }
  } else if (endpoint === 'announcements') {
    if (!form.value.title || !form.value.content) {
      modalTitle.value = '校验失败'
      modalMessage.value = '标题和内容不能为空'
      modalType.value = 'warning'
      modalVisible.value = true
      return
    }
  } else if (endpoint === 'users') {
    if (!form.value.username) {
       modalTitle.value = '校验失败'
       modalMessage.value = '用户名不能为空'
       modalType.value = 'warning'
       modalVisible.value = true
       return
    }
  }

  loading.value = true
  try {
    if (form.id) {
      let payload = { ...form.value }
      if (endpoint === 'users') {
        payload.email = normalizeEmail(payload.email)
      }
      await request.put(`/${endpoint}/${form.id}`, payload)
      modalTitle.value = '更新成功'
      modalMessage.value = '已保存变更'
      modalType.value = 'success'
      modalShowCancel.value = false
      modalVisible.value = true
    } else {
      let payload = form.value
      if (endpoint === 'announcements') {
        const type = (form.value.type || 'news').toLowerCase()
        const catMap: any = { news: 'News', activity: 'Activity', maintenance: 'Notification' }
        payload = {
          title: form.value.title,
          content: form.value.content,
          category: catMap[type]
        }
      } else if (endpoint === 'users') {
        payload = { ...form.value, email: normalizeEmail(form.value.email) }
      }
      await request.post(`/${endpoint}`, payload)
      if (endpoint === 'users') {
        modalTitle.value = '创建成功'
        modalMessage.value = '用户创建成功，默认密码为 123456'
        modalType.value = 'success'
        modalVisible.value = true
      } else {
        modalTitle.value = '创建成功'
        modalMessage.value = '资源已创建'
        modalType.value = 'success'
        modalShowCancel.value = false
        modalVisible.value = true
      }
    }
    dialogVisible.value = false
    fetchList(endpoint)
  } catch (error: any) {
    modalTitle.value = '操作失败'
    modalMessage.value = getErrorMsg(error)
    modalType.value = 'error'
    modalShowCancel.value = false
    modalVisible.value = true
  } finally {
    loading.value = false
  }
}

const onImageChange = async (e: Event) => {
  const input = e.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file) return
  const fd = new FormData()
  fd.append('file', file)
  try {
    const res: any = await request.post('/upload', fd)
    if (res?.url) {
      form.value.imageUrl = res.url
      modalTitle.value = '上传成功'
      modalMessage.value = '图片已上传并绑定'
      modalType.value = 'success'
      modalShowCancel.value = false
      modalVisible.value = true
    } else {
      modalTitle.value = '上传失败'
      modalMessage.value = '图片上传失败，请重试'
      modalType.value = 'error'
      modalShowCancel.value = false
      modalVisible.value = true
    }
  } catch (error) {
    modalTitle.value = '上传失败'
    modalMessage.value = '图片上传失败，请检查网络或文件格式'
    modalType.value = 'error'
    modalShowCancel.value = false
    modalVisible.value = true
  }
}

const handleDelete = (id: number, endpoint: string) => {
  modalTitle.value = '确认删除'
  modalMessage.value = '该操作不可恢复，是否继续？'
  modalType.value = 'warning'
  modalShowCancel.value = true
  pendingDelete.value = { id, endpoint }
  modalVisible.value = true
}

const onModalOk = async () => {
  if (pendingDelete.value) {
    try {
      await request.delete(`/${pendingDelete.value.endpoint}/${pendingDelete.value.id}`)
      modalTitle.value = '删除成功'
      modalMessage.value = '资源已删除'
      modalType.value = 'success'
      modalShowCancel.value = false
      modalVisible.value = true
      fetchList(pendingDelete.value.endpoint)
    } catch (error: any) {
      modalTitle.value = '删除失败'
      modalMessage.value = getErrorMsg(error)
      modalType.value = 'error'
      modalShowCancel.value = false
      modalVisible.value = true
    } finally {
      pendingDelete.value = null
      modalShowCancel.value = false
    }
  }
  if (pendingReset.value !== null) {
    try {
      await request.put(`/users/${pendingReset.value}`, { password: '123456' })
      modalTitle.value = '重置成功'
      modalMessage.value = '密码已重置为 123456'
      modalType.value = 'success'
      modalShowCancel.value = false
      modalVisible.value = true
    } catch (error: any) {
      modalTitle.value = '重置失败'
      modalMessage.value = getErrorMsg(error)
      modalType.value = 'error'
      modalShowCancel.value = false
      modalVisible.value = true
    } finally {
      pendingReset.value = null
      modalShowCancel.value = false
    }
  }
}
const onModalCancel = () => {
  pendingDelete.value = null
  pendingReset.value = null
  modalShowCancel.value = false
}

const resetPassword = (id: number) => {
  modalTitle.value = '重置密码'
  modalMessage.value = '确认将该用户密码重置为 123456 吗？'
  modalType.value = 'warning'
  modalShowCancel.value = true
  pendingReset.value = id
  modalVisible.value = true
}

const openRefundReview = (booking: any, action: 'approve' | 'reject') => {
  pendingRefundBooking.value = booking
  refundAction.value = action
  refundReviewVisible.value = true
}

const submitRefundReview = async () => {
  if (!pendingRefundBooking.value || !refundAction.value) return
  
  try {
    const endpoint = refundAction.value === 'approve' ? 'approve-refund' : 'reject-refund'
    await request.post(`/bookings/${pendingRefundBooking.value.id}/${endpoint}`, {})
    refundReviewVisible.value = false
    modalTitle.value = '操作成功'
    modalMessage.value = refundAction.value === 'approve' ? '退款已通过，订单状态已更新为已退款' : '退款已拒绝，订单状态恢复为已支付'
    modalType.value = 'success'
    modalShowCancel.value = false
    modalVisible.value = true
    fetchList('bookings')
    fetchStats()
  } catch (error: any) {
    modalTitle.value = '操作失败'
    modalMessage.value = getErrorMsg(error)
    modalType.value = 'error'
    modalShowCancel.value = false
    modalVisible.value = true
  }
}
// Charts & Stats
const fetchStats = async () => {
  try {
    const res: any = await request.get('/stats/summary')
    if (res) {
      statsData.value = {
        totalUsers: res.totalUsers || 0,
        todayOrders: res.todayOrders || 0,
        todayRevenue: res.todayRevenue || 0,
        totalRevenue: res.totalRevenue || 0,
        pendingRefunds: res.pendingRefunds || 0,
        newAttractions: res.newAttractions || 0
      }
    }
  } catch (error) {
    console.error('Fetch stats error:', error)
  }
}

const initCharts = async () => {
  if (!visitChart.value || !categoryChart.value) return

  try {
    // Fetch data from backend stats endpoints
    const [trendRes, catRes] = await Promise.all([
      request.get('/stats/visit-trend').catch(() => ({ dates: [], counts: [] })),
      request.get('/stats/attraction-category').catch(() => [])
    ]) as any

    // Visit Trend Chart
    const chart1 = echarts.init(visitChart.value)
    chart1.setOption({
      grid: { top: 30, right: 30, bottom: 30, left: 40, containLabel: true },
      xAxis: {
        type: 'category',
        data: trendRes.dates || [],
        axisLine: { lineStyle: { color: '#e2e8f0' } },
        axisLabel: { color: '#64748b' }
      },
      yAxis: {
        type: 'value',
        splitLine: { lineStyle: { type: 'dashed', color: '#f1f5f9' } }
      },
      series: [{
        data: trendRes.counts || [],
        type: 'line',
        smooth: true,
        color: '#3b82f6',
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(59, 130, 246, 0.3)' },
            { offset: 1, color: 'rgba(59, 130, 246, 0.05)' }
          ])
        }
      }],
      tooltip: { trigger: 'axis' }
    })

    // Category Chart
    const chart2 = echarts.init(categoryChart.value)
    chart2.setOption({
      tooltip: { trigger: 'item' },
      legend: { bottom: '0%', left: 'center' },
      series: [
        {
          name: '景点类型',
          type: 'pie',
          radius: ['40%', '70%'],
          center: ['50%', '45%'],
          itemStyle: {
            borderRadius: 8,
            borderColor: '#fff',
            borderWidth: 2
          },
          data: catRes || [],
          emphasis: { itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0, 0, 0, 0.5)' } }
        }
      ]
    })

    const resizeObserver = new ResizeObserver(() => {
      chart1.resize()
      chart2.resize()
    })
    resizeObserver.observe(visitChart.value)
    resizeObserver.observe(categoryChart.value)

  } catch (error) {
    console.error('Fetch chart data error:', error)
  }
}

onMounted(async () => {
  await nextTick()
  fetchStats()
  initCharts()
  fetchList('attractions')
})

</script>

<style scoped>
.animate-fade-in-up {
  animation: fadeInUp 0.5s ease-out backwards;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
</style>
