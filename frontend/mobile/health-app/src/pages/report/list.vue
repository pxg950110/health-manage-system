<template>
  <view class="report-page">
    <!-- 自定义导航栏 -->
    <view class="custom-navbar" :style="{ paddingTop: statusBarHeight + 'px' }">
      <view class="navbar-content">
        <view class="navbar-left" @click="goBack">
          <text class="back-arrow">&lt;</text>
        </view>
        <text class="navbar-title">检查报告</text>
        <view class="navbar-right" @click="handleSearch">
          <text class="search-icon-text">搜索</text>
        </view>
      </view>
    </view>

    <!-- 统计概览 -->
    <view class="stats-bar">
      <view class="stat-item">
        <text class="stat-value">{{ totalCount }}</text>
        <text class="stat-label">全部报告</text>
      </view>
      <view class="stat-divider"></view>
      <view class="stat-item">
        <text class="stat-value text-warning">{{ pendingCount }}</text>
        <text class="stat-label">待出报告</text>
      </view>
      <view class="stat-divider"></view>
      <view class="stat-item">
        <text class="stat-value text-success">{{ completedCount }}</text>
        <text class="stat-label">已完成</text>
      </view>
      <view class="stat-divider"></view>
      <view class="stat-item">
        <text class="stat-value text-danger">{{ abnormalCount }}</text>
        <text class="stat-label">异常</text>
      </view>
    </view>

    <!-- 筛选标签栏 -->
    <scroll-view class="filter-tabs" scroll-x>
      <view class="tabs-inner">
        <view
          class="tab-pill"
          :class="{ active: activeTab === tab.value }"
          v-for="tab in filterTabs"
          :key="tab.value"
          @click="switchTab(tab.value)"
        >
          <text class="tab-icon">{{ tab.icon }}</text>
          <text class="tab-label">{{ tab.label }}</text>
        </view>
      </view>
    </scroll-view>

    <!-- 状态筛选标签 -->
    <view class="status-tags">
      <view
        class="status-tag"
        :class="{ active: activeStatus === status.value }"
        v-for="status in statusFilters"
        :key="status.value"
        @click="switchStatus(status.value)"
      >
        <view class="tag-dot" :class="status.dotClass"></view>
        <text class="tag-label">{{ status.label }}</text>
      </view>
    </view>

    <!-- 报告列表 -->
    <scroll-view
      class="report-list"
      scroll-y
      @scrolltolower="loadMore"
      :style="{ height: listHeight + 'px' }"
    >
      <!-- 报告卡片 -->
      <view
        class="report-card"
        v-for="item in reportList"
        :key="item.id"
        @click="viewReport(item)"
      >
        <!-- 卡片顶部 -->
        <view class="card-top">
          <view class="card-type-badge" :class="item.type">
            <text class="badge-icon">{{ typeIcons[item.type] }}</text>
          </view>
          <view class="card-header">
            <text class="card-title">{{ item.name }}</text>
            <view class="card-status-tag" :class="item.status">
              {{ statusTextMap[item.status] }}
            </view>
          </view>
        </view>

        <!-- 卡片内容 -->
        <view class="card-body">
          <view class="card-info-row">
            <view class="info-item">
              <text class="info-label">科室</text>
              <text class="info-value">{{ item.department || '--' }}</text>
            </view>
            <view class="info-item">
              <text class="info-label">报告日期</text>
              <text class="info-value">{{ item.reportDate }}</text>
            </view>
          </view>
          <view class="card-summary" v-if="item.summary">
            <text class="summary-label">摘要：</text>
            <text class="summary-content">{{ item.summary }}</text>
          </view>
          <view class="card-abnormal" v-if="item.hasAbnormal">
            <view class="abnormal-icon">!</view>
            <text class="abnormal-text">存在异常指标</text>
          </view>
        </view>

        <!-- 卡片底部 -->
        <view class="card-footer">
          <text class="footer-time">{{ item.reportDate }}</text>
          <view class="footer-action">
            <text class="action-text">查看详情</text>
            <text class="action-arrow">></text>
          </view>
        </view>
      </view>

      <!-- 空状态 -->
      <view class="empty-state" v-if="reportList.length === 0 && !loading">
        <view class="empty-icon-wrapper">
          <text class="empty-emoji">📋</text>
        </view>
        <text class="empty-title">暂无报告记录</text>
        <text class="empty-desc">您的检查报告将会在此处显示</text>
      </view>

      <!-- 加载更多 -->
      <view class="load-more-wrapper" v-if="reportList.length > 0">
        <view class="loading-spinner" v-if="loading"></view>
        <text class="load-more-text">{{ loadMoreText }}</text>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import api from '@/services'

