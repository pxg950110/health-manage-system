// pages/profile/profile.js
const app = getApp()
const { showConfirm, showToast } = require('../../utils/util')

Page({
  data: {
    userInfo: null,
    patientInfo: null,
    riskLevelText: {
      low: '低',
      medium: '中',
      high: '高',
      critical: '极高'
    }
  },

  onLoad() {
    this.loadUserInfo()
  },

  onShow() {
    this.loadUserInfo()
  },

  // 加载用户信息
  loadUserInfo() {
    const userInfo = app.globalData.userInfo || wx.getStorageSync('userInfo')
    const patientInfo = app.globalData.patientInfo || wx.getStorageSync('patientInfo')
    
    this.setData({ userInfo, patientInfo })
  },

  // 跳转页面
  goPage(e) {
    const url = e.currentTarget.dataset.url
    wx.navigateTo({ url })
  },

  // 退出登录
  async handleLogout() {
    const confirmed = await showConfirm('确定要退出登录吗？')
    if (confirmed) {
      app.logout()
      showToast('已退出登录')
      this.loadUserInfo()
    }
  }
})
