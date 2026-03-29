<template>
  <view class="index-page">
    <!-- 自定义导航栏 -->
    <view class="custom-navbar" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="navbar-content">
        <view class="user-info" @click="goToProfile">
          <view class="avatar-wrap">
            <text class="avatar-text">{{ (userStore.userName || '用')[0] }}</text>
          </view>
          <view class="info">
            <text class="greeting">{{ greeting }}</text>
            <text class="name">{{ userStore.userName || '用户' }}</text>
          </view>
        </view>
        <view class="navbar-actions">
          <view class="icon-btn" @click="goToNotifications">
            <text class="navbar-icon">&#x1F514;</text>
            <view class="badge" v-if="unreadCount > 0">{{ unreadCount }}</view>
          </view>
        </view>
      </view>
    </view>

    <!-- 滚动内容 -->
    <scroll-view class="scroll-content" scroll-y @scrolltolower="loadMore">
      <!-- 健康概览卡片 -->
      <view class="health-overview-card">
        <view class="card-header">
          <view class="header-left">
            <view class="header-icon">
              <text class="heart-icon">&#x2764;</text>
            </view>
            <text class="title">健康概览</text>
          </view>
          <text class="more" @click="goToHealth">查看详情 ></text>
        </view>
        <view class="health-metrics">
          <view class="metric-item" @click="goToRecord('bp')">
            <view class="metric-icon bp-icon">
              <text class="metric-emoji">&#x1FA78;</text>
            </view>
            <view class="metric-content">
              <text class="metric-value">{{ latestBP || '--/--' }}</text>
              <text class="metric-label">血压(mmHg)</text>
            </view>
            <view class="metric-status" :class="bpStatus.class">
              {{ bpStatus.text }}
            </view>
          </view>

          <view class="metric-item" @click="goToRecord('bs')">
            <view class="metric-icon bs-icon">
              <text class="metric-emoji">&#x1F9EE;</text>
            </view>
            <view class="metric-content">
              <text class="metric-value">{{ latestBS || '--' }}</text>
              <text class="metric-label">血糖(mmol/L)</text>
            </view>
            <view class="metric-status" :class="bsStatus.class">
              {{ bsStatus.text }}
            </view>
          </view>

          <view class="metric-item" @click="goToRecord('weight')">
            <view class="metric-icon weight-icon">
              <text class="metric-emoji">&#x2696;</text>
            </view>
            <view class="metric-content">
              <text class="metric-value">{{ latestWeight || '--' }}</text>
              <text class="metric-label">体重(kg)</text>
            </view>
            <view class="metric-status normal">
              正常
            </view>
          </view>
        </view>
      </view>

      <!-- 快捷功能 -->
      <view class="quick-actions">
        <view class="action-item" @click="goToRecord('bp')">
          <view class="action-icon bp-bg">
            <text class="action-emoji">&#x1FA78;</text>
          </view>
          <text>记录血压</text>
        </view>
        <view class="action-item" @click="goToRecord('bs')">
          <view class="action-icon bs-bg">
            <text class="action-emoji">&#x1F9EE;</text>
          </view>
          <text>记录血糖</text>
        </view>
        <view class="action-item" @click="goToRecord('weight')">
          <view class="action-icon weight-bg">
            <text class="action-emoji">&#x2696;</text>
          </view>
          <text>记录体重</text>
        </view>
        <view class="action-item" @click="goToConsult">
          <view class="action-icon ai-bg">
            <text class="action-emoji">&#x1F916;</text>
          </view>
          <text>AI咨询</text>
        </view>
      </view>

      <!-- 待办随访 -->
      <view class="todo-section" v-if="todoFollowups.length > 0">
        <view class="section-header">
          <text class="title">待办随访</text>
          <text class="more" @click="goToFollowup">全部 {{ todoCount }} ></text>
        </view>
        <view class="todo-list">
          <view
            class="todo-item"
            v-for="item in todoFollowups"
            :key="item.id"
            @click="goToFollowupDetail(item.id)"
          >
            <view class="todo-icon">
              <text class="todo-emoji">&#x1F4CB;</text>
            </view>
            <view class="todo-content">
              <text class="todo-title">{{ item.title }}</text>
              <text class="todo-date">截止: {{ formatDate(item.dueDate) }}</text>
            </view>
            <view class="todo-status pending">
              待完成
            </view>
          </view>
        </view>
      </view>

      <!-- 健康提醒 -->
      <view class="reminder-section" v-if="reminders.length > 0">
        <view class="section-header">
          <text class="title">健康提醒</text>
        </view>
        <view class="reminder-list">
          <view
            class="reminder-item"
            v-for="item in reminders"
            :key="item.id"
            :class="item.type"
          >
            <text class="reminder-icon"></text>
            <text class="reminder-text">{{ item.content }}</text>
          </view>
        </view>
      </view>

      <!-- 待填写问卷 -->
      <view class="questionnaire-section" v-if="pendingQuestionnaires.length > 0">
        <view class="section-header">
          <text class="title">待填写问卷</text>
          <text class="more" @click="goToQuestionnaire">全部 ></text>
        </view>
        <scroll-view class="questionnaire-scroll" scroll-x>
          <view
            class="questionnaire-item"
            v-for="item in pendingQuestionnaires"
            :key="item.id"
            @click="goToFillQuestionnaire(item.id)"
          >
            <view class="questionnaire-icon">
              <text class="qn-emoji">&#x1F4DD;</text>
            </view>
            <text class="questionnaire-title">{{ item.title }}</text>
            <text class="questionnaire-desc">{{ item.description }}</text>
          </view>
        </scroll-view>
      </view>

      <!-- 健康资讯 -->
      <view class="news-section">
        <view class="section-header">
          <text class="title">健康资讯</text>
        </view>
        <view class="news-list">
          <view
            class="news-item"
            v-for="item in newsList"
            :key="item.id"
            @click="goToNewsDetail(item.id)"
          >
            <view class="news-image" :style="{ background: item.gradient || 'linear-gradient(135deg, #E5E7EB 0%, #D1D5DB 100%)' }">
              <text class="news-icon">{{ getNewsIcon(item.id) }}</text>
            </view>
            <view class="news-content">
              <text class="news-title">{{ item.title }}</text>
              <text class="news-desc">{{ item.description }}</text>
              <text class="news-time">{{ item.publishTime }}</text>
            </view>
          </view>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import { useHealthStore } from '@/store/health'
