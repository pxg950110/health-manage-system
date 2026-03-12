<template>
  <div class="health-chart-container">
    <div class="chart-header">
      <h3 class="chart-title">{{ title }}</h3>
      <div class="chart-actions">
        <el-radio-group v-model="timeRange" size="small" @change="handleTimeRangeChange">
          <el-radio-button label="7">7天</el-radio-button>
          <el-radio-button label="30">30天</el-radio-button>
          <el-radio-button label="90">90天</el-radio-button>
        </el-radio-group>
        <el-button size="small" @click="handleExport">
          <el-icon><Download /></el-icon>
          导出
        </el-button>
      </div>
    </div>

    <div class="chart-content" ref="chartRef" :style="{ height: height + 'px' }">
      <!-- 血压趋势图 -->
      <div v-if="type === 'bloodPressure'" class="bp-chart">
        <div class="chart-area">
          <!-- Y轴 -->
          <div class="y-axis">
            <span v-for="val in [200, 180, 160, 140, 120, 100, 80, 60]" :key="val">{{ val }}</span>
          </div>
          
          <!-- 图表主体 -->
          <div class="chart-body">
            <!-- 网格线 -->
            <div class="grid-lines">
              <div class="grid-line" v-for="i in 7" :key="i"></div>
            </div>
            
            <!-- 数据点 -->
            <svg class="chart-svg" :viewBox="`0 0 ${chartWidth} ${chartHeight}`">
              <!-- 收缩压折线 -->
              <polyline 
                class="line-systolic"
                :points="systolicPoints"
                fill="none"
                stroke="#00ffff"
                stroke-width="2"
              />
              <!-- 舒张压折线 -->
              <polyline 
                class="line-diastolic"
                :points="diastolicPoints"
                fill="none"
                stroke="#ff00ff"
                stroke-width="2"
              />
              <!-- 数据点 -->
              <g v-for="(point, index) in dataPoints" :key="index">
                <circle 
                  :cx="point.x" 
                  :cy="point.systolicY" 
                  r="4" 
                  fill="#00ffff"
                  class="data-point"
                  @mouseenter="showTooltip($event, point, 'systolic')"
                  @mouseleave="hideTooltip"
                />
                <circle 
                  :cx="point.x" 
                  :cy="point.diastolicY" 
                  r="4" 
                  fill="#ff00ff"
                  class="data-point"
                  @mouseenter="showTooltip($event, point, 'diastolic')"
                  @mouseleave="hideTooltip"
                />
              </g>
            </svg>
          </div>
        </div>
        
        <!-- X轴 -->
        <div class="x-axis">
          <span v-for="(label, index) in xLabels" :key="index">{{ label }}</span>
        </div>
        
        <!-- 图例 -->
        <div class="legend">
          <div class="legend-item">
            <span class="legend-color systolic"></span>
            <span>收缩压</span>
          </div>
          <div class="legend-item">
            <span class="legend-color diastolic"></span>
            <span>舒张压</span>
          </div>
        </div>
      </div>

      <!-- 血糖趋势图 -->
      <div v-else-if="type === 'bloodSugar'" class="bs-chart">
        <div class="chart-area">
          <div class="y-axis">
            <span v-for="val in [15, 12, 9, 6, 3, 0]" :key="val">{{ val }}</span>
          </div>
          
          <div class="chart-body">
            <div class="grid-lines">
              <div class="grid-line" v-for="i in 6" :key="i"></div>
            </div>
            
            <svg class="chart-svg" :viewBox="`0 0 ${chartWidth} ${chartHeight}`">
              <!-- 正常范围区域 -->
              <rect 
                x="0" 
                :y="normalRange.y" 
                :width="chartWidth" 
                :height="normalRange.height"
                fill="rgba(0, 255, 0, 0.1)"
              />
              
              <!-- 血糖折线 -->
              <polyline 
                class="line-sugar"
                :points="sugarPoints"
                fill="none"
                stroke="#ffa500"
                stroke-width="2"
              />
              
              <!-- 数据点 -->
              <g v-for="(point, index) in sugarDataPoints" :key="index">
                <circle 
                  :cx="point.x" 
                  :cy="point.y" 
                  r="4" 
                  fill="#ffa500"
                  class="data-point"
                  @mouseenter="showSugarTooltip($event, point)"
                  @mouseleave="hideTooltip"
                />
              </g>
            </svg>
          </div>
        </div>
        
        <div class="x-axis">
          <span v-for="(label, index) in xLabels" :key="index">{{ label }}</span>
        </div>
        
        <div class="legend">
          <div class="legend-item">
            <span class="legend-color sugar"></span>
            <span>血糖值</span>
          </div>
          <div class="legend-item">
            <span class="legend-color normal-range"></span>
            <span>正常范围 (3.9-6.1)</span>
          </div>
        </div>
      </div>

      <!-- 统计卡片 -->
      <div class="stats-cards">
        <div class="stat-card">
          <div class="stat-label">最高值</div>
          <div class="stat-value high">{{ maxValue }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-label">最低值</div>
          <div class="stat-value low">{{ minValue }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-label">平均值</div>
          <div class="stat-value avg">{{ avgValue }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-label">记录次数</div>
          <div class="stat-value count">{{ recordCount }}</div>
        </div>
      </div>
    </div>

    <!-- 提示框 -->
    <div v-show="tooltipVisible" class="chart-tooltip" :style="tooltipStyle">
      <div class="tooltip-content">
        <div class="tooltip-date">{{ tooltipData.date }}</div>
        <div class="tooltip-value">{{ tooltipData.label }}: {{ tooltipData.value }}</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { Download } from '@element-plus/icons-vue'

interface Props {
  type: 'bloodPressure' | 'bloodSugar'
  title: string
  height?: number
  patientId?: string
}

const props = withDefaults(defineProps<Props>(), {
  height: 400
})

const chartRef = ref<HTMLElement>()
const timeRange = ref('7')
const tooltipVisible = ref(false)
const tooltipStyle = ref({})
const tooltipData = ref<any>({})

const chartWidth = 800
const chartHeight = 300

// 模拟数据
const mockData = ref<any[]>([])

// 生成模拟数据
const generateMockData = () => {
  const days = parseInt(timeRange.value)
  const data = []
  const now = new Date()
  
  for (let i = days - 1; i >= 0; i--) {
    const date = new Date(now)
    date.setDate(date.getDate() - i)
    
    if (props.type === 'bloodPressure') {
      data.push({
        date: date.toISOString().split('T')[0],
        systolic: 120 + Math.floor(Math.random() * 30),
        diastolic: 70 + Math.floor(Math.random() * 20)
      })
    } else {
      data.push({
        date: date.toISOString().split('T')[0],
        value: 4 + Math.random() * 4
      })
    }
  }
  
  mockData.value = data
}

// X轴标签
const xLabels = computed(() => {
  return mockData.value.map(d => {
    const date = new Date(d.date)
    return `${date.getMonth() + 1}/${date.getDate()}`
  })
})

// 血压数据点
const dataPoints = computed(() => {
  if (props.type !== 'bloodPressure') return []
  
  const padding = 40
  const width = chartWidth - padding * 2
  const height = chartHeight - padding * 2
  
  return mockData.value.map((d, index) => {
    const x = padding + (index / (mockData.value.length - 1)) * width
    const systolicY = padding + ((200 - d.systolic) / 140) * height
    const diastolicY = padding + ((200 - d.diastolic) / 140) * height
    
    return {
      x,
      systolicY,
      diastolicY,
      date: d.date,
      systolic: d.systolic,
      diastolic: d.diastolic
    }
  })
})

// 收缩压折线点
const systolicPoints = computed(() => {
  return dataPoints.value.map(p => `${p.x},${p.systolicY}`).join(' ')
})

// 舒张压折线点
const diastolicPoints = computed(() => {
  return dataPoints.value.map(p => `${p.x},${p.diastolicY}`).join(' ')
})

// 血糖数据点
const sugarDataPoints = computed(() => {
  if (props.type !== 'bloodSugar') return []
  
  const padding = 40
  const width = chartWidth - padding * 2
  const height = chartHeight - padding * 2
  const maxVal = 15
  
  return mockData.value.map((d, index) => {
    const x = padding + (index / (mockData.value.length - 1)) * width
    const y = padding + ((maxVal - d.value) / maxVal) * height
    
    return {
      x,
      y,
      date: d.date,
      value: d.value.toFixed(1)
    }
  })
})

// 血糖折线点
const sugarPoints = computed(() => {
  return sugarDataPoints.value.map(p => `${p.x},${p.y}`).join(' ')
})

// 正常范围
const normalRange = computed(() => {
  const padding = 40
  const height = chartHeight - padding * 2
  const maxVal = 15
  const normalHigh = 6.1
  const normalLow = 3.9
  
  return {
    y: padding + ((maxVal - normalHigh) / maxVal) * height,
    height: ((normalHigh - normalLow) / maxVal) * height
  }
})

// 统计数据
const maxValue = computed(() => {
  if (props.type === 'bloodPressure') {
    return Math.max(...mockData.value.map(d => d.systolic)) + '/' + 
           Math.max(...mockData.value.map(d => d.diastolic))
  }
  return Math.max(...mockData.value.map(d => d.value)).toFixed(1)
})

const minValue = computed(() => {
  if (props.type === 'bloodPressure') {
    return Math.min(...mockData.value.map(d => d.systolic)) + '/' + 
           Math.min(...mockData.value.map(d => d.diastolic))
  }
  return Math.min(...mockData.value.map(d => d.value)).toFixed(1)
})

const avgValue = computed(() => {
  if (props.type === 'bloodPressure') {
    const avgSys = Math.round(mockData.value.reduce((sum, d) => sum + d.systolic, 0) / mockData.value.length)
    const avgDia = Math.round(mockData.value.reduce((sum, d) => sum + d.diastolic, 0) / mockData.value.length)
    return `${avgSys}/${avgDia}`
  }
  return (mockData.value.reduce((sum, d) => sum + d.value, 0) / mockData.value.length).toFixed(1)
})

const recordCount = computed(() => mockData.value.length)

// 显示提示框
const showTooltip = (event: MouseEvent, point: any, type: string) => {
  tooltipData.value = {
    date: point.date,
    label: type === 'systolic' ? '收缩压' : '舒张压',
    value: type === 'systolic' ? `${point.systolic} mmHg` : `${point.diastolic} mmHg`
  }
  
  tooltipStyle.value = {
    left: event.clientX + 10 + 'px',
    top: event.clientY - 40 + 'px'
  }
  
  tooltipVisible.value = true
}

const showSugarTooltip = (event: MouseEvent, point: any) => {
  tooltipData.value = {
    date: point.date,
    label: '血糖值',
    value: `${point.value} mmol/L`
  }
  
  tooltipStyle.value = {
    left: event.clientX + 10 + 'px',
    top: event.clientY - 40 + 'px'
  }
  
  tooltipVisible.value = true
}

const hideTooltip = () => {
  tooltipVisible.value = false
}

// 时间范围变化
const handleTimeRangeChange = () => {
  // 添加加载状态，提供更好的用户体验
  generateMockData()

  // 确保数据更新后图表正确渲染
  nextTick(() => {
    // 触发重新渲染
    console.log(`Time range changed to ${timeRange.value} days`)
  })
}

// 导出图表
const handleExport = () => {
  // TODO: 实现图表导出
  console.log('导出图表')
}

onMounted(() => {
  generateMockData()
})

watch(() => props.type, () => {
  generateMockData()
})
</script>

<style scoped lang="scss">
.health-chart-container {
  background: rgba(10, 20, 50, 0.85);
  border: 1px solid rgba(0, 255, 255, 0.3);
  border-radius: 12px;
  padding: 20px;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 16px;
  border-bottom: 1px solid rgba(0, 255, 255, 0.15);
}

.chart-title {
  color: #00ffff;
  font-size: 18px;
  margin: 0;
  font-weight: 600;
  text-shadow: 0 0 20px rgba(0, 255, 255, 0.3);
}

.chart-actions {
  display: flex;
  gap: 12px;
  align-items: center;

  :deep(.el-radio-button__inner) {
    background: rgba(255, 255, 255, 0.1);
    border-color: rgba(0, 255, 255, 0.3);
    color: rgba(255, 255, 255, 0.85);
    padding: 8px 16px;
    font-weight: 500;
    transition: all 0.3s;
  }

  :deep(.el-radio-button__inner:hover) {
    background: rgba(0, 255, 255, 0.15);
    border-color: rgba(0, 255, 255, 0.5);
    color: #00ffff;
    box-shadow: 0 0 12px rgba(0, 255, 255, 0.2);
  }

  :deep(.el-radio-button__original-radio:checked + .el-radio-button__inner) {
    background: linear-gradient(135deg, #00ffff 0%, #00cccc 100%) !important;
    border-color: #00ffff !important;
    color: #0a1f30 !important;
    font-weight: 600;
    box-shadow: 0 0 16px rgba(0, 255, 255, 0.4), 0 2px 8px rgba(0, 255, 255, 0.2);
  }

  :deep(.el-radio-button__inner:focus) {
    box-shadow: 0 0 0 3px rgba(0, 255, 255, 0.15);
  }
}

.chart-content {
  position: relative;
}

.chart-area {
  display: flex;
  height: 300px;
}

.y-axis {
  width: 40px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  padding: 20px 0;
  color: #888;
  font-size: 12px;
  text-align: right;
  padding-right: 10px;
}

.chart-body {
  flex: 1;
  position: relative;
}

.grid-lines {
  position: absolute;
  top: 20px;
  left: 0;
  right: 0;
  bottom: 20px;
  
  .grid-line {
    height: 1px;
    background: rgba(0, 255, 255, 0.1);
    margin-bottom: calc((100% - 7px) / 6);
  }
}

.chart-svg {
  width: 100%;
  height: 100%;
}

.data-point {
  cursor: pointer;
  transition: r 0.2s;
  
  &:hover {
    r: 6;
  }
}

.x-axis {
  display: flex;
  justify-content: space-between;
  padding-left: 40px;
  margin-top: 10px;
  color: #888;
  font-size: 12px;
}

.legend {
  display: flex;
  justify-content: center;
  gap: 24px;
  margin-top: 16px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #ccc;
  font-size: 14px;
}

.legend-color {
  width: 20px;
  height: 3px;
  border-radius: 2px;
  
  &.systolic { background: #00ffff; }
  &.diastolic { background: #ff00ff; }
  &.sugar { background: #ffa500; }
  &.normal-range { 
    background: rgba(0, 255, 0, 0.3);
    height: 12px;
    width: 12px;
    border-radius: 2px;
  }
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-top: 20px;
}

.stat-card {
  background: rgba(0, 255, 255, 0.05);
  border: 1px solid rgba(0, 255, 255, 0.2);
  border-radius: 8px;
  padding: 12px;
  text-align: center;
}

.stat-label {
  color: #888;
  font-size: 12px;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  
  &.high { color: #ff4444; }
  &.low { color: #44ff44; }
  &.avg { color: #00ffff; }
  &.count { color: #ffa500; }
}

.chart-tooltip {
  position: fixed;
  background: rgba(0, 0, 0, 0.9);
  border: 1px solid #00ffff;
  border-radius: 8px;
  padding: 12px;
  pointer-events: none;
  z-index: 1000;
}

.tooltip-date {
  color: #888;
  font-size: 12px;
  margin-bottom: 4px;
}

.tooltip-value {
  color: #00ffff;
  font-size: 16px;
  font-weight: bold;
}

// 响应式
@media (max-width: 768px) {
  .chart-header {
    flex-direction: column;
    gap: 12px;
    align-items: flex-start;
  }
  
  .stats-cards {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
