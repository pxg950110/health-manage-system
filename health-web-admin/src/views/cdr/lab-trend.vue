<template>
  <div class="lab-trend">
    <PageHeader :title="$t('cdr.labTrend')" :subtitle="$t('cdr.labTrendDesc')" />

    <el-card class="filter-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item :label="$t('cdr.empi')">
          <el-input v-model="searchForm.empi" :placeholder="$t('common.pleaseInput')" clearable />
        </el-form-item>
        <el-form-item :label="$t('cdr.indicator')">
          <el-select v-model="searchForm.selectedItems" multiple :placeholder="$t('common.pleaseSelect')" collapse-tags>
            <el-option label="空腹血糖 (GLU)" value="GLU" />
            <el-option label="糖化血红蛋白 (HBA1C)" value="HBA1C" />
            <el-option label="总胆固醇 (TC)" value="TC" />
            <el-option label="甘油三酯 (TG)" value="TG" />
            <el-option label="低密度脂蛋白 (LDL-C)" value="LDL-C" />
            <el-option label="高密度脂蛋白 (HDL-C)" value="HDL-C" />
            <el-option label="血钾 (K)" value="K" />
            <el-option label="血钠 (Na)" value="Na" />
            <el-option label="血肌酐 (Cr)" value="Cr" />
            <el-option label="尿素氮 (BUN)" value="BUN" />
            <el-option label="尿酸 (UA)" value="UA" />
          </el-select>
        </el-form-item>
        <el-form-item :label="$t('cdr.timeRange')">
          <el-select v-model="searchForm.timeRange" :placeholder="$t('common.pleaseSelect')">
            <el-option :label="$t('cdr.last30Days')" value="30" />
            <el-option :label="$t('cdr.last90Days')" value="90" />
            <el-option :label="$t('cdr.last180Days')" value="180" />
            <el-option :label="$t('cdr.last365Days')" value="365" />
            <el-option :label="$t('cdr.allTime')" value="all" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadTrendData">{{ $t('common.search') }}</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 趋势图表 -->
    <el-row :gutter="20">
      <el-col :xs="24" :lg="12" v-for="trend in trendData" :key="trend.itemCode">
        <el-card class="chart-card">
          <template #header>
            <div class="chart-header">
              <span>{{ trend.itemName }} ({{ trend.unit }})</span>
              <el-tag v-if="getTrendStatus(trend)" :type="getTrendStatus(trend).type" size="small">
                {{ getTrendStatus(trend).text }}
              </el-tag>
            </div>
          </template>
          <v-chart :option="getChartOption(trend)" autoresize class="chart" />
          <div class="chart-summary">
            <div class="summary-item">
              <span class="label">{{ $t('cdr.latestValue') }}:</span>
              <span class="value" :class="{ abnormal: isAbnormal(trend) }">
                {{ getLatestValue(trend) }}
              </span>
            </div>
            <div class="summary-item">
              <span class="label">{{ $t('cdr.referenceRange') }}:</span>
              <span class="value">{{ trend.referenceMin }} - {{ trend.referenceMax }}</span>
            </div>
            <div class="summary-item">
              <span class="label">{{ $t('cdr.trendDirection') }}:</span>
              <span class="value" :class="getTrendDirection(trend).class">
                {{ getTrendDirection(trend).text }}
              </span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-empty v-if="trendData.length === 0 && !loading" :description="$t('cdr.selectIndicator')" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent, MarkLineComponent } from 'echarts/components'
import { cdrApi, type LabTrend } from '@/api/cdr'
import PageHeader from '@/components/common/PageHeader.vue'

use([CanvasRenderer, LineChart, GridComponent, TooltipComponent, LegendComponent, MarkLineComponent])

const route = useRoute()
const { t } = useI18n()

const loading = ref(false)
const trendData = ref<LabTrend[]>([])

const searchForm = reactive({
  empi: '',
  selectedItems: ['GLU', 'HBA1C'] as string[],
  timeRange: '90'
})

onMounted(async () => {
  // 从路由参数获取 empi
  if (route.query.empi) {
    searchForm.empi = route.query.empi as string
  }
  if (searchForm.empi && searchForm.selectedItems.length > 0) {
    await loadTrendData()
  }
})

