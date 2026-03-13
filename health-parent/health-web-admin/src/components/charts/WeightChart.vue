<template>
  <div class="weight-chart">
    <div class="chart-header">
      <h3 class="chart-title">{{ title }}</h3>
      <div class="chart-actions">
        <el-radio-group v-model="timeRange" size="small" @change="fetchData">
          <el-radio-button label="7">7天</el-radio-button>
          <el-radio-button label="30">30天</el-radio-button>
          <el-radio-button label="90">90天</el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <div ref="chartRef" class="chart-container" :style="{ height: height + 'px' }"></div>

    <div class="chart-stats">
      <div class="stat-item">
        <span class="stat-label">当前体重</span>
        <span class="stat-value">{{ currentWeight }} kg</span>
      </div>
      <div class="stat-item">
        <span class="stat-label">目标体重</span>
        <span class="stat-value target">{{ targetWeight }} kg</span>
      </div>
      <div class="stat-item">
        <span class="stat-label">BMI</span>
        <span class="stat-value" :class="bmiClass">{{ bmi }}</span>
      </div>
      <div class="stat-item">
        <span class="stat-label">变化趋势</span>
        <span class="stat-value" :class="trendClass">{{ weightChange }}</span>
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
  data?: WeightData[]
  targetWeight?: number
  heightCm?: number
}

interface WeightData {
  date: string
  weight: number
  bodyFat?: number
}

const props = withDefaults(defineProps<Props>(), {
  title: '体重趋势',
  height: 350,
  targetWeight: 65,
  heightCm: 170
})

const chartRef = ref<HTMLElement>()
const timeRange = ref('30')
let chartInstance: echarts.ECharts | null = null

const chartData = ref<WeightData[]>([])

const currentWeight = computed(() => {
  if (chartData.value.length === 0) return '--'
  return chartData.value[chartData.value.length - 1].weight.toFixed(1)
})

const bmi = computed(() => {
  if (chartData.value.length === 0 || !props.heightCm) return '--'
  const weight = chartData.value[chartData.value.length - 1].weight
  const heightM = props.heightCm / 100
  const bmiValue = weight / (heightM * heightM)
  return bmiValue.toFixed(1)
})

const bmiClass = computed(() => {
  const bmiValue = parseFloat(bmi.value as string)
  if (bmiValue < 18.5) return 'underweight'
  if (bmiValue < 24) return 'normal'
  if (bmiValue < 28) return 'overweight'
  return 'obese'
})

const weightChange = computed(() => {
  if (chartData.value.length < 2) return '--'
  const first = chartData.value[0].weight
  const last = chartData.value[chartData.value.length - 1].weight
  const change = last - first
  const sign = change >= 0 ? '+' : ''
  return `${sign}${change.toFixed(1)} kg`
})

const trendClass = computed(() => {
  const change = parseFloat(weightChange.value as string)
  return change > 0 ? 'trend-up' : change < 0 ? 'trend-down' : 'trend-stable'
})

const fetchData = () => {
  if (props.data && props.data.length > 0) {
    chartData.value = props.data
  } else {
    generateMockData()
  }
  updateChart()
}

const generateMockData = () => {
  const days = parseInt(timeRange.value)
  const data: WeightData[] = []
  const now = new Date()
  let baseWeight = 70

  for (let i = days - 1; i >= 0; i--) {
    const date = new Date(now)
    date.setDate(date.getDate() - i)
    // 模拟轻微体重波动
    baseWeight += (Math.random() - 0.5) * 0.5
    data.push({
      date: date.toISOString().split('T')[0],
      weight: parseFloat(baseWeight.toFixed(1))
    })
  }

  chartData.value = data
}

const initChart = () => {
  if (!chartRef.value) return

  chartInstance = echarts.init(chartRef.value)
  updateChart()
  window.addEventListener('resize', handleResize)
}

const updateChart = () => {
  if (!chartInstance) return

  const dates = chartData.value.map(d => d.date)
  const weights = chartData.value.map(d => d.weight)

  const option: EChartsOption = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(10, 20, 40, 0.9)',
      borderColor: '#4ecdc4',
      textStyle: { color: '#fff' },
      formatter: (params: any) => {
        const p = params[0]
        return `<div style="color: #888;">${p.axisValue}</div>
                <div style="margin-top: 8px; color: #4ecdc4;">
                  <span style="display: inline-block; width: 10px; height: 10px; background: #4ecdc4; border-radius: 50%; margin-right: 8px;"></span>
                  体重: <strong>${p.value}</strong> kg
                </div>`
      }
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
      name: 'kg',
      nameTextStyle: { color: '#888' },
      axisLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } },
      axisLabel: { color: '#888' },
      splitLine: { lineStyle: { color: 'rgba(255,255,255,0.05)' } }
    },
    visualMap: {
      show: false,
      pieces: [
        { lte: props.targetWeight, color: '#4caf50' },
        { gt: props.targetWeight, color: '#ff9800' }
      ],
      outOfRange: { color: '#4ecdc4' }
    },
    series: [
      {
        name: '体重',
        type: 'line',
        data: weights,
        smooth: true,
        lineStyle: { width: 3 },
        itemStyle: {
          color: (params: any) => {
            return params.value > props.targetWeight ? '#ff9800' : '#4caf50'
          }
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(78, 205, 196, 0.3)' },
            { offset: 1, color: 'rgba(78, 205, 196, 0)' }
          ])
        },
        markLine: {
          data: [
            {
              yAxis: props.targetWeight,
              name: '目标体重',
              lineStyle: { color: '#4ecdc4', type: 'solid', width: 2 },
              label: { formatter: '目标: {c} kg', color: '#4ecdc4' }
            }
          ]
        }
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
.weight-chart {
  background: rgba(10, 20, 50, 0.85);
  border: 1px solid rgba(78, 205, 196, 0.3);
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
  color: #4ecdc4;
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
  background: rgba(78, 205, 196, 0.05);
  border: 1px solid rgba(78, 205, 196, 0.2);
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
  color: #4ecdc4;

  &.target { color: #9c27b0; }
  &.underweight { color: #2196f3; }
  &.normal { color: #4caf50; }
  &.overweight { color: #ff9800; }
  &.obese { color: #f44336; }
  &.trend-up { color: #ff9800; }
  &.trend-down { color: #4caf50; }
  &.trend-stable { color: #888; }
}

@media (max-width: 768px) {
  .chart-stats {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
