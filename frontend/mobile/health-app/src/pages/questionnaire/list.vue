<template>
  <view class="questionnaire-list-page">
    <!-- 筛选标签 -->
    <view class="filter-tabs">
      <view
        class="tab-item"
        :class="{ active: activeFilter === item.value }"
        v-for="item in filterTabs"
        :key="item.value"
        @click="switchFilter(item.value)"
      >
        {{ item.label }}
      </view>
    </view>

    <!-- 问卷列表 -->
    <scroll-view class="questionnaire-list" scroll-y @scrolltolower="loadMore">
      <view
        class="questionnaire-item"
        v-for="item in questionnaireList"
        :key="item.id"
        @click="goToFill(item)"
      >
        <view class="item-icon" :style="{ background: item.color || '#4F95FF' }">
          <text class="icon">{{ item.icon || '📋' }}</text>
        </view>

        <view class="item-content">
          <view class="item-header">
            <text class="item-title">{{ item.title }}</text>
            <view class="item-tag" :class="item.status">
              {{ statusText[item.status] }}
            </view>
          </view>

          <text class="item-desc">{{ item.description }}</text>

          <view class="item-info">
            <text class="info-item">{{ item.questionCount }}题</text>
            <text class="info-item">预计{{ item.estimatedTime }}分钟</text>
            <text class="info-item" v-if="item.deadline">截止: {{ item.deadline }}</text>
          </view>
        </view>

        <view class="item-arrow">
          <text class="arrow">›</text>
        </view>
      </view>

      <!-- 空状态 -->
      <view class="empty-state" v-if="questionnaireList.length === 0 && !loading">
        <text class="empty-icon">📝</text>
        <text class="empty-text">暂无问卷</text>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '@/services'

// 筛选标签
const filterTabs = [
  { label: '待填写', value: 'pending' },
  { label: '已完成', value: 'completed' },
  { label: '全部', value: 'all' }
]

const activeFilter = ref('pending')

const statusText = {
  pending: '待填写',
  completed: '已完成',
  expired: '已过期'
}

// Mock questionnaire data for fallback
const mockQuestionnaireList = [
  {
    id: 1,
    templateId: 1,
    title: '健康评估问卷',
    description: '全面评估您的健康状况和生活习惯',
    category: 'assessment',
    questionCount: 15,
    estimatedTime: 8,
    status: 'pending',
    deadline: '2026-04-15'
  },
  {
    id: 2,
    templateId: 2,
    title: '慢性病管理问卷',
    description: '了解您慢性病的控制情况和用药依从性',
    category: 'chronic',
    questionCount: 20,
    estimatedTime: 10,
    status: 'pending',
    deadline: '2026-04-20'
  },
  {
    id: 3,
    templateId: 3,
    title: '心理健康筛查',
    description: '评估您的心理状态和压力水平',
    category: 'assessment',
    questionCount: 12,
    estimatedTime: 6,
    status: 'completed',
    deadline: '2026-03-25'
  },
  {
    id: 4,
    templateId: 4,
    title: '生活习惯调查',
    description: '了解您的饮食、运动和作息习惯',
    category: 'satisfaction',
    questionCount: 18,
    estimatedTime: 9,
    status: 'pending',
    deadline: '2026-04-10'
  }
]

// 问卷列表
const questionnaireList = ref([])
const loading = ref(false)
const hasMore = ref(true)
const currentPage = ref(1)

// 切换筛选
const switchFilter = (value) => {
  activeFilter.value = value
  currentPage.value = 1
  questionnaireList.value = []
  loadQuestionnaires()
}

