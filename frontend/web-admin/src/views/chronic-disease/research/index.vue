<template>
  <div class="research-page">
    <!-- 页面头部 -->
    <el-page-header title="返回" @back="goBack">
      <template #content>
        <div class="header-content">
          <h2>科研汇总</h2>
          <el-tag type="info">数据分析</el-tag>
        </div>
      </template>
      <template #extra>
        <el-button-group>
          <el-button :icon="Refresh" @click="handleRefresh">刷新数据</el-button>
          <el-button :icon="Download" @click="handleExport">导出报告</el-button>
        </el-button-group>
      </template>
    </el-page-header>

    <!-- 筛选条件 -->
    <el-card shadow="never" class="filter-card">
      <el-form :inline="true" :model="filterForm">
        <el-form-item label="选择专病">
          <el-select
            v-model="filterForm.diseaseCode"
            placeholder="选择专病"
            style="width: 200px"
            @change="loadData"
          >
            <el-option
              v-for="disease in diseaseList"
              :key="disease.code"
              :label="disease.name"
              :value="disease.code"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="统计周期">
          <el-date-picker
            v-model="filterForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            style="width: 260px"
            @change="loadData"
          />
        </el-form-item>
        <el-form-item label="快捷选择">
          <el-radio-group v-model="filterForm.period" @change="handlePeriodChange">
            <el-radio-button value="month">本月</el-radio-button>
            <el-radio-button value="quarter">本季度</el-radio-button>
            <el-radio-button value="year">本年</el-radio-button>
            <el-radio-button value="all">全部</el-radio-button>
          </el-radio-group>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 加载状态 -->
    <el-skeleton v-if="loading" :rows="20" animated />

    <template v-else>
      <!-- 概览卡片 -->
      <el-row :gutter="20" class="overview-row">
        <el-col :xs="12" :sm="6">
          <el-card shadow="hover" class="overview-card">
            <el-statistic title="总患者数" :value="statistics.totalPatients">
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-statistic>
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="6">
          <el-card shadow="hover" class="overview-card">
            <el-statistic title="新增患者" :value="statistics.newPatients">
              <template #prefix>
                <el-icon style="color: #67c23a"><Plus /></el-icon>
              </template>
            </el-statistic>
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="6">
          <el-card shadow="hover" class="overview-card">
            <el-statistic title="平均年龄" :value="statistics.avgAge" suffix="岁">
              <template #prefix>
                <el-icon style="color: #409eff"><Calendar /></el-icon>
              </template>
            </el-statistic>
          </el-card>
        </el-col>
        <el-col :xs="12" :sm="6">
          <el-card shadow="hover" class="overview-card">
            <el-statistic title="随访完成率" :value="statistics.followUpRate" suffix="%">
              <template #prefix>
                <el-icon style="color: #e6a23c"><Bell /></el-icon>
              </template>
            </el-statistic>
          </el-card>
        </el-col>
      </el-row>

      <!-- 图表区域 -->
      <el-row :gutter="20" class="charts-row">
        <!-- 风险分布 -->
        <el-col :xs="24" :sm="12" :lg="8">
          <el-card header="风险等级分布" class="chart-card">
            <div ref="riskChartRef" class="chart-container"></div>
          </el-card>
        </el-col>

        <!-- 性别分布 -->
        <el-col :xs="24" :sm="12" :lg="8">
          <el-card header="性别分布" class="chart-card">
            <div ref="genderChartRef" class="chart-container"></div>
          </el-card>
        </el-col>

        <!-- 年龄分布 -->
        <el-col :xs="24" :sm="12" :lg="8">
          <el-card header="年龄分布" class="chart-card">
            <div ref="ageChartRef" class="chart-container"></div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 指标分析 -->
      <el-card header="指标分析" class="indicator-card">
        <template #extra>
          <el-select v-model="selectedIndicator" placeholder="选择指标" style="width: 200px">
            <el-option
              v-for="indicator in availableIndicators"
              :key="indicator.code"
              :label="indicator.name"
              :value="indicator.code"
            />
          </el-select>
        </template>

        <el-row :gutter="20">
          <el-col :span="16">
            <div ref="indicatorTrendChartRef" class="trend-chart"></div>
          </el-col>
          <el-col :span="8">
            <div class="indicator-stats" v-if="currentIndicatorStats">
              <div class="stat-item">
                <span class="label">平均值</span>
                <span class="value">{{ currentIndicatorStats.mean?.toFixed(2) }}</span>
                <span class="unit">{{ currentIndicatorStats.unit }}</span>
              </div>
              <div class="stat-item">
                <span class="label">中位数</span>
                <span class="value">{{ currentIndicatorStats.median?.toFixed(2) }}</span>
                <span class="unit">{{ currentIndicatorStats.unit }}</span>
              </div>
              <div class="stat-item">
                <span class="label">标准差</span>
                <span class="value">{{ currentIndicatorStats.stdDev?.toFixed(2) }}</span>
                <span class="unit">{{ currentIndicatorStats.unit }}</span>
              </div>
              <div class="stat-item">
                <span class="label">最小值</span>
                <span class="value">{{ currentIndicatorStats.min?.toFixed(2) }}</span>
                <span class="unit">{{ currentIndicatorStats.unit }}</span>
              </div>
              <div class="stat-item">
                <span class="label">最大值</span>
                <span class="value">{{ currentIndicatorStats.max?.toFixed(2) }}</span>
                <span class="unit">{{ currentIndicatorStats.unit }}</span>
              </div>
              <div class="stat-item highlight">
                <span class="label">异常率</span>
                <span class="value">{{ (currentIndicatorStats.abnormalRate * 100)?.toFixed(1) }}%</span>
              </div>
            </div>
          </el-col>
        </el-row>
      </el-card>

      <!-- 患者趋势 -->
      <el-card header="患者数量趋势" class="trend-card">
        <div ref="patientTrendChartRef" class="patient-trend-chart"></div>
      </el-card>

      <!-- 数据表格 -->
      <el-card header="详细数据" class="table-card">
        <template #extra>
          <el-button type="primary" size="small" @click="exportTableData">
            <el-icon><Download /></el-icon>
            导出CSV
          </el-button>
        </template>

        <el-table :data="tableData" stripe border max-height="400">
          <el-table-column prop="category" label="分类" width="120" fixed />
          <el-table-column prop="item" label="项目" min-width="150" />
          <el-table-column prop="value" label="数值" width="120" align="right" />
          <el-table-column prop="percentage" label="占比" width="100" align="right">
            <template #default="{ row }">
              {{ row.percentage ? `${row.percentage.toFixed(1)}%` : '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="description" label="说明" min-width="200" />
        </el-table>
      </el-card>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  User, Plus, Calendar, Bell, Refresh, Download
} from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { chronicDiseaseConfigApi } from '@/api/chronic-disease/config'
import { chronicDiseasePatientApi } from '@/api/chronic-disease/patient'
import type { ChronicDiseaseConfigV2 } from '@/api/chronic-disease/types'

const router = useRouter()

// 状态
const loading = ref(false)
const diseaseList = ref<ChronicDiseaseConfigV2[]>([])
const selectedIndicator = ref('')
const availableIndicators = ref<Array<{ code: string; name: string; unit?: string }>>([])

// 筛选条件
const filterForm = reactive({
  diseaseCode: '',
  dateRange: [] as string[],
  period: 'year'
})

// 统计数据
const statistics = ref({
  totalPatients: 0,
  newPatients: 0,
  avgAge: 0,
  followUpRate: 0
})

// 风险分布
const riskDistribution = ref<Record<string, number>>({})

// 性别分布
const genderDistribution = ref<Record<string, number>>({})

// 年龄分布
const ageDistribution = ref<Record<string, number>>({})

// 指标统计
const indicatorStats = ref<Record<string, any>>({})

// 患者趋势
const patientTrend = ref<Array<{ date: string; count: number }>>([])

// 图表引用
const riskChartRef = ref<HTMLElement>()
const genderChartRef = ref<HTMLElement>()
const ageChartRef = ref<HTMLElement>()
const indicatorTrendChartRef = ref<HTMLElement>()
const patientTrendChartRef = ref<HTMLElement>()

let riskChart: echarts.ECharts | null = null
let genderChart: echarts.ECharts | null = null
let ageChart: echarts.ECharts | null = null
let indicatorTrendChart: echarts.ECharts | null = null
let patientTrendChart: echarts.ECharts | null = null

// 当前指标统计
const currentIndicatorStats = computed(() => {
  if (!selectedIndicator.value) return null
  return indicatorStats.value[selectedIndicator.value]
})

// 表格数据
const tableData = computed(() => {
  const data: any[] = []

  // 风险分布
  Object.entries(riskDistribution.value).forEach(([level, count]) => {
    data.push({
      category: '风险分布',
      item: getRiskText(level),
      value: count,
      percentage: statistics.value.totalPatients > 0
        ? (count / statistics.value.totalPatients) * 100
        : 0,
      description: `${getRiskText(level)}风险患者数量`
    })
  })

  // 性别分布
  Object.entries(genderDistribution.value).forEach(([gender, count]) => {
    data.push({
      category: '性别分布',
      item: gender === 'male' ? '男性' : gender === 'female' ? '女性' : '未知',
      value: count,
      percentage: statistics.value.totalPatients > 0
        ? (count / statistics.value.totalPatients) * 100
        : 0,
      description: `${gender === 'male' ? '男性' : '女性'}患者数量`
    })
  })

  // 年龄分布
  Object.entries(ageDistribution.value).forEach(([group, count]) => {
    data.push({
      category: '年龄分布',
      item: group,
      value: count,
      percentage: statistics.value.totalPatients > 0
        ? (count / statistics.value.totalPatients) * 100
        : 0,
      description: `${group}年龄段患者数量`
    })
  })

  // 指标统计
  Object.entries(indicatorStats.value).forEach(([code, stats]: [string, any]) => {
    const indicator = availableIndicators.value.find(i => i.code === code)
    data.push({
      category: '指标统计',
      item: indicator?.name || code,
      value: stats.mean?.toFixed(2),
      percentage: stats.abnormalRate * 100,
      description: `平均值: ${stats.mean?.toFixed(2)}, 异常率: ${(stats.abnormalRate * 100)?.toFixed(1)}%`
    })
  })

  return data
})

// 加载专病列表
async function loadDiseaseList() {
  try {
    const response = await chronicDiseaseConfigApi.list({ status: 'PUBLISHED' })
    diseaseList.value = response.data.data?.content || []

    if (diseaseList.value.length && !filterForm.diseaseCode) {
      filterForm.diseaseCode = diseaseList.value[0].code
      loadData()
    }
  } catch (error) {
    console.error('加载专病列表失败:', error)
  }
}

// 加载数据
async function loadData() {
  if (!filterForm.diseaseCode) return

  loading.value = true
  try {
    // 获取专病配置
    const configResponse = await chronicDiseaseConfigApi.getByCode(filterForm.diseaseCode)
    const config = configResponse.data.data

    if (config?.indicators) {
      availableIndicators.value = config.indicators.map(i => ({
        code: i.code,
        name: i.name,
        unit: i.unit
      }))
      if (availableIndicators.value.length && !selectedIndicator.value) {
        selectedIndicator.value = availableIndicators.value[0].code
      }
    }

    // 获取统计数据
    const statsResponse = await chronicDiseasePatientApi.getStatistics(filterForm.diseaseCode)
    const stats = statsResponse.data.data

    if (stats) {
      statistics.value = {
        totalPatients: stats.totalPatients || 0,
        newPatients: stats.newPatients || 0,
        avgAge: calculateAvgAge(stats.byAgeGroup),
        followUpRate: 85 // TODO: 从后端获取
      }

      riskDistribution.value = stats.byRiskLevel || {}
      genderDistribution.value = stats.byGender || {}
      ageDistribution.value = stats.byAgeGroup || {}
      indicatorStats.value = stats.indicatorStats || {}
    }

    // 更新图表
    await nextTick()
    updateCharts()
  } catch (error) {
    console.error('加载数据失败:', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

// 计算平均年龄
function calculateAvgAge(byAgeGroup: Record<string, number>): number {
  if (!byAgeGroup) return 0

  let totalAge = 0
  let totalCount = 0

  Object.entries(byAgeGroup).forEach(([group, count]) => {
    const midAge = getGroupMidAge(group)
    totalAge += midAge * count
    totalCount += count
  })

  return totalCount > 0 ? Math.round(totalAge / totalCount) : 0
}

// 获取年龄段中位数
function getGroupMidAge(group: string): number {
  if (group.includes('0-17')) return 10
  if (group.includes('18-29')) return 24
  if (group.includes('30-44')) return 37
  if (group.includes('45-59')) return 52
  if (group.includes('60-74')) return 67
  if (group.includes('75+')) return 80
  return 40
}

// 更新图表
function updateCharts() {
  updateRiskChart()
  updateGenderChart()
  updateAgeChart()
  updateIndicatorTrendChart()
  updatePatientTrendChart()
}

// 更新风险分布图
function updateRiskChart() {
  if (!riskChartRef.value) return

  if (!riskChart) {
    riskChart = echarts.init(riskChartRef.value)
  }

  const data = [
    { value: riskDistribution.value['HIGH'] || 0, name: '高风险', itemStyle: { color: '#f56c6c' } },
    { value: riskDistribution.value['MEDIUM'] || 0, name: '中风险', itemStyle: { color: '#e6a23c' } },
    { value: riskDistribution.value['LOW'] || 0, name: '低风险', itemStyle: { color: '#67c23a' } }
  ]

  riskChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 10 },
    series: [{
      type: 'pie',
      radius: ['40%', '65%'],
      center: ['50%', '45%'],
      avoidLabelOverlap: false,
      label: { show: true, formatter: '{b}: {c}' },
      data
    }]
  })
}

// 更新性别分布图
function updateGenderChart() {
  if (!genderChartRef.value) return

  if (!genderChart) {
    genderChart = echarts.init(genderChartRef.value)
  }

  const data = [
    { value: genderDistribution.value['male'] || 0, name: '男性', itemStyle: { color: '#409eff' } },
    { value: genderDistribution.value['female'] || 0, name: '女性', itemStyle: { color: '#f56c6c' } }
  ]

  genderChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 10 },
    series: [{
      type: 'pie',
      radius: '60%',
      center: ['50%', '45%'],
      label: { show: true, formatter: '{b}: {c}' },
      data
    }]
  })
}

