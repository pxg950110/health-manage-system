// pages/consult/index.js
const { request } = require('../../utils/request')

Page({
  data: {
    messages: [],
    inputText: '',
    loading: false,
    scrollToView: ''
  },

  onLoad() {
    // 添加欢迎消息
    this.addMessage('assistant', '您好！我是您的健康助手。有什么健康问题需要咨询吗？')
  },

  // 输入消息
  handleInput(e) {
    this.setData({ inputText: e.detail.value })
  },

  // 发送消息
  async handleSend() {
    const { inputText, loading } = this.data
    
    if (!inputText.trim() || loading) return

    const message = inputText.trim()
    
    // 添加用户消息
    this.addMessage('user', message)
    
    this.setData({ 
      inputText: '',
      loading: true 
    })

    try {
      const res = await request({
        url: '/ai/chat',
        method: 'POST',
        data: { message }
      })

      if (res.code === 200) {
        this.addMessage('assistant', res.data.reply)
      } else {
        throw new Error(res.message || '咨询失败')
      }
    } catch (error) {
      console.error('咨询失败', error)
      this.addMessage('assistant', '抱歉，我暂时无法回答您的问题，请稍后再试。')
    } finally {
      this.setData({ loading: false })
    }
  },

  // 添加消息
  addMessage(role, content) {
    const messages = this.data.messages
    messages.push({
      id: Date.now(),
      role,
      content,
      time: this.formatTime(new Date())
    })

    this.setData({ 
      messages,
      scrollToView: `msg-${messages.length - 1}`
    })
  },

  // 格式化时间
  formatTime(date) {
    const hour = this.padZero(date.getHours())
    const minute = this.padZero(date.getMinutes())
    return `${hour}:${minute}`
  },

  padZero(num) {
    return num < 10 ? '0' + num : num
  },

  // 快捷问题
  handleQuickQuestion(e) {
    const question = e.currentTarget.dataset.question
    this.setData({ inputText: question }, () => {
      this.handleSend()
    })
  }
})
