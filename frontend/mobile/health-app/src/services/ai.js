/**
 * AI 相关 API
 */
import http from '@/utils/request'

export default {
  /**
   * AI 健康咨询
   */
  chat(message, sessionId = null) {
    return http.post('/ai/chat', { message, sessionId })
  },

  /**
   * 获取会话历史
   */
  getChatHistory(sessionId) {
    return http.get(`/ai/chat/sessions/${sessionId}`)
  },

  /**
   * 获取会话列表
   */
  getChatSessions(params) {
    return http.get('/ai/chat/sessions', params)
  },

  /**
   * 健康数据分析
   */
  analyzeHealthData(data) {
    return http.post('/ai/analyze', data)
  },

  /**
   * 生成健康报告
   */
  generateReport(params) {
    return http.post('/ai/report/generate', params)
  }
}