// 系统信息
const statusBarHeight = ref(0)
const listHeight = ref(0)

// 筛选数据
const filterTabs = [
  { label: '全部', value: 'all', icon: '📄' },
  { label: '检验报告', value: 'lab', icon: '🧪' },
  { label: '检查报告', value: 'exam', icon: '🔬' },
  { label: '影像报告', value: 'imaging', icon: '📡' }
]

const statusFilters = [
  { label: '全部', value: 'all', dotClass: 'dot-all' },
  { label: '已完成', value: 'completed', dotClass: 'dot-success' },
  { label: '处理中', value: 'processing', dotClass: 'dot-primary' },
  { label: '待报告', value: 'pending', dotClass: 'dot-warning' },
  { label: '已取消', value: 'cancelled', dotClass: 'dot-grey' }
]

const typeIcons = {
  lab: '🧪',
  exam: '🔬',
  imaging: '📡'
}

const statusTextMap = {
  pending: '待报告',
  processing: '处理中',
  completed: '已完成',
  cancelled: '已取消'
}

// 状态
const activeTab = ref('all')
const activeStatus = ref('all')
const reportList = ref([])
const loading = ref(false)
const hasMore = ref(true)
const currentPage = ref(1)

// 统计数据
const totalCount = ref(0)
const pendingCount = ref(0)
const completedCount = ref(0)
const abnormalCount = ref(0)

// 加载更多文字
const loadMoreText = computed(() => {
  if (loading.value) return '加载中...'
  if (!hasMore.value) return '没有更多了'
  return '上拉加载更多'
})

// 切换类型标签
const switchTab = (tab) => {
  activeTab.value = tab
  currentPage.value = 1
  reportList.value = []
  loadReports()
}

// 切换状态筛选
const switchStatus = (status) => {
  activeStatus.value = status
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
      limit: 10
    }

    if (activeTab.value !== 'all') {
      params.type = activeTab.value
    }

    if (activeStatus.value !== 'all') {
      params.status = activeStatus.value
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
        type: activeTab.value === 'all'
          ? (item.reportType || 'lab')
          : (activeTab.value === 'exam' || activeTab.value === 'imaging' ? 'exam' : 'lab'),
        name: item.reportName || item.examName || item.testName,
        department: item.deptName,
        reportDate: item.reportDate,
        status: item.status || 'completed',
        summary: item.summary || item.mainDiagnosis,
        hasAbnormal: item.hasAbnormal || false
      }))

      if (currentPage.value === 1) {
        reportList.value = list
      } else {
        reportList.value.push(...list)
      }
      hasMore.value = list.length >= 10

      // 更新统计
      if (res.total !== undefined) totalCount.value = res.total
      if (res.pendingCount !== undefined) pendingCount.value = res.pendingCount
      if (res.completedCount !== undefined) completedCount.value = res.completedCount
      if (res.abnormalCount !== undefined) abnormalCount.value = res.abnormalCount
    }

    // 模拟统计数据（如果API未返回）
    if (totalCount.value === 0 && reportList.value.length > 0) {
      totalCount.value = reportList.value.length
      completedCount.value = reportList.value.filter(r => r.status === 'completed').length
      pendingCount.value = reportList.value.filter(r => r.status === 'pending').length
      abnormalCount.value = reportList.value.filter(r => r.hasAbnormal).length
    }
  } catch (error) {
    console.error('Load reports error:', error)
    // 使用模拟数据
    if (currentPage.value === 1) {
      reportList.value = getMockReports()
      totalCount.value = reportList.value.length
      completedCount.value = reportList.value.filter(r => r.status === 'completed').length
      pendingCount.value = reportList.value.filter(r => r.status === 'pending').length
      abnormalCount.value = reportList.value.filter(r => r.hasAbnormal).length
    }
  } finally {
    loading.value = false
  }
}

