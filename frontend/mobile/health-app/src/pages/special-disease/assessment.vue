<template>
  <view class="assessment-page">
    <!-- 自定义导航栏 -->
    <view class="nav-bar">
      <view class="nav-bar__content">
        <view class="nav-bar__left" @click="goBack">
          <text class="nav-bar__back">&#xe60a;</text>
        </view>
        <view class="nav-bar__title">风险评估</view>
        <view class="nav-bar__right"></view>
      </view>
    </view>

    <scroll-view class="assessment-content" scroll-y>
      <!-- 风险评分大卡片 -->
      <view class="score-card" :class="riskLevelClass">
        <view class="score-header">
          <text class="score-label">综合风险评分</text>
          <text class="score-update">更新于 {{ lastUpdate }}</text>
        </view>
        <view class="score-gauge-wrap">
          <view class="score-gauge">
            <view class="gauge-arc"></view>
            <view class="gauge-needle" :style="{ transform: `rotate(${gaugeRotation}deg)` }"></view>
            <view class="gauge-center"></view>
          </view>
          <view class="score-display">
            <text class="score-value">{{ riskScore }}</text>
            <text class="score-unit">分</text>
          </view>
        </view>
        <view class="risk-tag" :class="riskLevelClass">
          <text class="risk-tag-text">{{ riskLevelText }}</text>
        </view>
      </view>

      <!-- 雷达图 - 多维度风险评估 -->
      <view class="chart-section">
        <view class="section-title">多维度风险评估</view>
        <health-chart
          type="radar"
          :chart-data="currentRadarChartData"
          :height="400"
          canvas-id="riskRadarChart"
        />
      </view>

      <!-- 趋势图 - 风险评分历史 -->
      <view class="chart-section">
        <view class="section-title">风险评分趋势</view>
        <health-chart
          type="line"
          :chart-data="currentTrendChartData"
          :height="250"
          canvas-id="riskTrendChart"
        />
      </view>

      <!-- 健康指标卡网格 -->
      <view class="section-title">健康指标</view>
      <view class="indicator-grid">
        <view
          class="indicator-card"
          v-for="item in indicatorList"
          :key="item.name"
          :style="{ borderLeftColor: item.color }"
        >
          <view class="indicator-name">{{ item.name }}</view>
          <view class="indicator-value-row">
            <text class="indicator-value">{{ item.value }}</text>
            <text class="indicator-unit">{{ item.unit }}</text>
          </view>
          <view class="indicator-status" :class="item.status">
            <text class="status-text">{{ item.statusText }}</text>
          </view>
        </view>
      </view>

      <!-- 评估历史 -->
      <view class="history-section">
        <view class="section-header">
          <text class="section-title">评估历史</text>
        </view>
        <view
          class="history-item"
          v-for="item in historyList"
          :key="item.id"
        >
          <view class="history-left">
            <view class="history-dot" :class="item.levelClass"></view>
            <view class="history-info">
              <text class="history-score">{{ item.score }}分</text>
              <text class="history-summary">{{ item.summary }}</text>
            </view>
          </view>
          <text class="history-date">{{ item.date }}</text>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import HealthChart from '@/components/health-chart.vue'
import api from '@/services'

const diseaseName = ref('')
const diseaseId = ref('')
const riskScore = ref(72)
const lastUpdate = ref('2026-03-28')
const loading = ref(false)

// 雷达图数据 - 多维度风险评估 (Mock fallback)
const mockRadarChartData = {
  categories: ['收缩压', '舒张压', '心率', 'BMI', '血糖', '胆固醇'],
  series: [{ name: '当前值', data: [85, 90, 75, 70, 78, 82] }]
}

// 趋势图数据 - 风险评分历史（最近6个月）(Mock fallback)
const mockTrendChartData = {
  categories: ['10月', '11月', '12月', '1月', '2月', '3月'],
  series: [{ name: '风险评分', data: [45, 58, 65, 62, 70, 72] }]
}

const riskLevelClass = computed(() => {
  if (riskScore.value < 40) return 'low-risk'
  if (riskScore.value < 70) return 'mid-risk'
  return 'high-risk'
})

const riskLevelText = computed(() => {
  if (riskScore.value < 40) return '低风险'
  if (riskScore.value < 70) return '中风险'
  return '高风险'
})

const gaugeRotation = computed(() => {
  // Convert score (0-100) to rotation (-90 to 90 degrees)
  return (riskScore.value / 100) * 180 - 90
})

// Chart data (will be replaced by API)
const radarChartData = ref({ categories: [], series: [] })
const trendChartData = ref({ categories: [], series: [] })

