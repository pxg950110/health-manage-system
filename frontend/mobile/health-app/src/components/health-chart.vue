<template>
  <view class="health-chart" :style="{ height: height + 'rpx' }">
    <view v-if="loading" class="chart-loading">
      <view class="loading-spinner"></view>
      <text class="loading-text">加载中...</text>
    </view>
    <view v-else-if="isEmpty" class="chart-empty">
      <text class="empty-icon">📊</text>
      <text class="empty-text">暂无数据</text>
    </view>
    <canvas v-else
      :id="canvasId"
      :canvas-id="canvasId"
      class="chart-canvas"
      :style="{ width: canvasWidth + 'px', height: canvasHeight + 'px' }"
      @touchstart="touchStart"
      @touchmove="touchMove"
      @touchend="touchEnd"
    ></canvas>
  </view>
</template>

<script setup>
import { ref, onMounted, watch, nextTick, getCurrentInstance } from 'vue'
import uCharts from '@qiun/ucharts'

const props = defineProps({
  type: { type: String, default: 'line' },
  chartData: { type: Object, default: () => ({}) },
  chartOpts: { type: Object, default: () => ({}) },
  height: { type: Number, default: 300 },
  loading: { type: Boolean, default: false },
  canvasId: { type: String, default: 'healthChart' }
})

const instance = getCurrentInstance()
const isEmpty = ref(false)
const canvasWidth = ref(375)
const canvasHeight = ref(200)
let chartInstance = null

const colorPalette = ['#4F95FF', '#FF6B6B', '#52C41A', '#FAAD14', '#9B59B6', '#0EA5E9']

const defaultOpts = {
  color: colorPalette,
  padding: [20, 20, 10, 20],
  enableScroll: false,
  legend: { show: true, position: 'bottom', lineHeight: 20 },
  xAxis: {
    disableGrid: true,
    labelCount: 5,
    fontSize: 11,
    fontColor: '#999'
  },
  yAxis: {
    gridType: 'dash',
    dashLength: 4,
    fontSize: 11,
    fontColor: '#999'
  },
  dataLabel: false,
  dataPointShape: true,
  dataPointShapeType: 'hollow',
  extra: {}
}

const typeExtra = {
  line: { line: { type: 'curve', width: 2, activeType: 'hollow' } },
  area: { area: { type: 'curve', opacity: 0.2, width: 2 } },
  column: { column: { type: 'group', width: 20, activeBgColor: '#4F95FF', activeBgOpacity: 0.08 } },
  pie: { pie: { activeOpacity: 0.5, activeRadius: 10, offsetAngle: 0, labelWidth: 15, ringWidth: 30 } },
  radar: { radar: { gridType: 'radar', gridColor: '#E8E8E8', gridCount: 4, opacity: 0.2, max: 100 } }
}

const initChart = () => {
  if (!props.chartData || !props.chartData.series || props.chartData.series.length === 0) {
    isEmpty.value = true
    return
  }

  const hasData = props.chartData.series.some(s => s.data && s.data.length > 0)
  if (!hasData) {
    isEmpty.value = true
    return
  }

  isEmpty.value = false

  nextTick(() => {
    const query = uni.createSelectorQuery().in(instance.proxy)
    query.select('.health-chart').boundingClientRect(rect => {
      if (!rect) return

      canvasWidth.value = rect.width
      canvasHeight.value = props.height / 2

      const mergedOpts = {
        ...defaultOpts,
        ...props.chartOpts,
        type: props.type,
        categories: props.chartData.categories || [],
        series: props.chartData.series || [],
        width: canvasWidth.value,
        height: canvasHeight.value,
        pixelRatio: 2,
        extra: {
          ...(typeExtra[props.type] || {}),
          ...(props.chartOpts.extra || {})
        }
      }

      chartInstance = new uCharts(mergedOpts)
    }).exec()
  })
}

const touchStart = (e) => {
  if (chartInstance) chartInstance.touchStart(e)
}
const touchMove = (e) => {
  if (chartInstance) chartInstance.touchMove(e)
}
const touchEnd = (e) => {
  if (chartInstance) chartInstance.touchEnd(e)
}

watch(() => props.chartData, () => {
  initChart()
}, { deep: true })

watch(() => props.loading, (val) => {
  if (!val) initChart()
})

onMounted(() => {
  if (!props.loading) {
    setTimeout(initChart, 300)
  }
})
</script>

<style lang="scss" scoped>
.health-chart {
  position: relative;
  width: 100%;
  background: #FFFFFF;
  border-radius: 16rpx;
  overflow: hidden;
}

.chart-canvas {
  display: block;
}

.chart-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;

  .loading-spinner {
    width: 48rpx;
    height: 48rpx;
    border: 4rpx solid #F0F0F0;
    border-top-color: #4F95FF;
    border-radius: 50%;
    animation: spin 0.8s linear infinite;
  }

  .loading-text {
    font-size: 24rpx;
    color: #999;
    margin-top: 16rpx;
  }
}

.chart-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;

  .empty-icon {
    font-size: 64rpx;
    margin-bottom: 16rpx;
    opacity: 0.5;
  }

  .empty-text {
    font-size: 26rpx;
    color: #999;
  }
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}
</style>
