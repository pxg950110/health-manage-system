// pages/login/login.js
const app = getApp()
const { request } = require('../../utils/request')

Page({
  data: {
    canIUseGetUserProfile: false,
    loading: false
  },

  onLoad() {
    // 检查是否支持getUserProfile
    if (wx.getUserProfile) {
      this.setData({ canIUseGetUserProfile: true })
    }
  },

  // 微信登录
  async handleGetUserProfile() {
    if (this.data.loading) return
    
    this.setData({ loading: true })

    try {
      // 1. 获取用户信息
      const { userInfo } = await wx.getUserProfile({
        desc: '用于完善健康档案'
      })

      // 2. 获取登录code
      const { code } = await wx.login()

      // 3. 发送到后端换取token
      const res = await request({
        url: '/auth/wx-login',
        method: 'POST',
        data: {
          code,
          userInfo: {
            nickName: userInfo.nickName,
            avatarUrl: userInfo.avatarUrl,
            gender: userInfo.gender
          }
        }
      })

      if (res.code === 200) {
        // 保存token和用户信息
        app.globalData.token = res.data.token
        app.globalData.userInfo = res.data.userInfo
        app.globalData.patientInfo = res.data.patientInfo
        
        wx.setStorageSync('token', res.data.token)
        wx.setStorageSync('userInfo', res.data.userInfo)
        wx.setStorageSync('patientInfo', res.data.patientInfo)

        // 提示成功
        wx.showToast({
          title: '登录成功',
          icon: 'success'
        })

        // 返回上一页或跳转首页
        setTimeout(() => {
          const pages = getCurrentPages()
          if (pages.length > 1) {
            wx.navigateBack()
          } else {
            wx.switchTab({ url: '/pages/index/index' })
          }
        }, 1500)
      } else {
        throw new Error(res.message || '登录失败')
      }
    } catch (error) {
      console.error('登录失败', error)
      wx.showToast({
        title: error.message || '登录失败',
        icon: 'none'
      })
    } finally {
      this.setData({ loading: false })
    }
  },

  // 手机号登录（备选方案）
  async handlePhoneLogin(e) {
    if (this.data.loading) return
    
    const { phoneNumber } = e.detail
    
    if (!phoneNumber) {
      wx.showToast({
        title: '请输入手机号',
        icon: 'none'
      })
      return
    }

    this.setData({ loading: true })

    try {
      const { code } = await wx.login()

      const res = await request({
        url: '/auth/phone-login',
        method: 'POST',
        data: {
          code,
          phoneNumber
        }
      })

      if (res.code === 200) {
        app.globalData.token = res.data.token
        app.globalData.userInfo = res.data.userInfo
        app.globalData.patientInfo = res.data.patientInfo

        wx.setStorageSync('token', res.data.token)
        wx.setStorageSync('userInfo', res.data.userInfo)
        wx.setStorageSync('patientInfo', res.data.patientInfo)

        wx.showToast({
          title: '登录成功',
          icon: 'success'
        })

        setTimeout(() => {
          wx.switchTab({ url: '/pages/index/index' })
        }, 1500)
      }
    } catch (error) {
      wx.showToast({
        title: error.message || '登录失败',
        icon: 'none'
      })
    } finally {
      this.setData({ loading: false })
    }
  },

  // 暂不登录
  handleSkip() {
    wx.switchTab({ url: '/pages/index/index' })
  }
})
