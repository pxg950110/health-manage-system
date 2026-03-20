<template>
  <div class="trend-chart-widget">
    <div class="chart-header">
      <h4 class="chart-title">{{ title }}</h4>
      <el-radio-group v-model="timeRange" size="small">
        <el-radio-button label="week">近一周</el-radio-button>
        <el-radio-button label="month">近一月</el-radio-button>
        <el-radio-button label="quarter">近三月</el-radio-button>
        <el-radio-button label="year">近一年</el-radio-button>
      </el-radio-group>
    </div>

    <div class="chart-container" ref="chartRef">
      <!-- ECharts 容器 -->
    </div>

    <div class="chart-summary">
      <div class="summary-item">
        <span class="summary-label">平均增长</span>
        <span class="summary-value positive">+12.5%</span>
      </div>
      <div class="summary-item">
        <span class="summary-label">环比</span>
        <span class="summary-value positive">+3.2%</span>
      </div>
      <div class="summary-item">
        <span class="summary-label">预测下月</span>
        <span class="summary-value">~286人</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch, computed } from 'vue'
import * as echarts from 'echarts'

const props = defineProps<{
  title?: string
  diseaseType?: string
  config?: Record<string, any>
}>()

const chartRef = ref<HTMLElement | null>(null)
const timeRange = ref<'week' | 'month' | 'quarter' | 'year'>('month')
let chartInstance: echarts.ECharts | null = null

const title = computed(() => props.title || '患者趋势分析')

// 模拟数据
const getDataByRange = () => {
  const ranges = {
    week: {
      categories: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'],
      newPatients: [5, 8, 6, 10, 7, 3, 4],
      followUps: [12, 15, 10, 18, 14, 8, 6]
    },
    month: {
      categories: ['第1周', '第2周', '第3周', '第4周'],
      newPatients: [25, 32, 28, 35],
      followUps: [45, 52, 48, 60]
    },
    quarter: {
      categories: ['1月', '2月', '3月'],
      newPatients: [85, 92, 110],
      followUps: [180, 195, 210]
    },
    year: {
      categories: ['Q1', 'Q2', 'Q3', 'Q4'],
      newPatients: [287, 312, 298, 345],
      followUps: [585, 620, 598, 680]
    }
  }
  return ranges[timeRange.value]
}

const initChart = () => {
  if (!chartRef.value) return
  chartInstance = echarts.init(chartRef.value)
  updateChart()
}

const updateChart = () => {
  if (!chartInstance) return

  const data = getDataByRange()

  const option: echarts.EChartsOption = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross'
      }
    },
    legend: {
      data: ['新增患者', '随访人数'],
      bottom: 0,
      textStyle: {
        color: 'var(--color-text-secondary)'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: data.categories,
      axisLine: {
        lineStyle: {
          color: 'var(--color-border-light)'
        }
      },
      axisLabel: {
        color: 'var(--color-text-secondary)'
      }
    },
    yAxis: {
      type: 'value',
      axisLine: {
        show: false
      },
      splitLine: {
        lineStyle: {
          color: 'var(--color-border-light)',
          type: 'dashed'
        }
      },
      axisLabel: {
        color: 'var(--color-text-secondary)'
      }
    },
    series: [
      {
        name: '新增患者',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: {
          width: 3,
          color: '#3B82F6'
        },
        itemStyle: {
          color: '#3B82F6'
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(59, 130, 246, 0.3)' },
            { offset: 1, color: 'rgba(59, 130, 246, 0.05)' }
          ])
        },
        data: data.newPatients
      },
      {
        name: '随访人数',
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: {
          width: 3,
          color: '#10B981'
        },
        itemStyle: {
          color: '#10B981'
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(16, 185, 129, 0.3)' },
            { offset: 1, color: 'rgba(16, 185, 129, 0.05)' }
          ])
        },
        data: data.followUps
      }
    ]
  }

  chartInstance.setOption(option, true)
}

const handleResize = () => {
  chartInstance?.resize()
}

watch(timeRange, () => {
  updateChart()
})

onMounted(() => {
  initChart()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  chartInstance?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.trend-chart-widget {
  display: flex;
  flex-direction: column;
  height: 100%;
  background: var(--color-bg-elevated);
  border: 1px solid var(--color-border-light);
  border-radius: var(--radius-lg);
  padding: 16px;
}

.chart-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.chart-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.chart-container {
  flex: 1;
  min-height: 200px;
}

.chart-summary {
  display: flex;
  gap: 24px;
  padding-top: 16px;
  border-top: 1px solid var(--color-border-light);
  margin-top: 16px;
}

.summary-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.summary-label {
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.summary-value {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);

  &.positive {
    color: var(--color-success);
  }

  &.negative {
    color: var(--color-danger);
  }
}
</style>
