<template>
  <div class="min-h-screen bg-gray-50 pt-20 pb-12">
    <div class="container mx-auto px-6 max-w-4xl">
      <div class="bg-white rounded-2xl shadow-sm overflow-hidden" v-loading="loading">
        <div class="p-8 border-b border-gray-100">
          <h2 class="text-2xl font-bold text-gray-900">我的预订</h2>
          <p class="text-gray-500 mt-2">管理您的所有行程和订单</p>
        </div>

        <div v-if="!loading && bookings.length === 0" class="p-16 text-center">
          <el-empty description="暂无预订记录" />
          <router-link to="/attractions">
            <el-button type="primary" class="mt-4">去探索</el-button>
          </router-link>
        </div>

        <div v-else-if="!loading" class="space-y-4">
          <div
            v-for="booking in bookings"
            :key="booking.id"
            :class="[
              'p-6 rounded-xl border border-gray-100 bg-white hover:shadow-md transition-all',
              booking.itemType === 'hotel' ? 'border-l-4 border-indigo-400' : 'border-l-4 border-teal-400'
            ]"
          >
            <div class="flex justify-between items-start mb-4">
              <div class="flex items-center gap-3">
                <span :class="[
                  'px-3 py-1 rounded-full text-xs font-bold uppercase',
                  booking.itemType === 'hotel' ? 'bg-indigo-50 text-indigo-600' : 'bg-teal-50 text-teal-600'
                ]">
                  {{ booking.itemType === 'hotel' ? '酒店' : '景点' }}
                </span>
                <span class="text-sm text-gray-400">{{ booking.bookingTime }}</span>
              </div>
              <el-tag :type="getStatusType(booking.status)" effect="light" round class="font-bold">
                {{ getStatusLabelCN(booking.status) }}
              </el-tag>
            </div>
            <div v-if="booking.paidTime" class="text-xs text-gray-400 mb-2">
              支付时间：{{ booking.paidTime }}
            </div>
            <div v-if="booking.refundReason" class="text-xs text-gray-400 mb-2">
              退款原因：{{ booking.refundReason }}
            </div>
            <div v-if="booking.refundTime" class="text-xs text-gray-400 mb-2">
              退款时间：{{ booking.refundTime }}
            </div>

            <div class="flex justify-between items-center">
              <div>
                <h3 class="text-lg font-bold text-gray-900 mb-2">{{ booking.itemName }}</h3>
                <p class="text-sm text-gray-500">订单号: #{{ 20240000 + booking.id }}</p>
                <p class="text-sm text-gray-500 mt-1">
                  <span v-if="booking.itemType === 'hotel'">
                    入住: {{ booking.checkInDate || '未选择' }}，退房: {{ booking.checkOutDate || '未选择' }}
                  </span>
                  <span v-else>
                    游玩日期: {{ booking.checkInDate || '未选择' }}
                  </span>
                </p>
              </div>
              <div class="text-right">
                <div class="text-2xl font-bold text-gray-900">¥ {{ booking.price }}</div>
                <el-button 
                  v-if="booking.status === 'confirmed'"
                  type="primary"
                  class="mr-2 bg-teal-600 border-teal-600 hover:bg-teal-700"
                  @click="handlePay(booking)"
                >
                  去支付
                </el-button>
                <el-button 
                  v-if="booking.status === 'confirmed'"
                  type="text" 
                  class="text-red-500 hover:text-red-600" 
                  @click="handleCancel(booking.id)"
                >
                  取消订单
                </el-button>
                <el-button 
                  v-if="booking.status === 'paid'"
                  type="warning"
                  plain
                  @click="openRefundDialog(booking)"
                >
                  申请退款
                </el-button>
              </div>
            </div>
          </div>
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
      <el-dialog v-model="refundDialogVisible" title="申请退款" width="420px" destroy-on-close>
        <el-form label-width="80px">
          <el-form-item label="订单号">
            <span class="text-gray-600">#{{ 20240000 + (refundBooking?.id || 0) }}</span>
          </el-form-item>
          <el-form-item label="退款金额">
            <span class="text-orange-500 font-bold">¥ {{ refundBooking?.price || 0 }}</span>
          </el-form-item>
          <el-form-item label="退款原因">
            <el-input v-model="refundReason" type="textarea" :rows="3" placeholder="请填写退款原因" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="refundDialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="refundSubmitting" @click="submitRefund" class="bg-teal-600 border-teal-600 hover:bg-teal-700">提交申请</el-button>
        </template>
      </el-dialog>
    </div>
  </div>
</template>

<script lang="ts" setup>
import { ref, onMounted, onActivated } from 'vue'
import request from '../utils/request'
import { useUser } from '../store/user'
import AppModal from '../components/AppModal.vue'

