<template>
  <div class="statistics-page">
    <div class="page-header">
      <h1>{{ t('statistics.title') }}</h1>
      <p class="subtitle">{{ t('statistics.subtitle') }}</p>
    </div>

    <div class="filter-card">
      <el-form :inline="true" :model="filterForm">
        <el-form-item :label="t('statistics.dateRange')">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            :range-separator="t('statistics.to')"
            :start-placeholder="t('statistics.startDate')"
            :end-placeholder="t('statistics.endDate')"
            value-format="YYYY-MM-DD"
            @change="handleDateChange"
          />
        </el-form-item>
        <el-form-item :label="t('statistics.granularity')">
          <el-select v-model="filterForm.granularity" style="width: 120px">
            <el-option :label="t('statistics.granDay')" value="DAY" />
            <el-option :label="t('statistics.granWeek')" value="WEEK" />
            <el-option :label="t('statistics.granMonth')" value="MONTH" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadStatistics">
            {{ t('statistics.generate') }}
          </el-button>
          <el-button @click="handleExport">
            <el-icon><Download /></el-icon>
            {{ t('common.export') }}
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="overview-cards">
      <div class="overview-card">
        <div class="overview-icon health-icon">
          <el-icon><TrendCharts /></el-icon>
        </div>
        <div class="overview-content">
          <div class="overview-value">{{ overview.healthScore || 0 }}</div>
          <div class="overview-label">{{ t('statistics.healthScore') }}</div>
        </div>
        <div class="overview-progress">
          <el-progress :percentage="overview.healthScore || 0" :stroke-width="8" :show-text="false" />
        </div>
      </div>
      <div class="overview-card">
        <div class="overview-icon records-icon">
          <el-icon><Document /></el-icon>
        </div>
        <div class="overview-content">
          <div class="overview-value">{{ overview.totalRecords || 0 }}</div>
          <div class="overview-label">{{ t('statistics.totalRecords') }}</div>
        </div>
      </div>
      <div class="overview-card">
        <div class="overview-icon normal-icon">
          <el-icon><CircleCheck /></el-icon>
        </div>
        <div class="overview-content">
          <div class="overview-value">{{ overview.normalMetricsCount || 0 }}</div>
          <div class="overview-label">{{ t('statistics.normalMetrics') }}</div>
        </div>
      </div>
      <div class="overview-card">
        <div class="overview-icon abnormal-icon">
          <el-icon><Warning /></el-icon>
        </div>
        <div class="overview-content">
          <div class="overview-value">{{ overview.abnormalMetricsCount || 0 }}</div>
          <div class="overview-label">{{ t('statistics.abnormalMetrics') }}</div>
        </div>
      </div>
    </div>

    <div class="charts-row">
      <div class="chart-card">
        <div class="chart-header">
          <h3>{{ t('statistics.trendChart') }}</h3>
        </div>
        <div class="chart-container">
          <Line :data="trendChartData" :options="trendChartOptions" />
        </div>
      </div>
      <div class="chart-card">
        <div class="chart-header">
          <h3>{{ t('statistics.distributionChart') }}</h3>
        </div>
        <div class="chart-container">
          <Doughnut :data="distributionChartData" :options="distributionChartOptions" />
        </div>
      </div>
    </div>

    <div class="metrics-card">
      <div class="card-header">
        <h3>{{ t('statistics.metricsDetail') }}</h3>
      </div>
      <el-table :data="metricsData" border v-loading="loading">
        <el-table-column prop="metricName" :label="t('statistics.metricName')" min-width="150" />
        <el-table-column prop="average" :label="t('statistics.average')" width="100" align="right">
          <template #default="{ row }">
            {{ formatNumber(row.average) }}
          </template>
        </el-table-column>
        <el-table-column prop="minimum" :label="t('statistics.minimum')" width="100" align="right">
          <template #default="{ row }">
            {{ formatNumber(row.minimum) }}
          </template>
        </el-table-column>
        <el-table-column prop="maximum" :label="t('statistics.maximum')" width="100" align="right">
          <template #default="{ row }">
            {{ formatNumber(row.maximum) }}
          </template>
        </el-table-column>
        <el-table-column prop="latest" :label="t('statistics.latest')" width="100" align="right">
          <template #default="{ row }">
            {{ formatNumber(row.latest) }}
          </template>
        </el-table-column>
        <el-table-column prop="count" :label="t('statistics.count')" width="80" align="center" />
        <el-table-column prop="changePercentage" :label="t('statistics.change')" width="120" align="center">
          <template #default="{ row }">
            <span :class="getChangeClass(row.changePercentage)">
              {{ formatChange(row.changePercentage) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="trend" :label="t('statistics.trend')" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getTrendType(row.trend)" size="small">
              {{ getTrendLabel(row.trend) }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="summary-card" v-if="overview.summary">
      <div class="card-header">
        <h3>{{ t('statistics.summary') }}</h3>
      </div>
      <div class="summary-content">
        <p>{{ overview.summary }}</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Download, TrendCharts, Document, CircleCheck, Warning } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import { statisticsApi, type HealthStatistics, type MetricStatistics } from '@/api/statistics'
import { Line, Doughnut } from 'vue-chartjs'
import { Chart as ChartJS, CategoryScale, LinearScale, PointElement, LineElement, Title, Tooltip, Legend, ArcElement, Filler } from 'chart.js'

ChartJS.register(CategoryScale, LinearScale, PointElement, LineElement, Title, Tooltip, Legend, ArcElement, Filler)

const { t } = useI18n()

const loading = ref(false)
const dateRange = ref<string[]>([])

const filterForm = reactive({
  granularity: 'DAY'
})

const overview = reactive<Partial<HealthStatistics>>({
  healthScore: 0,
  totalRecords: 0,
  normalMetricsCount: 0,
  abnormalMetricsCount: 0,
  summary: ''
})

const metricsData = ref<MetricStatistics[]>([])
const trendLabels = ref<string[]>([])
const trendDatasets = ref<{ label: string; data: number[]; borderColor: string; backgroundColor: string }[]>([])

function formatNumber(value?: number): string {
  if (value === undefined || value === null) return '-'
  return value.toFixed(2)
}

function formatChange(value?: number): string {
  if (value === undefined || value === null) return '-'
  const sign = value >= 0 ? '+' : ''
  return `${sign}${(value * 100).toFixed(1)}%`
}

function getChangeClass(value?: number): string {
  if (value === undefined || value === null) return ''
  if (value > 0) return 'change-up'
  if (value < 0) return 'change-down'
  return 'change-flat'
}

function getTrendType(trend?: string): string {
  const types: Record<string, string> = {
    'UP': 'danger',
    'DOWN': 'success',
    'STABLE': 'info'
  }
  return types[trend || ''] || 'info'
}

function getTrendLabel(trend?: string): string {
  const labels: Record<string, string> = {
    'UP': t('statistics.trendUp'),
    'DOWN': t('statistics.trendDown'),
    'STABLE': t('statistics.trendStable')
  }
  return labels[trend || ''] || trend || '-'
}

const trendChartData = computed(() => ({
  labels: trendLabels.value,
  datasets: trendDatasets.value
}))

const trendChartOptions = {
  responsive: true,
  maintainAspectRatio: false,
  plugins: {
    legend: { position: 'top' as const }
  },
  scales: {
    y: { beginAtZero: true }
  }
}

const distributionChartData = computed(() => ({
  labels: metricsData.value.map(m => m.metricName),
  datasets: [
    {
      data: metricsData.value.map(m => m.count),
      backgroundColor: [
        '#3b82f6', '#22c55e', '#f59e0b', '#ef4444', '#8b5cf6',
        '#ec4899', '#06b6d4', '#84cc16', '#f97316', '#6366f1'
      ]
    }
  ]
}))

const distributionChartOptions = {
  responsive: true,
  maintainAspectRatio: false,
  plugins: {
    legend: { position: 'left' as const }
  }
}

function handleDateChange() {
}

async function loadStatistics() {
  loading.value = true
  try {
    const endDate = new Date().toISOString().split('T')[0]
    const startDate = new Date(Date.now() - 30 * 24 * 60 * 60 * 1000).toISOString().split('T')[0]

    const data = await statisticsApi.getHealthStatistics({
      start_date: dateRange.value?.[0] || startDate,
      end_date: dateRange.value?.[1] || endDate,
      time_granularity: filterForm.granularity,
      include_trends: true,
      compare_with_previous: true
    })

    overview.healthScore = data.health_score
    overview.totalRecords = data.total_records
    overview.normalMetricsCount = data.normal_metrics_count
    overview.abnormalMetricsCount = data.abnormal_metrics_count
    overview.summary = data.summary

    if (data.statistics_by_type) {
      metricsData.value = Object.entries(data.statistics_by_type).map(([key, value]) => ({
        ...value,
        metricName: value.metric_name,
        changePercentage: value.change_percentage,
        standardDeviation: value.standard_deviation
      }))
    }

    if (data.trend_data && data.trend_data.length > 0) {
      trendLabels.value = data.trend_data.map(d => d.date)
      const colors = ['#3b82f6', '#22c55e', '#f59e0b', '#ef4444', '#8b5cf6']
      const metricNames = [...new Set(data.trend_data.map(d => d.metric_name).filter(Boolean))] as string[]
      trendDatasets.value = metricNames.slice(0, 5).map((name, index) => ({
        label: name,
        data: data.trend_data!.filter(d => d.metric_name === name).map(d => d.value),
        borderColor: colors[index % colors.length],
        backgroundColor: colors[index % colors.length] + '20',
        tension: 0.4,
        fill: false
      }))
    }
  } catch (error) {
    ElMessage.error(t('common.loadFailed'))
  } finally {
    loading.value = false
  }
}

function handleExport() {
  ElMessage.info(t('statistics.exporting'))
}

onMounted(() => {
  loadStatistics()
})
</script>

<style scoped lang="scss">
.statistics-page {
  padding: 24px;
  background: var(--color-bg-page);
}

.page-header {
  margin-bottom: 24px;
}

.page-header h1 {
  font-size: 24px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 8px 0;
}

.subtitle {
  color: var(--color-text-secondary);
  font-size: 14px;
  margin: 0;
}

.filter-card {
  background: var(--color-bg-elevated);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 24px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.overview-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.overview-card {
  background: var(--color-bg-elevated);
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.overview-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.health-icon {
  background: linear-gradient(135deg, #00d4aa 0%, #00b894 100%);
  color: white;
}

.records-icon {
  background: #eff6ff;
  color: #3b82f6;
}

.normal-icon {
  background: #f0fdf4;
  color: #22c55e;
}

.abnormal-icon {
  background: #fee2e2;
  color: #ef4444;
}

.overview-content {
  flex: 1;
}

.overview-value {
  font-size: 32px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.overview-label {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin-top: 4px;
}

.charts-row {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 24px;
  margin-bottom: 24px;
}

.chart-card {
  background: var(--color-bg-elevated);
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.chart-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 16px 0;
}

.chart-container {
  height: 300px;
}

.metrics-card,
.summary-card {
  background: var(--color-bg-elevated);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 24px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.card-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 16px 0;
}

.summary-content {
  padding: 16px;
  background: var(--color-bg-tertiary);
  border-radius: 8px;
  line-height: 1.6;
  color: var(--color-text-secondary);
}

.change-up {
  color: #ef4444;
}

.change-down {
  color: #22c55e;
}

.change-flat {
  color: #6b7280;
}

@media (max-width: 1200px) {
  .overview-cards {
    grid-template-columns: repeat(2, 1fr);
  }

  .charts-row {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .overview-cards {
    grid-template-columns: 1fr;
  }
}
</style>
