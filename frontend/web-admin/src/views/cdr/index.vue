<template>
  <div class="cdr-dashboard">
    <PageBar title="临床数据中心" icon="DataAnalysis">
      <template #actions>
        <span class="sync-time">数据同步: {{ lastSyncTime }}</span>
      </template>
    </PageBar>

    <div class="cdr-content" v-loading="loading">
      <!-- 统计卡片 -->
      <div class="stats-row">
        <div class="stat-card">
          <div class="stat-icon-box" style="background: #EFF6FF">
            <el-icon :size="22" color="#3B82F6"><Document /></el-icon>
          </div>
          <div class="stat-body">
            <div class="stat-label">检验报告数</div>
            <div class="stat-number">{{ dashboard.totalLabReports || 0 }}</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon-box" style="background: #F0FDF4">
            <el-icon :size="22" color="#22C55E"><FirstAidKit /></el-icon>
          </div>
          <div class="stat-body">
            <div class="stat-label">诊断记录数</div>
            <div class="stat-number">{{ dashboard.totalDiagnoses || 0 }}</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon-box" style="background: #FFFBEB">
            <el-icon :size="22" color="#F59E0B"><Memo /></el-icon>
          </div>
          <div class="stat-body">
            <div class="stat-label">处方记录数</div>
            <div class="stat-number">{{ dashboard.totalPrescriptions || 0 }}</div>
          </div>
        </div>
        <div class="stat-card">
          <div class="stat-icon-box" style="background: #F5F3FF">
            <el-icon :size="22" color="#8B5CF6"><Picture /></el-icon>
          </div>
          <div class="stat-body">
            <div class="stat-label">检查报告数</div>
            <div class="stat-number">{{ dashboard.totalExamReports || 0 }}</div>
          </div>
        </div>
      </div>

      <!-- 图表行 -->
      <div class="charts-row">
        <div class="chart-card">
          <div class="card-header">
            <h3 class="card-title">数据录入趋势</h3>
          </div>
          <div class="chart-container" ref="trendChartRef"></div>
        </div>
        <div class="chart-card">
          <div class="card-header">
            <h3 class="card-title">数据类型分布</h3>
          </div>
          <div class="chart-container" ref="distChartRef"></div>
        </div>
      </div>

      <!-- 快捷入口 -->
      <div class="quick-actions-card">
        <div class="card-header">
          <h3 class="card-title">快捷入口</h3>
        </div>
        <div class="action-grid">
          <div class="action-item" @click="$router.push('/cdr/lab-report')">
            <div class="action-icon" style="background: #EFF6FF"><el-icon :size="24" color="#3B82F6"><Document /></el-icon></div>
            <span>{{ $t('cdr.labReports') }}</span>
          </div>
          <div class="action-item" @click="$router.push('/cdr/lab-trend')">
            <div class="action-icon" style="background: #EFF6FF"><el-icon :size="24" color="#3B82F6"><TrendCharts /></el-icon></div>
            <span>{{ $t('cdr.labTrend') }}</span>
          </div>
          <div class="action-item" @click="$router.push('/cdr/diagnosis')">
            <div class="action-icon" style="background: #FFFBEB"><el-icon :size="24" color="#F59E0B"><FirstAidKit /></el-icon></div>
            <span>{{ $t('cdr.diagnosisHistory') }}</span>
          </div>
          <div class="action-item" @click="$router.push('/cdr/prescription')">
            <div class="action-icon" style="background: #F3F4F6"><el-icon :size="24" color="#6B7280"><Memo /></el-icon></div>
            <span>{{ $t('cdr.prescriptions') }}</span>
          </div>
          <div class="action-item" @click="$router.push('/cdr/exam-report')">
            <div class="action-icon" style="background: #F5F3FF"><el-icon :size="24" color="#8B5CF6"><Picture /></el-icon></div>
            <span>{{ $t('cdr.examReports') }}</span>
          </div>
          <div class="action-item" @click="$router.push('/cdr/inpatient')">
            <div class="action-icon" style="background: #EFF6FF"><el-icon :size="24" color="#3498DB"><House /></el-icon></div>
            <span>{{ $t('cdr.inpatientRecords') }}</span>
          </div>
          <div class="action-item" @click="$router.push('/cdr/alerts')">
            <div class="action-icon" style="background: #FEF2F2"><el-icon :size="24" color="#EF4444"><Bell /></el-icon></div>
            <span>{{ $t('cdr.alerts') }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { Document, TrendCharts, FirstAidKit, Memo, Picture, Bell, House, Refresh } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import type { ECharts } from 'echarts'
import PageBar from '@/components/common/PageBar.vue'
import { cdrApi, type CdrDashboard } from '@/api/cdr'

const { t } = useI18n()

const lastSyncTime = ref(new Date().toLocaleString('zh-CN'))

const dashboard = ref<CdrDashboard>({
  syncStatus: [],
  todaySyncCount: 0,
  totalPatients: 0,
  totalLabReports: 0,
  totalDiagnoses: 0,
  totalPrescriptions: 0,
  totalExamReports: 0,
  pendingAlerts: 0,
  recentSyncs: []
})

const loading = ref(false)

// Chart refs
const trendChartRef = ref<HTMLElement>()
const distChartRef = ref<HTMLElement>()
let trendChart: ECharts | null = null
let distChart: ECharts | null = null

function initTrendChart() {
  if (!trendChartRef.value) return
  if (trendChart) trendChart.dispose()
  trendChart = echarts.init(trendChartRef.value)

  const months = ['1月', '2月', '3月', '4月', '5月', '6月', '7月', '8月', '9月', '10月', '11月', '12月']

  trendChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    legend: {
      top: 0,
      textStyle: { fontSize: 12, color: '#6B7280' }
    },
    grid: { left: '3%', right: '4%', bottom: '3%', top: '15%', containLabel: true },
    xAxis: {
      type: 'category',
      data: months,
      axisLine: { lineStyle: { color: '#E5E7EB' } },
      axisTick: { show: false },
      axisLabel: { color: '#6B7280', fontSize: 12 }
    },
    yAxis: {
      type: 'value',
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#6B7280', fontSize: 12 },
      splitLine: { lineStyle: { color: '#F3F4F6', type: 'dashed' } }
    },
    series: [
      {
        name: '检验报告',
        type: 'bar',
        stack: 'total',
        barWidth: '40%',
        data: [32, 28, 45, 38, 52, 41, 35, 48, 56, 42, 39, 50],
        itemStyle: { color: '#3B82F6', borderRadius: [0, 0, 0, 0] }
      },
      {
        name: '诊断记录',
        type: 'bar',
        stack: 'total',
        data: [18, 22, 15, 24, 20, 26, 19, 23, 28, 21, 25, 30],
        itemStyle: { color: '#22C55E' }
      },
      {
        name: '处方记录',
        type: 'bar',
        stack: 'total',
        data: [25, 20, 30, 22, 35, 28, 24, 32, 38, 26, 29, 34],
        itemStyle: { color: '#F59E0B' }
      },
      {
        name: '检查报告',
        type: 'bar',
        stack: 'total',
        data: [12, 15, 10, 18, 14, 16, 11, 17, 20, 15, 13, 19],
        itemStyle: { color: '#8B5CF6', borderRadius: [4, 4, 0, 0] }
      }
    ]
  })
}