import api from '@/services'

const userStore = useUserStore()
const healthStore = useHealthStore()

// 状态栏高度
const statusBarHeight = ref(0)
const unreadCount = ref(0)

// 健康数据
const latestBP = ref('')
const latestBS = ref('')
const latestWeight = ref('')

// 待办随访
const todoFollowups = ref([])
const todoCount = ref(0)

// 健康提醒
const reminders = ref([])

// 待填写问卷
const pendingQuestionnaires = ref([])

// 健康资讯
const newsList = ref([])

// 问候语
const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return '凌晨好'
  if (hour < 9) return '早上好'
  if (hour < 12) return '上午好'
  if (hour < 14) return '中午好'
  if (hour < 18) return '下午好'
  if (hour < 22) return '晚上好'
  return '夜深了'
})

// 血压状态
const bpStatus = computed(() => {
  if (!latestBP.value) return { text: '暂无数据', class: '' }
  const [sys, dia] = latestBP.value.split('/').map(Number)
  if (sys >= 140 || dia >= 90) return { text: '偏高', class: 'warning' }
  if (sys < 90 || dia < 60) return { text: '偏低', class: 'danger' }
  return { text: '正常', class: 'normal' }
})

// 血糖状态
const bsStatus = computed(() => {
  if (!latestBS.value) return { text: '暂无数据', class: '' }
  const value = Number(latestBS.value)
  if (value >= 7.0) return { text: '偏高', class: 'warning' }
  if (value < 3.9) return { text: '偏低', class: 'danger' }
  return { text: '正常', class: 'normal' }
})

