<template>
  <div class="compliance-chart-widget">
    <div class="chart-header">
      <h4 class="chart-title">{{ title }}</h4>
      <el-radio-group v-model="chartType" size="small">
        <el-radio-button label="pie">饼图</el-radio-button>
        <el-radio-button label="bar">柱状图</el-radio-button>
      </el-radio-group>
    </div>

    <div class="chart-container" ref="chartRef">
      <!-- ECharts 容器 -->
    </div>

    <div class="chart-legend">
      <div
        v-for="item in chartData"
        :key="item.name"
        class="legend-item"
        :style="{ '--item-color': item.color }"
      >
        <span class="legend-dot"></span>
        <span class="legend-label">{{ item.name }}</span>
        <span class="legend-value">{{ item.value }}%</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, watch, computed } from 'vue'
import * as echarts from 'echarts'

interface ChartDataItem {
  name: string
  value: number
  color: string
}

const props = defineProps<{
  title?: string
  diseaseType?: string
  config?: Record<string, any>
}>()

const chartRef = ref<HTMLElement | null>(null)
const chartType = ref<'pie' | 'bar'>('pie')
let chartInstance: echarts.ECharts | null = null

const title = computed(() => props.title || '达标率分析')

// 默认数据 - 实际项目中应从 API 获取
const chartData = ref<ChartDataItem[]>([
  { name: '达标', value: 45, color: '#10B981' },
  { name: '部分达标', value: 30, color: '#F59E0B' },
  { name: '未达标', value: 25, color: '#EF4444' }
])

const initChart = () => {
  if (!chartRef.value) return

  chartInstance = echarts.init(chartRef.value)
  updateChart()
}

const updateChart = () => {
  if (!chartInstance) return

  const option = chartType.value === 'pie' ? getPieOption() : getBarOption()
  chartInstance.setOption(option, true)
}

const getPieOption = (): echarts.EChartsOption => {
  return {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c}% ({d}%)'
    },
    series: [
      {
        type: 'pie',
        radius: ['50%', '75%'],
        center: ['50%', '45%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 6,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 14,
            fontWeight: 'bold'
          }
        },
        data: chartData.value.map(item => ({
          name: item.name,
          value: item.value,
          itemStyle: { color: item.color }
        }))
      }
    ]
  }
}

const getBarOption = (): echarts.EChartsOption => {
  return {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: chartData.value.map(item => item.name),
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
      max: 100,
      axisLine: {
        show: false
      },
      splitLine: {
        lineStyle: {
          color: 'var(--color-border-light)'
        }
      },
      axisLabel: {
        color: 'var(--color-text-secondary)',
        formatter: '{value}%'
      }
    },
    series: [
      {
        type: 'bar',
        barWidth: '50%',
        data: chartData.value.map(item => ({
          value: item.value,
          itemStyle: {
            color: item.color,
            borderRadius: [4, 4, 0, 0]
          }
        })),
        label: {
          show: true,
          position: 'top',
          formatter: '{c}%',
          color: 'var(--color-text-secondary)'
        }
      }
    ]
  }
}

const handleResize = () => {
  chartInstance?.resize()
}

watch(chartType, () => {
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
.compliance-chart-widget {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.chart-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.chart-title {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.chart-container {
  flex: 1;
  min-height: 180px;
}

.chart-legend {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding-top: 12px;
  border-top: 1px solid var(--color-border-light);
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.legend-dot {
  width: 10px;
  height: 10px;
  border-radius: 2px;
  background: var(--item-color);
}

.legend-label {
  flex: 1;
  font-size: 13px;
  color: var(--color-text-secondary);
}

.legend-value {
  font-size: 13px;
  font-weight: 600;
  color: var(--color-text-primary);
}
</style>
