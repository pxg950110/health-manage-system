<template>
  <div class="indicators-tab">
    <!-- 指标概览 -->
    <el-row :gutter="20" class="indicator-overview">
      <el-col
        :xs="24"
        :sm="12"
        :md="8"
        :lg="6"
        v-for="indicator in indicators"
        :key="indicator.code"
      >
        <el-card
          shadow="hover"
          class="indicator-card"
          :class="indicator.status"
          @click="handleIndicatorClick(indicator)"
        >
          <div class="indicator-header">
            <div class="indicator-title">
              <span class="indicator-name">{{ indicator.name }}</span>
              <el-tag
                :type="getStatusTagType(indicator.status)"
                size="small"
              >
                {{ getStatusText(indicator.status) }}
              </el-tag>
            </div>
            <el-tooltip :content="indicator.description || ''" placement="top">
              <el-icon class="info-icon"><InfoFilled /></el-icon>
            </el-tooltip>
          </div>

          <div class="indicator-body">
            <div class="indicator-value">
              <span class="value">{{ formatValue(indicator.value, indicator) }}</span>
              <span class="unit">{{ indicator.unit }}</span>
            </div>

            <div class="indicator-trend" v-if="indicator.trend">
              <el-icon
                :class="['trend-icon', indicator.trend]"
              >
                <component :is="getTrendIcon(indicator.trend)" />
              </el-icon>
              <span :class="['trend-text', indicator.trend]">
                {{ getTrendText(indicator.trend) }}
                <template v-if="indicator.changeRate">
                  ({{ Math.abs(indicator.changeRate).toFixed(1) }}%)
                </template>
              </span>
            </div>
          </div>

          <div class="indicator-footer">
            <div class="reference-range">
              <span class="label">参考范围:</span>
              <span class="range">
                {{ formatRange(indicator.referenceRange) }}
              </span>
            </div>
            <div class="measure-date">
              {{ indicator.date ? formatDate(indicator.date) : '-' }}
            </div>
          </div>

          <!-- 告警信息 -->
          <el-alert
            v-if="indicator.alertMessage"
            :title="indicator.alertMessage"
            :type="indicator.status === 'critical' ? 'error' : 'warning'"
            :closable="false"
            show-icon
            class="indicator-alert"
          />
        </el-card>
      </el-col>
    </el-row>

    <!-- 指标详情抽屉 -->
    <el-drawer
      v-model="detailDrawerVisible"
      :title="selectedIndicator?.name"
      size="600px"
      direction="rtl"
    >
      <template v-if="selectedIndicator">
        <div class="indicator-detail">
          <!-- 基本信息 -->
          <el-descriptions :column="2" border>
            <el-descriptions-item label="指标代码">
              {{ selectedIndicator.code }}
            </el-descriptions-item>
            <el-descriptions-item label="数据来源">
              {{ getDataSourceText(selectedIndicator.dataSource) }}
            </el-descriptions-item>
            <el-descriptions-item label="当前值">
              <span :class="['value-text', selectedIndicator.status]">
                {{ formatValue(selectedIndicator.value, selectedIndicator) }}
                {{ selectedIndicator.unit }}
              </span>
            </el-descriptions-item>
            <el-descriptions-item label="测量时间">
              {{ formatDate(selectedIndicator.date) }}
            </el-descriptions-item>
            <el-descriptions-item label="参考范围" :span="2">
              {{ formatRange(selectedIndicator.referenceRange) }}
            </el-descriptions-item>
          </el-descriptions>

          <!-- 历史趋势图 -->
          <div class="trend-section">
            <h4>历史趋势</h4>
            <div ref="miniChartRef" class="mini-chart"></div>
          </div>

          <!-- 阈值设置 -->
          <div class="threshold-section" v-if="selectedIndicator.thresholds?.length">
            <h4>告警阈值</h4>
            <el-table :data="selectedIndicator.thresholds" size="small">
              <el-table-column label="级别" width="80">
                <template #default="{ row }">
                  <el-tag :type="row.level === 'critical' ? 'danger' : 'warning'" size="small">
                    {{ row.level === 'critical' ? '危急' : '警告' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="条件">
                <template #default="{ row }">
                  {{ row.operator }} {{ row.value }}
                </template>
              </el-table-column>
              <el-table-column label="提示信息" prop="message" />
            </el-table>
          </div>

          <!-- 相关建议 -->
          <div class="suggestions-section" v-if="suggestions.length">
            <h4>相关建议</h4>
            <el-timeline>
              <el-timeline-item
                v-for="(suggestion, index) in suggestions"
                :key="index"
                :type="suggestion.type"
              >
                {{ suggestion.content }}
              </el-timeline-item>
            </el-timeline>
          </div>
        </div>
      </template>
    </el-drawer>

    <!-- 指标对比 -->
    <el-card header="指标对比" class="comparison-card" v-if="comparisonData.length">
      <div ref="comparisonChartRef" class="comparison-chart"></div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { InfoFilled, CaretTop, CaretBottom, Minus } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { chronicDiseasePatientApi } from '@/api/chronic-disease/patient'
import { chronicDiseaseConfigApi } from '@/api/chronic-disease/config'
import type { IndicatorValue, IndicatorDefinitionV2 } from '@/api/chronic-disease/types'

const props = defineProps<{
  empi: string
  diseaseCode: string
}>()

// 状态
const loading = ref(false)
const indicators = ref<IndicatorValue[]>([])
const indicatorDefinitions = ref<IndicatorDefinitionV2[]>([])

// 详情抽屉
const detailDrawerVisible = ref(false)
const selectedIndicator = ref<IndicatorValue | null>(null)
const suggestions = ref<Array<{ type: string; content: string }>>([])

// 图表引用
const miniChartRef = ref<HTMLElement>()
const comparisonChartRef = ref<HTMLElement>()
let miniChart: echarts.ECharts | null = null
let comparisonChart: echarts.ECharts | null = null

// 对比数据
const comparisonData = computed(() => {
  return indicators.value
    .filter(i => typeof i.value === 'number')
    .map(i => ({
      code: i.code,
      name: i.name,
      value: Number(i.value),
      min: i.referenceRange?.min,
      max: i.referenceRange?.max,
      status: i.status
    }))
})

// 加载指标数据
async function loadIndicators() {
  loading.value = true
  try {
    // 获取指标定义
    const configResponse = await chronicDiseaseConfigApi.getByCode(props.diseaseCode)
    indicatorDefinitions.value = configResponse.data.data?.indicators || []

    // 获取当前指标值
    const response = await chronicDiseasePatientApi.getCurrentIndicators(props.empi, props.diseaseCode)
    const indicatorMap = response.data.data || {}

    // 合并定义和值
    indicators.value = indicatorDefinitions.value.map(def => {
      const value = indicatorMap[def.code] || {}
      return {
        code: def.code,
        name: def.name,
        value: value.value,
        unit: def.unit || value.unit,
        date: value.date,
        status: value.status || 'unknown',
        trend: value.trend || 'stable',
        changeRate: value.changeRate,
        referenceRange: def.referenceRange,
        thresholds: def.thresholds,
        dataSource: def.dataSource,
        description: def.description,
        display: def.display,
        alertMessage: getAlertMessage(value, def)
      }
    })
  } catch (error) {
    console.error('加载指标失败:', error)
    ElMessage.error('加载指标失败')
  } finally {
    loading.value = false
  }
}

// 获取告警消息
function getAlertMessage(value: any, def: IndicatorDefinitionV2): string | null {
  if (!value.value || !def.thresholds?.length) return null

  const numValue = parseFloat(value.value)
  if (isNaN(numValue)) return null

  for (const threshold of def.thresholds) {
    let triggered = false
    switch (threshold.operator) {
      case '>': triggered = numValue > threshold.value; break
      case '<': triggered = numValue < threshold.value; break
      case '>=': triggered = numValue >= threshold.value; break
      case '<=': triggered = numValue <= threshold.value; break
    }
    if (triggered) return threshold.message
  }
  return null
}

// 点击指标卡片
async function handleIndicatorClick(indicator: IndicatorValue) {
  selectedIndicator.value = indicator
  detailDrawerVisible.value = true

  // 生成建议
  generateSuggestions(indicator)

  // 加载历史趋势
  await nextTick()
  await loadIndicatorHistory()
}

// 生成建议
function generateSuggestions(indicator: IndicatorValue) {
  suggestions.value = []

  if (indicator.status === 'critical') {
    suggestions.value.push({
      type: 'danger',
      content: `${indicator.name}达到危急值，建议立即就医检查`
    })
  } else if (indicator.status === 'warning') {
    suggestions.value.push({
      type: 'warning',
      content: `${indicator.name}超出正常范围，建议关注并定期复查`
    })
  }

  if (indicator.trend === 'up') {
    suggestions.value.push({
      type: 'primary',
      content: `${indicator.name}呈上升趋势，请注意监测`
    })
  } else if (indicator.trend === 'down') {
    suggestions.value.push({
      type: 'success',
      content: `${indicator.name}呈下降趋势，继续保持`
    })
  }

  // 通用建议
  suggestions.value.push({
    type: 'info',
    content: '建议定期监测相关指标，保持健康生活方式'
  })
}

// 加载指标历史
async function loadIndicatorHistory() {
  if (!selectedIndicator.value || !miniChartRef.value) return

  try {
    const response = await chronicDiseasePatientApi.getIndicatorHistory(
      props.empi,
      props.diseaseCode,
      selectedIndicator.value.code,
      20
    )
    const history = response.data.data || []

    if (!miniChart) {
      miniChart = echarts.init(miniChartRef.value)
    }

    miniChart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: {
        type: 'category',
        data: history.map((h: any) => h.date?.substring(0, 10))
      },
      yAxis: {
        type: 'value',
        name: selectedIndicator.value.unit
      },
      series: [{
        type: 'line',
        data: history.map((h: any) => h.value),
        smooth: true,
        itemStyle: {
          color: (params: any) => {
            const status = history[params.dataIndex]?.status
            if (status === 'critical') return '#f56c6c'
            if (status === 'warning') return '#e6a23c'
            return '#67c23a'
          }
        },
        markLine: selectedIndicator.value.referenceRange ? {
          data: [
            {
              yAxis: selectedIndicator.value.referenceRange.min,
              name: '下限',
              lineStyle: { color: '#409eff', type: 'dashed' }
            },
            {
              yAxis: selectedIndicator.value.referenceRange.max,
              name: '上限',
              lineStyle: { color: '#409eff', type: 'dashed' }
            }
          ]
        } : undefined
      }]
    })
  } catch (error) {
    console.error('加载历史数据失败:', error)
  }
}