// 加载数据
const loadData = async () => {
  try {
    // 获取健康统计
    await healthStore.fetchHealthStats()

    // 获取最新记录
    const [bpRecords, bsRecords, weightRecords] = await Promise.all([
      api.patient.getBloodPressureRecords({ limit: 1 }).catch(() => null),
      api.patient.getBloodSugarRecords({ limit: 1 }).catch(() => null),
      api.patient.getWeightRecords({ limit: 1 }).catch(() => null)
    ])

    if (bpRecords?.[0]) {
      latestBP.value = `${bpRecords[0].systolic}/${bpRecords[0].diastolic}`
    }
    if (bsRecords?.[0]) {
      latestBS.value = bsRecords[0].value
    }
    if (weightRecords?.[0]) {
      latestWeight.value = weightRecords[0].value
    }

    // 获取待办随访
    const todoData = await api.followup.getTodoList({ limit: 3 }).catch(() => null)
    todoFollowups.value = todoData?.list || [
      { id: 1, title: '血压测量随访', dueDate: new Date().toISOString() },
      { id: 2, title: '血糖监测随访', dueDate: new Date(Date.now() + 86400000).toISOString() }
    ]
    todoCount.value = todoData?.total || todoFollowups.value.length

    // 获取待填写问卷
    const qnData = await api.questionnaire.getUserQuestionnaires({
      status: 'pending',
      limit: 5
    }).catch(() => null)
    pendingQuestionnaires.value = qnData?.list || [
      { id: 1, title: '健康评估问卷', description: '全面评估您的健康状况' },
      { id: 2, title: '生活习惯调查', description: '了解您的饮食和运动习惯' }
    ]

    // 获取健康提醒
    reminders.value = [
      { id: 1, type: 'warning', content: '您已超过7天未测量血压' },
      { id: 2, type: 'info', content: '明天上午10点有随访任务' }
    ]

    // 获取健康资讯 - Use gradient blocks instead of images
    newsList.value = [
      {
        id: 1,
        title: '春季养生指南',
        description: '春季是万物复苏的季节，也是养生的好时机...',
        gradient: 'linear-gradient(135deg, #FEF3C7 0%, #FDE68A 100%)',
        publishTime: '2024-03-15'
      },
      {
        id: 2,
        title: '高血压患者饮食注意事项',
        description: '高血压患者在饮食上需要注意以下几点...',
        gradient: 'linear-gradient(135deg, #DBEAFE 0%, #BFDBFE 100%)',
        publishTime: '2024-03-14'
      },
      {
        id: 3,
        title: '糖尿病患者运动建议',
        description: '合理的运动有助于控制血糖水平...',
        gradient: 'linear-gradient(135deg, #D1FAE5 0%, #A7F3D0 100%)',
        publishTime: '2024-03-13'
      }
    ]
  } catch (error) {
    console.error('Load data error:', error)
    // Ensure fallback data is available on error
    if (todoFollowups.value.length === 0) {
      todoFollowups.value = [
        { id: 1, title: '血压测量随访', dueDate: new Date().toISOString() }
      ]
    }
    if (pendingQuestionnaires.value.length === 0) {
      pendingQuestionnaires.value = [
        { id: 1, title: '健康评估问卷', description: '全面评估您的健康状况' }
      ]
    }
    if (newsList.value.length === 0) {
      newsList.value = [
        {
          id: 1,
          title: '健康资讯',
          description: '加载失败，请稍后重试',
          gradient: 'linear-gradient(135deg, #E5E7EB 0%, #D1D5DB 100%)',
          publishTime: ''
        }
      ]
    }
  }
}

