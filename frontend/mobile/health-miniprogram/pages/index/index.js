// pages/index/index.js
const app = getApp()
const { request } = require('../../utils/request')

Page({
  data: {
    patientInfo: null,
    healthStats: {
      bloodPressure: '--',
      bloodSugar: '--',
      heartRate: '--',
      weight: '--'
    },
    todoList: [],
    reminderList: [],
    quickActions: [
      { id: 1, label: '记录血压', action: 'recordBP', icon: '/assets/icons/bp.png', color: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)' },
      { id: 2, label: '记录血糖', action: 'recordBS', icon: '/assets/icons/bs.png', color: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
      { id: 3, label: '填写问卷', action: 'questionnaire', icon: '/assets/icons/questionnaire.png', color: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' },
      { id: 4, label: '健康咨询', action: 'consult', icon: '/assets/icons/consult.png', color: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' }
    ],
    riskLevelText: {
      low: '低',
      medium: '中',
      high: '高',
      critical: '极高'
    }
  },

  onLoad() {
    this.loadData()
  },

  onShow() {
    this.loadData()
  },

  onPullDownRefresh() {
    this.loadData().then(() => {
      wx.stopPullDownRefresh()
    })
  },

  // 加载数据
  async loadData() {
    const patientInfo = app.globalData.patientInfo || wx.getStorageSync('patientInfo')
    this.setData({ patientInfo })

    if (patientInfo) {
      await Promise.all([
        this.loadHealthStats(),
        this.loadTodoList(),
        this.loadReminders()
      ])
    }
  },

  // 加载健康统计
  async loadHealthStats() {
    try {
      const res = await request({
        url: '/patient/health-stats',
        method: 'GET'
      })
      if (res.code === 200) {
        this.setData({ healthStats: res.data })
      }
    } catch (error) {
      console.error('加载健康统计失败', error)
    }
  },

  // 加载待办列表
  async loadTodoList() {
    try {
      const res = await request({
        url: '/followup/todo',
        method: 'GET'
      })
      if (res.code === 200) {
        const todoList = res.data.map(item => ({
          ...item,
          statusText: this.getStatusText(item.status)
        }))
        this.setData({ todoList })
      }
    } catch (error) {
      console.error('加载待办失败', error)
    }
  },

  // 加载提醒
  async loadReminders() {
    try {
      const res = await request({
        url: '/patient/reminders',
        method: 'GET'
      })
      if (res.code === 200) {
        this.setData({ reminderList: res.data })
      }
    } catch (error) {
      console.error('加载提醒失败', error)
    }
  },

  // 状态文本
  getStatusText(status) {
    const map = {
      pending: '待完成',
      completed: '已完成',
      missed: '已逾期'
    }
    return map[status] || status
  },

  // 登录
  goLogin() {
    wx.navigateTo({ url: '/pages/login/login' })
  },

  // 跳转随访
  goFollowUp() {
    wx.switchTab({ url: '/pages/followup/followup' })
  },

  // 随访详情
  goFollowUpDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: `/pages/followup/detail?id=${id}` })
  },

  // 快捷操作
  handleQuickAction(e) {
    const action = e.currentTarget.dataset.action
    switch (action) {
      case 'recordBP':
        wx.navigateTo({ url: '/pages/record/bp' })
        break
      case 'recordBS':
        wx.navigateTo({ url: '/pages/record/bs' })
        break
      case 'questionnaire':
        wx.navigateTo({ url: '/pages/questionnaire/list' })
        break
      case 'consult':
        wx.navigateTo({ url: '/pages/consult/index' })
        break
    }
  },

  // 查看报告
  goReportList() {
    wx.navigateTo({ url: '/pages/report/list' })
  },

  // 查看健康档案
  goHealthRecords() {
    wx.switchTab({ url: '/pages/health/health' })
  }
})
