/**
 * 认证相关 API
 */
import http from '@/utils/request'

export default {
  /**
   * 手机号登录
   */
  loginWithPhone(phone, code) {
    return http.post('/auth/phone-login', { phone, code })
  },

  /**
   * 微信登录
   */
  loginWithWechat(code) {
    return http.post('/auth/wx-login', { code })
  },

  /**
   * 发送验证码
   */
  sendSmsCode(phone) {
    return http.post('/auth/send-sms', { phone })
  },

  /**
   * 刷新 Token
   */
  refreshToken(refreshToken) {
    return http.post('/auth/refresh', { refreshToken })
  },

  /**
   * 退出登录
   */
  logout() {
    return http.post('/auth/logout')
  },

  /**
   * 获取用户信息
   */
  getUserInfo() {
    return http.get('/auth/userinfo')
  }
}
