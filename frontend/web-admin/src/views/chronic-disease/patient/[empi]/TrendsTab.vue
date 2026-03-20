<template>
  <div class="trends-tab">
    <!-- 指标选择 -->
    <el-card shadow="never" class="selector-card">
      <el-form :inline="true">
        <el-form-item label="选择指标">
          <el-select
            v-model="selectedIndicators"
            multiple
            collapse-tags
            collapse-tags-tooltip
            placeholder="请选择要查看的指标"
            style="width: 400px"
            @change="loadTrends"
          >
            <el-option
              v-for="indicator in availableIndicators"
              :key="indicator.code"
              :label="indicator.name"
              :value="indicator.code"
            >
              <div style="display: flex; justify-content: space-between;">
                <span>{{ indicator.name }}</span>
                <span style="color: var(--el-text-color-secondary); font-size: 12px;">
                  {{ indicator.unit }}
                </span>
              </div>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-radio-group v-model="period" @change="loadTrends">
            <el-radio-button value="1m">1个月</el-radio-button>
            <el-radio-button value="3m">3个月</el-radio-button>
            <el-radio-button value="6m">6个月</el-radio-button>
            <el-radio-button value="1y">1年</el-radio-button>
            <el-radio-button value="all">全部</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="exportTrends" :disabled="!selectedIndicators.length">
            <el-icon><Download /></el-icon>
            导出数据
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 趋势图表 -->
    <el-card shadow="never" class="chart-card" v-loading="loading">
      <template #header>
        <div class="card-header">
          <span>指标趋势图</span>
          <el-checkbox v-model="showReferenceLine">显示参考范围</el-checkbox>
        </div>
      </template>
      <div ref="mainChartRef" class="main-chart"></div>
    </el-card>

    <!-- 单指标详情 -->
    <el-row :gutter="20" v-if="selectedIndicators.length">
      <el-col
        :xs="24"
        :sm="12"
        v-for="code in selectedIndicators"
        :key="code"
      >
        <el-card shadow="hover" class="indicator-trend-card">
          <template #header>
            <div class="indicator-header">
              <span class="indicator-name">{{ getIndicatorName(code) }}</span>
              <el-tag :type="getTrendTagType(code)" size="small">
                {{ getTrendSummary(code) }}
              </el-tag>
            </div>
          </template>
          <div :ref="el => setMiniChartRef(code, el)" class="mini-chart"></div>
          <div class="trend-stats">
            <div class="stat-item">
              <span class="label">最新值</span>
              <span class="value">{{ getLatestValue(code) }}</span>
            </div>
            <div class="stat-item">
              <span class="label">最高值</span>
              <span class="value">{{ getMaxValue(code) }}</span>
            </div>
            <div class="stat-item">
              <span class="label">最低值</span>
              <span class="value">{{ getMinValue(code) }}</span>
            </div>
            <div class="stat-item">
              <span class="label">平均值</span>
              <span class="value">{{ getAvgValue(code) }}</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 数据表格 -->
    <el-card shadow="never" class="table-card" v-if="selectedIndicators.length">
      <template #header>
        <div class="card-header">
          <span>详细数据</span>
          <el-button text type="primary" @click="toggleTableView">
            {{ showTable ? '收起' : '展开' }}
          </el-button>
        </div>
      </template>

      <el-collapse-transition>
        <el-table
          v-show="showTable"
          :data="tableData"
          stripe
          border
          max-height="400"
        >
          <el-table-column prop="date" label="日期" width="120" fixed />
          <el-table-column
            v-for="code in selectedIndicators"
            :key="code"
            :label="getIndicatorName(code)"
            min-width="120"
          >
            <template #default="{ row }">
              <span :class="['value-cell', row[`${code}_status`]]">
                {{ row[code] }}
                <el-icon v-if="row[`${code}_trend`] === 'up'"><CaretTop /></el-icon>
                <el-icon v-else-if="row[`${code}_trend`] === 'down'"><CaretBottom /></el-icon>
              </span>
            </template>
          </el-table-column>
        </el-table>
      </el-collapse-transition>
    </el-card>

    <!-- 空状态 -->
    <el-empty
      v-if="!selectedIndicators.length && !loading"
      description="请选择要查看的指标"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Download, CaretTop, CaretBottom } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { chronicDiseasePatientApi } from '@/api/chronic-disease/patient'
import { chronicDiseaseConfigApi } from '@/api/chronic-disease/config'
import type { IndicatorDefinitionV2, IndicatorTrend } from '@/api/chronic-disease/types'

const props = defineProps<{
  empi: string
  diseaseCode: string
}>()

// 状态
const loading = ref(false)
const period = ref('6m')
const selectedIndicators = ref<string[]>([])
const availableIndicators = ref<IndicatorDefinitionV2[]>([])
const trendData = ref<Record<string, IndicatorTrend>>({})
const showReferenceLine = ref(true)
const showTable = ref(false)

