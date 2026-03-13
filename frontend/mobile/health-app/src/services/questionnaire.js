/**
 * 问卷相关 API
 */
import http from '@/utils/request'

export default {
  /**
   * 获取问卷模板列表
   */
  getTemplates(params) {
    return http.get('/questionnaire/templates', params)
  },

  /**
   * 获取问卷详情
   */
  getTemplate(id) {
    return http.get(`/questionnaire/templates/${id}`)
  },

  /**
   * 获取用户问卷列表
   */
  getUserQuestionnaires(params) {
    return http.get('/questionnaire/user/list', params)
  },

  /**
   * 获取用户问卷详情
   */
  getUserQuestionnaire(id) {
    return http.get(`/questionnaire/user/${id}`)
  },

  /**
   * 填写问卷
   */
  fillQuestionnaire(data) {
    return http.post('/questionnaire/fill', data)
  },

  /**
   * 提交问卷
   */
  submitQuestionnaire(data) {
    return http.post('/questionnaire/submit', data)
  },

  /**
   * 获取问卷问题
   */
  getQuestions(templateId) {
    return http.get(`/questionnaire/templates/${templateId}/questions`)
  }
}
