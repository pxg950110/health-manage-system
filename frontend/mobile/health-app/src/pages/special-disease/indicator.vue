<template>
  <view class="indicator-page">
    <!-- 自定义导航栏 -->
    <view class="nav-bar">
      <view class="nav-bar__content">
        <view class="nav-bar__left" @click="goBack">
          <text class="nav-bar__back">&#xe60a;</text>
        </view>
        <view class="nav-bar__title">指标监测</view>
        <view class="nav-bar__right"></view>
      </view>
    </view>

    <scroll-view class="indicator-content" scroll-y>
      <!-- 指标选择 Tab -->
      <view class="indicator-tabs">
        <view
          class="tab-item"
          :class="{ active: activeTab === index }"
          v-for="(tab, index) in tabs"
          :key="index"
          @click="switchTab(index)"
        >
          {{ tab }}
        </view>
      </view>

      <!-- 趋势图占位 -->
      <view class="chart-area">
        <view class="chart-placeholder">
          <text class="chart-icon-text">&#x1F4C8;</text>
          <text class="chart-label">趋势图</text>
          <text class="chart-desc">最近30天 {{ tabs[activeTab] }} 变化趋势</text>
        </view>
      </view>

      <!-- 统计汇总 -->
      <view class="summary-row">
        <view class="summary-item high" :style="{ borderLeftColor: currentStats.highColor }">
          <text class="summary-label">最高值</text>
          <text class="summary-value" :style="{ color: currentStats.highColor }">{{ currentStats.high }}</text>
          <text class="summary-unit">{{ currentUnit }}</text>
        </view>
        <view class="summary-item low" :style="{ borderLeftColor: currentStats.lowColor }">
          <text class="summary-label">最低值</text>
          <text class="summary-value" :style="{ color: currentStats.lowColor }">{{ currentStats.low }}</text>
          <text class="summary-unit">{{ currentUnit }}</text>
        </view>
        <view class="summary-item avg" :style="{ borderLeftColor: currentStats.avgColor }">
          <text class="summary-label">平均值</text>
          <text class="summary-value" :style="{ color: currentStats.avgColor }">{{ currentStats.avg }}</text>
          <text class="summary-unit">{{ currentUnit }}</text>
        </view>
      </view>

      <!-- 最近数据记录 -->
      <view class="data-section">
        <view class="section-title">最近数据</view>
        <view
          class="data-item"
          v-for="item in currentRecords"
          :key="item.id"
        >
          <view class="data-left">
            <view class="data-main">
              <text class="data-value">{{ item.value }}</text>
              <text class="data-unit" v-if="activeTab !== 0">{{ currentUnit }}</text>
            </view>
            <view class="data-heart" v-if="activeTab === 0 && item.heartRate">
              <text class="heart-icon">❤️</text>
              <text class="heart-value">{{ item.heartRate }}</text>
            </view>
          </view>
          <view class="data-right">
            <text class="data-status" :class="item.status">{{ item.statusText }}</text>
            <text class="data-time">{{ item.time }}</text>
          </view>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { ref, computed } from 'vue'

const tabs = ['收缩压', '舒张压', '心率', '体重']
const activeTab = ref(0)

const statsData = [
  { high: '152', low: '118', avg: '132', highColor: '#EF4444', lowColor: '#22C55E', avgColor: '#4F95FF' },
  { high: '96', low: '72', avg: '84', highColor: '#EF4444', lowColor: '#22C55E', avgColor: '#4F95FF' },
  { high: '98', low: '62', avg: '78', highColor: '#EF4444', lowColor: '#22C55E', avgColor: '#4F95FF' },
  { high: '78.5', low: '72.3', avg: '75.2', highColor: '#EF4444', lowColor: '#22C55E', avgColor: '#4F95FF' }
]

const units = ['mmHg', 'mmHg', 'bpm', 'kg']

const recordsData = [
  [
    { id: 1, value: '138/86', status: 'high', statusText: '偏高', time: '03-28 08:30', heartRate: '78' },
    { id: 2, value: '132/82', status: 'high', statusText: '偏高', time: '03-27 08:15', heartRate: '75' },
    { id: 3, value: '128/80', status: 'normal', statusText: '正常', time: '03-26 08:20', heartRate: '72' },
    { id: 4, value: '142/88', status: 'high', statusText: '偏高', time: '03-25 08:30', heartRate: '82' },
    { id: 5, value: '135/84', status: 'high', statusText: '偏高', time: '03-24 08:10', heartRate: '76' }
  ],
  [
    { id: 6, value: '86', status: 'normal', statusText: '正常', time: '03-28 08:30' },
    { id: 7, value: '84', status: 'normal', statusText: '正常', time: '03-27 08:15' },
    { id: 8, value: '82', status: 'normal', statusText: '正常', time: '03-26 08:20' },
    { id: 9, value: '90', status: 'high', statusText: '偏高', time: '03-25 08:30' },
    { id: 10, value: '88', status: 'normal', statusText: '正常', time: '03-24 08:10' }
  ],
  [
    { id: 11, value: '78', status: 'normal', statusText: '正常', time: '03-28 08:30' },
    { id: 12, value: '82', status: 'normal', statusText: '正常', time: '03-27 08:15' },
    { id: 13, value: '75', status: 'normal', statusText: '正常', time: '03-26 08:20' },
    { id: 14, value: '80', status: 'normal', statusText: '正常', time: '03-25 08:30' },
    { id: 15, value: '76', status: 'normal', statusText: '正常', time: '03-24 08:10' }
  ],
  [
    { id: 16, value: '75.2', status: 'normal', statusText: '正常', time: '03-28 07:00' },
    { id: 17, value: '75.0', status: 'normal', statusText: '正常', time: '03-27 07:00' },
    { id: 18, value: '75.5', status: 'normal', statusText: '正常', time: '03-26 07:00' },
    { id: 19, value: '74.8', status: 'normal', statusText: '正常', time: '03-25 07:00' },
    { id: 20, value: '75.1', status: 'normal', statusText: '正常', time: '03-24 07:00' }
  ]
]