// 更新年龄分布图
function updateAgeChart() {
  if (!ageChartRef.value) return

  if (!ageChart) {
    ageChart = echarts.init(ageChartRef.value)
  }

  const ageGroups = ['0-17', '18-29', '30-44', '45-59', '60-74', '75+']
  const data = ageGroups.map(g => ageDistribution.value[g] || 0)

  ageChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: ageGroups,
      axisLabel: { rotate: 30 }
    },
    yAxis: { type: 'value' },
    series: [{
      type: 'bar',
      data,
      itemStyle: { color: '#409eff' },
      label: { show: true, position: 'top' }
    }]
  })
}

// 更新指标趋势图
function updateIndicatorTrendChart() {
  if (!indicatorTrendChartRef.value || !selectedIndicator.value) return

  if (!indicatorTrendChart) {
    indicatorTrendChart = echarts.init(indicatorTrendChartRef.value)
  }

  const stats = indicatorStats.value[selectedIndicator.value]
  const indicator = availableIndicators.value.find(i => i.code === selectedIndicator.value)

  // 模拟趋势数据
  const trendData = generateTrendData(stats)

  indicatorTrendChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: trendData.map(d => d.date)
    },
    yAxis: {
      type: 'value',
      name: indicator?.unit || ''
    },
    series: [{
      type: 'line',
      data: trendData.map(d => d.value),
      smooth: true,
      itemStyle: { color: '#409eff' },
      areaStyle: { opacity: 0.1 }
    }]
  })
}

