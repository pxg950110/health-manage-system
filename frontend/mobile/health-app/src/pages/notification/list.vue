<template>
  <view class="notification-page">
    <!-- 顶部操作栏 -->
    <view class="header-actions">
      <text class="unread-info">未读消息 ({{ unreadCount }})</text>
      <view class="mark-all-btn" @click="markAllRead" v-if="unreadCount > 0">
        <text class="btn-text">全部已读</text>
      </view>
    </view>

    <!-- 类型筛选标签 -->
    <view class="type-tabs">
      <view
        class="tab-item"
        :class="{ active: activeType === item.value }"
        v-for="item in typeTabs"
        :key="item.value"
        @click="switchType(item.value)"
      >
        {{ item.label }}
        <text class="count" v-if="item.count > 0">({{ item.count }})</text>
      </view>
    </view>

    <!-- 通知列表 -->
    <scroll-view
      class="notification-list"
      scroll-y
      @scrolltolower="loadMore"
      refresher-enabled
      :refresher-triggered="refreshing"
      @refresherrefresh="onRefresh"
    >
      <view
        class="notification-item"
        :class="{ unread: !item.isRead }"
        v-for="item in notificationList"
        :key="item.id"
        @click="handleNotificationClick(item)"
      >
        <!-- 图标 -->
        <view class="item-icon" :class="item.type">
          <text class="icon-emoji">{{ typeIcon[item.type] }}</text>
          <!-- 未读红点 -->
          <view class="unread-dot" v-if="!item.isRead"></view>
        </view>

        <!-- 内容 -->
        <view class="item-content">
          <view class="item-header">
            <text class="item-title">{{ item.title }}</text>
            <text class="item-time">{{ formatTime(item.createTime) }}</text>
          </view>
          <text class="item-desc">{{ item.content }}</text>
          <view class="item-type-tag" :class="item.type">
            {{ typeText[item.type] }}
          </view>
        </view>
      </view>

      <!-- 空状态 -->
      <view class="empty-state" v-if="notificationList.length === 0 && !loading">
        <text class="empty-icon">🔔</text>
        <text class="empty-text">暂无消息通知</text>
        <text class="empty-hint">您的消息将在这里显示</text>
      </view>

      <!-- 加载更多 -->
      <view class="load-more" v-if="hasMore">
        <text class="loading-text">{{ loading ? '加载中...' : '上拉加载更多' }}</text>
      </view>

      <!-- 没有更多 -->
      <view class="no-more" v-if="!hasMore && notificationList.length > 0">
        <text class="no-more-text">没有更多消息了</text>
      </view>
    </scroll-view>

    <!-- 安全区域 -->
    <view class="safe-area-bottom"></view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import api from '@/services'

// 类型标签
const typeTabs = ref([
  { label: '全部', value: 'all', count: 0 },
  { label: '随访提醒', value: 'followup', count: 0 },
  { label: '健康预警', value: 'health', count: 0 },
  { label: '系统消息', value: 'system', count: 0 }
])

const activeType = ref('all')

// 类型图标映射
const typeIcon = {
  followup: '📋',
  health: '⚠️',
  system: '📢'
}

// 类型文字映射
const typeText = {
  followup: '随访提醒',
  health: '健康预警',
  system: '系统消息'
}

// 通知列表
const notificationList = ref([])
const loading = ref(false)
const refreshing = ref(false)
const hasMore = ref(true)
const currentPage = ref(1)
const unreadCount = ref(0)

// 模拟数据
const mockNotifications = [
  {
    id: 1,
    type: 'followup',
    title: '高血压随访提醒',
    content: '您的高血压随访计划即将到期，请及时完成随访记录填写',
    createTime: new Date(Date.now() - 2 * 60 * 60 * 1000).getTime(),
    isRead: false
  },
  {
    id: 2,
    type: 'health',
    title: '血压异常预警',
    content: '您最近三次血压测量结果显示收缩压持续偏高，建议及时就医',
    createTime: new Date(Date.now() - 5 * 60 * 60 * 1000).getTime(),
    isRead: false
  },
  {
    id: 3,
    type: 'system',
    title: '系统维护通知',
    content: '健康管家系统将于今晚23:00-24:00进行系统维护，期间部分功能可能无法使用',
    createTime: new Date(Date.now() - 8 * 60 * 60 * 1000).getTime(),
    isRead: true
  },
  {
    id: 4,
    type: 'followup',
    title: '糖尿病随访提醒',
    content: '您的糖尿病随访计划已更新，请查看新的随访任务',
    createTime: new Date(Date.now() - 1 * 24 * 60 * 60 * 1000).getTime(),
    isRead: true
  },
  {
    id: 5,
    type: 'health',
    title: '血糖波动提醒',
    content: '您的血糖监测数据显示空腹血糖波动较大，建议注意饮食控制',
    createTime: new Date(Date.now() - 2 * 24 * 60 * 60 * 1000).getTime(),
    isRead: false
  },
  {
    id: 6,
    type: 'system',
    title: '新功能上线',
    content: '健康管理新增风险评估功能，快来体验吧！',
    createTime: new Date(Date.now() - 3 * 24 * 60 * 60 * 1000).getTime(),
    isRead: true
  },
  {
    id: 7,
    type: 'followup',
    title: '体重管理随访',
    content: '您的体重管理随访已完成，感谢您的配合',
    createTime: new Date(Date.now() - 4 * 24 * 60 * 60 * 1000).getTime(),
    isRead: true
  },
  {
    id: 8,
    type: 'health',
    title: '心率异常提醒',
    content: '检测到您静息心率略高于正常范围，建议适当运动并保持良好作息',
    createTime: new Date(Date.now() - 5 * 24 * 60 * 60 * 1000).getTime(),
    isRead: false
  }
]