function initDistChart() {
  if (!distChartRef.value) return
  if (distChart) distChart.dispose()
  distChart = echarts.init(distChartRef.value)

  distChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '10%', bottom: '3%', top: '5%', containLabel: true },
    xAxis: {
      type: 'value',
      axisLine: { show: false },
      axisLabel: { show: false },
      splitLine: { show: false }
    },
    yAxis: {
      type: 'category',
      data: ['检查报告', '处方记录', '诊断记录', '检验报告'],
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#6B7280', fontSize: 13 }
    },
    series: [{
      type: 'bar',
      barWidth: '55%',
      data: [
        { value: dashboard.value.totalExamReports || 186, itemStyle: { color: '#8B5CF6' } },
        { value: dashboard.value.totalPrescriptions || 324, itemStyle: { color: '#F59E0B' } },
        { value: dashboard.value.totalDiagnoses || 258, itemStyle: { color: '#22C55E' } },
        { value: dashboard.value.totalLabReports || 456, itemStyle: { color: '#3B82F6' } }
      ],
      itemStyle: { borderRadius: [0, 8, 8, 0] },
      label: {
        show: true,
        position: 'right',
        color: '#1F2937',
        fontSize: 13,
        fontWeight: 600
      }
    }]
  })
}

function handleResize() {
  trendChart?.resize()
  distChart?.resize()
}