// 更新对比图表
async function updateComparisonChart() {
  if (!comparisonChartRef.value || comparisonData.value.length === 0) return

  await nextTick()

  if (!comparisonChart) {
    comparisonChart = echarts.init(comparisonChartRef.value)
  }

  comparisonChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: ['当前值', '参考上限', '参考下限'] },
    xAxis: {
      type: 'category',
      data: comparisonData.value.map(d => d.name)
    },
    yAxis: { type: 'value' },
    series: [
      {
        name: '当前值',
        type: 'bar',
        data: comparisonData.value.map(d => ({
          value: d.value,
          itemStyle: {
            color: d.status === 'critical' ? '#f56c6c' :
                   d.status === 'warning' ? '#e6a23c' : '#67c23a'
          }
        }))
      },
      {
        name: '参考上限',
        type: 'line',
        data: comparisonData.value.map(d => d.max),
        lineStyle: { type: 'dashed', color: '#909399' },
        symbol: 'none'
      },
      {
        name: '参考下限',
        type: 'line',
        data: comparisonData.value.map(d => d.min),
        lineStyle: { type: 'dashed', color: '#909399' },
        symbol: 'none'
      }
    ]
  })
}

// 格式化值
function formatValue(value: any, indicator: IndicatorValue): string {
  if (value === null || value === undefined) return '-'
  if (typeof value === 'string') return value

  const decimalPlaces = indicator.display?.decimalPlaces ?? 1
  return Number(value).toFixed(decimalPlaces)
}

