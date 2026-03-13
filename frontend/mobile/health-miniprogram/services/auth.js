// services/auth.js
const { post } = require('../utils/request')

/**
 * 微信登录
 */
function wxLogin(data) {
  return post('/auth/wx-login', data)
}

/**
 * 手机号登录
 */
function phoneLogin(data) {
  return post('/auth/phone-login', data)
}

/**
 * 账号密码登录
 */
function accountLogin(data) {
  return post('/auth/login', data)
}

/**
 * 刷新token
 */
function refreshToken(refreshToken) {
  return post('/auth/refresh', { refreshToken })
}

/**
 * 验证token
 */
function validateToken() {
  return post('/auth/validate')
}

/**
 * 登出
 */
function logout() {
  return post('/auth/logout')
}

module.exports = {
  wxLogin,
  phoneLogin,
  accountLogin,
  refreshToken,
  validateToken,
  logout
}