// 切换类型
const switchType = (type) => {
  activeType.value = type
  currentPage.value = 1
  notificationList.value = []
  loadNotificationList()
}

// 加载通知列表
const loadNotificationList = async () => {
  if (loading.value) return

  try {
    loading.value = true
    const params = {
      type: activeType.value === 'all' ? undefined : activeType.value,
      page: currentPage.value,
      limit: 20
    }

    const res = await api.notification.getList(params)

    if (res?.list) {
      if (currentPage.value === 1) {
        notificationList.value = res.list
      } else {
        notificationList.value.push(...res.list)
      }
      hasMore.value = res.list.length >= 20
    }
  } catch (error) {
    console.error('Load notification list error:', error)
    // 使用模拟数据
    if (currentPage.value === 1) {
      let filteredList = mockNotifications
      if (activeType.value !== 'all') {
        filteredList = mockNotifications.filter(item => item.type === activeType.value)
      }
      notificationList.value = filteredList
      hasMore.value = false
    }
  } finally {
    loading.value = false
  }
}

// 加载未读数量
const loadUnreadCount = async () => {
  try {
    const res = await api.notification.getUnreadCount()
    if (res?.count !== undefined) {
      unreadCount.value = res.count
    }
  } catch (error) {
    console.error('Load unread count error:', error)
    // 使用模拟数据
    unreadCount.value = mockNotifications.filter(item => !item.isRead).length
  }
}

// 加载各类型统计
const loadTypeStats = async () => {
  try {
    const res = await api.notification.getList({ page: 1, limit: 1000 })
    if (res?.list) {
      const allList = res.list
      typeTabs.value[0].count = allList.length
      typeTabs.value[1].count = allList.filter(i => i.type === 'followup').length
      typeTabs.value[2].count = allList.filter(i => i.type === 'health').length
      typeTabs.value[3].count = allList.filter(i => i.type === 'system').length
    }
  } catch (error) {
    console.error('Load type stats error:', error)
    // 使用模拟数据
    typeTabs.value[0].count = mockNotifications.length
    typeTabs.value[1].count = mockNotifications.filter(i => i.type === 'followup').length
    typeTabs.value[2].count = mockNotifications.filter(i => i.type === 'health').length
    typeTabs.value[3].count = mockNotifications.filter(i => i.type === 'system').length
  }
}

// 下拉刷新
const onRefresh = async () => {
  refreshing.value = true
  currentPage.value = 1
  await Promise.all([
    loadNotificationList(),
    loadUnreadCount(),
    loadTypeStats()
  ])
  refreshing.value = false
}

// 加载更多
const loadMore = () => {
  if (!hasMore.value || loading.value) return
  currentPage.value++
  loadNotificationList()
}

// 点击通知
const handleNotificationClick = async (item) => {
  // 标记已读
  if (!item.isRead) {
    try {
      await api.notification.markRead(item.id)
      item.isRead = true
      unreadCount.value = Math.max(0, unreadCount.value - 1)
    } catch (error) {
      console.error('Mark read error:', error)
    }
  }

  // 跳转相关页面
  if (item.type === 'followup' && item.followupId) {
    uni.navigateTo({
      url: `/pages/followup/detail?id=${item.followupId}`
    })
  } else if (item.type === 'health' && item.healthRecordId) {
    uni.navigateTo({
      url: `/pages/health/health`
    })
  }
  // 系统消息暂不跳转
}

// 全部标记已读
const markAllRead = async () => {
  try {
    await api.notification.markAllRead()
    notificationList.value.forEach(item => {
      item.isRead = true
    })
    unreadCount.value = 0
    uni.showToast({
      title: '已全部标记为已读',
      icon: 'success'
    })
  } catch (error) {
    console.error('Mark all read error:', error)
    // 本地更新模拟数据
    notificationList.value.forEach(item => {
      item.isRead = true
    })
    unreadCount.value = 0
    uni.showToast({
      title: '已全部标记为已读',
      icon: 'success'
    })
  }
}

// 格式化时间
const formatTime = (timestamp) => {
  const now = Date.now()
  const diff = now - timestamp
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)

  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 7) return `${days}天前`

  const date = new Date(timestamp)
  const month = date.getMonth() + 1
  const day = date.getDate()
  return `${month}月${day}日`
}

onMounted(() => {
  loadNotificationList()
  loadUnreadCount()
  loadTypeStats()
})
</script>

