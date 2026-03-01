<template>
  <div class="health-dashboard">
    <div class="dashboard-header">
      <h3 class="dashboard-title">{{ title }}</h3>
      <div class="date-selector">
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          size="small"
          @change="fetchData"
        />
      </div>
    </div>

    <div class="dashboard-grid">
      <!-- 血压卡片 -->
      <div class="metric-card bp-card">
        <div class="card-header">
          <span class="card-icon">💓</span>
          <span class="card-title">血压</span>
          <el-tag :type="bpStatus.type" size="small">{{ bpStatus.text }}</el-tag>
        </div>
        <div class="card-value">{{ bpValue }}</div>
        <div class="card-unit">mmHg</div>
        <div class="card-trend" :class="bpTrend.class">
          <el-icon><component :is="bpTrend.icon" /></el-icon>
          <span>{{ bpTrend.text }}</span>
        </div>
        <div class="sparkline" ref="bpSparkline"></div>
      </div>

      <!-- 血糖卡片 -->
      <div class="metric-card bg-card">
        <div class="card-header">
          <span class="card-icon">🩸</span>
          <span class="card-title">血糖</span>
          <el-tag :type="bgStatus.type" size="small">{{ bgStatus.text }}</el-tag>
        </div>
        <div class="card-value">{{ bgValue }}</div>
        <div class="card-unit">mmol/L</div>
        <div class="card-trend" :class="bgTrend.class">
          <el-icon><component :is="bgTrend.icon" /></el-icon>
          <span>{{ bgTrend.text }}</span>
        </div>
        <div class="sparkline" ref="bgSparkline"></div>
      </div>

      <!-- 心率卡片 -->
      <div class="metric-card hr-card">
        <div class="card-header">
          <span class="card-icon">❤️</span>
          <span class="card-title">心率</span>
          <el-tag type="success" size="small">正常</el-tag>
        </div>
        <div class="card-value">{{ hrValue }}</div>
        <div class="card-unit">bpm</div>
        <div class="card-trend stable">
          <el-icon><Minus /></el-icon>
          <span>稳定</span>
        </div>
        <div class="sparkline" ref="hrSparkline"></div>
      </div>

      <!-- 体重卡片 -->
      <div class="metric-card weight-card">
        <div class="card-header">
          <span class="card-icon">⚖️</span>
          <span class="card-title">体重</span>
          <el-tag type="info" size="small">BMI: {{ bmiValue }}</el-tag>
        </div>
        <div class="card-value">{{ weightValue }}</div>
        <div class="card-unit">kg</div>
        <div class="card-trend" :class="weightTrend.class">
          <el-icon><component :is="weightTrend.icon" /></el-icon>
          <span>{{ weightTrend.text }}</span>
        </div>
        <div class="sparkline" ref="weightSparkline"></div>
      </div>
    </div>

    <!-- 综合趋势图 -->
    <div class="trend-section">
      <div class="section-header">
        <h4 class="section-title">健康趋势总览</h4>
        <el-radio-group v-model="trendPeriod" size="small" @change="updateTrendChart">
          <el-radio-button label="7">7天</el-radio-button>
          <el-radio-button label="30">30天</el-radio-button>
        </el-radio-group>
      </div>
      <div ref="trendChartRef" class="trend-chart"></div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import type { EChartsOption } from 'echarts'
import { ArrowUp, ArrowDown, Minus } from '@element-plus/icons-vue'

interface Props {
  title?: string
  patientId?: string
}

const props = withDefaults(defineProps<Props>(), {
  title: '健康数据仪表板'
})

const dateRange = ref<[Date, Date]>([new Date(Date.now() - 7 * 24 * 60 * 60 * 1000), new Date()])
const trendPeriod = ref('7')

// 血压数据
const bpValue = ref('125/82')
const bpStatus = computed(() => {
  const systolic = parseInt(bpValue.value.split('/')[0])
  if (systolic > 140) return { type: 'danger', text: '偏高' }
  if (systolic > 120) return { type: 'warning', text: '正常高值' }
  return { type: 'success', text: '正常' }
})
const bpTrend = computed(() => {
  return { icon: ArrowDown, class: 'trend-down', text: '较上周 -3' }
})

// 血糖数据
const bgValue = ref('5.8')
const bgStatus = computed(() => {
  const val = parseFloat(bgValue.value)
  if (val > 7.0) return { type: 'danger', text: '偏高' }
  if (val > 6.1) return { type: 'warning', text: '正常高值' }
  return { type: 'success', text: '正常' }
})
const bgTrend = computed(() => {
  return { icon: Minus, class: 'trend-stable', text: '稳定' }
})

// 心率数据
const hrValue = ref('72')

// 体重数据
const weightValue = ref('68.5')
const bmiValue = ref('23.7')
const weightTrend = computed(() => {
  return { icon: ArrowDown, class: 'trend-down', text: '较上周 -0.5kg' }
})

// 图表引用
const bpSparkline = ref<HTMLElement>()
const bgSparkline = ref<HTMLElement>()
const hrSparkline = ref<HTMLElement>()
const weightSparkline = ref<HTMLElement>()
const trendChartRef = ref<HTMLElement>()

let sparklineCharts: echarts.ECharts[] = []
let trendChart: echarts.ECharts | null = null

const generateSparklineData = () => {
  return Array.from({ length: 10 }, () => Math.random() * 30 + 70)
}