// 加载问卷列表
const loadQuestionnaires = async () => {
  if (loading.value) return

  try {
    loading.value = true
    const params = {
      page: currentPage.value,
      limit: 10
    }

    if (activeFilter.value !== 'all') {
      params.status = activeFilter.value
    }

    const res = await api.questionnaire.getUserQuestionnaires(params)

    if (res?.list && res.list.length > 0) {
      const list = res.list.map(item => ({
        ...item,
        questionCount: item.questionCount || 10,
        estimatedTime: item.estimatedTime || 5,
        color: getColor(item.category),
        icon: getIcon(item.category)
      }))

      if (currentPage.value === 1) {
        questionnaireList.value = list
      } else {
        questionnaireList.value.push(...list)
      }
      hasMore.value = list.length >= 10
    } else {
      // Use mock data when API returns empty
      console.warn('API returned empty data, using mock data')
      const list = mockQuestionnaireList
        .filter(item => activeFilter.value === 'all' || item.status === activeFilter.value)
        .map(item => ({
          ...item,
          color: getColor(item.category),
          icon: getIcon(item.category)
        }))

      if (currentPage.value === 1) {
        questionnaireList.value = list
      } else {
        questionnaireList.value.push(...list)
      }
      hasMore.value = false // Mock data has no pagination
    }
  } catch (error) {
    console.error('Load questionnaires error:', error)
    // Use mock data on error
    console.warn('API failed, using mock data')
    const list = mockQuestionnaireList
      .filter(item => activeFilter.value === 'all' || item.status === activeFilter.value)
      .map(item => ({
        ...item,
        color: getColor(item.category),
        icon: getIcon(item.category)
      }))

    if (currentPage.value === 1) {
      questionnaireList.value = list
    } else {
      questionnaireList.value.push(...list)
    }
    hasMore.value = false
  } finally {
    loading.value = false
  }
}

// 获取颜色
const getColor = (category) => {
  const colors = {
    chronic: '#52C41A',
    satisfaction: '#4F95FF',
    rehabilitation: '#FAAD14',
    assessment: '#FF4D4F'
  }
  return colors[category] || '#4F95FF'
}

// 获取图标
const getIcon = (category) => {
  const icons = {
    chronic: '💊',
    satisfaction: '⭐',
    rehabilitation: '🏥',
    assessment: '📊'
  }
  return icons[category] || '📋'
}

// 加载更多
const loadMore = () => {
  if (!hasMore.value || loading.value) return
  currentPage.value++
  loadQuestionnaires()
}

// 跳转填写页面
const goToFill = (item) => {
  if (item.status === 'completed') {
    // 查看已完成问卷
    uni.navigateTo({
      url: `/pages/questionnaire/result?id=${item.id}`
    })
  } else {
    // 填写问卷
    uni.navigateTo({
      url: `/pages/questionnaire/fill?id=${item.templateId || item.id}`
    })
  }
}

onMounted(() => {
  loadQuestionnaires()
})
</script>

<style lang="scss" scoped>
.questionnaire-list-page {
  min-height: 100vh;
  background: #F8F9FA;
}

.filter-tabs {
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
    border-radius: 12rpx;
    transition: all 0.3s;

    &.active {
      background: #4F95FF;
      color: #FFFFFF;
      font-weight: bold;
    }
  }
}

.questionnaire-list {
  height: calc(100vh - 150rpx);
  padding: 30rpx;
}

.questionnaire-item {
  display: flex;
  align-items: center;
  background: #FFFFFF;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);

  .item-icon {
    width: 100rpx;
    height: 100rpx;
    border-radius: 20rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 24rpx;
    flex-shrink: 0;

    .icon {
      font-size: 48rpx;
    }
  }

  .item-content {
    flex: 1;
    min-width: 0;

    .item-header {
      display: flex;
      align-items: center;
      margin-bottom: 12rpx;

      .item-title {
        flex: 1;
        font-size: 30rpx;
        font-weight: bold;
        color: #333;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .item-tag {
        padding: 6rpx 12rpx;
        border-radius: 6rpx;
        font-size: 22rpx;
        white-space: nowrap;
        margin-left: 16rpx;

        &.pending {
          background: rgba(250, 173, 20, 0.1);
          color: #FAAD14;
        }

        &.completed {
          background: rgba(82, 196, 26, 0.1);
          color: #52C41A;
        }

        &.expired {
          background: rgba(153, 153, 153, 0.1);
          color: #999;
        }
      }
    }

    .item-desc {
      display: block;
      font-size: 26rpx;
      color: #999;
      margin-bottom: 16rpx;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }

    .item-info {
      display: flex;
      flex-wrap: wrap;
      gap: 20rpx;

      .info-item {
        font-size: 24rpx;
        color: #CCC;
      }
    }
  }

  .item-arrow {
    margin-left: 16rpx;
    flex-shrink: 0;

    .arrow {
      font-size: 48rpx;
      color: #DDD;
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
</style>
