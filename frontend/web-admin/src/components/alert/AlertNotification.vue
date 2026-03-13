<template>
  <teleport to="body">
    <transition name="notification">
      <div
        v-if="visible"
        class="alert-notification"
        :class="`alert-${alert.level}`"
        @click="handleClick"
      >
        <div class="notification-icon">
          <el-icon v-if="alert.level === 'critical'"><Warning /></el-icon>
          <el-icon v-else><Bell /></el-icon>
        </div>
        <div class="notification-content">
          <div class="notification-header">
            <span class="notification-title">{{ alert.title || $t('alert.newAlert') }}</span>
            <span class="notification-time">{{ formatTime(alert.createdAt) }}</span>
          </div>
          <div class="notification-message">{{ alert.message }}</div>
          <div v-if="alert.patientName" class="notification-patient">
            <el-icon><User /></el-icon>
            {{ alert.patientName }}
          </div>
        </div>
        <el-button
          class="notification-close"
          :icon="Close"
          circle
          size="small"
          @click.stop="handleClose"
        />
      </div>
    </transition>
  </teleport>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { Warning, Bell, User, Close } from '@element-plus/icons-vue'
import { getRelativeTime } from '@/utils/date'

interface AlertData {
  id: string | number
  level: 'critical' | 'warning' | 'info'
  title?: string
  message: string
  patientName?: string
  patientId?: string | number
  createdAt: string
  readAt?: string
}

const props = defineProps<{
  alert: AlertData
  duration?: number
}>()

const emit = defineEmits<{
  close: []
  click: [alert: AlertData]
}>()

const { t } = useI18n()
const router = useRouter()

const visible = ref(true)
const timer = ref<number | null>(null)

const levelClass = computed(() => `alert-${props.alert.level}`)

function formatTime(time: string): string {
  return getRelativeTime(time)
}

function handleClose() {
  visible.value = false
  emit('close')
}

function handleClick() {
  emit('click', props.alert)

  // 如果有患者ID，跳转到患者详情
  if (props.alert.patientId) {
    router.push(`/patient/${props.alert.patientId}`)
  }
}

// 自动关闭
if (props.duration && props.duration > 0) {
  timer.value = window.setTimeout(() => {
    handleClose()
  }, props.duration)
}

// 组件卸载时清除定时器
import { onBeforeUnmount } from 'vue'
onBeforeUnmount(() => {
  if (timer.value) {
    clearTimeout(timer.value)
  }
})
</script>

<style scoped>
.alert-notification {
  position: fixed;
  top: 80px;
  right: 20px;
  width: 360px;
  max-width: calc(100vw - 40px);
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
  display: flex;
  gap: 12px;
  padding: 16px;
  cursor: pointer;
  z-index: 9999;
  border-left: 4px solid #409EFF;
}

.alert-notification.alert-critical {
  border-left-color: #F56C6C;
  background: linear-gradient(135deg, #fef2f2 0%, #fff 100%);
}

.alert-notification.alert-warning {
  border-left-color: #E6A23C;
  background: linear-gradient(135deg, #fef9e7 0%, #fff 100%);
}

.alert-notification.alert-info {
  border-left-color: #409EFF;
  background: linear-gradient(135deg, #f0f9ff 0%, #fff 100%);
}

.notification-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.alert-critical .notification-icon {
  background: #FEE;
  color: #F56C6C;
}

.alert-warning .notification-icon {
  background: #FEF3CD;
  color: #E6A23C;
}

.alert-info .notification-icon {
  background: #E1F3FD;
  color: #409EFF;
}

.notification-content {
  flex: 1;
  min-width: 0;
}

.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.notification-title {
  font-weight: 600;
  font-size: 14px;
  color: #303133;
}

.notification-time {
  font-size: 12px;
  color: #909399;
}

.notification-message {
  font-size: 13px;
  color: #606266;
  line-height: 1.5;
  margin-bottom: 6px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.notification-patient {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #409EFF;
}

.notification-close {
  flex-shrink: 0;
  color: #909399;
}

.notification-close:hover {
  color: #606266;
}

/* 动画 */
.notification-enter-active {
  animation: slide-in 0.3s ease-out;
}

.notification-leave-active {
  animation: slide-out 0.3s ease-in;
}

@keyframes slide-in {
  from {
    transform: translateX(100%);
    opacity: 0;
  }
  to {
    transform: translateX(0);
    opacity: 1;
  }
}

@keyframes slide-out {
  from {
    transform: translateX(0);
    opacity: 1;
  }
  to {
    transform: translateX(100%);
    opacity: 0;
  }
}

/* 移动端适配 */
@media (max-width: 768px) {
  .alert-notification {
    right: 10px;
    left: 10px;
    width: auto;
  }
}
</style>
