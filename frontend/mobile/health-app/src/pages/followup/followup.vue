<template>
  <view class="followup-page">
    <!-- 状态切换 -->
    <view class="status-tabs">
      <view
        class="tab-item"
        :class="{ active: activeStatus === item.value }"
        v-for="item in statusTabs"
        :key="item.value"
        @click="switchStatus(item.value)"
      >
        {{ item.label }}
        <text class="count" v-if="item.count > 0">({{ item.count }})</text>
      </view>
    </view>

    <!-- 随访列表 -->
    <scroll-view class="followup-list" scroll-y @scrolltolower="loadMore">
      <view
        class="followup-item"
        v-for="item in followupList"
        :key="item.id"
        @click="goToDetail(item.id)"
      >
        <view class="item-header">
          <view class="item-title">{{ item.title }}</view>
          <view class="item-status" :class="item.status">
            {{ statusText[item.status] }}
          </view>
        </view>

        <view class="item-info">
          <view class="info-row">
            <text class="label">随访类型:</text>
            <text class="value">{{ item.type }}</text>
          </view>
          <view class="info-row">
            <text class="label">随访时间:</text>
            <text class="value">{{ item.scheduledDate }}</text>
          </view>
          <view class="info-row" v-if="item.doctor">
            <text class="label">随访医生:</text>
            <text class="value">{{ item.doctor }}</text>
          </view>
        </view>

        <view class="item-footer" v-if="item.status === 'pending'">
          <button class="action-btn primary" @click.stop="startFollowup(item.id)">
            开始随访
          </button>
        </view>
      </view>

      <!-- 空状态 -->
      <view class="empty-state" v-if="followupList.length === 0 && !loading">
        <text class="empty-icon">📋</text>
        <text class="empty-text">暂无随访记录</text>
      </view>

      <!-- 加载更多 -->
      <view class="load-more" v-if="hasMore">
        <text class="loading-text">{{ loading ? '加载中...' : '上拉加载更多' }}</text>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/services'

// 状态标签
const statusTabs = ref([
  { label: '待办', value: 'pending', count: 0 },
  { label: '已完成', value: 'completed', count: 0 },
  { label: '已取消', value: 'cancelled', count: 0 }
])

const activeStatus = ref('pending')

const statusText = {
  pending: '待完成',
  completed: '已完成',
  cancelled: '已取消',
  expired: '已过期'
}

// 随访列表
const followupList = ref([])
const loading = ref(false)
const hasMore = ref(true)
const currentPage = ref(1)

// 切换状态
const switchStatus = (status) => {
  activeStatus.value = status
  currentPage.value = 1
  followupList.value = []
  loadFollowupList()
}

// 加载随访列表
const loadFollowupList = async () => {
  if (loading.value) return

  try {
    loading.value = true
    const params = {
      status: activeStatus.value,
      page: currentPage.value,
      limit: 10
    }

    const res = await api.followup.getList(params)

    if (res?.list) {
      if (currentPage.value === 1) {
        followupList.value = res.list
      } else {
        followupList.value.push(...res.list)
      }
      hasMore.value = res.list.length >= 10
    }
  } catch (error) {
    console.error('Load followup list error:', error)
  } finally {
    loading.value = false
  }
}

// 加载统计数据
const loadStats = async () => {
  try {
    const stats = await api.followup.getStats()
    if (stats) {
      statusTabs.value[0].count = stats.pending || 0
      statusTabs.value[1].count = stats.completed || 0
      statusTabs.value[2].count = stats.cancelled || 0
    }
  } catch (error) {
    console.error('Load stats error:', error)
  }
}

// 加载更多
const loadMore = () => {
  if (!hasMore.value || loading.value) return
  currentPage.value++
  loadFollowupList()
}

// 跳转详情
const goToDetail = (id) => {
  uni.navigateTo({
    url: `/pages/followup/detail?id=${id}`
  })
}

// 开始随访
const startFollowup = (id) => {
  uni.navigateTo({
    url: `/pages/followup/detail?id=${id}&action=start`
  })
}

onMounted(() => {
  loadFollowupList()
  loadStats()
})
</script>

<style lang="scss" scoped>
.followup-page {
  min-height: 100vh;
  background: #F8F9FA;
}

.status-tabs {
  position: sticky;
  top: 0;
  z-index: 10;
  display: flex;
  background: #FFFFFF;
  padding: 20rpx 30rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);

  .tab-item {
    flex: 1;
    text-align: center;
    padding: 20rpx 0;
    font-size: 28rpx;
    color: #666;
    border-radius: 50rpx;
    transition: all 0.3s;

    &.active {
      background: #4F95FF;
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

.followup-list {
  height: calc(100vh - 150rpx);
  padding: 30rpx;
}

.followup-item {
  background: #FFFFFF;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
  border-left: 6rpx solid #4F95FF;

  .item-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 20rpx;
    padding-bottom: 20rpx;
    border-bottom: 1rpx solid #F0F0F0;

    .item-title {
      flex: 1;
      font-size: 32rpx;
      font-weight: bold;
      color: #333;
      padding-right: 20rpx;
    }

    .item-status {
      padding: 8rpx 20rpx;
      border-radius: 50rpx;
      font-size: 24rpx;
      white-space: nowrap;

      &.pending {
        background: rgba(250, 173, 20, 0.15);
        color: #FAAD14;
      }

      &.completed {
        background: rgba(82, 196, 26, 0.15);
        color: #52C41A;
      }

      &.cancelled,
      &.expired {
        background: rgba(153, 153, 153, 0.15);
        color: #999;
      }
    }
  }

  .item-info {
    .info-row {
      display: flex;
      margin-bottom: 12rpx;

      &:last-child {
        margin-bottom: 0;
      }

      .label {
        width: 160rpx;
        font-size: 26rpx;
        color: #999;
      }

      .value {
        flex: 1;
        font-size: 26rpx;
        color: #333;
      }
    }
  }

  .item-footer {
    margin-top: 20rpx;
    padding-top: 20rpx;
    border-top: 1rpx solid #F0F0F0;
    display: flex;
    justify-content: flex-end;

    .action-btn {
      padding: 16rpx 40rpx;
      border-radius: 12rpx;
      font-size: 28rpx;
      border: none;

      &.primary {
        background: #4F95FF;
        color: #FFFFFF;
      }

      &::after {
        border: none;
      }
    }
  }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 150rpx 0;

  .empty-icon {
    font-size: 120rpx;
    margin-bottom: 30rpx;
    opacity: 0.5;
  }

  .empty-text {
    font-size: 28rpx;
    color: #999;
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
</style>
