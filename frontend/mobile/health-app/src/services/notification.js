/**
 * 消息通知 API
 */
import http from '@/utils/request'

export default {
  /**
   * 获取通知列表
   */
  getList(params) {
    return http.get('/notification/list', params)
  },

  /**
   * 获取未读数量
   */
  getUnreadCount() {
    return http.get('/notification/unread-count')
  },

  /**
   * 标记已读
   */
  markRead(id) {
    return http.put(`/notification/${id}/read`)
  },

  /**
   * 全部标记已读
   */
  markAllRead() {
    return http.put('/notification/read-all')
  }
}