const indicatorList = ref([
  { name: '收缩压', value: '138', unit: 'mmHg', status: 'high', statusText: '偏高', color: '#EF4444' },
  { name: '舒张压', value: '86', unit: 'mmHg', status: 'normal', statusText: '正常', color: '#22C55E' },
  { name: '心率', value: '78', unit: 'bpm', status: 'normal', statusText: '正常', color: '#22C55E' },
  { name: 'BMI', value: '24.5', unit: 'kg/m2', status: 'normal', statusText: '正常', color: '#22C55E' },
  { name: '空腹血糖', value: '6.8', unit: 'mmol/L', status: 'high', statusText: '偏高', color: '#EF4444' },
  { name: '总胆固醇', value: '5.2', unit: 'mmol/L', status: 'normal', statusText: '正常', color: '#22C55E' }
])

const historyList = ref([
  { id: 1, score: 72, summary: '中等风险，注意血糖和血压管理', date: '2026-03-28', levelClass: 'high-risk' },
  { id: 2, score: 65, summary: '中等风险，血压有改善趋势', date: '2026-03-15', levelClass: 'mid-risk' },
  { id: 3, score: 58, summary: '中等风险，需加强饮食控制', date: '2026-03-01', levelClass: 'mid-risk' },
  { id: 4, score: 45, summary: '低风险边缘，各项指标基本正常', date: '2026-02-15', levelClass: 'mid-risk' }
])

// Computed properties for chart data with fallback
const currentRadarChartData = computed(() => {
  return radarChartData.value.categories?.length > 0 ? radarChartData.value : mockRadarChartData
})

const currentTrendChartData = computed(() => {
  return trendChartData.value.categories?.length > 0 ? trendChartData.value : mockTrendChartData
})

