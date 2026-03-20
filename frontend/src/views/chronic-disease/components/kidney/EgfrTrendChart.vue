<template>
  <div class="egfr-trend-chart">
    <el-card>
      <template #header>
        <div class="card-header">
          <span class="title">肾小球滤过率(eGFR)趋势图</span>
          <div class="header-actions">
            <el-radio-group v-model="timeRange" size="small" @change="loadData">
              <el-radio-button label="3m">3个月</el-radio-button>
              <el-radio-button label="6m">6个月</el-radio-button>
              <el-radio-button label="1y">1年</el-radio-button>
              <el-radio-button label="all">全部</el-radio-button>
            </el-radio-group>
          </div>
        </div>
      </template>

      <!-- CKD分期参考线说明 -->
      <div class="ckd-stages-legend">
        <div class="stage-item g1">G1: ≥90 (正常)</div>
        <div class="stage-item g2">G2: 60-89 (轻度下降)</div>
        <div class="stage-item g3a">G3a: 45-59 (轻至中度)</div>
        <div class="stage-item g3b">G3b: 30-44 (中至重度)</div>
        <div class="stage-item g4">G4: 15-29 (重度下降)</div>
        <div class="stage-item g5">G5: &lt;15 (肾衰竭)</div>
      </div>

      <!-- eGFR趋势图 -->
      <div ref="chartRef" class="chart-container"></div>

      <!-- 统计信息 -->
      <el-row :gutter="20" class="stats-row">
        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-label">当前eGFR</div>
            <div class="stat-value">{{ stats.current }}</div>
            <div class="stat-unit">ml/min/1.73m²</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-label">平均值</div>
            <div class="stat-value">{{ stats.average }}</div>
            <div class="stat-unit">ml/min/1.73m²</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-label">变化趋势</div>
            <div class="stat-value" :class="trendClass">{{ stats.trend }}</div>
            <div class="stat-unit">{{ stats.trendDesc }}</div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-item">
            <div class="stat-label">CKD分期</div>
            <div class="stat-value">{{ stats.ckdStage }}</div>
            <div class="stat-unit">{{ stats.ckdDesc }}</div>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'

const timeRange = ref('6m')
const chartRef = ref<HTMLElement>()
let chartInstance: echarts.ECharts | null = null

const stats = ref({
  current: 75,
  average: 72,
  trend: '稳定',
  trendDesc: '近期无明显变化',
  ckdStage: 'G2',
  ckdDesc: '轻度下降'
})

const trendClass = computed(() => {
  if (stats.value.trend === '上升') return 'trend-up'
  if (stats.value.trend === '下降') return 'trend-down'
  return 'trend-stable'
})

const loadData = async () => {
  // TODO: 从API加载数据
  renderChart()
}

const renderChart = () => {
  if (!chartRef.value) return

  if (chartInstance) {
    chartInstance.dispose()
  }

  chartInstance = echarts.init(chartRef.value)

  const mockData = [
    { date: '2025-09', value: 80 },
    { date: '2025-10', value: 78 },
    { date: '2025-11', value: 76 },
    { date: '2025-12', value: 74 },
    { date: '2026-01', value: 73 },
    { date: '2026-02', value: 75 },
    { date: '2026-03', value: 75 }
  ]

  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: (params: any) => {
        const data = params[0]
        return `${data.name}<br/>eGFR: <strong>${data.value}</strong> ml/min/1.73m²`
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
      data: mockData.map(d => d.date),
      boundaryGap: false
    },
    yAxis: {
      type: 'value',
      min: 0,
      max: 120,
      splitLine: {
        lineStyle: {
          type: 'dashed'
        }
      }
    },
    series: [
      {
        name: 'eGFR',
        type: 'line',
        data: mockData.map(d => d.value),
        smooth: true,
        lineStyle: {
          width: 3,
          color: '#667eea'
        },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(102, 126, 234, 0.3)' },
              { offset: 1, color: 'rgba(102, 126, 234, 0.05)' }
            ]
          }
        },
        markLine: {
          silent: true,
          lineStyle: {
            type: 'dashed',
            width: 2
          },
          data: [
            { yAxis: 90, lineStyle: { color: '#67C23A' }, label: { formatter: 'G1: 90' } },
            { yAxis: 60, lineStyle: { color: '#E6A23C' }, label: { formatter: 'G2: 60' } },
            { yAxis: 45, lineStyle: { color: '#F56C6C' }, label: { formatter: 'G3a: 45' } },
            { yAxis: 30, lineStyle: { color: '#F56C6C' }, label: { formatter: 'G3b: 30' } },
            { yAxis: 15, lineStyle: { color: '#909399' }, label: { formatter: 'G4: 15' } }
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
  loadData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  chartInstance?.dispose()
})
</script>

<style scoped>
.egfr-trend-chart {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title {
  font-size: 18px;
  font-weight: bold;
}

.ckd-stages-legend {
  display: flex;
  gap: 15px;
  margin-bottom: 20px;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 4px;
  flex-wrap: wrap;
}

.stage-item {
  font-size: 12px;
  padding: 4px 8px;
  border-radius: 4px;
  color: white;
}

.g1 { background: #67C23A; }
.g2 { background: #E6A23C; }
.g3a { background: #F56C6C; }
.g3b { background: #E6A23C; }
.g4 { background: #909399; }
.g5 { background: #303133; }

.chart-container {
  width: 100%;
  height: 400px;
}

.stats-row {
  margin-top: 20px;
}

.stat-item {
  text-align: center;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
}

.stat-label {
  font-size: 14px;
  color: #606266;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 4px;
}

.stat-unit {
  font-size: 12px;
  color: #909399;
}

.trend-up { color: #67C23A; }
.trend-down { color: #F56C6C; }
.trend-stable { color: #409EFF; }
</style>