const { user } = useUser()
const loading = ref(true)
const bookings = ref([])
const modalVisible = ref(false)
const modalTitle = ref('提示')
const modalMessage = ref('')
const modalType = ref<'success'|'error'|'warning'|'info'>('info')
const modalShowCancel = ref(false)
const pendingCancelId = ref<number | null>(null)
const refundDialogVisible = ref(false)
const refundBooking = ref<any>(null)
const refundReason = ref('')
const refundSubmitting = ref(false)

const getStatusType = (s: string) => {
  const key = (s || '').toLowerCase()
  const map: any = { paid: 'success', confirmed: 'warning', pending: 'warning', cancelled: 'danger', refund_pending: 'warning', refunded: 'info' }
  return map[key] || 'info'
}
const getStatusLabelCN = (s: string) => {
  const key = (s || '').toLowerCase()
  const map: any = { paid: '已支付', confirmed: '已确认', pending: '待支付', cancelled: '已取消', refund_pending: '退款审核中', refunded: '已退款' }
  return map[key] || s
}

const fetchBookings = async () => {
  if (!user.value) {
    loading.value = false
    return
  }
  loading.value = true
  try {
    const res: any = await request.get(`/bookings/user/${user.value.id}`)
    if (res && Array.isArray(res)) {
      bookings.value = res.reverse()
    } else {
      bookings.value = []
    }
  } catch (error) {
    console.error('Fetch bookings error:', error)
    modalTitle.value = '获取失败'
    modalMessage.value = '获取订单数据失败，请稍后重试'
    modalType.value = 'error'
    modalShowCancel.value = false
    modalVisible.value = true
    bookings.value = []
  } finally {
    loading.value = false
  }
}

const handleCancel = (id: number) => {
  modalTitle.value = '取消订单'
  modalMessage.value = '确定要取消这个订单吗？'
  modalType.value = 'warning'
  modalShowCancel.value = true
  pendingCancelId.value = id
  modalVisible.value = true
}
const onModalOk = async () => {
  if (pendingCancelId.value !== null) {
    try {
      await request.put(`/bookings/${pendingCancelId.value}`, { status: 'cancelled' })
      modalTitle.value = '已取消'
      modalMessage.value = '订单已取消'
      modalType.value = 'success'
      modalShowCancel.value = false
      modalVisible.value = true
      await fetchBookings()
    } catch (error) {
      const data = (error as any)?.response?.data
      const msg = typeof data === 'string' ? data : (data?.message || data?.error || '取消失败')
      modalTitle.value = '取消失败'
      modalMessage.value = msg
      modalType.value = 'error'
      modalShowCancel.value = false
      modalVisible.value = true
    } finally {
      pendingCancelId.value = null
      modalShowCancel.value = false
    }
  }
}
const onModalCancel = () => {
  pendingCancelId.value = null
  modalShowCancel.value = false
}

const openRefundDialog = (booking: any) => {
  refundBooking.value = booking
  refundReason.value = ''
  refundDialogVisible.value = true
}

const submitRefund = async () => {
  if (!refundReason.value.trim()) {
    modalTitle.value = '提示'
    modalMessage.value = '请填写退款原因'
    modalType.value = 'warning'
    modalShowCancel.value = false
    modalVisible.value = true
    return
  }
  refundSubmitting.value = true
  try {
    await request.post(`/bookings/${refundBooking.value.id}/refund`, { reason: refundReason.value.trim() })
    refundDialogVisible.value = false
    modalTitle.value = '申请已提交'
    modalMessage.value = '退款申请已提交，等待管理员审核'
    modalType.value = 'success'
    modalShowCancel.value = false
    modalVisible.value = true
    await fetchBookings()
  } catch (error) {
    const data = (error as any)?.response?.data
    const msg = typeof data === 'string' ? data : (data?.error || '退款申请失败')
    modalTitle.value = '申请失败'
    modalMessage.value = msg
    modalType.value = 'error'
    modalShowCancel.value = false
    modalVisible.value = true
  } finally {
    refundSubmitting.value = false
  }
}

const handlePay = async (booking: any) => {
  try {
    await request.put(`/bookings/${booking.id}`, { status: 'paid' })
    modalTitle.value = '支付成功'
    modalMessage.value = '状态已更新为已支付'
    modalType.value = 'success'
    modalShowCancel.value = false
    modalVisible.value = true
    await fetchBookings()
  } catch (error) {
    const data = (error as any)?.response?.data
    const msg = typeof data === 'string' ? data : (data?.message || data?.error || '支付失败')
    modalTitle.value = '支付失败'
    modalMessage.value = msg
    modalType.value = 'error'
    modalShowCancel.value = false
    modalVisible.value = true
  }
}

onMounted(() => {
  fetchBookings()
})
onActivated(() => {
  fetchBookings()
})
</script>

*** End of File
