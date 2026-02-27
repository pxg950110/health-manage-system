// pages/record/bp.js
const { request } = require('../../utils/request')

Page({
  data: {
    systolic: '',
    diastolic: '',
    pulse: '',
    measureTime: '',
    note: '',
    position: 'sitting', // sitting, standing, lying
    arm: 'left', // left, right
    submitting: false
  },

  onLoad() {
    // 设置默认测量时间为当前时间
    const now = new Date()
    const measureTime = this.formatTime(now)
    this.setData({ measureTime })
  },

  // 格式化时间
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

  // 输入收缩压
  handleSystolicInput(e) {
    this.setData({ systolic: e.detail.value })
  },

  // 输入舒张压
  handleDiastolicInput(e) {
    this.setData({ diastolic: e.detail.value })
  },

  // 输入脉搏
  handlePulseInput(e) {
    this.setData({ pulse: e.detail.value })
  },

  // 选择测量时间
  handleTimeChange(e) {
    this.setData({ measureTime: e.detail.value })
  },

  // 选择体位
  handlePositionChange(e) {
    this.setData({ position: e.detail.value })
  },

  // 选择手臂
  handleArmChange(e) {
    this.setData({ arm: e.detail.value })
  },

  // 输入备注
  handleNoteInput(e) {
    this.setData({ note: e.detail.value })
  },

  // 提交记录
  async handleSubmit() {
    const { systolic, diastolic, pulse, measureTime, position, arm, note } = this.data

    // 验证必填项
    if (!systolic || !diastolic) {
      wx.showToast({
        title: '请输入血压值',
        icon: 'none'
      })
      return
    }

    const systolicNum = parseInt(systolic)
    const diastolicNum = parseInt(diastolic)

    if (systolicNum < 60 || systolicNum > 250) {
      wx.showToast({
        title: '收缩压应在60-250之间',
        icon: 'none'
      })
      return
    }

    if (diastolicNum < 40 || diastolicNum > 150) {
      wx.showToast({
        title: '舒张压应在40-150之间',
        icon: 'none'
      })
      return
    }

    if (systolicNum <= diastolicNum) {
      wx.showToast({
        title: '收缩压应大于舒张压',
        icon: 'none'
      })
      return
    }

    this.setData({ submitting: true })

    try {
      const res = await request({
        url: '/patient/record/blood-pressure',
        method: 'POST',
        data: {
          systolic: systolicNum,
          diastolic: diastolicNum,
          pulse: pulse ? parseInt(pulse) : null,
          measureTime,
          position,
          arm,
          note
        }
      })

      if (res.code === 200) {
        wx.showToast({
          title: '记录成功',
          icon: 'success'
        })

        // 返回上一页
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

  // 血压评估
  getBPEvaluation(systolic, diastolic) {
    if (systolic < 90 || diastolic < 60) {
      return { level: '低血压', color: '#3498db' }
    } else if (systolic < 120 && diastolic < 80) {
      return { level: '正常', color: '#2ecc71' }
    } else if (systolic < 140 || diastolic < 90) {
      return { level: '正常高值', color: '#f39c12' }
    } else if (systolic < 160 || diastolic < 100) {
      return { level: '高血压1级', color: '#e67e22' }
    } else if (systolic < 180 || diastolic < 110) {
      return { level: '高血压2级', color: '#e74c3c' }
    } else {
      return { level: '高血压3级', color: '#c0392b' }
    }
  }
})
