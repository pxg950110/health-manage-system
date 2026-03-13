// services/patient.js
const { get, post } = require('../utils/request')

/**
 * 获取患者信息
 */
function getPatientInfo() {
  return get('/patient/profile')
}

/**
 * 获取健康统计
 */
function getHealthStats() {
  return get('/patient/health-stats')
}

/**
 * 获取健康档案
 */
function getHealthRecords(params) {
  return get('/patient/health-records', params)
}

/**
 * 获取检验报告
 */
function getLabReports(params) {
  return get('/cdr/lab/reports', params)
}

/**
 * 获取检查报告
 */
function getExamReports(params) {
  return get('/cdr/exam/reports', params)
}

/**
 * 获取诊断记录
 */
function getDiagnosisList(params) {
  return get('/cdr/diagnosis', params)
}

/**
 * 记录血压
 */
function recordBloodPressure(data) {
  return post('/patient/record/blood-pressure', data)
}

/**
 * 记录血糖
 */
function recordBloodSugar(data) {
  return post('/patient/record/blood-sugar', data)
}

/**
 * 记录体重
 */
function recordWeight(data) {
  return post('/patient/record/weight', data)
}

module.exports = {
  getPatientInfo,
  getHealthStats,
  getHealthRecords,
  getLabReports,
  getExamReports,
  getDiagnosisList,
  recordBloodPressure,
  recordBloodSugar,
  recordWeight
}
