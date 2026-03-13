// pages/report/list.js
const { request } = require('../../utils/request')

Page({
  data: {
    reports: [],
    loading: false,
    activeTab: 'lab', // lab, exam
    tabs: [
      { key: 'lab', label: '检验报告' },
      { key: 'exam', label: '检查报告' }
    ]
  },

  onLoad() {
    this.loadReports()
  },

  onShow() {
    this.loadReports()
  },

  onPullDownRefresh() {
    this.loadReports().then(() => {
      wx.stopPullDownRefresh()
    })
  },

  // 加载报告列表
  async loadReports() {
    this.setData({ loading: true })

    try {
      const url = this.data.activeTab === 'lab' ? '/cdr/lab/reports' : '/cdr/exam/reports'
      
      const res = await request({
        url,
        method: 'GET'
      })

      if (res.code === 200) {
        const reports = res.data.map(item => ({
          ...item,
          reportTimeText: this.formatTime(item.reportTime)
        }))
        
        this.setData({ reports })
      }
    } catch (error) {
      console.error('加载报告失败', error)
      wx.showToast({
        title: '加载失败',
        icon: 'none'
      })
    } finally {
      this.setData({ loading: false })
    }
  },

  // 切换tab
  handleTabChange(e) {
    const tab = e.currentTarget.dataset.tab
    this.setData({ activeTab: tab }, () => {
      this.loadReports()
    })
  },

  // 查看报告详情
  goReportDetail(e) {
    const { id, type } = e.currentTarget.dataset
    wx.navigateTo({
      url: `/pages/report/detail?id=${id}&type=${type}`
    })
  },

  // 格式化时间
  formatTime(timestamp) {
    const date = new Date(timestamp)
    const year = date.getFullYear()
    const month = this.padZero(date.getMonth() + 1)
    const day = this.padZero(date.getDate())
    const hour = this.padZero(date.getHours())
    const minute = this.padZero(date.getMinutes())
    
    return `${year}-${month}-${day} ${hour}:${minute}`
  },

  padZero(num) {
    return num < 10 ? '0' + num : num
  }
})
