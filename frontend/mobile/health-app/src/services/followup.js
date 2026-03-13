/**
 * 随访相关 API
 */
import http from '@/utils/request'

export default {
  /**
   * 获取待办随访列表
   */
  getTodoList(params) {
    return http.get('/followup/todo', params)
  },

  /**
   * 获取随访列表
   */
  getList(params) {
    return http.get('/followup/list', params)
  },

  /**
   * 获取随访详情
   */
  getDetail(id) {
    return http.get(`/followup/${id}`)
  },

  /**
   * 完成随访
   */
  complete(id, data) {
    return http.post(`/followup/${id}/complete`, data)
  },

  /**
   * 获取随访计划
   */
  getPlan(patientId) {
    return http.get(`/followup/plan/${patientId}`)
  },

  /**
   * 获取随访记录统计
   */
  getStats() {
    return http.get('/followup/stats')
  }
}