const currentStats = computed(() => statsData[activeTab.value])
const currentUnit = computed(() => units[activeTab.value])
const currentRecords = computed(() => recordsData[activeTab.value])

const switchTab = (index) => {
  activeTab.value = index
}

const goBack = () => {
  uni.navigateBack()
}
</script>

<style lang="scss" scoped>
$primary: #4F95FF;
$bg-color: #F8FAFC;
$text-primary: #18181B;
$text-secondary: #71717A;

.indicator-page {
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

.indicator-content {
  height: calc(100vh - 132rpx);
}

.indicator-tabs {
  display: flex;
  background: #FFFFFF;
  padding: 20rpx 30rpx;
  gap: 16rpx;

  .tab-item {
    flex: 1;
    text-align: center;
    padding: 18rpx 0;
    font-size: 28rpx;
    color: $text-secondary;
    background: $bg-color;
    border-radius: 12rpx;
    transition: all 0.3s;

    &.active {
      background: $primary;
      color: #FFFFFF;
      font-weight: 600;
    }
  }
}

.chart-area {
  margin: 24rpx 30rpx;

  .chart-placeholder {
    height: 360rpx;
    background: #F1F5F9;
    border-radius: 24rpx;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;

    .chart-icon-text {
      font-size: 64rpx;
      margin-bottom: 16rpx;
      opacity: 0.5;
    }

    .chart-label {
      font-size: 30rpx;
      font-weight: 600;
      color: $text-primary;
      margin-bottom: 8rpx;
    }

    .chart-desc {
      font-size: 24rpx;
      color: $text-secondary;
    }
  }
}

.summary-row {
  display: flex;
  padding: 0 30rpx;
  gap: 16rpx;
  margin-bottom: 24rpx;
}

.summary-item {
  flex: 1;
  background: #FFFFFF;
  border-radius: 24rpx;
  padding: 28rpx 20rpx;
  text-align: center;
  border-left: 6rpx solid transparent;

  .summary-label {
    display: block;
    font-size: 24rpx;
    color: $text-secondary;
    margin-bottom: 12rpx;
  }

  .summary-value {
    font-size: 40rpx;
    font-weight: 700;
    line-height: 1;
  }

  .summary-unit {
    display: block;
    font-size: 22rpx;
    color: $text-secondary;
    margin-top: 8rpx;
  }
}

.data-section {
  margin: 0 30rpx;
  background: #FFFFFF;
  border-radius: 24rpx;
  padding: 36rpx;
}

.section-title {
  font-size: 32rpx;
  font-weight: 600;
  color: $text-primary;
  margin-bottom: 24rpx;
}

.data-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24rpx 0;
  border-bottom: 1rpx solid #F1F5F9;

  &:last-child {
    border-bottom: none;
  }

  .data-left {
    flex: 1;
  }

  .data-main {
    display: flex;
    align-items: baseline;
    margin-bottom: 6rpx;

    .data-value {
      font-size: 36rpx;
      font-weight: 700;
      color: $text-primary;
    }

    .data-unit {
      font-size: 24rpx;
      color: $text-secondary;
      margin-left: 8rpx;
    }
  }

  .data-heart {
    display: flex;
    align-items: center;
    font-size: 22rpx;
    color: $text-secondary;

    .heart-icon {
      font-size: 24rpx;
      margin-right: 6rpx;
    }

    .heart-value {
      font-weight: 500;
    }
  }

  .data-right {
    display: flex;
    align-items: center;

    .data-status {
      font-size: 24rpx;
      padding: 4rpx 16rpx;
      border-radius: 16rpx;
      margin-right: 16rpx;

      &.normal {
        background: rgba(34, 197, 94, 0.1);
        color: #22C55E;
      }

      &.high {
        background: rgba(239, 68, 68, 0.1);
        color: #EF4444;
      }

      &.low {
        background: rgba(245, 158, 11, 0.1);
        color: #F59E0B;
      }
    }

    .data-time {
      font-size: 24rpx;
      color: $text-secondary;
    }
  }
}
</style>
