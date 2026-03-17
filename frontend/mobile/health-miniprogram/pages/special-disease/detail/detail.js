// pages/special-disease/detail/detail.js
const specialDiseaseService = require('../../../services/special-disease')
const { formatDate } = require('../../../utils/util')

Page({
  data: {
    recordId: null,
    record: null,
    diseaseType: null,
    activeTab: 'info',
    tabs: [
      { key: 'info', name: '基本信息' },
      { key: 'assessment', name: '评估记录' },
      { key: 'indicator', name: '指标监测' }
    ],
    assessments: [],
    indicators: [],
    coreIndicators: [],
    loading: true
  },

  onLoad(options) {
    this.recordId = options.id
    this.loadData()
  },

  onPullDownRefresh() {
    this.loadData().then(() => {
      wx.stopPullDownRefresh()
    })
  },

  async loadData() {
    this.setData({ loading: true })
    try {
      const res = await specialDiseaseService.getRecordDetail(this.recordId)
      if (res.code === 200 || res.data) {
        const record = res.data
        record.diseaseEmoji = this.getDiseaseEmoji(record.diseaseCode)
        record.severityText = this.getSeverityText(record.severity)
        record.riskLevelText = this.getRiskLevelText(record.riskLevel)
        record.statusText = this.getStatusText(record.status)
        record.diagnosisDateText = record.diagnosisDate ? formatDate(record.diagnosisDate, 'YYYY-MM-DD') : '-'

        let diseaseType = null
        let coreIndicators = []

        // 获取专病类型详情
        if (record.diseaseTypeId) {
          try {
            const typeRes = await specialDiseaseService.getDiseaseType(record.diseaseTypeId)
            if (typeRes.data) {
              diseaseType = typeRes.data
              coreIndicators = diseaseType.coreIndicators || []
            }
          } catch (e) {
            console.error('获取专病类型失败', e)
          }
        }

        this.setData({
          record,
          diseaseType,
          coreIndicators,
          loading: false
        })

        // 加载Tab数据
        this.loadTabData(this.data.activeTab)
      }
    } catch (error) {
      console.error('加载详情失败', error)
      this.setData({ loading: false })
      wx.showToast({
        title: '加载失败',
        icon: 'none'
      })
    }
  },

  async loadTabData(tab) {
    switch (tab) {
      case 'assessment':
        await this.loadAssessments()
        break
      case 'indicator':
        await this.loadIndicators()
        break
    }
  },

  async loadAssessments() {
    try {
      const res = await specialDiseaseService.getAssessments(this.recordId, { size: 20 })
      if (res.code === 200 || res.data) {
        const assessments = (res.data?.data || res.data || []).map(item => ({
          ...item,
          assessmentDateText: formatDate(item.assessmentDate, 'YYYY-MM-DD'),
          riskLevelText: this.getRiskLevelText(item.riskLevel)
        }))
        this.setData({ assessments })
      }
    } catch (error) {
      console.error('加载评估记录失败', error)
    }
  },

  async loadIndicators() {
    try {
      const res = await specialDiseaseService.getIndicators(this.recordId, { size: 50 })
      if (res.code === 200 || res.data) {
        const indicators = (res.data?.data || res.data || []).map(item => ({
          ...item,
          measureDateText: item.measureDate ? formatDate(item.measureDate, 'MM-DD HH:mm') : '-',
          isAbnormal: item.isAbnormal || false
        }))
        this.setData({ indicators })
      }
    } catch (error) {
      console.error('加载指标记录失败', error)
    }
  },

  getDiseaseEmoji(code) {
    const emojiMap = {
      'DIABETES': '🩺',
      'HYPERTENSION': '💓',
      'CHD': '❤️',
      'STROKE': '🧠',
      'COPD': '🫁'
    }
    return emojiMap[code] || '🏥'
  },

  getSeverityText(severity) {
    const map = { 'mild': '轻度', 'moderate': '中度', 'severe': '重度' }
    return map[severity] || severity || '-'
  },

  getRiskLevelText(level) {
    const map = { 'low': '低危', 'medium': '中危', 'high': '高危', 'very_high': '极高危' }
    return map[level] || level || '-'
  },

  getStatusText(status) {
    const map = {
      'active': '活动期',
      'stable': '稳定',
      'controlled': '控制良好',
      'worsening': '恶化',
      'resolved': '缓解'
    }
    return map[status] || status || '-'
  },

  switchTab(e) {
    const tab = e.currentTarget.dataset.tab
    this.setData({ activeTab: tab })
    this.loadTabData(tab)
  },

  goBack() {
    wx.navigateBack()
  },

  goToAssessment() {
    wx.navigateTo({
      url: `/pages/special-disease/assessment/assessment?recordId=${this.recordId}`
    })
  },

  goToIndicator() {
    wx.navigateTo({
      url: `/pages/special-disease/indicator/indicator?recordId=${this.recordId}`
    })
  },

  viewAssessment(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/special-disease/assessment/assessment?id=${id}&recordId=${this.recordId}`
    })
  },

  onShareAppMessage() {
    return {
      title: '专病健康管理',
      path: '/pages/special-disease/list'
    }
  }
})
