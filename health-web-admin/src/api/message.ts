// 消息推送API
import request from '@/utils/request'

export const messageApi = {
  // 发送消息
  send(data: any) {
    return request({
      url: '/api/message/send',
      method: 'post',
      data
    })
  },

  // 批量发送
  batchSend(data: any) {
    return request({
      url: '/api/message/batch-send',
      method: 'post',
      data
    })
  },

  // 发送随访提醒
  sendFollowUpReminder(userId: string, message: string) {
    return request({
      url: '/api/message/followup-reminder',
      method: 'post',
      params: { userId, message }
    })
  },

  // 发送健康提醒
  sendHealthReminder(userId: string, type: string, message: string) {
    return request({
      url: '/api/message/health-reminder',
      method: 'post',
      params: { userId, type, message }
    })
  },

  // 获取消息历史
  getHistory(params: any) {
    return request({
      url: '/api/message/history',
      method: 'get',
      params
    })
  },

  // 标记已读
  markAsRead(id: number) {
    return request({
      url: `/api/message/read/${id}`,
      method: 'put'
    })
  },

  // 获取未读数量
  getUnreadCount(userId: string) {
    return request({
      url: '/api/message/unread-count',
      method: 'get',
      params: { userId }
    })
  }
}
