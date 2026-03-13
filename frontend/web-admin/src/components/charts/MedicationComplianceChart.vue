<template>
  <div class="medication-compliance-chart">
    <div class="chart-header">
      <h3 class="chart-title">{{ title }}</h3>
      <div class="chart-actions">
        <el-radio-group v-model="viewType" size="small" @change="updateChart">
          <el-radio-button label="week">周视图</el-radio-button>
          <el-radio-button label="month">月视图</el-radio-button>
        </el-radio-group>
      </div>
    </div>

    <div class="compliance-overview">
      <div class="compliance-rate" :class="rateClass">
        <svg class="progress-ring" viewBox="0 0 120 120">
          <circle
            class="progress-ring-bg"
            cx="60"
            cy="60"
            r="54"
            fill="none"
            stroke="rgba(255,255,255,0.1)"
            stroke-width="8"
          />
          <circle
            class="progress-ring-circle"
            cx="60"
            cy="60"
            r="54"
            fill="none"
            :stroke="rateColor"
            stroke-width="8"
            :stroke-dasharray="circumference"
            :stroke-dashoffset="dashOffset"
            stroke-linecap="round"
          />
        </svg>
        <div class="rate-text">
          <div class="rate-value">{{ overallCompliance }}%</div>
          <div class="rate-label">依从率</div>
        </div>
      </div>
      <div class="compliance-details">
        <div class="detail-item">
          <span class="detail-label">已服药</span>
          <span class="detail-value success">{{ takenDoses }} 次</span>
        </div>
        <div class="detail-item">
          <span class="detail-label">漏服药</span>
          <span class="detail-value warning">{{ missedDoses }} 次</span>
        </div>
        <div class="detail-item">
          <span class="detail-label">总剂量</span>
          <span class="detail-value">{{ totalDoses }} 次</span>
        </div>
      </div>
    </div>

    <div ref="chartRef" class="chart-container" :style="{ height: height + 'px' }"></div>

    <div class="medication-list">
      <div v-for="med in medications" :key="med.id" class="medication-item">
        <div class="med-icon">{{ med.icon }}</div>
        <div class="med-info">
          <div class="med-name">{{ med.name }}</div>
          <div class="med-schedule">{{ med.schedule }}</div>
        </div>
        <div class="med-compliance">
          <div class="compliance-bar">
            <div class="compliance-fill" :style="{ width: med.compliance + '%', backgroundColor: getComplianceColor(med.compliance) }"></div>
          </div>
          <span class="compliance-value" :style="{ color: getComplianceColor(med.compliance) }">
            {{ med.compliance }}%
          </span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import type { EChartsOption } from 'echarts'

interface Props {
  title?: string
  height?: number
  patientId?: string
}

interface Medication {
  id: string
  name: string
  icon: string
  schedule: string
  compliance: number
}

const props = withDefaults(defineProps<Props>(), {
  title: '用药依从性',
  height: 250
})

const chartRef = ref<HTMLElement>()
const viewType = ref('week')
let chartInstance: echarts.ECharts | null = null

const medications = ref<Medication[]>([
  { id: '1', name: '氨氯地平', icon: '💊', schedule: '每日1次', compliance: 95 },
  { id: '2', name: '二甲双胍', icon: '💉', schedule: '每日2次', compliance: 88 },
  { id: '3', name: '阿托伐他汀', icon: '💊', schedule: '每晚1次', compliance: 75 },
  { id: '4', name: '阿司匹林', icon: '💧', schedule: '每日1次', compliance: 100 }
])

const overallCompliance = computed(() => {
  const total = medications.value.reduce((sum, m) => sum + m.compliance, 0)
  return Math.round(total / medications.value.length)
})

const takenDoses = ref(45)
const missedDoses = ref(5)
const totalDoses = computed(() => takenDoses.value + missedDoses.value)

const circumference = 2 * Math.PI * 54
const dashOffset = computed(() => {
  return circumference - (overallCompliance.value / 100) * circumference
})

const rateClass = computed(() => {
  if (overallCompliance.value >= 90) return 'excellent'
  if (overallCompliance.value >= 75) return 'good'
  if (overallCompliance.value >= 60) return 'fair'
  return 'poor'
})

const rateColor = computed(() => {
  const rate = overallCompliance.value
  if (rate >= 90) return '#4caf50'
  if (rate >= 75) return '#8bc34a'
  if (rate >= 60) return '#ff9800'
  return '#f44336'
})

const getComplianceColor = (value: number) => {
  if (value >= 90) return '#4caf50'
  if (value >= 75) return '#8bc34a'
  if (value >= 60) return '#ff9800'
  return '#f44336'
}

