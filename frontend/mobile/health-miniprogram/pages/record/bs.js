// pages/record/bs.js
const { request } = require('../../utils/request')

Page({
  data: {
    bloodSugar: '',
    measureType: 'fasting', // fasting, beforeMeal, afterMeal, bedtime
    measureTime: '',
    note: '',
    submitting: false,
    measureTypes: [
      { value: 'fasting', label: '空腹' },
      { value: 'beforeMeal', label: '餐前' },
      { value: 'afterMeal', label: '餐后2小时' },
      { value: 'bedtime', label: '睡前' }
    ]
  },

  onLoad() {
    const now = new Date()
    const measureTime = this.formatTime(now)
    this.setData({ measureTime })
  },

  formatTime(date) {
    const year = date.getFullYear()
    const month = this.padZero(date.getMonth() + 1)
    const day = this.padZero(date.getDate())
    const hour = this.padZero(date.getHours())
    const minute = this.padZero(date.getMinutes())
    
    return `${year}-${month}-${day} ${hour}:${minute}`
  },

  padZero(num) {
    return num < 10 ? '0' + num : num
  },

  // 输入血糖值
  handleBloodSugarInput(e) {
    this.setData({ bloodSugar: e.detail.value })
  },

  // 选择测量类型
  handleTypeChange(e) {
    this.setData({ measureType: e.detail.value })
  },

  // 选择测量时间
  handleTimeChange(e) {
    this.setData({ measureTime: e.detail.value })
  },

  // 输入备注
  handleNoteInput(e) {
    this.setData({ note: e.detail.value })
  },

  // 提交记录
  async handleSubmit() {
    const { bloodSugar, measureType, measureTime, note } = this.data

    if (!bloodSugar) {
      wx.showToast({
        title: '请输入血糖值',
        icon: 'none'
      })
      return
    }

    const bloodSugarNum = parseFloat(bloodSugar)

    if (bloodSugarNum < 1.0 || bloodSugarNum > 35.0) {
      wx.showToast({
        title: '血糖值应在1.0-35.0之间',
        icon: 'none'
      })
      return
    }

    this.setData({ submitting: true })

    try {
      const res = await request({
        url: '/patient/record/blood-sugar',
        method: 'POST',
        data: {
          bloodSugar: bloodSugarNum,
          measureType,
          measureTime,
          note
        }
      })

      if (res.code === 200) {
        wx.showToast({
          title: '记录成功',
          icon: 'success'
        })

        setTimeout(() => {
          wx.navigateBack()
        }, 1500)
      } else {
        throw new Error(res.message || '记录失败')
      }
    } catch (error) {
      wx.showToast({
        title: error.message || '记录失败',
        icon: 'none'
      })
    } finally {
      this.setData({ submitting: false })
    }
  },

  // 血糖评估
  getBSEvaluation(bloodSugar, type) {
    if (type === 'fasting') {
      if (bloodSugar < 3.9) {
        return { level: '低血糖', color: '#3498db', advice: '建议立即补充糖分' }
      } else if (bloodSugar <= 6.1) {
        return { level: '正常', color: '#2ecc71', advice: '继续保持' }
      } else if (bloodSugar <= 7.0) {
        return { level: '空腹血糖受损', color: '#f39c12', advice: '建议控制饮食' }
      } else {
        return { level: '偏高', color: '#e74c3c', advice: '建议就医检查' }
      }
    } else if (type === 'afterMeal') {
      if (bloodSugar < 3.9) {
        return { level: '低血糖', color: '#3498db', advice: '建议立即补充糖分' }
      } else if (bloodSugar <= 7.8) {
        return { level: '正常', color: '#2ecc71', advice: '继续保持' }
      } else if (bloodSugar <= 11.1) {
        return { level: '糖耐量受损', color: '#f39c12', advice: '建议控制饮食' }
      } else {
        return { level: '偏高', color: '#e74c3c', advice: '建议就医检查' }
      }
    } else {
      if (bloodSugar < 3.9) {
        return { level: '低血糖', color: '#3498db' }
      } else if (bloodSugar <= 10.0) {
        return { level: '正常', color: '#2ecc71' }
      } else {
        return { level: '偏高', color: '#e74c3c' }
      }
    }
  }
})
