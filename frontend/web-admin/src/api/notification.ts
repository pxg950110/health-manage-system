import apiClient from './client'

export interface Notification {
  id: number
  type: 'health_alert' | 'follow_up' | 'system' | 'lab_result'
  title: string
  content: string
  isRead: boolean
  createdAt: string
  extra?: Record<string, any>
}

export interface NotificationPage {
  list: Notification[]
  total: number
  page: number
  size: number
}

export const notificationApi = {
  getList(params: { page: number; size: number; type?: string; isRead?: boolean }) {
    return apiClient.get<any, NotificationPage>('/support/notifications', { params })
  },

  getUnreadCount() {
    return apiClient.get<any, number>('/support/notifications/unread-count')
  },

  markAsRead(id: number) {
    return apiClient.put(`/support/notifications/${id}/read`)
  },

  markAllRead() {
    return apiClient.put('/support/notifications/read-all')
  }
}