// 更新患者趋势图
function updatePatientTrendChart() {
  if (!patientTrendChartRef.value) return

  if (!patientTrendChart) {
    patientTrendChart = echarts.init(patientTrendChartRef.value)
  }

  // 生成12个月的模拟数据
  const months = []
  const counts = []
  const now = new Date()

  for (let i = 11; i >= 0; i--) {
    const date = new Date(now.getFullYear(), now.getMonth() - i, 1)
    months.push(`${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}`)
    counts.push(Math.floor(statistics.value.totalPatients * (0.7 + Math.random() * 0.3)))
  }

  patientTrendChart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: {
      type: 'category',
      data: months
    },
    yAxis: { type: 'value' },
    series: [{
      type: 'line',
      data: counts,
      smooth: true,
      itemStyle: { color: '#67c23a' },
      areaStyle: { opacity: 0.1 }
    }]
  })
}

// 生成趋势数据
function generateTrendData(stats: any) {
  const data = []
  const now = new Date()

  for (let i = 11; i >= 0; i--) {
    const date = new Date(now.getFullYear(), now.getMonth() - i, 1)
    data.push({
      date: `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}`,
      value: stats?.mean ? stats.mean * (0.9 + Math.random() * 0.2) : 0
    })
  }

  return data
}

// 获取风险文本
function getRiskText(level: string): string {
  const map: Record<string, string> = {
    HIGH: '高',
    MEDIUM: '中',
    LOW: '低'
  }
  return map[level] || level
}