// 图表引用
const mainChartRef = ref<HTMLElement>()
const miniChartRefs = reactive<Record<string, HTMLElement | null>>({})
let mainChart: echarts.ECharts | null = null
const miniCharts = reactive<Record<string, echarts.ECharts>>({})

// 设置小图表引用
function setMiniChartRef(code: string, el: any) {
  if (el) {
    miniChartRefs[code] = el
  }
}

// 表格数据
const tableData = computed(() => {
  if (!selectedIndicators.value.length || !Object.keys(trendData.value).length) {
    return []
  }

  // 获取所有日期
  const dateSet = new Set<string>()
  selectedIndicators.value.forEach(code => {
    trendData.value[code]?.data?.forEach(d => dateSet.add(d.date))
  })

  const dates = Array.from(dateSet).sort((a, b) =>
    new Date(b).getTime() - new Date(a).getTime()
  )

  return dates.map(date => {
    const row: Record<string, any> = { date }
    selectedIndicators.value.forEach(code => {
      const trend = trendData.value[code]
      const point = trend?.data?.find(d => d.date === date)
      if (point) {
        row[code] = point.value
        row[`${code}_status`] = point.status
        row[`${code}_trend`] = point.trend
      }
    })
    return row
  })
})

// 加载可用指标
async function loadAvailableIndicators() {
  try {
    const response = await chronicDiseaseConfigApi.getByCode(props.diseaseCode)
    availableIndicators.value = response.data.data?.indicators || []

    // 默认选择前3个指标
    if (availableIndicators.value.length && !selectedIndicators.value.length) {
      selectedIndicators.value = availableIndicators.value
        .slice(0, 3)
        .map(i => i.code)
      loadTrends()
    }
  } catch (error) {
    console.error('加载指标定义失败:', error)
  }
}

// 加载趋势数据
async function loadTrends() {
  if (!selectedIndicators.value.length) return

  loading.value = true
  try {
    const response = await chronicDiseasePatientApi.getIndicatorTrends(
      props.empi,
      props.diseaseCode,
      selectedIndicators.value,
      period.value
    )
    trendData.value = response.data.data || {}

    await nextTick()
    updateCharts()
  } catch (error) {
    console.error('加载趋势数据失败:', error)
    ElMessage.error('加载趋势数据失败')
  } finally {
    loading.value = false
  }
}

// 更新图表
function updateCharts() {
  updateMainChart()
  selectedIndicators.value.forEach(code => {
    updateMiniChart(code)
  })
}

// 更新主图表
function updateMainChart() {
  if (!mainChartRef.value || !selectedIndicators.value.length) return

  if (!mainChart) {
    mainChart = echarts.init(mainChartRef.value)
  }

  const colors = ['#409eff', '#67c23a', '#e6a23c', '#f56c6c', '#909399']
  const series: any[] = []
  const legendData: string[] = []

  selectedIndicators.value.forEach((code, index) => {
    const trend = trendData.value[code]
    if (!trend?.data?.length) return

    const def = availableIndicators.value.find(i => i.code === code)
    const name = def?.name || code
    legendData.push(name)

    // 主数据线
    series.push({
      name,
      type: 'line',
      data: trend.data.map(d => [d.date, d.value]),
      smooth: true,
      symbol: 'circle',
      symbolSize: 6,
      itemStyle: { color: colors[index % colors.length] },
      lineStyle: { width: 2 },
      emphasis: {
        focus: 'series'
      }
    })

    // 参考范围区域
    if (showReferenceLine.value && trend.referenceRange) {
      const { min, max } = trend.referenceRange
      if (min !== undefined || max !== undefined) {
        series.push({
          name: `${name}(参考范围)`,
          type: 'line',
          data: trend.data.map(d => [d.date, max]),
          lineStyle: { opacity: 0 },
          stack: `range-${code}`,
          symbol: 'none',
          areaStyle: { opacity: 0.1, color: colors[index % colors.length] }
        })
        series.push({
          name: `${name}(参考范围下)`,
          type: 'line',
          data: trend.data.map(d => [d.date, min]),
          lineStyle: { opacity: 0 },
          stack: `range-${code}`,
          symbol: 'none',
          areaStyle: { opacity: 0.1, color: colors[index % colors.length] }
        })
      }
    }
  })

  mainChart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'cross' }
    },
    legend: {
      data: legendData,
      top: 10
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: 60,
      containLabel: true
    },
    xAxis: {
      type: 'time',
      axisLabel: {
        formatter: '{MM}-{dd}'
      }
    },
    yAxis: {
      type: 'value'
    },
    dataZoom: selectedIndicators.value.length > 1 ? [
      {
        type: 'inside',
        start: 0,
        end: 100
      },
      {
        start: 0,
        end: 100
      }
    ] : undefined,
    series
  }, true)
}