<style lang="scss" scoped>
.notification-page {
  min-height: 100vh;
  background: linear-gradient(180deg, #F0F5FF 0%, #F8F9FA 100%);
  padding-bottom: constant(safe-area-inset-bottom);
  padding-bottom: env(safe-area-inset-bottom);
}

.header-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 30rpx;
  background: #FFFFFF;

  .unread-info {
    font-size: 28rpx;
    color: #666;
    font-weight: 500;
  }

  .mark-all-btn {
    padding: 12rpx 24rpx;
    background: linear-gradient(135deg, #4F95FF 0%, #3B7FEE 100%);
    border-radius: 50rpx;
    box-shadow: 0 4rpx 12rpx rgba(79, 149, 255, 0.25);

    .btn-text {
      font-size: 24rpx;
      color: #FFFFFF;
      font-weight: 500;
    }
  }
}

.type-tabs {
  display: flex;
  background: #FFFFFF;
  padding: 0 20rpx 20rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);

  .tab-item {
    flex: 1;
    text-align: center;
    padding: 20rpx 10rpx;
    font-size: 28rpx;
    color: #666;
    border-radius: 50rpx;
    transition: all 0.3s;
    position: relative;

    &.active {
      background: linear-gradient(135deg, #4F95FF 0%, #3B7FEE 100%);
      color: #FFFFFF;
      font-weight: bold;
      box-shadow: 0 4rpx 12rpx rgba(79, 149, 255, 0.3);
    }

    .count {
      font-size: 24rpx;
      margin-left: 4rpx;
    }
  }
}

.notification-list {
  height: calc(100vh - 240rpx);
  padding: 20rpx 30rpx;
}

.notification-item {
  display: flex;
  background: #FFFFFF;
  border-radius: 24rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.06);
  transition: all 0.3s;
  position: relative;

  &.unread {
    background: linear-gradient(135deg, #FFFFFF 0%, #F0F9FF 100%);
    border-left: 6rpx solid #4F95FF;

    &::before {
      content: '';
      position: absolute;
      top: 30rpx;
      right: 30rpx;
      width: 16rpx;
      height: 16rpx;
      background: #FF4D4F;
      border-radius: 50%;
      box-shadow: 0 0 0 4rpx rgba(255, 77, 79, 0.2);
    }
  }

  &:active {
    transform: scale(0.98);
    box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.06);
  }

  .item-icon {
    width: 88rpx;
    height: 88rpx;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 24rpx;
    flex-shrink: 0;
    position: relative;

    &.followup {
      background: linear-gradient(135deg, #E8F5E9 0%, #C8E6C9 100%);
    }

    &.health {
      background: linear-gradient(135deg, #FFF3E0 0%, #FFE0B2 100%);
    }

    &.system {
      background: linear-gradient(135deg, #E3F2FD 0%, #BBDEFB 100%);
    }

    .icon-emoji {
      font-size: 44rpx;
    }

    .unread-dot {
      position: absolute;
      top: 0;
      right: 0;
      width: 20rpx;
      height: 20rpx;
      background: #FF4D4F;
      border-radius: 50%;
      border: 4rpx solid #FFFFFF;
    }
  }

  .item-content {
    flex: 1;
    min-width: 0;

    .item-header {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      margin-bottom: 12rpx;

      .item-title {
        flex: 1;
        font-size: 30rpx;
        font-weight: bold;
        color: #333;
        padding-right: 20rpx;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .item-time {
        font-size: 22rpx;
        color: #999;
        white-space: nowrap;
      }
    }

    .item-desc {
      display: block;
      font-size: 26rpx;
      color: #666;
      line-height: 40rpx;
      margin-bottom: 12rpx;
      overflow: hidden;
      text-overflow: ellipsis;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
    }

    .item-type-tag {
      display: inline-block;
      padding: 6rpx 16rpx;
      border-radius: 8rpx;
      font-size: 22rpx;

      &.followup {
        background: rgba(76, 175, 80, 0.12);
        color: #52C41A;
      }

      &.health {
        background: rgba(255, 152, 0, 0.12);
        color: #FAAD14;
      }

      &.system {
        background: rgba(33, 150, 243, 0.12);
        color: #4F95FF;
      }
    }
  }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 200rpx 0;

  .empty-icon {
    font-size: 140rpx;
    margin-bottom: 30rpx;
    opacity: 0.4;
  }

  .empty-text {
    font-size: 28rpx;
    color: #999;
    margin-bottom: 12rpx;
  }

  .empty-hint {
    font-size: 24rpx;
    color: #BBB;
  }
}

.load-more {
  padding: 30rpx 0;
  text-align: center;

  .loading-text {
    font-size: 26rpx;
    color: #999;
  }
}

.no-more {
  padding: 30rpx 0;
  text-align: center;

  .no-more-text {
    font-size: 24rpx;
    color: #CCC;
  }
}

.safe-area-bottom {
  height: constant(safe-area-inset-bottom);
  height: env(safe-area-inset-bottom);
}
</style>