onMounted(async () => {
  await loadDashboard()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  trendChart?.dispose()
  distChart?.dispose()
  window.removeEventListener('resize', handleResize)
})

async function loadDashboard() {
  loading.value = true
  try {
    const response = await cdrApi.getDashboard()
    dashboard.value = response.data
    lastSyncTime.value = new Date().toLocaleString('zh-CN')
  } catch (error) {
    ElMessage.error(t('messages.loadFailed'))
  } finally {
    loading.value = false
    await nextTick()
    initTrendChart()
    initDistChart()
  }
}

function getDataTypeName(type: string): string {
  const typeMap: Record<string, string> = {
    diagnosis: t('cdr.dataTypeDiagnosis'),
    lab_report: t('cdr.dataTypeLabReport'),
    prescription: t('cdr.dataTypePrescription'),
    exam_report: t('cdr.dataTypeExamReport'),
    inpatient: t('cdr.dataTypeInpatient'),
    patient: t('cdr.dataTypePatient')
  }
  return typeMap[type] || type
}

function formatTime(time: string): string {
  if (!time) return '-'
  return new Date(time).toLocaleString()
}
</script>

<style scoped>
.cdr-dashboard {
  min-height: 100%;
  display: flex;
  flex-direction: column;
}

.cdr-content {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
}

/* 统计卡片 */
.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card {
  background: #FFFFFF;
  border-radius: 12px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  transition: all 0.3s ease;
}

.stat-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transform: translateY(-2px);
}

.stat-icon-box {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-body {
  flex: 1;
  min-width: 0;
}

.stat-label {
  font-size: 14px;
  color: #6B7280;
  margin-bottom: 8px;
  line-height: 1;
}

.stat-number {
  font-family: 'Space Grotesk', 'Inter', sans-serif;
  font-size: 28px;
  font-weight: 700;
  color: #1F2937;
  line-height: 1;
}

/* 图表行 */
.charts-row {
  display: grid;
  grid-template-columns: 3fr 2fr;
  gap: 20px;
  margin-bottom: 20px;
}

.chart-card {
  background: #FFFFFF;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.card-title {
  font-family: 'Space Grotesk', 'Inter', sans-serif;
  font-size: 16px;
  font-weight: 600;
  color: #1F2937;
  margin: 0;
}

.chart-container {
  height: 320px;
}

/* 快捷入口 */
.quick-actions-card {
  background: #FFFFFF;
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.action-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 16px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 16px 12px;
  cursor: pointer;
  border-radius: 10px;
  transition: all 0.3s ease;
}

.action-item:hover {
  background: #F9FAFB;
  transform: translateY(-2px);
}

.action-item span {
  font-size: 13px;
  color: #6B7280;
}

.action-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 同步时间 */
.sync-time {
  font-size: 13px;
  color: #6B7280;
}

@media (max-width: 1200px) {
  .stats-row {
    grid-template-columns: repeat(2, 1fr);
  }
  .charts-row {
    grid-template-columns: 1fr;
  }
  .action-grid {
    grid-template-columns: repeat(4, 1fr);
  }
}

@media (max-width: 768px) {
  .stats-row {
    grid-template-columns: 1fr;
  }
  .action-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
