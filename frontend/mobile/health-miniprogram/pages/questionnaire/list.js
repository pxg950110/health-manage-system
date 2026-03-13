// pages/questionnaire/list.js
const { request } = require('../../utils/request')

Page({
  data: {
    questionnaireList: [],
    loading: false,
    activeTab: 'todo', // todo, completed
    tabs: [
      { key: 'todo', label: '待填写' },
      { key: 'completed', label: '已完成' }
    ]
  },

  onLoad() {
    this.loadQuestionnaires()
  },

  onShow() {
    this.loadQuestionnaires()
  },

  onPullDownRefresh() {
    this.loadQuestionnaires().then(() => {
      wx.stopPullDownRefresh()
    })
  },

  // 加载问卷列表
  async loadQuestionnaires() {
    this.setData({ loading: true })

    try {
      const res = await request({
        url: '/questionnaire/user',
        method: 'GET',
        data: {
          status: this.data.activeTab
        }
      })

      if (res.code === 200) {
        const questionnaireList = res.data.map(item => ({
          ...item,
          statusText: this.getStatusText(item.status),
          createTimeText: this.formatTime(item.createTime)
        }))
        
        this.setData({ questionnaireList })
      }
    } catch (error) {
      console.error('加载问卷失败', error)
      wx.showToast({
        title: '加载失败',
        icon: 'none'
      })
    } finally {
      this.setData({ loading: false })
    }
  },

  // 切换tab
  handleTabChange(e) {
    const tab = e.currentTarget.dataset.tab
    this.setData({ activeTab: tab }, () => {
      this.loadQuestionnaires()
    })
  },

  // 跳转问卷详情
  goQuestionnaireDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/questionnaire/fill?id=${id}`
    })
  },

  // 状态文本
  getStatusText(status) {
    const map = {
      pending: '待填写',
      in_progress: '进行中',
      completed: '已完成',
      expired: '已过期'
    }
    return map[status] || status
  },

  // 格式化时间
  formatTime(timestamp) {
    const date = new Date(timestamp)
    const now = new Date()
    const diff = now - date
    
    if (diff < 60000) {
      return '刚刚'
    } else if (diff < 3600000) {
      return Math.floor(diff / 60000) + '分钟前'
    } else if (diff < 86400000) {
      return Math.floor(diff / 3600000) + '小时前'
    } else {
      const month = date.getMonth() + 1
      const day = date.getDate()
      return `${month}月${day}日`
    }
  }
})