async function loadTrendData() {
  if (!searchForm.empi) {
    ElMessage.warning(t('cdr.pleaseInputEmpi'))
    return
  }
  if (searchForm.selectedItems.length === 0) {
    ElMessage.warning(t('cdr.pleaseSelectIndicator'))
    return
  }

  loading.value = true
  try {
    const response = await cdrApi.getLabTrend({
      empi: searchForm.empi,
      itemCodes: searchForm.selectedItems
    })
    trendData.value = response.data
  } catch (error) {
    ElMessage.error(t('messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

function getChartOption(trend: LabTrend) {
  const dates = trend.data.map(d => d.date)
  const values = trend.data.map(d => d.value)
  const abnormalPoints = trend.data.map(d => d.abnormalFlag !== 'N')

  return {
    tooltip: {
      trigger: 'axis',
      formatter: (params: any) => {
        const point = params[0]
        const isAbnormal = abnormalPoints[point.dataIndex]
        return `${point.axisValue}<br/>
                ${trend.itemName}: ${point.value} ${trend.unit}
                ${isAbnormal ? '<span style="color:#E6A23C">(异常)</span>' : ''}`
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
      axisLabel: {
        rotate: 45
      }
    },
    yAxis: {
      type: 'value',
      name: trend.unit
    },
    series: [
      {
        name: trend.itemName,
        type: 'line',
        data: values,
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        itemStyle: {
          color: (params: any) => abnormalPoints[params.dataIndex] ? '#E6A23C' : '#409EFF'
        },
        lineStyle: {
          width: 2
        },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0, y: 0, x2: 0, y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
              { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
            ]
          }
        }
      }
    ],
    markLine: {
      silent: true,
      data: [
        {
          yAxis: trend.referenceMin,
          name: t('cdr.lowerLimit'),
          lineStyle: { color: '#67C23A', type: 'dashed' },
          label: { formatter: t('cdr.lowerLimit') }
        },
        {
          yAxis: trend.referenceMax,
          name: t('cdr.upperLimit'),
          lineStyle: { color: '#E6A23C', type: 'dashed' },
          label: { formatter: t('cdr.upperLimit') }
        }
      ]
    }
  }
}

function getLatestValue(trend: LabTrend): string {
  if (!trend.data || trend.data.length === 0) return '-'
  const latest = trend.data[trend.data.length - 1]
  return `${latest.value} ${trend.unit}`
}

function isAbnormal(trend: LabTrend): boolean {
  if (!trend.data || trend.data.length === 0) return false
  const latest = trend.data[trend.data.length - 1]
  return latest.value < trend.referenceMin || latest.value > trend.referenceMax
}

function getTrendStatus(trend: LabTrend): { type: string; text: string } | null {
  if (!trend.data || trend.data.length < 2) return null
  const latest = trend.data[trend.data.length - 1]
  if (latest.value < trend.referenceMin) {
    return { type: 'warning', text: t('cdr.belowNormal') }
  }
  if (latest.value > trend.referenceMax) {
    return { type: 'danger', text: t('cdr.aboveNormal') }
  }
  return { type: 'success', text: t('cdr.withinNormal') }
}

function getTrendDirection(trend: LabTrend): { text: string; class: string } {
  if (!trend.data || trend.data.length < 2) {
    return { text: '-', class: '' }
  }
  const first = trend.data[0].value
  const last = trend.data[trend.data.length - 1].value
  const diff = last - first
  const percent = Math.abs(diff / first * 100).toFixed(1)

  if (Math.abs(diff) < 0.01) {
    return { text: t('cdr.stable'), class: 'stable' }
  }
  if (diff > 0) {
    return { text: `↑ ${percent}%`, class: 'up' }
  }
  return { text: `↓ ${percent}%`, class: 'down' }
}
</script>

<style scoped>
.lab-trend {
  padding: 0;
}

.filter-card {
  margin-bottom: 20px;
}

.chart-card {
  margin-bottom: 20px;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart {
  height: 300px;
  width: 100%;
}

.chart-summary {
  display: flex;
  gap: 24px;
  padding-top: 12px;
  border-top: 1px solid #EBEEF5;
  margin-top: 12px;
}

.summary-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.summary-item .label {
  color: #909399;
  font-size: 13px;
}

.summary-item .value {
  font-weight: 500;
  color: #303133;
}

.summary-item .value.abnormal {
  color: #E6A23C;
}

.summary-item .value.up {
  color: #F56C6C;
}

.summary-item .value.down {
  color: #67C23A;
}

.summary-item .value.stable {
  color: #909399;
}
</style>
