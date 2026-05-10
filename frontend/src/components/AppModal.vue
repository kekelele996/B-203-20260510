<template>
  <el-dialog
    v-model="visible"
    :title="title"
    width="420px"
    destroy-on-close
    class="rounded-2xl app-modal"
    :close-on-click-modal="false"
    :show-close="true"
    center
  >
    <div class="space-y-3">
      <div class="flex items-start gap-3">
        <div class="p-2 rounded-xl" :class="badgeClass">
          <el-icon :class="iconClass"><component :is="icon" /></el-icon>
        </div>
        <div class="text-gray-700 leading-relaxed">
          {{ message }}
        </div>
      </div>
    </div>
    <template #footer>
      <div class="flex justify-end gap-2">
        <el-button v-if="showCancel" plain @click="handleCancel">取消</el-button>
        <el-button type="primary" class="bg-teal-600 border-teal-600" @click="handleOk">确定</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script lang="ts" setup>
import { computed } from 'vue'
import { CircleCheck, WarningFilled, CloseBold, InfoFilled } from '@element-plus/icons-vue'

const props = defineProps<{
  modelValue: boolean
  title?: string
  message?: string
  type?: 'success' | 'error' | 'warning' | 'info'
  showCancel?: boolean
}>()

const emit = defineEmits(['update:modelValue', 'ok', 'cancel'])

const visible = computed({
  get: () => props.modelValue,
  set: (val: boolean) => emit('update:modelValue', val)
})

const title = computed(() => props.title ?? '提示')
const message = computed(() => props.message ?? '')
const type = computed(() => props.type ?? 'info')
const showCancel = computed(() => props.showCancel ?? false)

const icon = computed(() => {
  switch (type.value) {
    case 'success': return CircleCheck
    case 'error': return CloseBold
    case 'warning': return WarningFilled
    default: return InfoFilled
  }
})
const iconClass = computed(() => {
  const map: any = { success: 'text-emerald-600', error: 'text-red-600', warning: 'text-amber-600', info: 'text-teal-600' }
  return `text-2xl ${map[type.value]}`
})
const badgeClass = computed(() => {
  const map: any = { success: 'bg-emerald-50', error: 'bg-red-50', warning: 'bg-amber-50', info: 'bg-teal-50' }
  return map[type.value]
})

const handleOk = () => {
  emit('ok')
  emit('update:modelValue', false)
}
const handleCancel = () => {
  emit('cancel')
  emit('update:modelValue', false)
}
</script>

<style scoped>
.app-modal :deep(.el-dialog__header) {
  font-weight: 700;
  color: #0f766e;
}
</style>
