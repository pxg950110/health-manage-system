// services/questionnaire.js
const { get, post } = require('../utils/request')

/**
 * 获取用户问卷列表
 */
function getUserQuestionnaires(params) {
  return get('/questionnaire/user', params)
}

/**
 * 获取问卷模板列表
 */
function getTemplateList(params) {
  return get('/questionnaire/templates', params)
}

/**
 * 获取问卷模板详情
 */
function getTemplateDetail(id) {
  return get(`/questionnaire/templates/${id}`)
}

/**
 * 提交问卷
 */
function submitQuestionnaire(data) {
  return post('/questionnaire/submit', data)
}

/**
 * 获取问卷结果
 */
function getQuestionnaireResult(id) {
  return get(`/questionnaire/result/${id}`)
}

/**
 * 获取问卷分析
 */
function analyzeQuestionnaire(id) {
  return post(`/questionnaire/analyze/${id}`)
}

module.exports = {
  getUserQuestionnaires,
  getTemplateList,
  getTemplateDetail,
  submitQuestionnaire,
  getQuestionnaireResult,
  analyzeQuestionnaire
}