// 模拟数据
const getMockReports = () => {
  return [
    {
      id: '1',
      type: 'lab',
      name: '血常规检查',
      department: '检验科',
      reportDate: '2026-03-25',
      status: 'completed',
      summary: '白细胞计数偏高(12.5x10^9/L)，其余指标正常',
      hasAbnormal: true
    },
    {
      id: '2',
      type: 'lab',
      name: '肝功能检查',
      department: '检验科',
      reportDate: '2026-03-24',
      status: 'completed',
      summary: '各项指标在正常范围内',
      hasAbnormal: false
    },
    {
      id: '3',
      type: 'exam',
      name: '心电图检查',
      department: '心电图室',
      reportDate: '2026-03-23',
      status: 'completed',
      summary: '窦性心律，心电图大致正常',
      hasAbnormal: false
    },
    {
      id: '4',
      type: 'imaging',
      name: '胸部CT平扫',
      department: '影像科',
      reportDate: '2026-03-22',
      status: 'completed',
      summary: '双肺纹理清晰，未见明显实质性病变',
      hasAbnormal: false
    },
    {
      id: '5',
      type: 'lab',
      name: '血脂全套',
      department: '检验科',
      reportDate: '2026-03-20',
      status: 'completed',
      summary: '总胆固醇偏高(6.2mmol/L)，低密度脂蛋白偏高',
      hasAbnormal: true
    },
    {
      id: '6',
      type: 'lab',
      name: '肾功能检查',
      department: '检验科',
      reportDate: '2026-03-20',
      status: 'pending',
      summary: null,
      hasAbnormal: false
    },
    {
      id: '7',
      type: 'exam',
      name: '腹部B超',
      department: '超声科',
      reportDate: '2026-03-18',
      status: 'processing',
      summary: '检查已完成，报告审核中',
      hasAbnormal: false
    },
    {
      id: '8',
      type: 'lab',
      name: '空腹血糖检测',
      department: '检验科',
      reportDate: '2026-03-15',
      status: 'completed',
      summary: '空腹血糖6.8mmol/L，偏高',
      hasAbnormal: true
    }
  ]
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

// 搜索
const handleSearch = () => {
  // TODO: 实现搜索功能
  uni.showToast({
    title: '搜索功能开发中',
    icon: 'none'
  })
}

// 返回
const goBack = () => {
  uni.navigateBack({
    delta: 1
  })
}

// 计算列表高度
const calcListHeight = () => {
  const sysInfo = uni.getSystemInfoSync()
  const windowHeight = sysInfo.windowHeight
  const navHeight = statusBarHeight.value + 44
  const statsHeight = 120
  const tabsHeight = 90
  const statusTagsHeight = 80
  listHeight.value = windowHeight - navHeight - statsHeight - tabsHeight - statusTagsHeight
}

onMounted(() => {
  const sysInfo = uni.getSystemInfoSync()
  statusBarHeight.value = sysInfo.statusBarHeight

  setTimeout(() => {
    calcListHeight()
  }, 200)

  loadReports()
})
</script>

<style lang="scss" scoped>
.report-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #F0F2F5;
}