const initChart = () => {
  if (!chartRef.value) return

  chartInstance = echarts.init(chartRef.value)
  updateChart()
  window.addEventListener('resize', handleResize)
}

const updateChart = () => {
  if (!chartInstance) return

  const isWeek = viewType.value === 'week'
  const days = isWeek ? 7 : 30
  const dates: string[] = []
  const data: number[] = []

  for (let i = days - 1; i >= 0; i--) {
    const date = new Date()
    date.setDate(date.getDate() - i)
    dates.push(`${date.getMonth() + 1}/${date.getDate()}`)
    // 模拟依从性数据
    data.push(Math.round(70 + Math.random() * 30))
  }

  const option: EChartsOption = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(10, 20, 40, 0.9)',
      borderColor: '#9c27b0',
      textStyle: { color: '#fff' },
      formatter: (params: any) => {
        const p = params[0]
        return `<div style="color: #888;">${p.axisValue}</div>
                <div style="margin-top: 8px; color: #9c27b0;">
                  依从率: <strong>${p.value}%</strong>
                </div>`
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
      data: dates,
      axisLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } },
      axisLabel: { color: '#888' }
    },
    yAxis: {
      type: 'value',
      name: '%',
      nameTextStyle: { color: '#888' },
      axisLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } },
      axisLabel: { color: '#888', formatter: '{value}%' },
      splitLine: { lineStyle: { color: 'rgba(255,255,255,0.05)' } },
      min: 0,
      max: 100
    },
    visualMap: {
      show: false,
      pieces: [
        { lte: 60, color: '#f44336' },
        { lte: 75, color: '#ff9800' },
        { lte: 90, color: '#8bc34a' },
        { gt: 90, color: '#4caf50' }
      ]
    },
    series: [
      {
        name: '依从率',
        type: 'bar',
        data: data,
        barWidth: isWeek ? '40%' : '60%',
        itemStyle: {
          borderRadius: [4, 4, 0, 0],
          color: (params: any) => {
            if (params.value >= 90) return '#4caf50'
            if (params.value >= 75) return '#8bc34a'
            if (params.value >= 60) return '#ff9800'
            return '#f44336'
          }
        },
        markLine: {
          data: [
            { yAxis: 80, name: '目标线', lineStyle: { color: '#9c27b0', type: 'dashed' } }
          ],
          label: { show: false }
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
  initChart()
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chartInstance?.dispose()
})
</script>

<style scoped lang="scss">
.medication-compliance-chart {
  background: rgba(10, 20, 50, 0.85);
  border: 1px solid rgba(156, 39, 176, 0.3);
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
  color: #9c27b0;
  font-size: 18px;
  margin: 0;
}

.compliance-overview {
  display: flex;
  gap: 30px;
  margin-bottom: 20px;
  padding: 20px;
  background: rgba(156, 39, 176, 0.05);
  border-radius: 12px;
}

.compliance-rate {
  position: relative;
  width: 120px;
  height: 120px;
}

.progress-ring {
  width: 100%;
  height: 100%;
  transform: rotate(-90deg);
}

.progress-ring-circle {
  transition: stroke-dashoffset 0.5s ease;
}

.rate-text {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
}

.rate-value {
  font-size: 28px;
  font-weight: bold;
  color: #fff;
}

.rate-label {
  font-size: 12px;
  color: #888;
}

.compliance-details {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 12px;
}

.detail-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.detail-label {
  color: #888;
  font-size: 14px;
}

.detail-value {
  font-size: 16px;
  font-weight: bold;

  &.success { color: #4caf50; }
  &.warning { color: #ff9800; }
}

.chart-container {
  width: 100%;
}

.medication-list {
  margin-top: 20px;
}

.medication-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: rgba(255, 255, 255, 0.03);
  border-radius: 8px;
  margin-bottom: 8px;
}

.med-icon {
  font-size: 24px;
}

.med-info {
  flex: 1;
}

.med-name {
  color: #fff;
  font-size: 14px;
  font-weight: 500;
}

.med-schedule {
  color: #888;
  font-size: 12px;
  margin-top: 2px;
}

.med-compliance {
  display: flex;
  align-items: center;
  gap: 12px;
}

.compliance-bar {
  width: 80px;
  height: 8px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 4px;
  overflow: hidden;
}

.compliance-fill {
  height: 100%;
  border-radius: 4px;
  transition: width 0.3s ease;
}

.compliance-value {
  font-size: 14px;
  font-weight: bold;
  min-width: 40px;
  text-align: right;
}

@media (max-width: 768px) {
  .compliance-overview {
    flex-direction: column;
    align-items: center;
  }
}
</style>
