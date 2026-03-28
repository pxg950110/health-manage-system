/**
 * 专病管理 API
 */
import http from '@/utils/request'

export default {
  /**
   * 获取专病列表
   */
  getList(params) {
    return http.get('/special-disease/list', params)
  },

  /**
   * 获取专病详情
   */
  getDetail(diseaseCode) {
    return http.get(`/special-disease/detail/${diseaseCode}`)
  },

  /**
   * 获取专病风险评估
   */
  getAssessment(diseaseCode) {
    return http.get(`/special-disease/${diseaseCode}/assessment`)
  },

  /**
   * 提交风险评估
   */
  submitAssessment(diseaseCode, data) {
    return http.post(`/special-disease/${diseaseCode}/assessment`, data)
  },

  /**
   * 获取指标监测数据
   */
  getIndicators(diseaseCode, params) {
    return http.get(`/special-disease/${diseaseCode}/indicators`, params)
  },

  /**
   * 获取指标趋势数据
   */
  getIndicatorTrend(diseaseCode, indicatorCode, params) {
    return http.get(`/special-disease/${diseaseCode}/indicators/${indicatorCode}/trend`, params)
  },

  /**
   * 获取健康教育文章列表
   */
  getEducationList(diseaseCode, params) {
    return http.get(`/special-disease/${diseaseCode}/education`, params)
  },

  /**
   * 获取健康教育文章详情
   */
  getEducationDetail(articleId) {
    return http.get(`/special-disease/education/${articleId}`)
  },

  /**
   * 获取专病管理方案
   */
  getManagementPlan(diseaseCode) {
    return http.get(`/special-disease/${diseaseCode}/plan`)
  },

  /**
   * 获取专病统计概览
   */
  getStatistics(diseaseCode) {
    return http.get(`/special-disease/${diseaseCode}/statistics`)
  }
}
