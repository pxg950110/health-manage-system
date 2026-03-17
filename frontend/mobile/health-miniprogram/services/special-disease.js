/**
 * 专病管理服务
 */
const { request } = require('../utils/request')

const specialDiseaseService = {
  // ==================== 专病类型 ====================

  /**
   * 获取专病类型列表
   */
  getDiseaseTypes(params) {
    return request({
      url: '/management/special-disease/types',
      method: 'GET',
      data: params
    })
  },

  /**
   * 获取专病类型详情
   */
  getDiseaseType(id) {
    return request({
      url: `/management/special-disease/types/${id}`,
      method: 'GET'
    })
  },

  /**
   * 获取评估模板
   */
  getAssessmentTemplate(typeId) {
    return request({
      url: `/management/special-disease/types/${typeId}/assessment-template`,
      method: 'GET'
    })
  },

  // ==================== 专病档案 ====================

  /**
   * 获取我的专病档案列表
   */
  getMyRecords(params) {
    return request({
      url: '/management/special-disease/search',
      method: 'GET',
      data: params
    })
  },

  /**
   * 获取专病档案详情
   */
  getRecordDetail(id) {
    return request({
      url: `/management/special-disease/${id}`,
      method: 'GET'
    })
  },

  /**
   * 获取患者的专病档案
   */
  getPatientRecords(patientId) {
    return request({
      url: `/management/special-disease/patient/${patientId}`,
      method: 'GET'
    })
  },

  // ==================== 评估记录 ====================

  /**
   * 获取评估记录列表
   */
  getAssessments(recordId, params) {
    return request({
      url: `/management/special-disease/${recordId}/assessments`,
      method: 'GET',
      data: params
    })
  },

  /**
   * 获取评估详情
   */
  getAssessmentDetail(recordId, assessmentId) {
    return request({
      url: `/management/special-disease/${recordId}/assessments/${assessmentId}`,
      method: 'GET'
    })
  },

  /**
   * 获取最新评估
   */
  getLatestAssessment(recordId) {
    return request({
      url: `/management/special-disease/${recordId}/assessments/latest`,
      method: 'GET'
    })
  },

  /**
   * 创建评估记录
   */
  createAssessment(recordId, data) {
    return request({
      url: `/management/special-disease/${recordId}/assessments`,
      method: 'POST',
      data
    })
  },

  // ==================== 指标监测 ====================

  /**
   * 获取指标记录
   */
  getIndicators(recordId, params) {
    return request({
      url: `/management/special-disease/${recordId}/indicators`,
      method: 'GET',
      data: params
    })
  },

  /**
   * 添加指标记录
   */
  addIndicator(recordId, data) {
    return request({
      url: `/management/special-disease/${recordId}/indicators`,
      method: 'POST',
      data
    })
  },

  /**
   * 批量添加指标
   */
  addIndicatorsBatch(recordId, data) {
    return request({
      url: `/management/special-disease/${recordId}/indicators/batch`,
      method: 'POST',
      data
    })
  },

  /**
   * 获取指标趋势
   */
  getIndicatorTrend(recordId, indicatorCode, params) {
    return request({
      url: `/management/special-disease/${recordId}/indicators/trend`,
      method: 'GET',
      data: { indicatorCode, ...params }
    })
  },

  /**
   * 获取异常指标
   */
  getAbnormalIndicators(recordId) {
    return request({
      url: `/management/special-disease/${recordId}/indicators/abnormal`,
      method: 'GET'
    })
  },

  // ==================== 随访模板 ====================

  /**
   * 获取随访模板
   */
  getFollowTemplate(typeId) {
    return request({
      url: `/management/special-disease/types/${typeId}/follow-template`,
      method: 'GET'
    })
  }
}

module.exports = specialDiseaseService