// 格式化范围
function formatRange(range?: { min?: number; max?: number }): string {
  if (!range) return '未设置'
  const { min, max } = range
  if (min !== undefined && max !== undefined) {
    return `${min} - ${max}`
  }
  if (min !== undefined) return `≥ ${min}`
  if (max !== undefined) return `≤ ${max}`
  return '未设置'
}

// 格式化日期
function formatDate(date: string): string {
  if (!date) return '-'
  return new Date(date).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  })
}

// 获取状态标签类型
function getStatusTagType(status: string): string {
  const map: Record<string, string> = {
    normal: 'success',
    warning: 'warning',
    critical: 'danger',
    unknown: 'info'
  }
  return map[status] || 'info'
}

// 获取状态文本
function getStatusText(status: string): string {
  const map: Record<string, string> = {
    normal: '正常',
    warning: '偏高',
    critical: '危急',
    unknown: '未知'
  }
  return map[status] || status
}

// 获取趋势图标
function getTrendIcon(trend: string) {
  const map: Record<string, any> = {
    up: CaretTop,
    down: CaretBottom,
    stable: Minus
  }
  return map[trend] || Minus
}

// 获取趋势文本
function getTrendText(trend: string): string {
  const map: Record<string, string> = {
    up: '上升',
    down: '下降',
    stable: '稳定'
  }
  return map[trend] || trend
}

