<template>
  <teleport to="body">
    <transition name="toast-group">
      <div class="alert-notification-container">
        <alert-notification
          v-for="alert in alerts"
          :key="alert.id"
          :alert="alert"
          :duration="5000"
          @close="removeAlert(alert.id)"
          @click="handleAlertClick"
        />
      </div>
    </transition>
  </teleport>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import AlertNotification from './AlertNotification.vue'
import { getWebSocketClient } from '@/utils/websocket'
import type { WebSocketClient } from '@/utils/websocket'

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

const router = useRouter()
const alerts = ref<AlertData[]>([])
const maxVisible = 3

/**
 * 添加预警通知
 */
function addAlert(alert: AlertData) {
  // 限制同时显示的数量
  if (alerts.value.length >= maxVisible) {
    alerts.value.pop()
  }

  // 添加到开头
  alerts.value.unshift({
    ...alert,
    createdAt: alert.createdAt || new Date().toISOString()
  })

  // 浏览器通知（如果用户允许）
  if ('Notification' in window && Notification.permission === 'granted') {
    new Notification(alert.title || '新预警', {
      body: alert.message,
      icon: '/favicon.ico',
      tag: String(alert.id)
    })
  }
}

/**
 * 移除预警通知
 */
function removeAlert(id: string | number) {
  const index = alerts.value.findIndex(a => a.id === id)
  if (index > -1) {
    alerts.value.splice(index, 1)
  }
}

/**
 * 处理预警点击
 */
function handleAlertClick(alert: AlertData) {
  // 跳转到预警详情或患者详情
  if (alert.patientId) {
    router.push(`/patient/${alert.patientId}`)
  } else {
    router.push('/cdr/alerts')
  }
}

/**
 * 初始化WebSocket预警监听
 */
function initWebSocketListener(wsClient: WebSocketClient) {
  // 监听预警消息
  wsClient.on('alert', (data: any) => {
    addAlert({
      id: data.id || Date.now(),
      level: data.level || 'info',
      title: data.title,
      message: data.message || data.content,
      patientName: data.patientName,
      patientId: data.patientId,
      createdAt: data.createdAt || new Date().toISOString()
    })
  })

  // 监听预警列表批量推送
  wsClient.on('alert_batch', (data: any) => {
    if (Array.isArray(data.alerts)) {
      data.alerts.forEach((alert: any) => {
        addAlert({
          id: alert.id || Date.now() + Math.random(),
          level: alert.level || 'info',
          title: alert.title,
          message: alert.message || alert.content,
          patientName: alert.patientName,
          patientId: alert.patientId,
          createdAt: alert.createdAt || new Date().toISOString()
        })
      })
    }
  })
}

/**
 * 初始化浏览器通知权限
 */
async function initNotificationPermission() {
  if ('Notification' in window && Notification.permission === 'default') {
    try {
      await Notification.requestPermission()
    } catch (error) {
      console.warn('Failed to request notification permission:', error)
    }
  }
}

/**
 * 启动预警通知服务
 */
function start() {
  // 初始化浏览器通知权限
  initNotificationPermission()

  // 如果有WebSocket客户端，初始化监听
  const wsClient = getWebSocketClient()
  if (wsClient) {
    initWebSocketListener(wsClient)
  }
}

// 导出供外部使用
defineExpose({
  addAlert,
  removeAlert,
  start
})

// 自动启动
onMounted(() => {
  start()
})
</script>

<style scoped>
.alert-notification-container {
  position: fixed;
  top: 80px;
  right: 20px;
  z-index: 9999;
  display: flex;
  flex-direction: column;
  gap: 12px;
  pointer-events: none;
}

.alert-notification-container > * {
  pointer-events: auto;
}

.toast-group-enter-active,
.toast-group-leave-active {
  transition: all 0.3s ease;
}

.toast-group-enter-from,
.toast-group-leave-to {
  opacity: 0;
  transform: translateX(30px);
}

/* 移动端适配 */
@media (max-width: 768px) {
  .alert-notification-container {
    right: 10px;
    left: 10px;
  }
}
</style>
