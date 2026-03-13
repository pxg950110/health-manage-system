// pages/followup/detail.js
const { request } = require('../../utils/request')

Page({
  data: {
    followupId: null,
    followup: null,
    formData: {
      systolic: '',
      diastolic: '',
      heartRate: '',
      bloodSugar: '',
      weight: '',
      symptoms: [],
      medicationCompliance: '',
      notes: ''
    },
    symptomOptions: [
      { value: 'headache', label: '头痛' },
      { value: 'dizziness', label: '头晕' },
      { value: 'fatigue', label: '乏力' },
      { value: 'chest_pain', label: '胸痛' },
      { value: 'shortness_breath', label: '气短' },
      { value: 'nausea', label: '恶心' },
      { value: 'insomnia', label: '失眠' },
      { value: 'edema', label: '水肿' }
    ],
    complianceOptions: [
      { value: 'good', label: '规律服药' },
      { value: 'fair', label: '偶尔漏服' },
      { value: 'poor', label: '经常漏服' },
      { value: 'none', label: '未服药' }
    ],
    submitting: false
  },

  onLoad(options) {
    const { id } = options
    if (id) {
      this.setData({ followupId: id })
      this.loadFollowup(id)
    }
  },

  // 加载随访详情
  async loadFollowup(id) {
    try {
      const res = await request({
        url: `/followup/${id}`,
        method: 'GET'
      })

      if (res.code === 200) {
        this.setData({ followup: res.data })
      }
    } catch (error) {
      console.error('加载随访详情失败', error)
      wx.showToast({
        title: '加载失败',
        icon: 'none'
      })
    }
  },

  // 输入收缩压
  handleSystolicInput(e) {
    this.setData({ 'formData.systolic': e.detail.value })
  },

  // 输入舒张压
  handleDiastolicInput(e) {
    this.setData({ 'formData.diastolic': e.detail.value })
  },

  // 输入心率
  handleHeartRateInput(e) {
    this.setData({ 'formData.heartRate': e.detail.value })
  },

  // 输入血糖
  handleBloodSugarInput(e) {
    this.setData({ 'formData.bloodSugar': e.detail.value })
  },

  // 输入体重
  handleWeightInput(e) {
    this.setData({ 'formData.weight': e.detail.value })
  },

  // 选择症状
  handleSymptomChange(e) {
    this.setData({ 'formData.symptoms': e.detail.value })
  },

  // 选择服药依从性
  handleComplianceChange(e) {
    this.setData({ 'formData.medicationCompliance': e.detail.value })
  },

  // 输入备注
  handleNotesInput(e) {
    this.setData({ 'formData.notes': e.detail.value })
  },

  // 提交随访
  async handleSubmit() {
    const { followupId, formData } = this.data

    // 验证必填项
    if (!formData.systolic || !formData.diastolic) {
      wx.showToast({
        title: '请填写血压值',
        icon: 'none'
      })
      return
    }

    this.setData({ submitting: true })

    try {
      const res = await request({
        url: `/followup/${followupId}/complete`,
        method: 'POST',
        data: {
          ...formData,
          systolic: parseInt(formData.systolic),
          diastolic: parseInt(formData.diastolic),
          heartRate: formData.heartRate ? parseInt(formData.heartRate) : null,
          bloodSugar: formData.bloodSugar ? parseFloat(formData.bloodSugar) : null,
          weight: formData.weight ? parseFloat(formData.weight) : null
        }
      })

      if (res.code === 200) {
        wx.showModal({
          title: '提交成功',
          content: '随访已完成！',
          showCancel: false,
          success: () => {
            wx.navigateBack()
          }
        })
      } else {
        throw new Error(res.message || '提交失败')
      }
    } catch (error) {
      wx.showToast({
        title: error.message || '提交失败',
        icon: 'none'
      })
    } finally {
      this.setData({ submitting: false })
    }
  }
})
