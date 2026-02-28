// utils/message.js
// 消息推送工具类

/**
 * 消息类型
 */
const MessageType = {
  FOLLOW_UP: 'follow_up',         // 随访提醒
  HEALTH: 'health',               // 健康提醒
  QUESTIONNAIRE: 'questionnaire', // 问卷提醒
  SYSTEM: 'system'                // 系统通知
}

/**
 * 消息服务
 */
class MessageService {
  constructor() {
    this.listeners = []
    this.unreadCount = 0
  }

  /**
   * 初始化消息服务
   */
  init() {
    // 监听WebSocket消息
    this.connectWebSocket()
    
    // 请求消息权限
    this.requestPermission()
  }

  /**
   * 连接WebSocket
   */
  connectWebSocket() {
    // TODO: 实现WebSocket连接
    console.log('WebSocket连接中...')
  }

  /**
   * 请求消息权限
   */
  async requestPermission() {
    try {
      // 小程序订阅消息
      // wx.requestSubscribeMessage()
    } catch (error) {
      console.error('请求消息权限失败', error)
    }
  }

  /**
   * 发送消息
   */
  async send(userId, title, content, type = MessageType.SYSTEM) {
    try {
      const res = await request({
        url: '/api/message/send',
        method: 'POST',
        data: { userId, title, content, type }
      })
      return res
    } catch (error) {
      console.error('发送消息失败', error)
      throw error
    }
  }

  /**
   * 获取消息历史
   */
  async getHistory(page = 1, size = 20) {
    try {
      const res = await request({
        url: '/api/message/history',
        method: 'GET',
        data: { page, size }
      })
      return res.data
    } catch (error) {
      console.error('获取消息历史失败', error)
      throw error
    }
  }

  /**
   * 获取未读数量
   */
  async getUnreadCount() {
    try {
      const res = await request({
        url: '/api/message/unread-count',
        method: 'GET'
      })
      this.unreadCount = res.data
      return res.data
    } catch (error) {
      console.error('获取未读数量失败', error)
      return 0
    }
  }

  /**
   * 标记已读
   */
  async markAsRead(messageId) {
    try {
      await request({
        url: `/api/message/read/${messageId}`,
        method: 'PUT'
      })
      this.unreadCount = Math.max(0, this.unreadCount - 1)
    } catch (error) {
      console.error('标记已读失败', error)
    }
  }

  /**
   * 添加消息监听器
   */
  addListener(callback) {
    this.listeners.push(callback)
  }

  /**
   * 移除消息监听器
   */
  removeListener(callback) {
    const index = this.listeners.indexOf(callback)
    if (index > -1) {
      this.listeners.splice(index, 1)
    }
  }

  /**
   * 触发消息事件
   */
  emit(message) {
    this.listeners.forEach(callback => callback(message))
  }

  /**
   * 显示本地通知
   */
  showLocalNotification(title, content) {
    // 小程序不支持本地通知，可以使用弹窗替代
    wx.showModal({
      title,
      content,
      showCancel: false
    })
  }

  /**
   * 震动提醒
   */
  vibrate() {
    wx.vibrateShort()
  }
}

// 导出
module.exports = {
  MessageType,
  messageService: new MessageService()
}
