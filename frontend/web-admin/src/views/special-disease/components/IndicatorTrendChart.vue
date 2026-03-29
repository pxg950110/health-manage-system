<template>
  <div class="indicator-trend-chart">
    <div
      ref="chartRef"
      class="chart-container"
      :style="{ height: `${height}px` }"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'

interface TrendDataItem {
  date: string
  value: number
}

const props = withDefaults(defineProps<{
  indicatorName: string
  unit: string
  data: TrendDataItem[]
  normalRange?: string
  targetRange?: string
  height?: number
  showLegend?: boolean
}>(), {
  normalRange: '',
  targetRange: '',
  height: 200,
  showLegend: true,
})

const chartRef = ref<HTMLElement>()
let chartInstance: echarts.ECharts | null = null
let resizeObserver: ResizeObserver | null = null

/**
 * 解析范围字符串为 [min, max] 数值数组
 * "3.9-6.1" → [3.9, 6.1]
 * "<7.0"     → [null, 7.0]
 * ">60"      → [60, null]
 * ""         → [null, null]
 */
function parseRange(range: string): [number | null, number | null] {
  if (!range) return [null, null]

  const trimmed = range.trim()

  // 格式: "<7.0" 或 "<=7.0"
  const ltMatch = trimmed.match(/^<=?\s*(\d+\.?\d*)$/)
  if (ltMatch) return [null, parseFloat(ltMatch[1])]

  // 格式: ">60" 或 ">=60"
  const gtMatch = trimmed.match(/^>=?\s*(\d+\.?\d*)$/)
  if (gtMatch) return [parseFloat(gtMatch[1]), null]

  // 格式: "3.9-6.1" 或 "3.9~6.1"
  const rangeMatch = trimmed.match(/^(\d+\.?\d*)\s*[-~]\s*(\d+\.?\d*)$/)
  if (rangeMatch) return [parseFloat(rangeMatch[1]), parseFloat(rangeMatch[2])]

  return [null, null]
}

/**
 * 判断数值是否超出正常范围
 */
function isAbnormal(value: number, range: string): boolean {
  const [min, max] = parseRange(range)
  if (min === null && max === null) return false
  if (min !== null && value < min) return true
  if (max !== null && value > max) return true
  return false
}

/**
 * 构建 markArea 数据
 * 只为有边界的一侧生成区域，另一侧延伸到 y 轴边界
 */
function buildMarkAreaData(
  range: string,
  color: string,
): any[] {
  const [min, max] = parseRange(range)
  if (min === null && max === null) return []

  if (min !== null && max !== null) {
    // 有上下界
    return [
      [
        { yAxis: min, itemStyle: { color } },
        { yAxis: max },
      ],
    ]
  }

  if (max !== null) {
    // 只有上界，如 "<7.0"
    return [
      [
        { yAxis: 0, itemStyle: { color } },
        { yAxis: max },
      ],
    ]
  }

  // 只有下界，如 ">60"
  return [
    [
      { yAxis: min, itemStyle: { color } },
        { yAxis: 'max' } as unknown as number,
    ],
  ]
}

