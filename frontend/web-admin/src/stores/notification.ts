import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { notificationApi, type Notification } from '@/api/notification'

export const useNotificationStore = defineStore('notification', () => {
  const notifications = ref<Notification[]>([])
  const unreadCount = ref(0)
  const loading = ref(false)
  const currentPage = ref(1)
  const total = ref(0)
  const activeFilter = ref<'all' | 'unread' | 'system'>('all')

  const filteredNotifications = computed(() => {
    if (activeFilter.value === 'unread') {
      return notifications.value.filter(n => !n.isRead)
    }
    if (activeFilter.value === 'system') {
      return notifications.value.filter(n => n.type === 'system')
    }
    return notifications.value
  })

  async function fetchNotifications() {
    loading.value = true
    try {
      const params: any = { page: currentPage.value, size: 20 }
      if (activeFilter.value === 'unread') {
        params.isRead = false
      }
      if (activeFilter.value === 'system') {
        params.type = 'system'
      }
      const result = await notificationApi.getList(params)
      notifications.value = result.list || []
      total.value = result.total
    } catch (e) {
      // Mock fallback
      notifications.value = [
        { id: 1, type: 'health_alert', title: 'Health Alert: High Blood Pressure', content: "Patient Zhang Wei's blood pressure exceeded 180/110 mmHg", isRead: false, createdAt: new Date(Date.now() - 300000).toISOString() },
        { id: 2, type: 'follow_up', title: 'Follow-up Reminder', content: '3 patients have follow-up tasks due today', isRead: false, createdAt: new Date(Date.now() - 1800000).toISOString() },
        { id: 3, type: 'lab_result', title: 'Lab Results Available', content: 'Blood test results for Li Ming have been processed', isRead: true, createdAt: new Date(Date.now() - 7200000).toISOString() },
        { id: 4, type: 'system', title: 'System Update', content: 'Platform maintenance scheduled for tonight 02:00-04:00', isRead: true, createdAt: new Date(Date.now() - 86400000).toISOString() }
      ]
      total.value = 4
    } finally {
      loading.value = false
    }
  }

  async function fetchUnreadCount() {
    try {
      unreadCount.value = await notificationApi.getUnreadCount()
    } catch {
      unreadCount.value = notifications.value.filter(n => !n.isRead).length
    }
  }

  async function markAsRead(id: number) {
    try {
      await notificationApi.markAsRead(id)
    } catch { /* ignore */ }
    const notif = notifications.value.find(n => n.id === id)
    if (notif) {
      notif.isRead = true
      unreadCount.value = Math.max(0, unreadCount.value - 1)
    }
  }

  async function markAllRead() {
    try {
      await notificationApi.markAllRead()
    } catch { /* ignore */ }
    notifications.value.forEach(n => { n.isRead = true })
    unreadCount.value = 0
  }

  function setFilter(filter: 'all' | 'unread' | 'system') {
    activeFilter.value = filter
  }

  return {
    notifications,
    unreadCount,
    loading,
    currentPage,
    total,
    activeFilter,
    filteredNotifications,
    fetchNotifications,
    fetchUnreadCount,
    markAsRead,
    markAllRead,
    setFilter
  }
})
