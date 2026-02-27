// services/followup.js
const { get, post } = require('../utils/request')

/**
 * 获取随访列表
 */
function getFollowUpList(params) {
  return get('/followup/list', params)
}

/**
 * 获取待办随访
 */
function getTodoList() {
  return get('/followup/todo')
}

/**
 * 获取随访详情
 */
function getFollowUpDetail(id) {
  return get(`/followup/${id}`)
}

/**
 * 完成随访
 */
function completeFollowUp(id, data) {
  return post(`/followup/${id}/complete`, data)
}

/**
 * 获取随访记录
 */
function getFollowUpRecords(params) {
  return get('/followup/records', params)
}

module.exports = {
  getFollowUpList,
  getTodoList,
  getFollowUpDetail,
  completeFollowUp,
  getFollowUpRecords
}
