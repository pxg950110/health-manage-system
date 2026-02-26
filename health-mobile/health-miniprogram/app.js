// app.js
App({
  globalData: {
    userInfo: null,
    token: null,
    baseUrl: 'https://api.health.com/api',
    patientInfo: null
  },

  onLaunch() {
    // 检查登录状态
    this.checkLoginStatus()
  },

  // 检查登录状态
  checkLoginStatus() {
    const token = wx.getStorageSync('token')
    const userInfo = wx.getStorageSync('userInfo')
    
    if (token && userInfo) {
      this.globalData.token = token
      this.globalData.userInfo = userInfo
      this.getPatientInfo()
    } else {
      this.login()
    }
  },

  // 微信登录
  login() {
    wx.login({
      success: (res) => {
        if (res.code) {
          this.wxLogin(res.code)
        }
      }
    })
  },

  // 后端登录
  wxLogin(code) {
    wx.request({
      url: `${this.globalData.baseUrl}/auth/wx-login`,
      method: 'POST',
      data: { code },
      success: (res) => {
        if (res.data.code === 200) {
          const { token, user, patient } = res.data.data
          this.globalData.token = token
          this.globalData.userInfo = user
          this.globalData.patientInfo = patient
          
          wx.setStorageSync('token', token)
          wx.setStorageSync('userInfo', user)
          
          if (patient) {
            wx.setStorageSync('patientInfo', patient)
          }
        }
      }
    })
  },

  // 获取患者信息
  getPatientInfo() {
    wx.request({
      url: `${this.globalData.baseUrl}/patient/profile`,
      header: {
        'Authorization': `Bearer ${this.globalData.token}`
      },
      success: (res) => {
        if (res.data.code === 200) {
          this.globalData.patientInfo = res.data.data
          wx.setStorageSync('patientInfo', res.data.data)
        }
      }
    })
  },

  // 检查是否登录
  isLoggedIn() {
    return !!this.globalData.token
  },

  // 退出登录
  logout() {
    this.globalData.token = null
    this.globalData.userInfo = null
    this.globalData.patientInfo = null
    wx.removeStorageSync('token')
    wx.removeStorageSync('userInfo')
    wx.removeStorageSync('patientInfo')
    this.login()
  }
})