// 格式化日期
const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getMonth() + 1}月${date.getDate()}日`
}

// 跳转方法
const goToProfile = () => {
  uni.switchTab({
    url: '/pages/profile/profile'
  })
}

const goToNotifications = () => {
  uni.navigateTo({
    url: '/pages/notification/list'
  })
}

const goToHealth = () => {
  uni.switchTab({
    url: '/pages/health/health'
  })
}

const goToRecord = (type) => {
  uni.navigateTo({
    url: `/pages/record/${type}`
  })
}

const goToConsult = () => {
  uni.navigateTo({
    url: '/pages/consult/consult'
  })
}

const goToFollowup = () => {
  uni.switchTab({
    url: '/pages/followup/followup'
  })
}

const goToFollowupDetail = (id) => {
  uni.navigateTo({
    url: `/pages/followup/detail?id=${id}`
  })
}

const goToQuestionnaire = () => {
  uni.navigateTo({
    url: '/pages/questionnaire/list'
  })
}

const goToFillQuestionnaire = (id) => {
  uni.navigateTo({
    url: `/pages/questionnaire/fill?id=${id}`
  })
}

const goToNewsDetail = (id) => {
  uni.navigateTo({
    url: `/pages/news/detail?id=${id}`
  })
}

const loadMore = () => {
  // 加载更多数据
}

// Get news icon based on ID
const getNewsIcon = (id) => {
  const icons = ['🌸', '💊', '🏃', '🥗', '💤', '💧']
  return icons[id % icons.length] || '📰'
}

onMounted(() => {
  // 获取状态栏高度
  uni.getSystemInfo({
    success: (res) => {
      statusBarHeight.value = res.statusBarHeight
    }
  })

  // 检查登录状态并加载数据
  if (userStore.hasLogin) {
    loadData()
  }
})
</script>

<style lang="scss" scoped>
.index-page {
  min-height: 100vh;
  background: #F8F9FA;
}

.custom-navbar {
  background: linear-gradient(135deg, #4F95FF 0%, #6BA8FF 100%);
  padding-bottom: 20rpx;

  .navbar-content {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 0 30rpx;

    .user-info {
      display: flex;
      align-items: center;

      .avatar-wrap {
        width: 80rpx;
        height: 80rpx;
        border-radius: 50%;
        margin-right: 20rpx;
        border: 4rpx solid rgba(255, 255, 255, 0.3);
        background: rgba(255, 255, 255, 0.2);
        display: flex;
        align-items: center;
        justify-content: center;

        .avatar-text {
          font-size: 32rpx;
          font-weight: bold;
          color: #FFFFFF;
        }
      }

      .info {
        display: flex;
        flex-direction: column;

        .greeting {
          font-size: 24rpx;
          color: rgba(255, 255, 255, 0.8);
          margin-bottom: 4rpx;
        }

        .name {
          font-size: 32rpx;
          font-weight: bold;
          color: #FFFFFF;
        }
      }
    }

    .navbar-actions {
      .icon-btn {
        position: relative;
        width: 64rpx;
        height: 64rpx;
        background: rgba(255, 255, 255, 0.2);
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;

        .navbar-icon {
          font-size: 32rpx;
        }

        .badge {
          position: absolute;
          top: 0;
          right: 0;
          min-width: 32rpx;
          height: 32rpx;
          background: #FF4D4F;
          color: #FFFFFF;
          font-size: 20rpx;
          border-radius: 16rpx;
          display: flex;
          align-items: center;
          justify-content: center;
          padding: 0 8rpx;
        }
      }
    }
  }
}

.scroll-content {
  height: calc(100vh - var(--status-bar-height) - 100rpx);
  padding: 30rpx;
}

.health-overview-card {
  background: linear-gradient(135deg, #4F95FF 0%, #6BA8FF 100%);
  border-radius: 24rpx;
  padding: 30rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 8rpx 30rpx rgba(79, 149, 255, 0.3);

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 30rpx;

    .header-left {
      display: flex;
      align-items: center;

      .header-icon {
        width: 48rpx;
        height: 48rpx;
        margin-right: 12rpx;

        .heart-icon {
          font-size: 36rpx;
          color: #FF6B8A;
          animation: heartbeat 1.5s ease-in-out infinite;
        }
      }
    }

    .title {
      font-size: 32rpx;
      font-weight: bold;
      color: #FFFFFF;
    }

    .more {
      font-size: 26rpx;
      color: rgba(255, 255, 255, 0.8);
    }
  }

  .health-metrics {
    .metric-item {
      display: flex;
      align-items: center;
      padding: 20rpx 24rpx;
      margin-bottom: 16rpx;
      background: rgba(255, 255, 255, 0.15);
      border-radius: 16rpx;

      &:last-child {
        margin-bottom: 0;
      }

      .metric-icon {
        width: 72rpx;
        height: 72rpx;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-right: 20rpx;

        &.bp-icon {
          background: rgba(255, 77, 79, 0.2);
        }

        &.bs-icon {
          background: rgba(82, 196, 26, 0.2);
        }

        &.weight-icon {
          background: rgba(255, 255, 255, 0.2);
        }

        .metric-emoji {
          font-size: 32rpx;
        }
      }

      .metric-content {
        flex: 1;
        display: flex;
        flex-direction: column;

        .metric-value {
          font-size: 36rpx;
          font-weight: bold;
          color: #FFFFFF;
          margin-bottom: 4rpx;
        }

        .metric-label {
          font-size: 24rpx;
          color: rgba(255, 255, 255, 0.7);
        }
      }

      .metric-status {
        padding: 8rpx 16rpx;
        border-radius: 20rpx;
        font-size: 24rpx;
        font-weight: 500;

        &.normal {
          background: rgba(82, 196, 26, 0.2);
          color: #B7FF6E;
        }

        &.warning {
          background: rgba(250, 173, 20, 0.2);
          color: #FFD666;
        }

        &.danger {
          background: rgba(255, 77, 79, 0.2);
          color: #FF9999;
        }
      }
    }
  }
}

@keyframes heartbeat {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.15); }
}

.quick-actions {
  display: flex;
  justify-content: space-around;
  background: #FFFFFF;
  border-radius: 24rpx;
  padding: 40rpx 20rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);

  .action-item {
    display: flex;
    flex-direction: column;
    align-items: center;

    .action-icon {
      width: 96rpx;
      height: 96rpx;
      border-radius: 24rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-bottom: 16rpx;

      &.bp-bg {
        background: linear-gradient(135deg, #FF6B6B, #FF8E8E);
      }

      &.bs-bg {
        background: linear-gradient(135deg, #52C41A, #73D13D);
      }

      &.weight-bg {
        background: linear-gradient(135deg, #4F95FF, #6BA8FF);
      }

      &.ai-bg {
        background: linear-gradient(135deg, #9B59B6, #B07CD8);
      }

      .action-emoji {
        font-size: 40rpx;
      }
    }

    text {
      font-size: 26rpx;
      color: #333;
    }
  }
}

.todo-section,
.reminder-section,
.questionnaire-section,
.news-section {
  background: #FFFFFF;
  border-radius: 24rpx;
  padding: 30rpx;
  margin-bottom: 30rpx;
  box-shadow: 0 4rpx 20rpx rgba(0, 0, 0, 0.05);

  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24rpx;

    .title {
      font-size: 32rpx;
      font-weight: bold;
      color: #333;
    }

    .more {
      font-size: 26rpx;
      color: #999;
    }
  }
}

.todo-list {
  .todo-item {
    display: flex;
    align-items: center;
    padding: 24rpx;
    background: #F8F9FA;
    border-radius: 16rpx;
    margin-bottom: 16rpx;
    border-left: 6rpx solid #4F95FF;

    &:last-child {
      margin-bottom: 0;
    }

    .todo-icon {
      width: 64rpx;
      height: 64rpx;
      background: rgba(79, 149, 255, 0.1);
      border-radius: 12rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-right: 20rpx;

      .todo-emoji {
        font-size: 28rpx;
      }
    }

    .todo-content {
      flex: 1;
      display: flex;
      flex-direction: column;

      .todo-title {
        font-size: 28rpx;
        color: #333;
        margin-bottom: 8rpx;
      }

      .todo-date {
        font-size: 24rpx;
        color: #999;
      }
    }

    .todo-status {
      padding: 8rpx 16rpx;
      border-radius: 20rpx;
      font-size: 24rpx;

      &.pending {
        background: rgba(250, 173, 20, 0.1);
        color: #FAAD14;
      }
    }
  }
}

.reminder-list {
  .reminder-item {
    display: flex;
    align-items: center;
    padding: 20rpx 24rpx;
    background: #FFF8F0;
    border-radius: 12rpx;
    margin-bottom: 12rpx;
    border-left: 6rpx solid #FAAD14;

    &.info {
      background: #F0F8FF;
      border-left-color: #4F95FF;
    }

    &:last-child {
      margin-bottom: 0;
    }

    .reminder-icon {
      width: 32rpx;
      height: 32rpx;
      margin-right: 16rpx;
    }

    .reminder-text {
      font-size: 26rpx;
      color: #666;
    }
  }
}

.questionnaire-scroll {
  white-space: nowrap;

  .questionnaire-item {
    display: inline-block;
    width: 240rpx;
    padding: 24rpx;
    background: #F8F9FA;
    border-radius: 16rpx;
    margin-right: 20rpx;
    vertical-align: top;

    &:last-child {
      margin-right: 0;
    }

    .questionnaire-icon {
      width: 64rpx;
      height: 64rpx;
      background: linear-gradient(135deg, #52C41A, #73D13D);
      border-radius: 12rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      margin-bottom: 16rpx;

      .qn-emoji {
        font-size: 28rpx;
      }
    }

    .questionnaire-title {
      display: block;
      font-size: 28rpx;
      color: #333;
      margin-bottom: 8rpx;
      white-space: normal;
    }

    .questionnaire-desc {
      display: block;
      font-size: 24rpx;
      color: #999;
      white-space: normal;
    }
  }
}

.news-list {
  .news-item {
    display: flex;
    padding: 20rpx 0;
    border-bottom: 1rpx solid #F0F0F0;

    &:last-child {
      border-bottom: none;
    }

    .news-image {
      width: 200rpx;
      height: 140rpx;
      border-radius: 12rpx;
      margin-right: 20rpx;
      flex-shrink: 0;
      display: flex;
      align-items: center;
      justify-content: center;

      .news-icon {
        font-size: 64rpx;
      }
    }

    .news-content {
      flex: 1;
      display: flex;
      flex-direction: column;

      .news-title {
        font-size: 28rpx;
        color: #333;
        margin-bottom: 8rpx;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .news-desc {
        font-size: 24rpx;
        color: #999;
        margin-bottom: auto;
        overflow: hidden;
        text-overflow: ellipsis;
        display: -webkit-box;
        -webkit-line-clamp: 2;
        -webkit-box-orient: vertical;
      }

      .news-time {
        font-size: 22rpx;
        color: #CCC;
      }
    }
  }
}
</style>
