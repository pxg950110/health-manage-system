<template>
  <div class="ecg-monitor">
    <div class="monitor-header">
      <h3>{{ title }}</h3>
      <el-button type="primary" size="small" @click="handleAddRecord">
        <el-icon><Plus /></el-icon>
        添加记录
      </el-button>
    </div>

    <!-- 心电图状态概览 -->
    <el-alert
      :type="ecgStatus.type"
      :title="ecgStatus.message"
      :closable="false"
      show-icon
      class="status-alert"
    />

    <!-- 近期心电图记录 -->
    <div class="recent-records">
      <h4>近期心电图记录</h4>
      <el-table :data="recentRecords" stripe style="width: 100%" size="small">
        <el-table-column prop="date" label="日期" width="110" />
        <el-table-column prop="type" label="检查类型" width="120">
          <template #default="{ row }">
            <el-tag size="small" :type="getExamTypeType(row.type)">
              {{ row.type }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="heartRate" label="心率" width="80">
          <template #default="{ row }">
            <span :class="{ 'text-danger': isHeartRateAbnormal(row.heartRate) }">
              {{ row.heartRate }} bpm
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="rhythm" label="心律" width="100" />
        <el-table-column prop="abnormalities" label="异常标记" min-width="150">
          <template #default="{ row }">
            <el-tag
              v-for="abn in row.abnormalities"
              :key="abn"
              size="small"
              type="warning"
              effect="dark"
              style="margin-right: 4px; margin-bottom: 4px;"
            >
              {{ abn }}
            </el-tag>
            <el-tag v-if="row.abnormalities.length === 0" size="small" type="success">
              正常
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="stSegment" label="ST段" width="100">
          <template #default="{ row }">
            <span :class="{ 'text-danger': row.stSegment !== '正常' }">
              {{ row.stSegment }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="handleViewDetail(row)">
              查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- ST段变化分析 -->
    <div class="st-analysis">
      <h4>ST段变化分析</h4>
      <div class="analysis-cards">
        <el-card shadow="hover" class="analysis-card">
          <div class="card-title">最新ST段状态</div>
          <div class="card-value" :class="latestStStatus.class">
            {{ latestStStatus.value }}
          </div>
          <div class="card-trend">{{ latestStStatus.trend }}</div>
        </el-card>
        <el-card shadow="hover" class="analysis-card">
          <div class="card-title">异常次数（近30天）</div>
          <div class="card-value">{{ abnormalCount }}</div>
          <div class="card-trend" :class="{ 'text-danger': abnormalCount > 0 }">
            {{ abnormalCount > 0 ? '需关注' : '正常范围' }}
          </div>
        </el-card>
        <el-card shadow="hover" class="analysis-card">
          <div class="card-title">平均心率</div>
          <div class="card-value">{{ averageHeartRate }} bpm</div>
          <div class="card-trend">{{ heartRateStatus }}</div>
        </el-card>
      </div>
    </div>

    <!-- 心电图趋势图表 -->
    <div class="chart-container">
      <h4>心电图趋势对比</h4>
      <div ref="ecgChartRef" class="echart-wrapper" style="height: 300px;"></div>
    </div>

    <!-- 动态心电图报告 -->
    <div class="holter-report" v-if="holterReport">
      <h4>动态心电图报告</h4>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="检查日期">{{ holterReport.date }}</el-descriptions-item>
        <el-descriptions-item label="监测时长">{{ holterReport.duration }}</el-descriptions-item>
        <el-descriptions-item label="最小心率">{{ holterReport.minHeartRate }} bpm</el-descriptions-item>
        <el-descriptions-item label="最大心率">{{ holterReport.maxHeartRate }} bpm</el-descriptions-item>
        <el-descriptions-item label="平均心率">{{ holterReport.avgHeartRate }} bpm</el-descriptions-item>
        <el-descriptions-item label="室性早搏">{{ holterReport.veCount }} 次</el-descriptions-item>
        <el-descriptions-item label="房性早搏">{{ holterReport.aeCount }} 次</el-descriptions-item>
        <el-descriptions-item label="ST段改变">{{ holterReport.stChanges }} 次</el-descriptions-item>
        <el-descriptions-item label="结论" :span="2">
          <span :class="holterReport.isNormal ? 'text-success' : 'text-warning'">
            {{ holterReport.conclusion }}
          </span>
        </el-descriptions-item>
      </el-descriptions>
    </div>

    <!-- 临床指南提醒 -->
    <el-card class="guideline-card">
      <template #header>
        <div class="card-header">
          <el-icon><InfoFilled /></el-icon>
          <span>临床指南提醒</span>
        </div>
      </template>
      <el-timeline>
        <el-timeline-item
          v-for="(guide, index) in guidelines"
          :key="index"
          :type="guide.type"
        >
          <strong>{{ guide.title }}</strong>
          <p>{{ guide.content }}</p>
        </el-timeline-item>
      </el-timeline>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted, onBeforeUnmount } from 'vue'
import { Plus, InfoFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import type { EChartsOption } from 'echarts'

// Props定义
interface Props {
  diseaseCode?: string
  diseaseInfo?: any
  patientData?: any
}

const props = withDefaults(defineProps<Props>(), {
  diseaseCode: '',
  diseaseInfo: null,
  patientData: null
})

// 组件状态
const title = ref('心电图监测')
const ecgChartRef = ref<HTMLElement>()
let ecgChart: echarts.ECharts | null = null

// 心电图记录数据类型
interface ECGRecord {
  date: string
  type: string
  heartRate: number
  rhythm: string
  abnormalities: string[]
  stSegment: string
}

// 动态心电图报告类型
interface HolterReport {
  date: string
  duration: string
  minHeartRate: number
  maxHeartRate: number
  avgHeartRate: number
  veCount: number
  aeCount: number
  stChanges: number
  conclusion: string
  isNormal: boolean
}

// 近期心电图记录
const recentRecords = ref<ECGRecord[]>([
  {
    date: '2024-03-19',
    type: '静息心电图',
    heartRate: 78,
    rhythm: '窦性心律',
    abnormalities: ['ST段轻度下移'],
    stSegment: '轻度下移'
  },
  {
    date: '2024-03-15',
    type: '静息心电图',
    heartRate: 75,
    rhythm: '窦性心律',
    abnormalities: [],
    stSegment: '正常'
  },
  {
    date: '2024-03-01',
    type: '静息心电图',
    heartRate: 82,
    rhythm: '窦性心律',
    abnormalities: ['T波低平'],
    stSegment: '正常'
  },
  {
    date: '2024-02-15',
    type: '动态心电图',
    heartRate: 76,
    rhythm: '窦性心律',
    abnormalities: ['偶发室性早搏'],
    stSegment: '正常'
  }
])

// 动态心电图报告
const holterReport = ref<HolterReport | null>({
  date: '2024-02-15',
  duration: '24小时',
  minHeartRate: 58,
  maxHeartRate: 145,
  avgHeartRate: 76,
  veCount: 128,
  aeCount: 45,
  stChanges: 0,
  conclusion: '窦性心律，偶发室性早搏，ST-T无动态改变',
  isNormal: true
})

// 临床指南
const guidelines = ref([
  {
    type: 'primary',
    title: '静息心电图复查频率',
    content: '根据病情稳定程度，建议每3-6个月复查一次静息心电图'
  },
  {
    type: 'warning',
    title: '动态心电图检查',
    content: '当出现心悸、胸闷、头晕等症状时，应进行动态心电图检查'
  },
  {
    type: 'info',
    title: 'ST段变化监测',
    content: '持续关注ST段变化，如出现持续性ST段抬高或压低，需及时就医'
  }
])

// 心电图状态
const ecgStatus = computed(() => {
  const hasAbnormalities = recentRecords.value.some(
    r => r.abnormalities.length > 0 || r.stSegment !== '正常'
  )
  if (!hasAbnormalities) {
    return { type: 'success', message: '心电图基本正常，继续保持' }
  } else if (recentRecords.value[0].abnormalities.includes('ST段明显下移') ||
             recentRecords.value[0].abnormalities.includes('ST段抬高')) {
    return { type: 'error', message: '发现ST段异常，请及时就医' }
  }
  return { type: 'warning', message: '心电图有轻微异常，请持续关注' }
})

// 最新ST段状态
const latestStStatus = computed(() => {
  const latest = recentRecords.value[0]
  if (latest.stSegment === '正常') {
    return { value: '正常', class: 'text-success', trend: '稳定' }
  } else if (latest.stSegment.includes('明显')) {
    return { value: latest.stSegment, class: 'text-danger', trend: '需紧急关注' }
  }
  return { value: latest.stSegment, class: 'text-warning', trend: '需关注' }
})

// 异常次数（近30天）
const abnormalCount = computed(() => {
  return recentRecords.value.filter(r =>
    r.abnormalities.length > 0 || r.stSegment !== '正常'
  ).length
})

// 平均心率
const averageHeartRate = computed(() => {
  if (recentRecords.value.length === 0) return 0
  const sum = recentRecords.value.reduce((acc, r) => acc + r.heartRate, 0)
  return Math.round(sum / recentRecords.value.length)
})

// 心率状态
const heartRateStatus = computed(() => {
  const avg = averageHeartRate.value
  if (avg >= 60 && avg <= 100) {
    return '正常范围'
  } else if (avg < 60) {
    return '心率偏慢'
  } else {
    return '心率偏快'
  }
})

// 判断心率是否异常
function isHeartRateAbnormal(rate: number): boolean {
  return rate < 60 || rate > 100
}

// 获取检查类型标签
function getExamTypeType(type: string): string {
  const map: Record<string, string> = {
    '静息心电图': 'primary',
    '动态心电图': 'success',
    '运动心电图': 'warning'
  }
  return map[type] || 'info'
}

// 查看详情
function handleViewDetail(record: ECGRecord) {
  console.log('[ECGMonitor] 查看心电图详情:', record)
  ElMessage.info('心电图详情页面（待实现）')
}

// 添加记录
function handleAddRecord() {
  console.log('[ECGMonitor] 添加心电图记录')
  ElMessage.info('打开心电图记录表单（待实现）')
  // TODO: 打开表单对话框
}

// 初始化图表
function initChart() {
  if (!ecgChartRef.value) return

  ecgChart = echarts.init(ecgChartRef.value)

  const option: EChartsOption = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['心率', 'ST段偏差']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: recentRecords.value.map(r => r.date)
    },
    yAxis: [
      {
        type: 'value',
        name: '心率',
        position: 'left',
        min: 40,
        max: 120
      },
      {
        type: 'value',
        name: 'ST段偏差',
        position: 'right',
        min: -3,
        max: 3
      }
    ],
    series: [
      {
        name: '心率',
        type: 'line',
        data: recentRecords.value.map(r => r.heartRate),
        smooth: true
      },
      {
        name: 'ST段偏差',
        type: 'line',
        yAxisIndex: 1,
        data: recentRecords.value.map(r => {
          if (r.stSegment === '正常') return 0
          if (r.stSegment.includes('下移')) return -1
          if (r.stSegment.includes('抬高')) return 1
          return 0
        }),
        smooth: true
      }
    ]
  }

  ecgChart.setOption(option)
}