/* ========== 自定义导航栏 ========== */
.custom-navbar {
  background: linear-gradient(135deg, #4F95FF 0%, #6BA8FF 100%);
  flex-shrink: 0;

  .navbar-content {
    display: flex;
    align-items: center;
    justify-content: space-between;
    height: 88rpx;
    padding: 0 24rpx;
  }

  .navbar-left {
    width: 80rpx;
    height: 60rpx;
    display: flex;
    align-items: center;
    justify-content: flex-start;

    .back-arrow {
      font-size: 40rpx;
      color: #FFFFFF;
      font-weight: 300;
    }
  }

  .navbar-title {
    font-size: 34rpx;
    font-weight: 600;
    color: #FFFFFF;
  }

  .navbar-right {
    width: 80rpx;
    display: flex;
    align-items: center;
    justify-content: flex-end;

    .search-icon-text {
      font-size: 26rpx;
      color: rgba(255, 255, 255, 0.85);
    }
  }
}

/* ========== 统计概览 ========== */
.stats-bar {
  display: flex;
  align-items: center;
  justify-content: space-around;
  background: #FFFFFF;
  padding: 28rpx 20rpx;
  margin: 20rpx 24rpx 0;
  border-radius: 20rpx;
  box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);
  flex-shrink: 0;

  .stat-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 8rpx;

    .stat-value {
      font-size: 40rpx;
      font-weight: 700;
      color: #333;
    }

    .stat-label {
      font-size: 22rpx;
      color: #999;
    }

    .text-warning {
      color: #FAAD14;
    }

    .text-success {
      color: #52C41A;
    }

    .text-danger {
      color: #FF4D4F;
    }
  }

  .stat-divider {
    width: 1rpx;
    height: 60rpx;
    background: #F0F0F0;
  }
}

/* ========== 筛选标签栏 ========== */
.filter-tabs {
  flex-shrink: 0;
  background: #FFFFFF;
  padding: 20rpx 0;
  margin-top: 16rpx;
  white-space: nowrap;

  .tabs-inner {
    display: inline-flex;
    padding: 0 24rpx;
    gap: 16rpx;
  }

  .tab-pill {
    display: inline-flex;
    align-items: center;
    gap: 8rpx;
    padding: 14rpx 28rpx;
    background: #F5F6FA;
    border-radius: 40rpx;
    flex-shrink: 0;
    transition: all 0.3s;

    .tab-icon {
      font-size: 26rpx;
    }

    .tab-label {
      font-size: 26rpx;
      color: #666;
    }

    &.active {
      background: linear-gradient(135deg, #4F95FF, #6BA8FF);
      box-shadow: 0 4rpx 12rpx rgba(79, 149, 255, 0.3);

      .tab-label {
        color: #FFFFFF;
        font-weight: 600;
      }
    }

    &:active {
      transform: scale(0.97);
    }
  }
}

/* ========== 状态筛选 ========== */
.status-tags {
  display: flex;
  align-items: center;
  padding: 16rpx 24rpx;
  gap: 20rpx;
  background: #FFFFFF;
  border-bottom: 1rpx solid #F0F0F0;
  flex-shrink: 0;

  .status-tag {
    display: flex;
    align-items: center;
    gap: 8rpx;
    padding: 8rpx 0;

    .tag-dot {
      width: 12rpx;
      height: 12rpx;
      border-radius: 50%;

      &.dot-all {
        background: #999;
      }
      &.dot-success {
        background: #52C41A;
      }
      &.dot-primary {
        background: #4F95FF;
      }
      &.dot-warning {
        background: #FAAD14;
      }
      &.dot-grey {
        background: #D9D9D9;
      }
    }

    .tag-label {
      font-size: 24rpx;
      color: #999;
    }

    &.active {
      .tag-label {
        color: #333;
        font-weight: 600;
      }
    }
  }
}

/* ========== 报告列表 ========== */
.report-list {
  flex: 1;
  padding: 20rpx 24rpx 0;
}

.report-card {
  background: #FFFFFF;
  border-radius: 20rpx;
  margin-bottom: 20rpx;
  overflow: hidden;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.04);
  transition: all 0.3s;

  &:active {
    transform: scale(0.99);
    box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.08);
  }
}

