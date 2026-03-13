<template>
  <div ref="chartRef" class="indicator-trend-chart" :style="{ width: width, height: height }"></div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import type { EChartsOption } from 'echarts'

interface IndicatorData {
  date: string
  value: number
  normalRange?: [number, number]
}

interface IndicatorSeries {
  name: string
  unit: string
  data: IndicatorData[]
  color?: string
  normalRange?: [number, number]
}

interface Props {
  data: IndicatorSeries[]
  width?: string
  height?: string
  theme?: 'light' | 'dark'
  showReferenceLine?: boolean
  smooth?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  width: '100%',
  height: '400px',
  theme: 'light',
  showReferenceLine: true,
  smooth: true
})

const chartRef = ref<HTMLDivElement>()
let chartInstance: echarts.ECharts | null = null

const defaultColors = [
  '#409EFF', '#67C23A', '#E6A23C', '#F56C6C',
  '#909399', '#C0C4CC', '#6B7280', '#8B5CF6'
]

function getMarkArea(data: IndicatorData[], normalRange?: [number, number]) {
  if (!normalRange || !props.showReferenceLine) return []

  const [min, max] = normalRange
  const dates = data.map(d => d.date)

  return [
    {
      name: '正常范围',
      itemStyle: {
        color: 'rgba(103, 194, 58, 0.1)'
      },
      data: [
        [dates[0], max],
        [dates[dates.length - 1], max],
        [dates[dates.length - 1], min],
        [dates[0], min]
      ] as any
    }
  ]
}

function initChart() {
  if (!chartRef.value) return

  chartInstance = echarts.init(chartRef.value, props.theme)

  const xAxisData = props.data[0]?.data.map(d => d.date) || []

  const series = props.data.map((item, index) => ({
    name: item.name,
    type: 'line',
    data: item.data.map(d => d.value),
    smooth: props.smooth,
    symbol: 'circle',
    symbolSize: 6,
    lineStyle: {
      width: 2,
      color: item.color || defaultColors[index % defaultColors.length]
    },
    itemStyle: {
      color: item.color || defaultColors[index % defaultColors.length]
    },
    markArea: getMarkArea(item.data, item.normalRange),
    markLine: props.showReferenceLine && item.normalRange ? {
      silent: true,
      lineStyle: {
        type: 'dashed',
        color: '#67C23A'
      },
      data: [
        { yAxis: item.normalRange[1], label: { show: false } },
        { yAxis: item.normalRange[0], label: { show: false } }
      ]
    } : undefined,
    markPoint: {
      data: item.data
        .map((d, i) => {
          const range = item.normalRange || item.data.find(x => x.normalRange)?.normalRange
          if (range && (d.value > range[1] || d.value < range[0])) {
            return {
              name: '异常',
              value: d.value,
              xAxis: i,
              yAxis: d.value,
              itemStyle: { color: '#F56C6C' }
            }
          }
          return null
        })
        .filter(Boolean) as any
    }
  }))

  const option: EChartsOption = {
    tooltip: {
      trigger: 'axis',
      formatter: (params: any) => {
        if (!params || params.length === 0) return ''

        let result = `<strong>${params[0].axisValue}</strong><br/>`
        params.forEach((param: any) => {
          const series = props.data.find(s => s.name === param.seriesName)
          result += `${param.marker} ${param.seriesName}: ${param.value} ${series?.unit || ''}<br/>`

          // 显示参考范围
          if (series?.normalRange) {
            const [min, max] = series.normalRange
            const inRange = param.value >= min && param.value <= max
            result += `&nbsp;&nbsp;参考范围: ${min}-${max} ${inRange ? '(正常)' : '(异常)'}<br/>`
          }
        })
        return result
      }
    },
    legend: {
      data: props.data.map(d => d.name),
      bottom: 10
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '15%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: xAxisData,
      axisLine: {
        lineStyle: { color: '#DCDFE6' }
      },
      axisLabel: {
        color: '#606266',
        rotate: xAxisData.length > 10 ? 45 : 0
      }
    },
    yAxis: {
      type: 'value',
      axisLine: {
        lineStyle: { color: '#DCDFE6' }
      },
      axisLabel: {
        color: '#606266',
        formatter: (value: number) => {
          // 智能单位显示
          if (value >= 1000) return (value / 1000).toFixed(1) + 'k'
          return value.toString()
        }
      },
      splitLine: {
        lineStyle: {
          color: '#EBEEF5',
          type: 'dashed'
        }
      }
    },
    dataZoom: xAxisData.length > 20 ? [
      {
        type: 'inside',
        start: 0,
        end: 40
      },
      {
        start: 0,
        end: 40,
        handleIcon: 'M10.7,11.9v-1.3H9.3v1.3c-4.9,0.3-8.8,4.4-8.8,9.4c0,5,3.9,9.1,8.8,9.4v1.3h1.3v-1.3c4.9-0.3,8.8-4.4,8.8-9.4C19.5,16.3,15.6,12.2,10.7,11.9z M13.3,24.4H6.7V23.1h6.6V24.4z M13.3,19.6H6.7v-1.4h6.6V19.6z',
        handleSize: '80%',
        handleStyle: {
          color: '#fff',
          shadowBlur: 3,
          shadowColor: 'rgba(0, 0, 0, 0.6)',
          shadowOffsetX: 2,
          shadowOffsetY: 2
        }
      }
    ] : undefined,
    series
  }

  chartInstance.setOption(option)
}

function updateChart() {
  if (!chartInstance) return
  initChart()
}

function resize() {
  chartInstance?.resize()
}

onMounted(() => {
  initChart()
  window.addEventListener('resize', resize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resize)
  chartInstance?.dispose()
})

watch(() => props.data, updateChart, { deep: true })

defineExpose({
  resize,
  refresh: updateChart
})
</script>

<style scoped>
.indicator-trend-chart {
  min-height: 300px;
}
</style>