// 处理周期变化
function handlePeriodChange() {
  const now = new Date()
  let start: Date

  switch (filterForm.period) {
    case 'month':
      start = new Date(now.getFullYear(), now.getMonth(), 1)
      break
    case 'quarter':
      start = new Date(now.getFullYear(), Math.floor(now.getMonth() / 3) * 3, 1)
      break
    case 'year':
      start = new Date(now.getFullYear(), 0, 1)
      break
    default:
      filterForm.dateRange = []
      loadData()
      return
  }

  filterForm.dateRange = [
    start.toISOString().split('T')[0],
    now.toISOString().split('T')[0]
  ]
  loadData()
}

// 刷新
function handleRefresh() {
  loadData()
  ElMessage.success('数据已刷新')
}

// 导出报告
function handleExport() {
  ElMessage.info('报告导出功能开发中')
}

// 导出表格数据
function exportTableData() {
  if (!tableData.value.length) {
    ElMessage.warning('没有数据可导出')
    return
  }

  const headers = ['分类', '项目', '数值', '占比', '说明']
  const rows = tableData.value.map(row => [
    row.category,
    row.item,
    row.value,
    row.percentage?.toFixed(1) + '%',
    row.description
  ])

  const csvContent = [
    headers.join(','),
    ...rows.map(row => row.map(cell => `"${cell}"`).join(','))
  ].join('\n')

  const blob = new Blob(['\ufeff' + csvContent], { type: 'text/csv;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `科研汇总_${filterForm.diseaseCode}_${new Date().toISOString().split('T')[0]}.csv`
  link.click()
  URL.revokeObjectURL(url)

  ElMessage.success('导出成功')
}

// 返回
function goBack() {
  router.push('/chronic-disease/list')
}

// 监听指标选择
watch(selectedIndicator, () => {
  updateIndicatorTrendChart()
})

// 窗口大小变化时重绘图表
function handleResize() {
  riskChart?.resize()
  genderChart?.resize()
  ageChart?.resize()
  indicatorTrendChart?.resize()
  patientTrendChart?.resize()
}

onMounted(() => {
  loadDiseaseList()
  window.addEventListener('resize', handleResize)
})
</script>

<style scoped lang="scss">
.research-page {
  padding: 20px;

  .header-content {
    display: flex;
    align-items: center;
    gap: 12px;

    h2 {
      margin: 0;
    }
  }
}

.filter-card {
  margin: 20px 0;
}

.overview-row {
  margin-bottom: 20px;

  .overview-card {
    text-align: center;

    :deep(.el-statistic__head) {
      font-size: 14px;
    }

    :deep(.el-statistic__number) {
      font-size: 28px;
    }
  }
}

.charts-row {
  margin-bottom: 20px;

  .chart-card {
    .chart-container {
      height: 280px;
    }
  }
}

.indicator-card {
  margin-bottom: 20px;

  .trend-chart {
    height: 300px;
  }

  .indicator-stats {
    padding: 20px;

    .stat-item {
      display: flex;
      align-items: center;
      padding: 12px 0;
      border-bottom: 1px solid var(--el-border-color-lighter);

      &:last-child {
        border-bottom: none;
      }

      &.highlight {
        background: var(--el-color-warning-light-9);
        margin: 0 -20px;
        padding: 12px 20px;
        border-radius: 4px;

        .value {
          color: var(--el-color-warning);
          font-size: 20px;
        }
      }

      .label {
        flex: 1;
        color: var(--el-text-color-secondary);
        font-size: 14px;
      }

      .value {
        font-size: 16px;
        font-weight: 600;
        margin-right: 8px;
      }

      .unit {
        color: var(--el-text-color-secondary);
        font-size: 12px;
      }
    }
  }
}

.trend-card {
  margin-bottom: 20px;

  .patient-trend-chart {
    height: 300px;
  }
}

.table-card {
  margin-bottom: 20px;
}
</style>
