// pages/special-disease/assessment/assessment.js
const specialDiseaseService = require('../../../services/special-disease')
const { formatDate } = require('../../../utils/util')

Page({
  data: {
    recordId: null,
    assessmentId: null,
    isEdit: false,
    loading: false,
    submitting: false,

    // 表单数据
    formData: {
      assessmentType: '综合评估',
      assessmentDate: '',
      items: {},
      totalScore: 0,
      notes: ''
    },

    // 评估类型选项
    assessmentTypes: ['综合评估', '并发症筛查', '风险评分', '生活质量评估'],
    typeIndex: 0,

    // 评估模板
    template: null,
    assessmentItems: []
  },

  onLoad(options) {
    this.recordId = options.recordId

    if (options.id) {
      this.assessmentId = options.id
      this.setData({ isEdit: true })
      this.loadAssessmentDetail()
    } else {
      this.loadTemplate()
    }

    // 设置当前日期
    const today = formatDate(new Date(), 'YYYY-MM-DD')
    this.setData({
      'formData.assessmentDate': today
    })
  },

  // 加载评估模板
  async loadTemplate() {
    try {
      // 先获取专病档案信息
      const recordRes = await specialDiseaseService.getRecordDetail(this.recordId)
      if (recordRes.data && recordRes.data.diseaseTypeId) {
        const templateRes = await specialDiseaseService.getAssessmentTemplate(recordRes.data.diseaseTypeId)
        if (templateRes.data) {
          const template = templateRes.data
          let assessmentItems = []

          if (Array.isArray(template)) {
            assessmentItems = template[0]?.items || []
          } else if (template.items) {
            assessmentItems = template.items
          }

          this.setData({
            template,
            assessmentItems
          })
        }
      }
    } catch (error) {
      console.error('加载评估模板失败', error)
    }
  },

  // 加载评估详情
  async loadAssessmentDetail() {
    this.setData({ loading: true })
    try {
      const res = await specialDiseaseService.getAssessmentDetail(this.recordId, this.assessmentId)
      if (res.data) {
        const formData = {
          assessmentType: res.data.assessmentType || '综合评估',
          assessmentDate: formatDate(res.data.assessmentDate, 'YYYY-MM-DD'),
          items: res.data.items || {},
          totalScore: res.data.totalScore || 0,
          notes: res.data.notes || ''
        }
        const typeIndex = this.data.assessmentTypes.indexOf(formData.assessmentType)
        this.setData({
          formData,
          typeIndex: typeIndex >= 0 ? typeIndex : 0,
          loading: false
        })
      }
    } catch (error) {
      console.error('加载评估详情失败', error)
      this.setData({ loading: false })
    }
  },

  // 日期选择
  onDateChange(e) {
    this.setData({
      'formData.assessmentDate': e.detail.value
    })
  },

  // 评估类型选择
  onTypeChange(e) {
    const index = e.detail.value
    this.setData({
      typeIndex: index,
      'formData.assessmentType': this.data.assessmentTypes[index]
    })
  },

  // 评分项变化
  onScoreChange(e) {
    const { code } = e.currentTarget.dataset
    const value = e.detail.value

    this.setData({
      [`formData.items.${code}`]: parseInt(value) || 0
    })

    // 计算总分
    this.calculateTotalScore()
  },

  // 计算总分
  calculateTotalScore() {
    let total = 0
    const items = this.data.formData.items

    Object.values(items).forEach(value => {
      const num = parseInt(value) || 0
      total += num
    })

    this.setData({
      'formData.totalScore': total
    })
  },

  // 备注输入
  onNotesInput(e) {
    this.setData({
      'formData.notes': e.detail.value
    })
  },

  // 提交评估
  async submitAssessment() {
    const { formData } = this.data

    if (!formData.assessmentDate) {
      wx.showToast({ title: '请选择评估日期', icon: 'none' })
      return
    }

    this.setData({ submitting: true })

    try {
      const data = {
        assessmentType: formData.assessmentType,
        assessmentDate: formData.assessmentDate,
        items: formData.items,
        totalScore: formData.totalScore,
        notes: formData.notes
      }

      await specialDiseaseService.createAssessment(this.recordId, data)

      wx.showToast({
        title: '提交成功',
        icon: 'success'
      })

      setTimeout(() => {
        wx.navigateBack()
      }, 1500)
    } catch (error) {
      console.error('提交评估失败', error)
      wx.showToast({
        title: '提交失败',
        icon: 'none'
      })
    } finally {
      this.setData({ submitting: false })
    }
  }
})