// 获取数据来源文本
function getDataSourceText(source: string): string {
  const map: Record<string, string> = {
    lab: '检验',
    exam: '检查',
    calculated: '计算'
  }
  return map[source] || source
}

// 监听props变化
watch(() => [props.empi, props.diseaseCode], () => {
  loadIndicators()
})

// 初始化
onMounted(() => {
  loadIndicators().then(() => {
    updateComparisonChart()
  })
})
</script>

<style scoped lang="scss">
.indicators-tab {
  .indicator-overview {
    margin-bottom: 20px;
  }

  .indicator-card {
    margin-bottom: 16px;
    cursor: pointer;
    transition: all 0.3s;

    &:hover {
      transform: translateY(-2px);
    }

    &.warning {
      border-left: 3px solid #e6a23c;
    }

    &.critical {
      border-left: 3px solid #f56c6c;
    }

    .indicator-header {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      margin-bottom: 12px;

      .indicator-title {
        display: flex;
        flex-direction: column;
        gap: 4px;

        .indicator-name {
          font-weight: 600;
          font-size: 14px;
        }
      }

      .info-icon {
        color: var(--el-text-color-secondary);
        cursor: help;
      }
    }

    .indicator-body {
      .indicator-value {
        .value {
          font-size: 32px;
          font-weight: 700;
        }

        .unit {
          font-size: 14px;
          color: var(--el-text-color-secondary);
          margin-left: 4px;
        }
      }

      .indicator-trend {
        display: flex;
        align-items: center;
        gap: 4px;
        margin-top: 8px;

        .trend-icon {
          &.up { color: #f56c6c; }
          &.down { color: #67c23a; }
          &.stable { color: #909399; }
        }

        .trend-text {
          font-size: 12px;

          &.up { color: #f56c6c; }
          &.down { color: #67c23a; }
          &.stable { color: #909399; }
        }
      }
    }

    .indicator-footer {
      margin-top: 12px;
      padding-top: 12px;
      border-top: 1px solid var(--el-border-color-lighter);

      .reference-range {
        font-size: 12px;
        color: var(--el-text-color-secondary);

        .label {
          margin-right: 4px;
        }
      }

      .measure-date {
        font-size: 12px;
        color: var(--el-text-color-placeholder);
        margin-top: 4px;
      }
    }

    .indicator-alert {
      margin-top: 12px;
    }
  }
}

.indicator-detail {
  .trend-section,
  .threshold-section,
  .suggestions-section {
    margin-top: 24px;

    h4 {
      margin-bottom: 16px;
      font-size: 14px;
      font-weight: 600;
    }
  }

  .mini-chart {
    height: 200px;
  }

  .value-text {
    font-weight: 600;

    &.normal { color: #67c23a; }
    &.warning { color: #e6a23c; }
    &.critical { color: #f56c6c; }
  }
}

.comparison-card {
  .comparison-chart {
    height: 300px;
  }
}
</style>