const createSparkline = (container: HTMLElement, color: string, data: number[]) => {
  const chart = echarts.init(container)
  const option: EChartsOption = {
    grid: { top: 0, right: 0, bottom: 0, left: 0 },
    xAxis: { type: 'category', show: false, data: Array(10).fill('') },
    yAxis: { type: 'value', show: false },
    series: [{
      type: 'line',
      data: data,
      smooth: true,
      showSymbol: false,
      lineStyle: { color, width: 2 },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: color + '40' },
          { offset: 1, color: color + '00' }
        ])
      }
    }]
  }
  chart.setOption(option)
  return chart
}

const createTrendChart = () => {
  if (!trendChartRef.value) return

  trendChart = echarts.init(trendChartRef.value)

  const dates: string[] = []
  const bpData: number[] = []
  const bgData: number[] = []
  const hrData: number[] = []

  for (let i = 6; i >= 0; i--) {
    const date = new Date()
    date.setDate(date.getDate() - i)
    dates.push(`${date.getMonth() + 1}/${date.getDate()}`)
    bpData.push(120 + Math.random() * 20)
    bgData.push(5 + Math.random() * 2)
    hrData.push(65 + Math.random() * 15)
  }

  const option: EChartsOption = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(10, 20, 40, 0.9)',
      borderColor: '#00ffff',
      textStyle: { color: '#fff' }
    },
    legend: {
      data: ['收缩压', '血糖', '心率'],
      textStyle: { color: '#888' }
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
      axisLabel: { color: '#888' }
    },
    yAxis: [
      {
        type: 'value',
        name: '血压/心率',
        position: 'left',
        axisLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } },
        axisLabel: { color: '#888' },
        splitLine: { lineStyle: { color: 'rgba(255,255,255,0.05)' } }
      },
      {
        type: 'value',
        name: '血糖',
        position: 'right',
        axisLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } },
        axisLabel: { color: '#888', formatter: '{value} mmol/L' },
        splitLine: { show: false }
      }
    ],
    series: [
      {
        name: '收缩压',
        type: 'line',
        data: bpData,
        smooth: true,
        lineStyle: { color: '#00ffff' },
        itemStyle: { color: '#00ffff' }
      },
      {
        name: '血糖',
        type: 'line',
        yAxisIndex: 1,
        data: bgData,
        smooth: true,
        lineStyle: { color: '#ff9800' },
        itemStyle: { color: '#ff9800' }
      },
      {
        name: '心率',
        type: 'line',
        data: hrData,
        smooth: true,
        lineStyle: { color: '#ff6b6b' },
        itemStyle: { color: '#ff6b6b' }
      }
    ]
  }

  trendChart.setOption(option)
}

const updateTrendChart = () => {
  createTrendChart()
}

const fetchData = () => {
  // 实际应用中应从API获取数据
}

const handleResize = () => {
  sparklineCharts.forEach(c => c.resize())
  trendChart?.resize()
}

onMounted(() => {
  // 创建迷你图
  if (bpSparkline.value) {
    sparklineCharts.push(createSparkline(bpSparkline.value, '#00ffff', generateSparklineData()))
  }
  if (bgSparkline.value) {
    sparklineCharts.push(createSparkline(bgSparkline.value, '#ff9800', generateSparklineData().map(v => v / 15)))
  }
  if (hrSparkline.value) {
    sparklineCharts.push(createSparkline(hrSparkline.value, '#ff6b6b', generateSparklineData().map(v => v - 10)))
  }
  if (weightSparkline.value) {
    sparklineCharts.push(createSparkline(weightSparkline.value, '#4ecdc4', generateSparklineData().map(v => v / 2)))
  }

  // 创建趋势图
  createTrendChart()

  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  sparklineCharts.forEach(c => c.dispose())
  trendChart?.dispose()
})
</script>

<style scoped lang="scss">
.health-dashboard {
  background: rgba(10, 20, 50, 0.85);
  border: 1px solid rgba(0, 255, 255, 0.2);
  border-radius: 12px;
  padding: 20px;
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.dashboard-title {
  color: #00ffff;
  font-size: 20px;
  margin: 0;
}

.dashboard-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.metric-card {
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  padding: 16px;
  position: relative;
  overflow: hidden;

  &.bp-card { border-color: rgba(0, 255, 255, 0.3); }
  &.bg-card { border-color: rgba(255, 152, 0, 0.3); }
  &.hr-card { border-color: rgba(255, 107, 107, 0.3); }
  &.weight-card { border-color: rgba(78, 205, 196, 0.3); }
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
}

.card-icon {
  font-size: 20px;
}

.card-title {
  color: #fff;
  font-size: 14px;
  font-weight: 500;
}

.card-value {
  font-size: 32px;
  font-weight: bold;
  color: #fff;
  line-height: 1;
}

.card-unit {
  color: #888;
  font-size: 12px;
  margin-top: 4px;
}

.card-trend {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  margin-top: 8px;

  &.trend-down { color: #4caf50; }
  &.trend-up { color: #ff9800; }
  &.trend-stable { color: #888; }
}

.sparkline {
  height: 40px;
  margin-top: 8px;
}

.trend-section {
  margin-top: 24px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.section-title {
  color: #fff;
  font-size: 16px;
  margin: 0;
}

.trend-chart {
  height: 300px;
}

@media (max-width: 1200px) {
  .dashboard-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .dashboard-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .dashboard-grid {
    grid-template-columns: 1fr;
  }
}
</style>
