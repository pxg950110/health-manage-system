/**
 * CDR (临床数据仓库) 相关 API
 */
import http from '@/utils/request'

export default {
  /**
   * 获取检验报告列表
   */
  getLabReports(params) {
    return http.get('/cdr/lab/reports', params)
  },

  /**
   * 获取检验报告详情
   */
  getLabReportDetail(id) {
    return http.get(`/cdr/lab/reports/${id}`)
  },

  /**
   * 获取检验结果
   */
  getLabResults(reportId) {
    return http.get(`/cdr/lab/reports/${reportId}/results`)
  },

  /**
   * 获取检查报告列表
   */
  getExamReports(params) {
    return http.get('/cdr/exam/reports', params)
  },

  /**
   * 获取检查报告详情
   */
  getExamReportDetail(id) {
    return http.get(`/cdr/exam/reports/${id}`)
  },

  /**
   * 获取处方列表
   */
  getPrescriptions(params) {
    return http.get('/cdr/prescriptions', params)
  },

  /**
   * 获取处方详情
   */
  getPrescriptionDetail(id) {
    return http.get(`/cdr/prescriptions/${id}`)
  },

  /**
   * 获取诊断记录
   */
  getDiagnoses(params) {
    return http.get('/cdr/diagnoses', params)
  },

  /**
   * 获取门诊记录
   */
  getOutpatientVisits(params) {
    return http.get('/cdr/outpatient/visits', params)
  },

  /**
   * 获取住院记录
   */
  getInpatientVisits(params) {
    return http.get('/cdr/inpatient/visits', params)
  },

  /**
   * 获取病历文书
   */
  getMedicalRecords(params) {
    return http.get('/cdr/medical-records', params)
  }
}