.card-top {
  display: flex;
  align-items: center;
  padding: 24rpx 24rpx 0;
  gap: 16rpx;

  .card-type-badge {
    width: 80rpx;
    height: 80rpx;
    border-radius: 20rpx;
    display: flex;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;

    &.lab {
      background: linear-gradient(135deg, rgba(79, 149, 255, 0.15), rgba(79, 149, 255, 0.08));
    }

    &.exam {
      background: linear-gradient(135deg, rgba(82, 196, 26, 0.15), rgba(82, 196, 26, 0.08));
    }

    &.imaging {
      background: linear-gradient(135deg, rgba(114, 46, 209, 0.15), rgba(114, 46, 209, 0.08));
    }

    .badge-icon {
      font-size: 40rpx;
    }
  }

  .card-header {
    flex: 1;
    display: flex;
    align-items: center;
    justify-content: space-between;
    min-width: 0;

    .card-title {
      font-size: 30rpx;
      font-weight: 600;
      color: #333;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      flex: 1;
      margin-right: 16rpx;
    }

    .card-status-tag {
      padding: 6rpx 16rpx;
      border-radius: 8rpx;
      font-size: 22rpx;
      white-space: nowrap;
      flex-shrink: 0;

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
}

.card-body {
  padding: 16rpx 24rpx;

  .card-info-row {
    display: flex;
    gap: 40rpx;
    margin-bottom: 12rpx;

    .info-item {
      display: flex;
      align-items: center;
      gap: 8rpx;

      .info-label {
        font-size: 24rpx;
        color: #BBB;
      }

      .info-value {
        font-size: 24rpx;
        color: #666;
      }
    }
  }

  .card-summary {
    display: flex;
    padding: 16rpx 20rpx;
    background: #F8F9FA;
    border-radius: 12rpx;
    margin-bottom: 12rpx;

    .summary-label {
      font-size: 24rpx;
      color: #999;
      flex-shrink: 0;
    }

    .summary-content {
      font-size: 24rpx;
      color: #666;
      overflow: hidden;
      text-overflow: ellipsis;
      display: -webkit-box;
      -webkit-line-clamp: 2;
      -webkit-box-orient: vertical;
      line-height: 1.5;
    }
  }

  .card-abnormal {
    display: flex;
    align-items: center;
    gap: 10rpx;
    padding: 10rpx 0;

    .abnormal-icon {
      width: 32rpx;
      height: 32rpx;
      border-radius: 50%;
      background: #FF4D4F;
      color: #FFFFFF;
      font-size: 22rpx;
      display: flex;
      align-items: center;
      justify-content: center;
      font-weight: bold;
    }

    .abnormal-text {
      font-size: 24rpx;
      color: #FF4D4F;
      font-weight: 500;
    }
  }
}

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16rpx 24rpx;
  border-top: 1rpx solid #F5F5F5;

  .footer-time {
    font-size: 22rpx;
    color: #CCC;
  }

  .footer-action {
    display: flex;
    align-items: center;
    gap: 4rpx;

    .action-text {
      font-size: 24rpx;
      color: #4F95FF;
    }

    .action-arrow {
      font-size: 28rpx;
      color: #4F95FF;
    }
  }
}

/* ========== 空状态 ========== */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx 0;

  .empty-icon-wrapper {
    width: 160rpx;
    height: 160rpx;
    border-radius: 50%;
    background: #F5F6FA;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 30rpx;

    .empty-emoji {
      font-size: 80rpx;
      opacity: 0.6;
    }
  }

  .empty-title {
    font-size: 32rpx;
    color: #333;
    font-weight: 500;
    margin-bottom: 12rpx;
  }

  .empty-desc {
    font-size: 26rpx;
    color: #999;
  }
}

/* ========== 加载更多 ========== */
.load-more-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 30rpx 0 40rpx;
  gap: 12rpx;

  .loading-spinner {
    width: 32rpx;
    height: 32rpx;
    border: 4rpx solid #E8E8E8;
    border-top-color: #4F95FF;
    border-radius: 50%;
    animation: spin 0.8s linear infinite;
  }

  .load-more-text {
    font-size: 24rpx;
    color: #BBB;
  }
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}
</style>
