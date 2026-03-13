// services/ai.js
const { post } = require('../utils/request')

/**
 * 健康咨询对话
 */
function chat(message) {
  return post('/ai/chat', { message })
}

/**
 * 健康风险评估
 */
function riskAssessment(data) {
  return post('/ai/analyze/risk', data)
}

/**
 * 诊断建议
 */
function diagnosisSuggestion(data) {
  return post('/ai/analyze/diagnosis', data)
}

/**
 * 问卷分析
 */
function questionnaireAnalysis(data) {
  return post('/ai/analyze/questionnaire', data)
}

/**
 * 健康建议生成
 */
function healthAdvice(data) {
  return post('/ai/analyze/health-advice', data)
}

module.exports = {
  chat,
  riskAssessment,
  diagnosisSuggestion,
  questionnaireAnalysis,
  healthAdvice
}