// Load assessment data from API
const loadAssessmentData = async () => {
  if (!diseaseId.value) return

  try {
    loading.value = true
    const res = await api.specialDisease.getAssessment(diseaseId.value)
    if (res?.data) {
      riskScore.value = res.data.score || riskScore.value
      lastUpdate.value = res.data.lastUpdate || lastUpdate.value

      if (res.data.radarChart) {
        radarChartData.value = res.data.radarChart
      }
      if (res.data.trendChart) {
        trendChartData.value = res.data.trendChart
      }
      if (res.data.indicators) {
        indicatorList.value = res.data.indicators
      }
      if (res.data.history) {
        historyList.value = res.data.history
      }
    }
  } catch (error) {
    console.warn('API failed, using mock data:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const options = currentPage.options || currentPage.$route?.query || {}
  diseaseName.value = decodeURIComponent(options.name || '专病管理')
  diseaseId.value = options.id || ''

  if (diseaseId.value) {
    loadAssessmentData()
  }
})

const goBack = () => {
  uni.navigateBack()
}
</script>

<style lang="scss" scoped>
$primary: #4F95FF;
$bg-color: #F8FAFC;
$text-primary: #18181B;
$text-secondary: #71717A;

.assessment-page {
  min-height: 100vh;
  background: $bg-color;
}

.nav-bar {
  position: sticky;
  top: 0;
  z-index: 100;
  background: #FFFFFF;

  .nav-bar__content {
    display: flex;
    align-items: center;
    justify-content: space-between;
    height: 88rpx;
    padding: 0 30rpx;
    padding-top: var(--status-bar-height, 44rpx);
  }

  .nav-bar__left {
    width: 80rpx;
    display: flex;
    align-items: center;
  }

  .nav-bar__back {
    font-size: 36rpx;
    color: $text-primary;
  }

  .nav-bar__title {
    flex: 1;
    text-align: center;
    font-size: 34rpx;
    font-weight: 600;
    color: $text-primary;
  }

  .nav-bar__right {
    width: 80rpx;
  }
}

.assessment-content {
  height: calc(100vh - 132rpx);
  padding: 24rpx 30rpx;
}

.score-card {
  background: #FFFFFF;
  border-radius: 24rpx;
  padding: 40rpx;
  margin-bottom: 32rpx;

  .score-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 28rpx;

    .score-label {
      font-size: 30rpx;
      font-weight: 600;
      color: $text-primary;
    }

    .score-update {
      font-size: 24rpx;
      color: $text-secondary;
    }
  }

  .score-gauge-wrap {
    position: relative;
    display: flex;
    flex-direction: column;
    align-items: center;
    margin-bottom: 32rpx;
  }

  .score-gauge {
    position: relative;
    width: 400rpx;
    height: 200rpx;
    margin-bottom: 20rpx;
  }

  .gauge-arc {
    position: absolute;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    border-radius: 200rpx 200rpx 0 0;
    background: linear-gradient(90deg, #22C55E 0%, #F59E0B 50%, #EF4444 100%);
  }

  .gauge-needle {
    position: absolute;
    bottom: 0;
    left: 50%;
    width: 6rpx;
    height: 180rpx;
    background: #18181B;
    border-radius: 3rpx;
    transform-origin: bottom center;
    transition: transform 0.5s ease;
  }

  .gauge-center {
    position: absolute;
    bottom: -20rpx;
    left: 50%;
    transform: translateX(-50%);
    width: 40rpx;
    height: 40rpx;
    border-radius: 50%;
    background: #18181B;
  }

  .score-display {
    display: flex;
    align-items: baseline;
    justify-content: center;
    margin-top: 20rpx;

    .score-value {
      font-size: 80rpx;
      font-weight: 700;
      color: $text-primary;
      line-height: 1;
    }

    .score-unit {
      font-size: 30rpx;
      color: $text-secondary;
      margin-left: 8rpx;
    }
  }

  .risk-tag {
    display: inline-flex;
    padding: 8rpx 24rpx;
    border-radius: 20rpx;

    &.low-risk {
      background: rgba(34, 197, 94, 0.1);
      .risk-tag-text { color: #22C55E; }
    }

    &.mid-risk {
      background: rgba(245, 158, 11, 0.1);
      .risk-tag-text { color: #F59E0B; }
    }

    &.high-risk {
      background: rgba(239, 68, 68, 0.1);
      .risk-tag-text { color: #EF4444; }
    }

    .risk-tag-text {
      font-size: 26rpx;
      font-weight: 500;
    }
  }
}

.section-title {
  font-size: 32rpx;
  font-weight: 600;
  color: $text-primary;
  margin-bottom: 24rpx;
}

.chart-section {
  margin-bottom: 32rpx;
  background: #FFFFFF;
  border-radius: 24rpx;
  padding: 30rpx;

  .section-title {
    margin-bottom: 20rpx;
  }
}

.indicator-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 20rpx;
  margin-bottom: 32rpx;
}

.indicator-card {
  width: calc((100% - 20rpx) / 2);
  background: #FFFFFF;
  border-radius: 24rpx;
  padding: 28rpx;
  border-left: 6rpx solid transparent;

  .indicator-name {
    font-size: 26rpx;
    color: $text-secondary;
    margin-bottom: 16rpx;
  }

  .indicator-value-row {
    display: flex;
    align-items: baseline;
    margin-bottom: 16rpx;

    .indicator-value {
      font-size: 44rpx;
      font-weight: 700;
      color: $text-primary;
      line-height: 1;
    }

    .indicator-unit {
      font-size: 22rpx;
      color: $text-secondary;
      margin-left: 8rpx;
    }
  }

  .indicator-status {
    display: inline-flex;
    padding: 4rpx 16rpx;
    border-radius: 16rpx;

    &.normal {
      background: rgba(34, 197, 94, 0.1);
      .status-text { color: #22C55E; }
    }

    &.high {
      background: rgba(239, 68, 68, 0.1);
      .status-text { color: #EF4444; }
    }

    &.low {
      background: rgba(245, 158, 11, 0.1);
      .status-text { color: #F59E0B; }
    }

    .status-text {
      font-size: 22rpx;
      font-weight: 500;
    }
  }
}

.history-section {
  background: #FFFFFF;
  border-radius: 24rpx;
  padding: 36rpx;
}

.section-header {
  margin-bottom: 24rpx;

  .section-title {
    margin-bottom: 0;
  }
}

.history-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 0;
  border-bottom: 1rpx solid #F1F5F9;

  &:last-child {
    border-bottom: none;
  }

  .history-left {
    display: flex;
    align-items: center;
    flex: 1;
  }

  .history-dot {
    width: 20rpx;
    height: 20rpx;
    border-radius: 50%;
    margin-right: 20rpx;
    flex-shrink: 0;

    &.low-risk { background: #22C55E; }
    &.mid-risk { background: #F59E0B; }
    &.high-risk { background: #EF4444; }
  }

  .history-info {
    flex: 1;
  }

  .history-score {
    font-size: 28rpx;
    font-weight: 600;
    color: $text-primary;
    margin-bottom: 6rpx;
    display: block;
  }

  .history-summary {
    font-size: 24rpx;
    color: $text-secondary;
    display: block;
  }

  .history-date {
    font-size: 24rpx;
    color: $text-secondary;
    margin-left: 20rpx;
    flex-shrink: 0;
  }
}
</style>
