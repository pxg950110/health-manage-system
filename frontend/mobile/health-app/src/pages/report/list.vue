<template>
  <view class="report-list-page">
    <!-- 报告类型筛选 -->
    <view class="report-tabs">
      <view
        class="tab-item"
        :class="{ active: activeTab === item.value }"
        v-for="item in reportTabs"
        :key="item.value"
        @click="switchTab(item.value)"
      >
        {{ item.label }}
      </view>
    </view>

    <!-- 搜索栏 -->
    <view class="search-bar">
      <view class="search-input">
        <text class="search-icon">🔍</text>
        <input
          class="input"
          type="text"
          v-model="searchKeyword"
          placeholder="搜索报告名称"
          @confirm="handleSearch"
        />
      </view>
    </view>

    <!-- 报告列表 -->
    <scroll-view class="report-list" scroll-y @scrolltolower="loadMore">
      <view
        class="report-item"
        v-for="item in reportList"
        :key="item.id"
        @click="viewReport(item)"
      >
        <view class="report-icon" :class="item.type">
          <text class="icon" :class="'icon-' + item.type"></text>
        </view>

        <view class="report-content">
          <view class="report-header">
            <text class="report-name">{{ item.name }}</text>
            <view class="report-status" :class="item.status">
              {{ statusText[item.status] }}
            </view>
          </view>

          <view class="report-info">
            <text class="info-item" v-if="item.department">{{ item.department }}</text>
            <text class="info-item">{{ item.reportDate }}</text>
          </view>

          <view class="report-summary" v-if="item.summary">
            <text class="summary-text">{{ item.summary }}</text>
          </view>
        </view>

        <view class="report-arrow">
          <text class="arrow">›</text>
        </view>
      </view>

      <!-- 空状态 -->
      <view class="empty-state" v-if="reportList.length === 0 && !loading">
        <text class="empty-icon">📄</text>
        <text class="empty-text">暂无报告记录</text>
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

// 报告类型标签
const reportTabs = [
  { label: '全部', value: 'all' },
  { label: '检验', value: 'lab' },
  { label: '检查', value: 'exam' },
  { label: '影像', value: 'imaging' }
]

const activeTab = ref('all')
const searchKeyword = ref('')
const reportList = ref([])
const loading = ref(false)
const hasMore = ref(true)
const currentPage = ref(1)

const statusText = {
  pending: '待报告',
  processing: '处理中',
  completed: '已完成',
  cancelled: '已取消'
}

// 切换标签
const switchTab = (tab) => {
  activeTab.value = tab
  currentPage.value = 1
  reportList.value = []
  loadReports()
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  reportList.value = []
  loadReports()
}

// 加载报告列表
const loadReports = async () => {
  if (loading.value) return

  try {
    loading.value = true
    const params = {
      page: currentPage.value,
      limit: 10,
      keyword: searchKeyword.value
    }

    if (activeTab.value !== 'all') {
      params.type = activeTab.value
    }

    // 根据类型调用不同的API
    let res
    if (activeTab.value === 'exam' || activeTab.value === 'imaging') {
      res = await api.cdr.getExamReports(params)
    } else {
      res = await api.cdr.getLabReports(params)
    }

    if (res?.list) {
      const list = res.list.map(item => ({
        id: item.id,
        type: activeTab.value === 'exam' || activeTab.value === 'imaging' ? 'exam' : 'lab',
        name: item.reportName || item.examName || item.testName,
        department: item.deptName,
        reportDate: item.reportDate,
        status: item.status || 'completed',
        summary: item.summary || item.mainDiagnosis
      }))

      if (currentPage.value === 1) {
        reportList.value = list
      } else {
        reportList.value.push(...list)
      }
      hasMore.value = list.length >= 10
    }
  } catch (error) {
    console.error('Load reports error:', error)
  } finally {
    loading.value = false
  }
}

// 加载更多
const loadMore = () => {
  if (!hasMore.value || loading.value) return
  currentPage.value++
  loadReports()
}

// 查看报告详情
const viewReport = (item) => {
  uni.navigateTo({
    url: `/pages/report/detail?id=${item.id}&type=${item.type}`
  })
}

onMounted(() => {
  loadReports()
})
</script>

<style lang="scss" scoped>
.report-list-page {
  min-height: 100vh;
  background: #F8F9FA;
}

.report-tabs {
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

.search-bar {
  padding: 20rpx 30rpx;

  .search-input {
    display: flex;
    align-items: center;
    background: #FFFFFF;
    border-radius: 50rpx;
    padding: 20rpx 30rpx;

    .search-icon {
      font-size: 32rpx;
      margin-right: 16rpx;
    }

    .input {
      flex: 1;
      font-size: 28rpx;
    }
  }
}

.report-list {
  height: calc(100vh - 250rpx);
  padding: 0 30rpx 30rpx;
}

.report-item {
  display: flex;
  align-items: center;
  background: #FFFFFF;
  border-radius: 20rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);

  .report-icon {
    width: 80rpx;
    height: 80rpx;
    border-radius: 16rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-right: 20rpx;
    flex-shrink: 0;

    &.lab {
      background: rgba(79, 149, 255, 0.1);
    }

    &.exam,
    &.imaging {
      background: rgba(82, 196, 26, 0.1);
    }

    .icon {
      width: 40rpx;
      height: 40rpx;
    }
  }

  .report-content {
    flex: 1;
    min-width: 0;

    .report-header {
      display: flex;
      align-items: center;
      margin-bottom: 12rpx;

      .report-name {
        flex: 1;
        font-size: 30rpx;
        font-weight: bold;
        color: #333;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .report-status {
        padding: 6rpx 12rpx;
        border-radius: 8rpx;
        font-size: 22rpx;
        white-space: nowrap;
        margin-left: 16rpx;

        &.pending {
          background: rgba(250, 173, 20, 0.1);
          color: #FAAD14;
        }

        &.processing {
          background: rgba(79, 149, 255, 0.1);
          color: #4F95FF;
        }

        &.completed {
          background: rgba(82, 196, 26, 0.1);
          color: #52C41A;
        }

        &.cancelled {
          background: rgba(153, 153, 153, 0.1);
          color: #999;
        }
      }
    }

    .report-info {
      display: flex;
      flex-wrap: wrap;
      gap: 20rpx;
      margin-bottom: 12rpx;

      .info-item {
        font-size: 24rpx;
        color: #999;
      }
    }

    .report-summary {
      .summary-text {
        font-size: 26rpx;
        color: #666;
        overflow: hidden;
        text-overflow: ellipsis;
        display: -webkit-box;
        -webkit-line-clamp: 1;
        -webkit-box-orient: vertical;
      }
    }
  }

  .report-arrow {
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

.load-more {
  padding: 30rpx 0;
  text-align: center;

  .loading-text {
    font-size: 26rpx;
    color: #999;
  }
}

.icon {
  &.icon-lab {
    background: url('/static/icons/lab.png') center/cover no-repeat;
  }

  &.icon-exam,
  &.icon-imaging {
    background: url('/static/icons/exam.png') center/cover no-repeat;
  }
}
</style>