// 更新小图表
function updateMiniChart(code: string) {
  const el = miniChartRefs[code]
  if (!el) return

  const trend = trendData.value[code]
  if (!trend?.data?.length) return

  if (!miniCharts[code]) {
    miniCharts[code] = echarts.init(el)
  }

  const def = availableIndicators.value.find(i => i.code === code)
  const color = getStatusColor(trend.trend)

  miniCharts[code].setOption({
    tooltip: { trigger: 'axis' },
    grid: {
      left: 0,
      right: 0,
      top: 5,
      bottom: 5
    },
    xAxis: {
      type: 'category',
      show: false,
      data: trend.data.map(d => d.date)
    },
    yAxis: {
      type: 'value',
      show: false
    },
    series: [{
      type: 'line',
      data: trend.data.map(d => ({
        value: d.value,
        itemStyle: { color: getStatusColor(d.status) }
      })),
      smooth: true,
      symbol: 'none',
      lineStyle: { color, width: 2 },
      areaStyle: { opacity: 0.1, color }
    }]
  })
}

// 获取指标名称
function getIndicatorName(code: string): string {
  const def = availableIndicators.value.find(i => i.code === code)
  return def?.name || code
}

// 获取趋势标签类型
function getTrendTagType(code: string): string {
  const trend = trendData.value[code]?.trend
  if (trend === 'up') return 'danger'
  if (trend === 'down') return 'success'
  return 'info'
}

// 获取趋势摘要
function getTrendSummary(code: string): string {
  const trend = trendData.value[code]
  if (!trend) return '-'

  const trendText = trend.trend === 'up' ? '上升' :
                    trend.trend === 'down' ? '下降' : '稳定'
  const rate = trend.changeRate ? `(${Math.abs(trend.changeRate).toFixed(1)}%)` : ''
  return `${trendText}${rate}`
}

// 获取状态颜色
function getStatusColor(status: string): string {
  const map: Record<string, string> = {
    normal: '#67c23a',
    warning: '#e6a23c',
    critical: '#f56c6c'
  }
  return map[status] || '#409eff'
}

// 获取最新值
function getLatestValue(code: string): string {
  const trend = trendData.value[code]
  if (!trend?.data?.length) return '-'
  const def = availableIndicators.value.find(i => i.code === code)
  const latest = trend.data[0]
  return `${latest.value} ${def?.unit || ''}`
}

// 获取最大值
function getMaxValue(code: string): string {
  const trend = trendData.value[code]
  if (!trend?.data?.length) return '-'
  const values = trend.data.map(d => Number(d.value)).filter(v => !isNaN(v))
  if (!values.length) return '-'
  const max = Math.max(...values)
  const def = availableIndicators.value.find(i => i.code === code)
  return `${max.toFixed(1)} ${def?.unit || ''}`
}

// 获取最小值
function getMinValue(code: string): string {
  const trend = trendData.value[code]
  if (!trend?.data?.length) return '-'
  const values = trend.data.map(d => Number(d.value)).filter(v => !isNaN(v))
  if (!values.length) return '-'
  const min = Math.min(...values)
  const def = availableIndicators.value.find(i => i.code === code)
  return `${min.toFixed(1)} ${def?.unit || ''}`
}

// 获取平均值
function getAvgValue(code: string): string {
  const trend = trendData.value[code]
  if (!trend?.data?.length) return '-'
  const values = trend.data.map(d => Number(d.value)).filter(v => !isNaN(v))
  if (!values.length) return '-'
  const avg = values.reduce((a, b) => a + b, 0) / values.length
  const def = availableIndicators.value.find(i => i.code === code)
  return `${avg.toFixed(1)} ${def?.unit || ''}`
}

// 切换表格显示
function toggleTableView() {
  showTable.value = !showTable.value
}

// 导出数据
function exportTrends() {
  ElMessage.info('导出功能开发中')
}

// 监听参考线显示
watch(showReferenceLine, () => {
  updateMainChart()
})

// 监听props变化
watch(() => [props.empi, props.diseaseCode], () => {
  loadAvailableIndicators()
})

// 初始化
onMounted(() => {
  loadAvailableIndicators()
})
</script>

<style scoped lang="scss">
.trends-tab {
  .selector-card {
    margin-bottom: 20px;
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }

  .chart-card {
    margin-bottom: 20px;

    .main-chart {
      height: 400px;
    }
  }

  .indicator-trend-card {
    margin-bottom: 20px;

    .indicator-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .indicator-name {
        font-weight: 600;
      }
    }

    .mini-chart {
      height: 80px;
      margin: 12px 0;
    }

    .trend-stats {
      display: flex;
      justify-content: space-between;
      padding-top: 12px;
      border-top: 1px solid var(--el-border-color-lighter);

      .stat-item {
        text-align: center;

        .label {
          display: block;
          font-size: 12px;
          color: var(--el-text-color-secondary);
          margin-bottom: 4px;
        }

        .value {
          font-size: 14px;
          font-weight: 500;
        }
      }
    }
  }

  .table-card {
    .value-cell {
      display: inline-flex;
      align-items: center;
      gap: 2px;

      &.warning { color: #e6a23c; }
      &.critical { color: #f56c6c; }
    }
  }
}
</style>
