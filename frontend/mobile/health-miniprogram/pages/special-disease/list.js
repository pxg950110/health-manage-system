// pages/special-disease/list.js
const specialDiseaseService = require('../../services/special-disease')
const { formatDate } = require('../../utils/util')

Page({
  data: {
    specialDiseaseList: [],
    diseaseTypes: [],
    loading: false,
    activeFilter: 'all',
    filters: [
      { key: 'all', name: '全部' },
      { key: 'high', name: '高风险' },
      { key: 'pending', name: '待随访' }
    ]
  },

  onLoad() {
    this.loadData()
  },

  onShow() {
    // 每次显示页面时刷新数据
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
      // 并行加载专病列表和专病类型
      const [listRes, typesRes] = await Promise.all([
        specialDiseaseService.getMyRecords({ size: 50 }),
        specialDiseaseService.getDiseaseTypes({ status: 'active' })
      ])

      const diseaseTypes = typesRes.data || []
      const typeMap = {}
      diseaseTypes.forEach(t => {
        typeMap[t.diseaseCode] = t
      })

      const specialDiseaseList = (listRes.data?.data || listRes.data || []).map(item => ({
        ...item,
        diseaseColor: typeMap[item.diseaseCode]?.color || '#667eea',
        diseaseEmoji: this.getDiseaseEmoji(item.diseaseCode),
        severityText: this.getSeverityText(item.severity),
        riskLevelText: this.getRiskLevelText(item.riskLevel),
        statusText: this.getStatusText(item.status),
        diagnosisDateText: item.diagnosisDate ? formatDate(item.diagnosisDate, 'YYYY-MM-DD') : '-',
        nextFollowUpText: item.nextFollowUp ? formatDate(item.nextFollowUp, 'MM-DD') : '-',
        isOverdue: this.isOverdue(item.nextFollowUp)
      }))

      this.setData({
        specialDiseaseList,
        diseaseTypes,
        loading: false
      })
    } catch (error) {
      console.error('加载数据失败', error)
      this.setData({ loading: false })
      wx.showToast({
        title: '加载失败',
        icon: 'none'
      })
    }
  },

  // 获取疾病对应emoji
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

  // 获取严重程度文本
  getSeverityText(severity) {
    const map = { 'mild': '轻度', 'moderate': '中度', 'severe': '重度' }
    return map[severity] || severity || '-'
  },

  // 获取风险等级文本
  getRiskLevelText(level) {
    const map = { 'low': '低危', 'medium': '中危', 'high': '高危', 'very_high': '极高危' }
    return map[level] || level || '-'
  },

  // 获取状态文本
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

  // 判断是否逾期
  isOverdue(date) {
    if (!date) return false
    return new Date(date) < new Date()
  },

  // 切换筛选
  switchFilter(e) {
    const key = e.currentTarget.dataset.key
    this.setData({ activeFilter: key })
    // 根据筛选条件过滤列表
    this.filterList(key)
  },

  // 过滤列表
  filterList(filterKey) {
    let filteredList = this.data.specialDiseaseList
    if (filterKey === 'high') {
      filteredList = this.data.specialDiseaseList.filter(
        item => item.riskLevel === 'high' || item.riskLevel === 'very_high'
      )
    } else if (filterKey === 'pending') {
      filteredList = this.data.specialDiseaseList.filter(
        item => item.isOverdue || item.status === 'active'
      )
    }
    this.setData({ filteredList })
  },

  // 查看详情
  goToDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/special-disease/detail/detail?id=${id}`
    })
  },

  // 进行评估
  goToAssessment(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/special-disease/assessment/assessment?recordId=${id}`
    })
  },

  // 记录指标
  goToIndicator(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/special-disease/indicator/indicator?recordId=${id}`
    })
  },

  // 查看健康教育
  goToEducation(e) {
    const typeCode = e.currentTarget.dataset.code
    wx.navigateTo({
      url: `/pages/special-disease/education/education?code=${typeCode}`
    })
  }
})