// 窗口大小变化时调整图表
function handleResize() {
  ecgChart?.resize()
}

// 监听props变化
watch(() => props.diseaseCode, (newCode) => {
  if (newCode && newCode !== 'CHD') {
    console.warn('[ECGMonitor] 非冠心病疾病，组件可能不适用')
  }
}, { immediate: true })

onMounted(() => {
  // 初始化图表
  setTimeout(() => {
    initChart()
  }, 100)

  // 监听窗口大小变化
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  ecgChart?.dispose()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.ecg-monitor {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.monitor-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.monitor-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.status-alert {
  margin-bottom: 16px;
}

.recent-records,
.st-analysis,
.chart-container,
.holter-report {
  h4 {
    margin: 0 0 12px 0;
    font-size: 14px;
    font-weight: 500;
    color: #606266;
  }
}

.text-danger {
  color: #f56c6c;
  font-weight: 600;
}

.text-success {
  color: #67c23a;
  font-weight: 600;
}

.text-warning {
  color: #e6a23c;
  font-weight: 600;
}

.st-analysis {
  .analysis-cards {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 16px;
  }

  .analysis-card {
    text-align: center;

    .card-title {
      font-size: 13px;
      color: #909399;
      margin-bottom: 8px;
    }

    .card-value {
      font-size: 24px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 4px;
    }

    .card-trend {
      font-size: 12px;
      color: #909399;
    }
  }
}

.chart-container {
  .echart-wrapper {
    width: 100%;
  }
}

.holter-report {
  :deep(.el-descriptions__label) {
    font-weight: 500;
  }
}

.guideline-card {
  .card-header {
    display: flex;
    align-items: center;
    gap: 8px;
    font-weight: 500;
  }

  :deep(.el-timeline-item__timestamp) {
    font-size: 12px;
    color: #909399;
  }

  p {
    margin: 4px 0 0 0;
    font-size: 13px;
    color: #606266;
  }
}
</style>
