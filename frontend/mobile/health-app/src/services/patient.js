/**
 * 患者相关 API
 */
import http from '@/utils/request'

export default {
  /**
   * 获取患者信息
   */
  getProfile() {
    return http.get('/patient/profile')
  },

  /**
   * 更新患者信息
   */
  updateProfile(data) {
    return http.put('/patient/profile', data)
  },

  /**
   * 获取健康统计
   */
  getHealthStats() {
    return http.get('/patient/health-stats')
  },

  /**
   * 获取健康指标列表
   */
  getIndicators(params) {
    return http.get('/patient/indicators', params)
  },

  /**
   * 记录血压
   */
  recordBloodPressure(data) {
    return http.post('/patient/record/blood-pressure', data)
  },

  /**
   * 记录血糖
   */
  recordBloodSugar(data) {
    return http.post('/patient/record/blood-sugar', data)
  },

  /**
   * 记录体重
   */
  recordWeight(data) {
    return http.post('/patient/record/weight', data)
  },

  /**
   * 记录心率
   */
  recordHeartRate(data) {
    return http.post('/patient/record/heart-rate', data)
  },

  /**
   * 获取血压记录
   */
  getBloodPressureRecords(params) {
    return http.get('/patient/records/blood-pressure', params)
  },

  /**
   * 获取血糖记录
   */
  getBloodSugarRecords(params) {
    return http.get('/patient/records/blood-sugar', params)
  },

  /**
   * 获取体重记录
   */
  getWeightRecords(params) {
    return http.get('/patient/records/weight', params)
  },

  /**
   * 删除健康记录
   */
  deleteRecord(type, id) {
    return http.delete(`/patient/record/${type}/${id}`)
  },

  /**
   * 获取患者标签
   */
  getTags() {
    return http.get('/patient/tags')
  },

  /**
   * 添加患者标签
   */
  addTag(tagId) {
    return http.post('/patient/tags', { tagId })
  },

  /**
   * 删除患者标签
   */
  removeTag(tagId) {
    return http.delete(`/patient/tags/${tagId}`)
  }
}
