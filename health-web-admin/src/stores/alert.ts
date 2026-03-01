import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { alertServiceApi, type Alert, AlertStatus, AlertSeverity, AlertType } from '@/api/alertService'
import { createAlertWebSocket, type WebSocketClient } from '@/utils/websocket'

export const useAlertStore = defineStore('alert', () => {
  // 状态
  const alerts = ref<Alert[]>([])
  const currentAlert = ref<Alert | null>(null)
  const statistics = ref<any>(null)
  const trend = ref<any>(null)
  const loading = ref(false)
  const wsConnected = ref(false)

  // 筛选条件
  const filters = ref({
    page: 1,
    size: 10,
    patientId: undefined as number | undefined,
    alertType: undefined as AlertType | undefined,
    severity: undefined as AlertSeverity | undefined,
    status: undefined as AlertStatus | undefined,
    assignedTo: undefined as number | undefined,
    startDate: undefined as string | undefined,
    endDate: undefined as string | undefined,
    keyword: undefined as string | undefined
  })

  // WebSocket客户端
  let wsClient: WebSocketClient | null = null

  // 计算属性
  const pendingAlerts = computed(() =>
    alerts.value.filter(a => a.status === AlertStatus.PENDING)
  )

  const criticalAlerts = computed(() =>
    alerts.value.filter(a => a.severity === AlertSeverity.CRITICAL)
  )

  const highSeverityAlerts = computed(() =>
    alerts.value.filter(a => a.severity === AlertSeverity.HIGH)
  )

  const unreadAlerts = computed(() =>
    alerts.value.filter(a => !a.readAt)
  )

  const alertCountByStatus = computed(() => {
    const counts: Record<AlertStatus, number> = {
      [AlertStatus.PENDING]: 0,
      [AlertStatus.PROCESSING]: 0,
      [AlertStatus.RESOLVED]: 0,
      [AlertStatus.IGNORED]: 0,
      [AlertStatus.REFERRED]: 0
    }
    alerts.value.forEach(alert => {
      if (alert.status) {
        counts[alert.status]++
      }
    })
    return counts
  })

  const alertCountBySeverity = computed(() => {
    const counts: Record<AlertSeverity, number> = {
      [AlertSeverity.LOW]: 0,
      [AlertSeverity.MEDIUM]: 0,
      [AlertSeverity.HIGH]: 0,
      [AlertSeverity.CRITICAL]: 0
    }
    alerts.value.forEach(alert => {
      if (alert.severity) {
        counts[alert.severity]++
      }
    })
    return counts
  })

  // Actions
  async function fetchAlerts(params?: typeof filters.value) {
    loading.value = true
    try {
      const response = await alertServiceApi.getAlerts({
        ...filters.value,
        ...params
      })
      alerts.value = response.records || []
      return response
    } catch (error) {
      console.error('获取预警列表失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  async function fetchAlert(id: number) {
    loading.value = true
    try {
      const alert = await alertServiceApi.getAlert(id)
      currentAlert.value = alert
      return alert
    } catch (error) {
      console.error('获取预警详情失败:', error)
      throw error
    } finally {
      loading.value = false
    }
  }

  async function createAlert(data: any) {
    try {
      const alert = await alertServiceApi.createAlert(data)
      alerts.value.unshift(alert)
      return alert
    } catch (error) {
      console.error('创建预警失败:', error)
      throw error
    }
  }

  async function updateAlert(id: number, data: any) {
    try {
      const alert = await alertServiceApi.updateAlert(id, data)
      const index = alerts.value.findIndex(a => a.id === id)
      if (index !== -1) {
        alerts.value[index] = alert
      }
      return alert
    } catch (error) {
      console.error('更新预警失败:', error)
      throw error
    }
  }

  async function deleteAlert(id: number) {
    try {
      await alertServiceApi.deleteAlert(id)
      alerts.value = alerts.value.filter(a => a.id !== id)
    } catch (error) {
      console.error('删除预警失败:', error)
      throw error
    }
  }

  async function batchUpdateStatus(alertIds: number[], status: AlertStatus) {
    try {
      await alertServiceApi.batchUpdateStatus(alertIds, status)
      // 更新本地状态
      alerts.value.forEach(alert => {
        if (alertIds.includes(alert.id)) {
          alert.status = status
        }
      })
    } catch (error) {
      console.error('批量更新状态失败:', error)
      throw error
    }
  }

  async function markAsRead(id: number) {
    try {
      await alertServiceApi.markAsRead(id)
      const alert = alerts.value.find(a => a.id === id)
      if (alert) {
        alert.readAt = new Date().toISOString()
      }
    } catch (error) {
      console.error('标记已读失败:', error)
      throw error
    }
  }

  async function markAllAsRead() {
    try {
      await alertServiceApi.markAllRead()
      alerts.value.forEach(alert => {
        if (!alert.readAt) {
          alert.readAt = new Date().toISOString()
        }
      })
    } catch (error) {
      console.error('标记全部已读失败:', error)
      throw error
    }
  }

  async function fetchStatistics(params?: any) {
    try {
      const stats = await alertServiceApi.getStatistics(params)
      statistics.value = stats
      return stats
    } catch (error) {
      console.error('获取统计数据失败:', error)
      throw error
    }
  }

  async function fetchTrend(days = 7) {
    try {
      const trendData = await alertServiceApi.getTrend({ days })
      trend.value = trendData
      return trendData
    } catch (error) {
      console.error('获取趋势数据失败:', error)
      throw error
    }
  }

  // WebSocket连接管理
  function connectWebSocket() {
    const token = localStorage.getItem('token') || undefined
    wsClient = createAlertWebSocket(token)

    wsClient.onStatusChange((status) => {
      wsConnected.value = status === 'connected'
    })

    // 监听新预警
    wsClient.on('alert.created', (data) => {
      console.log('新预警:', data)
      // 添加到列表顶部
      if (data.data) {
        alerts.value.unshift(data.data)
      }
    })

    // 监听预警更新
    wsClient.on('alert.updated', (data) => {
      console.log('预警更新:', data)
      if (data.data) {
        const index = alerts.value.findIndex(a => a.id === data.data.id)
        if (index !== -1) {
          alerts.value[index] = data.data
        }
      }
    })

    // 监听预警处理
    wsClient.on('alert.handled', (data) => {
      console.log('预警已处理:', data)
      if (data.data) {
        const index = alerts.value.findIndex(a => a.id === data.data.alertId)
        if (index !== -1 && data.data.status) {
          alerts.value[index].status = data.data.status
        }
      }
    })

    wsClient.connect().catch(error => {
      console.error('WebSocket连接失败:', error)
    })
  }

  function disconnectWebSocket() {
    if (wsClient) {
      wsClient.disconnect()
      wsClient = null
      wsConnected.value = false
    }
  }

  function setFilters(newFilters: Partial<typeof filters.value>) {
    filters.value = { ...filters.value, ...newFilters }
  }

  function resetFilters() {
    filters.value = {
      page: 1,
      size: 10,
      patientId: undefined,
      alertType: undefined,
      severity: undefined,
      status: undefined,
      assignedTo: undefined,
      startDate: undefined,
      endDate: undefined,
      keyword: undefined
    }
  }

  function clearCurrentAlert() {
    currentAlert.value = null
  }

  return {
    // 状态
    alerts,
    currentAlert,
    statistics,
    trend,
    loading,
    wsConnected,
    filters,

    // 计算属性
    pendingAlerts,
    criticalAlerts,
    highSeverityAlerts,
    unreadAlerts,
    alertCountByStatus,
    alertCountBySeverity,

    // 方法
    fetchAlerts,
    fetchAlert,
    createAlert,
    updateAlert,
    deleteAlert,
    batchUpdateStatus,
    markAsRead,
    markAllAsRead,
    fetchStatistics,
    fetchTrend,
    connectWebSocket,
    disconnectWebSocket,
    setFilters,
    resetFilters,
    clearCurrentAlert
  }
}, {
  persist: {
    key: 'health-alert',
    storage: localStorage,
    paths: ['filters']
  }
})