function buildOptions(): echarts.EChartsOption {
  const dates = props.data.map((d) => d.date)
  const values = props.data.map((d) => d.value)

  // 异常点 scatter 数据: 正常值为 null(不显示)
  const scatterData = props.data.map((d) =>
    isAbnormal(d.value, props.normalRange) ? d.value : null,
  )

  // 正常范围阴影带
  const normalMarkArea = buildMarkAreaData(
    props.normalRange,
    'rgba(103, 194, 58, 0.15)',
  )

  // 目标范围阴影带(如果提供了且不同于 normalRange)
  const targetMarkArea =
    props.targetRange && props.targetRange !== props.normalRange
      ? buildMarkAreaData(props.targetRange, 'rgba(64, 158, 255, 0.10)')
      : []

  const markAreaData = [...normalMarkArea, ...targetMarkArea]

  // 构建 legend 数据
  const legendData: string[] = [props.indicatorName]
  if (props.normalRange) legendData.push('正常范围')
  if (props.targetRange && props.targetRange !== props.normalRange) {
    legendData.push('目标范围')
  }

  return {
    tooltip: {
      trigger: 'axis',
      formatter(params: unknown) {
        const p = Array.isArray(params) ? params : [params]
        const date = p[0]?.axisValue ?? ''
        const val = p[0]?.value ?? ''
        const lines = [`<b>${date}</b>`]
        lines.push(`${props.indicatorName}: <b>${val}</b> ${props.unit}`)
        if (props.normalRange) {
          lines.push(`正常范围: ${props.normalRange} ${props.unit}`)
        }
        return lines.join('<br/>')
      },
    },
    legend: {
      show: props.showLegend,
      bottom: 0,
      data: legendData,
      textStyle: { fontSize: 11, color: '#909399' },
      itemWidth: 16,
      itemHeight: 10,
    },
    grid: {
      left: 40,
      right: 20,
      top: 30,
      bottom: props.showLegend ? 40 : 30,
    },
    xAxis: {
      type: 'category',
      data: dates,
      boundaryGap: false,
      axisLabel: {
        fontSize: 11,
        color: '#909399',
        formatter(value: string) {
          // 日期太长时只显示月-日
          if (value.length > 10) return value.slice(5, 10)
          return value
        },
      },
      axisLine: { lineStyle: { color: '#E4E7ED' } },
      axisTick: { show: false },
    },
    yAxis: {
      type: 'value',
      axisLabel: { fontSize: 11, color: '#909399' },
      splitLine: { lineStyle: { color: '#EBEEF5', type: 'dashed' } },
    },
    series: [
      {
        name: props.indicatorName,
        type: 'line',
        data: values,
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        lineStyle: { color: '#4F95FF', width: 2 },
        itemStyle: { color: '#4F95FF' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(79, 149, 255, 0.25)' },
            { offset: 1, color: 'rgba(79, 149, 255, 0.02)' },
          ]),
        },
        markArea: markAreaData.length
          ? {
              silent: true,
              data: markAreaData,
            }
          : undefined,
      },
      {
        name: '异常值',
        type: 'scatter',
        data: scatterData,
        symbolSize: 10,
        itemStyle: {
          color: '#f56c6c',
          borderColor: '#fff',
          borderWidth: 2,
        },
        tooltip: {
          show: true,
          formatter(params: unknown) {
            const p = params as { axisValue?: string; value?: number }
            const date = p.axisValue ?? ''
            const val = p.value ?? ''
            return `<b>${date}</b><br/>` +
              `<span style="color:#f56c6c;font-weight:bold">${val} ${props.unit}</span><br/>` +
              `超出正常范围 (${props.normalRange} ${props.unit})`
          },
        },
      },
    ],
  }
}

function initChart() {
  if (!chartRef.value) return
  chartInstance = echarts.init(chartRef.value)
  chartInstance.setOption(buildOptions())
}

function updateChart() {
  if (!chartInstance) return
  chartInstance.setOption(buildOptions(), true)
}

// 监听数据变化
watch(
  () => [props.data, props.normalRange, props.targetRange, props.indicatorName, props.unit, props.showLegend],
  () => {
    nextTick(updateChart)
  },
  { deep: true },
)

onMounted(() => {
  nextTick(() => {
    initChart()

    // 使用 ResizeObserver 响应容器尺寸变化
    if (chartRef.value) {
      resizeObserver = new ResizeObserver(() => {
        chartInstance?.resize()
      })
      resizeObserver.observe(chartRef.value)
    }

    // 兜底: 监听窗口 resize
    window.addEventListener('resize', handleResize)
  })
})

function handleResize() {
  chartInstance?.resize()
}

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  resizeObserver?.disconnect()
  resizeObserver = null
  chartInstance?.dispose()
  chartInstance = null
})
</script>

<style scoped lang="scss">
.indicator-trend-chart {
  width: 100%;

  .chart-container {
    width: 100%;
    min-height: 160px;
  }
}
</style>
