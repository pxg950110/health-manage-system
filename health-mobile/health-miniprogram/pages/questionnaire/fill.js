// pages/questionnaire/fill.js
const { request } = require('../../utils/request')

Page({
  data: {
    questionnaireId: null,
    questionnaire: null,
    questions: [],
    answers: {},
    currentIndex: 0,
    progress: 0,
    submitting: false
  },

  onLoad(options) {
    const { id } = options
    if (id) {
      this.setData({ questionnaireId: id })
      this.loadQuestionnaire(id)
    }
  },

  // 加载问卷详情
  async loadQuestionnaire(id) {
    try {
      const res = await request({
        url: `/questionnaire/templates/${id}`,
        method: 'GET'
      })

      if (res.code === 200) {
        const questions = res.data.questions || []
        
        this.setData({
          questionnaire: res.data,
          questions,
          progress: 0
        })
      }
    } catch (error) {
      console.error('加载问卷失败', error)
      wx.showToast({
        title: '加载失败',
        icon: 'none'
      })
    }
  },

  // 单选题选择
  handleRadioChange(e) {
    const { questionId } = e.currentTarget.dataset
    const value = e.detail.value
    
    this.setData({
      [`answers.${questionId}`]: value
    }, () => {
      this.updateProgress()
    })
  },

  // 多选题选择
  handleCheckboxChange(e) {
    const { questionId } = e.currentTarget.dataset
    const values = e.detail.value
    
    this.setData({
      [`answers.${questionId}`]: values
    }, () => {
      this.updateProgress()
    })
  },

  // 文本输入
  handleTextInput(e) {
    const { questionId } = e.currentTarget.dataset
    const value = e.detail.value
    
    this.setData({
      [`answers.${questionId}`]: value
    }, () => {
      this.updateProgress()
    })
  },

  // 更新进度
  updateProgress() {
    const { questions, answers } = this.data
    const total = questions.length
    let completed = 0
    
    questions.forEach(q => {
      const answer = answers[q.id]
      if (answer !== undefined && answer !== '' && 
          (Array.isArray(answer) ? answer.length > 0 : true)) {
        completed++
      }
    })
    
    const progress = Math.round((completed / total) * 100)
    this.setData({ progress })
  },

  // 上一题
  prevQuestion() {
    const { currentIndex } = this.data
    if (currentIndex > 0) {
      this.setData({ currentIndex: currentIndex - 1 })
    }
  },

  // 下一题
  nextQuestion() {
    const { currentIndex, questions } = this.data
    if (currentIndex < questions.length - 1) {
      this.setData({ currentIndex: currentIndex + 1 })
    }
  },

  // 提交问卷
  async handleSubmit() {
    const { questionnaireId, answers } = this.data
    
    // 验证必答题
    const { questions } = this.data
    for (let q of questions) {
      if (q.required) {
        const answer = answers[q.id]
        if (!answer || (Array.isArray(answer) && answer.length === 0)) {
          wx.showToast({
            title: '请完成所有必答题',
            icon: 'none'
          })
          return
        }
      }
    }

    this.setData({ submitting: true })

    try {
      const res = await request({
        url: '/questionnaire/submit',
        method: 'POST',
        data: {
          questionnaireId,
          answers
        }
      })

      if (res.code === 200) {
        wx.showModal({
          title: '提交成功',
          content: '感谢您的参与！',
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
