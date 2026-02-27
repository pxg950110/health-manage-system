// pages/health/health.js
const patientService = require('../../services/patient')
const { formatDate } = require('../../utils/util')

Page({
  data: {
    activeTab: 'record',
    bpRecords: [],
    labReports: [],
    examReports: [],
    diagnosisList: [],
    bpChartEc: {},
    bsChartEc: {}
  },

  onLoad() {
    this.loadData()
  },

  onPullDownRefresh() {
    this.loadData().then(() => {
      wx.stopPullDownRefresh()
    })
  },

  // 切换标签
  switchTab(e) {
    const tab = e.currentTarget.dataset.tab
    this.setData({ activeTab: tab })
    this.loadTabData(tab)
  },

  // 加载数据
  async loadData() {
    await this.loadTabData(this.data.activeTab)
  },

  // 加载标签数据
  async loadTabData(tab) {
    switch (tab) {
      case 'record':
        await this.loadRecords()
        break
      case 'lab':
        await this.loadLabReports()
        break
      case 'exam':
        await this.loadExamReports()
        break
      case 'diagnosis':
        await this.loadDiagnosis()
        break
    }
  },

  // 加载健康记录
  async loadRecords() {
    try {
      const res = await patientService.getHealthRecords({ type: 'bp', limit: 10 })
      if (res.code === 200) {
        const bpRecords = res.data.map(item => ({
          ...item,
          date: formatDate(item.recordTime, 'MM-DD HH:mm')
        }))
        this.setData({ bpRecords })
      }
    } catch (error) {
      console.error('加载健康记录失败', error)
    }
  },

  // 加载检验报告
  async loadLabReports() {
    try {
      const res = await patientService.getLabReports({ page: 0, size: 20 })
      if (res.code === 200) {
        const labReports = res.data.records.map(item => ({
          ...item,
          reportDate: formatDate(item.reportDate, 'YYYY-MM-DD')
        }))
        this.setData({ labReports })
      }
    } catch (error) {
      console.error('加载检验报告失败', error)
    }
  },

  // 加载检查报告
  async loadExamReports() {
    try {
      const res = await patientService.getExamReports({ page: 0, size: 20 })
      if (res.code === 200) {
        const examReports = res.data.records.map(item => ({
          ...item,
          reportDate: formatDate(item.reportDate, 'YYYY-MM-DD')
        }))
        this.setData({ examReports })
      }
    } catch (error) {
      console.error('加载检查报告失败', error)
    }
  },

  // 加载诊断记录
  async loadDiagnosis() {
    try {
      const res = await patientService.getDiagnosisList({ page: 0, size: 50 })
      if (res.code === 200) {
        const diagnosisList = res.data.records.map(item => ({
          ...item,
          visitDate: formatDate(item.visitDate, 'YYYY-MM-DD')
        }))
        this.setData({ diagnosisList })
      }
    } catch (error) {
      console.error('加载诊断记录失败', error)
    }
  },

  // 记录血压
  recordBP() {
    wx.navigateTo({ url: '/pages/record/bp' })
  },

  // 记录血糖
  recordBS() {
    wx.navigateTo({ url: '/pages/record/bs' })
  },

  // 查看检验报告
  viewLabReport(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: `/pages/report/lab?id=${id}` })
  },

  // 查看检查报告
  viewExamReport(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: `/pages/report/exam?id=${id}` })
  }
})
