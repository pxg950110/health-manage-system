/**
 * 用户状态管理
 */
import { defineStore } from 'pinia'
import api from '@/services'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: uni.getStorageSync('token') || '',
    userInfo: uni.getStorageSync('userInfo') || null,
    isLogin: false
  }),

  getters: {
    /**
     * 是否已登录
     */
    hasLogin: (state) => !!state.token,

    /**
     * 获取用户名
     */
    userName: (state) => state.userInfo?.fullName || state.userInfo?.phone || '用户',

    /**
     * 获取用户头像
     */
    avatar: (state) => state.userInfo?.avatar || '/static/images/default-avatar.png'
  },

  actions: {
    /**
     * 设置 Token
     */
    setToken(token) {
      this.token = token
      uni.setStorageSync('token', token)
    },

    /**
     * 设置用户信息
     */
    setUserInfo(userInfo) {
      this.userInfo = userInfo
      uni.setStorageSync('userInfo', userInfo)
    },

    /**
     * 登录
     */
    async login(loginData) {
      try {
        const res = await api.auth.loginWithPhone(loginData.phone, loginData.code)
        this.setToken(res.token)
        this.setUserInfo(res.userInfo)
        this.isLogin = true
        return res
      } catch (error) {
        throw error
      }
    },

    /**
     * 微信登录
     */
    async loginWithWechat() {
      try {
        const { code } = await uni.login({
          provider: 'weixin'
        })
        const res = await api.auth.loginWithWechat(code)
        this.setToken(res.token)
        this.setUserInfo(res.userInfo)
        this.isLogin = true
        return res
      } catch (error) {
        throw error
      }
    },

    /**
     * 获取用户信息
     */
    async getUserInfo() {
      try {
        const res = await api.auth.getUserInfo()
        this.setUserInfo(res)
        return res
      } catch (error) {
        throw error
      }
    },

    /**
     * 检查登录状态
     */
    checkLogin() {
      const token = uni.getStorageSync('token')
      const userInfo = uni.getStorageSync('userInfo')
      if (token && userInfo) {
        this.token = token
        this.userInfo = userInfo
        this.isLogin = true
      } else {
        this.isLogin = false
      }
    },

    /**
     * 退出登录
     */
    async logout() {
      try {
        await api.auth.logout()
      } catch (error) {
        console.error('Logout error:', error)
      } finally {
        this.token = ''
        this.userInfo = null
        this.isLogin = false
        uni.removeStorageSync('token')
        uni.removeStorageSync('userInfo')
        uni.reLaunch({
          url: '/pages/login/login'
        })
      }
    }
  }
})
