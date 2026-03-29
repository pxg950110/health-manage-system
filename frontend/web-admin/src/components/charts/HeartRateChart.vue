<template>
  <div class="heart-rate-chart">
    <div class="chart-header">
      <h3 class="chart-title">{{ title }}</h3>
      <div class="chart-actions">
        <el-radio-group v-model="timeRange" size="small" @change="fetchData">
          <el-radio-button value="7">7天</el-radio-button>
          <el-radio-button value="30">30天</el-radio-button>
          <el-radio-button label="90">90天</el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <div ref="chartRef" class="chart-container" :style="{ height: height + 'px' }"></div>

    <div class="chart-stats">
      <div class="stat-item">
        <span class="stat-label">平均心率</span>
        <span class="stat-value">{{ averageHR }} bpm</span>
      </div>
      <div class="stat-item">
        <span class="stat-label">最高心率</span>
        <span class="stat-value high">{{ maxHR }} bpm</span>
      </div>
      <div class="stat-item">
        <span class="stat-label">最低心率</span>
        <span class="stat-value low">{{ minHR }} bpm</span>
      </div>
      <div class="stat-item">
        <span class="stat-label">静息心率</span>
        <span class="stat-value">{{ restingHR }} bpm</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import * as echarts from 'echarts'
import type { EChartsOption } from 'echarts'

interface Props {
  title?: string
  height?: number
  patientId?: string
  data?: HeartRateData[]
}

interface HeartRateData {
  date: string
  heartRate: number
  restingHeartRate?: number
  afterExercise?: number
}

const props = withDefaults(defineProps<Props>(), {
  title: '心率趋势',
  height: 350
})

const chartRef = ref<HTMLElement>()
const timeRange = ref('7')
let chartInstance: echarts.ECharts | null = null

const chartData = ref<HeartRateData[]>([])

const averageHR = computed(() => {
  if (chartData.value.length === 0) return '--'
  const avg = chartData.value.reduce((sum, d) => sum + d.heartRate, 0) / chartData.value.length
  return Math.round(avg)
})

const maxHR = computed(() => {
  if (chartData.value.length === 0) return '--'
  return Math.max(...chartData.value.map(d => d.heartRate))
})

const minHR = computed(() => {
  if (chartData.value.length === 0) return '--'
  return Math.min(...chartData.value.map(d => d.heartRate))
})

const restingHR = computed(() => {
  if (chartData.value.length === 0) return '--'
  const resting = chartData.value.find(d => d.restingHeartRate)
  return resting?.restingHeartRate || chartData.value[0].heartRate - 10
})

const fetchData = () => {
  // 使用传入的数据或生成模拟数据
  if (props.data && props.data.length > 0) {
    chartData.value = props.data
  } else {
    generateMockData()
  }
  updateChart()
}

const generateMockData = () => {
  const days = parseInt(timeRange.value)
  const data: HeartRateData[] = []
  const now = new Date()

  for (let i = days - 1; i >= 0; i--) {
    const date = new Date(now)
    date.setDate(date.getDate() - i)
    data.push({
      date: date.toISOString().split('T')[0],
      heartRate: Math.round(65 + Math.random() * 25),
      restingHeartRate: Math.round(58 + Math.random() * 10)
    })
  }

  chartData.value = data
}

const initChart = () => {
  if (!chartRef.value) return

  chartInstance = echarts.init(chartRef.value)
  updateChart()

  // 监听窗口大小变化
  window.addEventListener('resize', handleResize)
}

const updateChart = () => {
  if (!chartInstance) return

  const dates = chartData.value.map(d => d.date)
  const heartRates = chartData.value.map(d => d.heartRate)
  const restingHRs = chartData.value.map(d => d.restingHeartRate || d.heartRate - 10)

  const option: EChartsOption = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(10, 20, 40, 0.9)',
      borderColor: '#00ffff',
      textStyle: { color: '#fff' },
      formatter: (params: any) => {
        let result = `<div style="color: #888;">${params[0].axisValue}</div>`
        params.forEach((param: any) => {
          result += `<div style="margin-top: 4px;">
            <span style="display: inline-block; width: 10px; height: 10px; background: ${param.color}; border-radius: 50%; margin-right: 8px;"></span>
            ${param.seriesName}: <strong style="color: #00ffff;">${param.value}</strong> bpm
          </div>`
        })
        return result
      }
    },
    legend: {
      data: ['心率', '静息心率'],
      textStyle: { color: '#888' },
      top: 10
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } },
      axisLabel: { color: '#888', formatter: (val: string) => {
        const d = new Date(val)
        return `${d.getMonth() + 1}/${d.getDate()}`
      }}
    },
    yAxis: {
      type: 'value',
      name: 'bpm',
      nameTextStyle: { color: '#888' },
      axisLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } },
      axisLabel: { color: '#888' },
      splitLine: { lineStyle: { color: 'rgba(255,255,255,0.05)' } },
      min: 40,
      max: 140
    },
    series: [
      {
        name: '心率',
        type: 'line',
        data: heartRates,
        smooth: true,
        lineStyle: { color: '#ff6b6b', width: 3 },
        itemStyle: { color: '#ff6b6b' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(255, 107, 107, 0.3)' },
            { offset: 1, color: 'rgba(255, 107, 107, 0)' }
          ])
        },
        markLine: {
          data: [
            { yAxis: 60, name: '正常下限', lineStyle: { color: '#4caf50', type: 'dashed' } },
            { yAxis: 100, name: '正常上限', lineStyle: { color: '#ff9800', type: 'dashed' } }
          ],
          label: { show: false }
        }
      },
      {
        name: '静息心率',
        type: 'line',
        data: restingHRs,
        smooth: true,
        lineStyle: { color: '#4ecdc4', width: 2, type: 'dashed' },
        itemStyle: { color: '#4ecdc4' }
      }
    ]
  }

  chartInstance.setOption(option)
}

const handleResize = () => {
  chartInstance?.resize()
}

onMounted(() => {
  fetchData()
  initChart()
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chartInstance?.dispose()
})

watch(() => props.data, () => {
  fetchData()
})
</script>

<style scoped lang="scss">
.heart-rate-chart {
  background: rgba(10, 20, 50, 0.85);
  border: 1px solid rgba(255, 107, 107, 0.3);
  border-radius: 12px;
  padding: 20px;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.chart-title {
  color: #ff6b6b;
  font-size: 18px;
  margin: 0;
}

.chart-container {
  width: 100%;
}

.chart-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-top: 20px;
}

.stat-item {
  background: rgba(255, 107, 107, 0.05);
  border: 1px solid rgba(255, 107, 107, 0.2);
  border-radius: 8px;
  padding: 12px;
  text-align: center;
}

.stat-label {
  display: block;
  color: #888;
  font-size: 12px;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 20px;
  font-weight: bold;
  color: #ff6b6b;

  &.high { color: #ff4444; }
  &.low { color: #4caf50; }
}

@media (max-width: 768px) {
  .chart-stats {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
