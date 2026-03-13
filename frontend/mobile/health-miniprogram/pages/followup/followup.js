// pages/followup/followup.js
const followupService = require('../../services/followup')
const { formatDate, showToast, showLoading, hideLoading } = require('../../utils/util')

Page({
  data: {
    todoList: [],
    todoCount: 0,
    historyList: [],
    hasMore: true,
    page: 0,
    showModal: false,
    currentId: null,
    formData: {
      systolic: '',
      diastolic: '',
      heartRate: '',
      bloodSugar: '',
      symptoms: '',
      medicationCompliance: 'good'
    },
    followUpTypeText: {
      outpatient: '门诊随访',
      phone: '电话随访',
      home: '家庭随访',
      video: '视频随访'
    },
    statusText: {
      pending: '待完成',
      completed: '已完成',
      missed: '已逾期'
    },
    complianceOptions: [
      { label: '规律服药', value: 'good' },
      { label: '偶尔漏服', value: 'fair' },
      { label: '经常漏服', value: 'poor' }
    ]
  },

  onLoad() {
    this.loadData()
  },

  onShow() {
    this.loadData()
  },

  onPullDownRefresh() {
    this.loadData().then(() => {
      wx.stopPullDownRefresh()
    })
  },

  // 加载数据
  async loadData() {
    await Promise.all([
      this.loadTodoList(),
      this.loadHistory()
    ])
  },

  // 加载待办
  async loadTodoList() {
    try {
      const res = await followupService.getTodoList()
      if (res.code === 200) {
        const todoList = res.data.map(item => ({
          ...item,
          followUpDate: formatDate(item.followUpDate, 'YYYY-MM-DD')
        }))
        this.setData({ 
          todoList,
          todoCount: todoList.filter(i => i.status === 'pending').length
        })
      }
    } catch (error) {
      console.error('加载待办失败', error)
    }
  },

  // 加载历史
  async loadHistory() {
    try {
      const res = await followupService.getFollowUpRecords({ page: this.data.page, size: 10 })
      if (res.code === 200) {
        const historyList = res.data.records.map(item => ({
          ...item,
          followUpDate: formatDate(item.followUpDate, 'YYYY-MM-DD')
        }))
        this.setData({ 
          historyList: this.data.page === 0 ? historyList : [...this.data.historyList, ...historyList],
          hasMore: res.data.records.length >= 10
        })
      }
    } catch (error) {
      console.error('加载历史失败', error)
    }
  },

  // 加载更多
  loadMore() {
    this.setData({ page: this.data.page + 1 })
    this.loadHistory()
  },

  // 查看详情
  goDetail(e) {
    const id = e.currentTarget.dataset.id
    wx.navigateTo({ url: `/pages/followup/detail?id=${id}` })
  },

  // 开始随访
  startFollowUp(e) {
    const id = e.currentTarget.dataset.id
    this.setData({ 
      showModal: true,
      currentId: id,
      formData: {
        systolic: '',
        diastolic: '',
        heartRate: '',
        bloodSugar: '',
        symptoms: '',
        medicationCompliance: 'good'
      }
    })
  },

  // 关闭弹窗
  closeModal() {
    this.setData({ showModal: false, currentId: null })
  },

  // 选择依从性
  selectCompliance(e) {
    const value = e.currentTarget.dataset.value
    this.setData({ 'formData.medicationCompliance': value })
  },

  // 提交随访
  async submitFollowUp() {
    const { formData, currentId } = this.data
    
    if (!formData.systolic || !formData.diastolic) {
      showToast('请填写血压值')
      return
    }

    showLoading('提交中...')
    
    try {
      const res = await followupService.completeFollowUp(currentId, {
        vitalSigns: {
          bloodPressure: [Number(formData.systolic), Number(formData.diastolic)],
          heartRate: Number(formData.heartRate),
          bloodSugar: Number(formData.bloodSugar)
        },
        symptoms: formData.symptoms,
        medicationCompliance: formData.medicationCompliance
      })
      
      hideLoading()
      
      if (res.code === 200) {
        showToast('提交成功', 'success')
        this.closeModal()
        this.loadData()
      } else {
        showToast(res.message || '提交失败')
      }
    } catch (error) {
      hideLoading()
      showToast('提交失败')
    }
  }
})
