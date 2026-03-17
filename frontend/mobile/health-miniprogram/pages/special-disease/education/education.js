// pages/special-disease/education/education.js
const specialDiseaseService = require('../../../services/special-disease')

Page({
  data: {
    diseaseCode: '',
    diseaseType: null,
    loading: true,
    activeTab: 'guide',
    tabs: [
      { key: 'guide', name: '健康指南' },
      { key: 'indicators', name: '监测指标' },
      { key: 'assessment', name: '评估量表' }
    ]
  },

  onLoad(options) {
    this.setData({
      diseaseCode: options.code || ''
    })
    this.loadDiseaseType()
  },

  // 加载专病类型详情
  async loadDiseaseType() {
    try {
      const res = await specialDiseaseService.getDiseaseTypes({ diseaseCode: this.data.diseaseCode })
      if (res.data && res.data.length > 0) {
        this.setData({
          diseaseType: res.data[0],
          loading: false
        })
      }
    } catch (error) {
      console.error('加载专病类型失败', error)
      this.setData({ loading: false })
    }
  },

  // 切换Tab
  switchTab(e) {
    const tab = e.currentTarget.dataset.tab
    this.setData({ activeTab: tab })
  },

  // 开始自我评估
  startAssessment() {
    wx.navigateTo({
      url: `/pages/special-disease/assessment/assessment?diseaseCode=${this.data.diseaseCode}`
    })
  },

  // 记录指标
  recordIndicator() {
    wx.navigateTo({
      url: `/pages/special-disease/indicator/indicator?diseaseCode=${this.data.diseaseCode}`
    })
  },

  // 返回
  goBack() {
    wx.navigateBack()
  }
})
