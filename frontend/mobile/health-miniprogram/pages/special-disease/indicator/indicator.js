// pages/special-disease/indicator/indicator.js
const specialDiseaseService = require('../../../services/special-disease')
const { formatDate } = require('../../../utils/util')

Page({
  data: {
    recordId: null,
    coreIndicators: [],
    formData: {
    indicatorCode: '',
    indicatorName: '',
    indicatorValue: '',
    unit: '',
    measureDate: '',
    measureMethod: '仪器测量',
    notes: ''
    },
    selectedIndicator: null,
    submitting: false
  },

  onLoad(options) {
    this.recordId = options.recordId
    this.loadCoreIndicators()
    this.initFormData()
  },

  // 初始化表单数据
  initFormData() {
    const now = new Date()
    const measureDate = formatDate(now, 'YYYY-MM-DD HH:mm')
    this.setData({
      'formData.measureDate': measureDate
    })
  },

  // 加载核心指标
  async loadCoreIndicators() {
    try {
    const recordRes = await specialDiseaseService.getRecordDetail(this.recordId)
    if (recordRes.data && recordRes.data.diseaseTypeId) {
      const typeRes = await specialDiseaseService.getDiseaseType(recordRes.data.diseaseTypeId)
      if (typeRes.data && typeRes.data.coreIndicators) {
        this.setData({
          coreIndicators: typeRes.data.coreIndicators
        })
      }
    }
  } catch (error) {
    console.error('加载核心指标失败', error)
  }
  },

  // 选择指标
  onIndicatorChange(e) {
    const index = e.detail.value
    const indicator = this.data.coreIndicators[index]
    if (indicator) {
      this.setData({
        'formData.indicatorCode': indicator.code,
        'formData.indicatorName': indicator.name,
        'formData.unit': indicator.unit,
        selectedIndicator: indicator
      })
    }
  },

  // 输入指标值
  onValueInput(e) {
    this.setData({
      'formData.indicatorValue': e.detail.value
    })
  },

  // 选择测量时间
  onDateTimeChange(e) {
    this.setData({
      'formData.measureDate': e.detail.value
    })
  },

  // 选择测量方法
  onMethodChange(e) {
    const methods = ['仪器测量', '自我感觉', '医院检查', '家庭自测']
    const index = e.detail.value
    this.setData({
      'formData.measureMethod': methods[index]
    })
  },

  // 输入备注
  onNotesInput(e) {
    this.setData({
      'formData.notes': e.detail.value
    })
  },

  // 提交指标
  async submitIndicator() {
    const { formData } = this.data

    if (!formData.indicatorCode) {
      wx.showToast({ title: '请选择指标', icon: 'none' })
      return
    }

    if (!formData.indicatorValue) {
      wx.showToast({ title: '请输入指标值', icon: 'none' })
      return
    }

    this.setData({ submitting: true })

    try {
      const data = {
        indicatorCode: formData.indicatorCode,
        indicatorName: formData.indicatorName,
        indicatorValue: parseFloat(formData.indicatorValue),
        unit: formData.unit,
        measureDate: formData.measureDate,
        measureMethod: formData.measureMethod,
        notes: formData.notes
      }

      await specialDiseaseService.addIndicator(this.recordId, data)

      wx.showToast({
        title: '记录成功',
        icon: 'success'
      })

      // 重置表单
      this.setData({
        'formData.indicatorCode': '',
        'formData.indicatorName': '',
        'formData.indicatorValue': '',
        'formData.notes': '',
        selectedIndicator: null
      })

    } catch (error) {
      console.error('提交指标失败', error)
      wx.showToast({
        title: '记录失败',
        icon: 'none'
      })
    } finally {
      this.setData({ submitting: false })
    }
  },

  // 查看历史记录
  viewHistory() {
    wx.navigateTo({
      url: `/pages/special-disease/detail/detail?id=${this.recordId}&tab=indicator`
    })
  }
})
