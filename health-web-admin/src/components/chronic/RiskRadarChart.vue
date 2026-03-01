<template>
  <div ref="chartRef" class="risk-radar-chart" :style="{ width: width, height: height }"></div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch, onBeforeUnmount } from 'vue'
import * as echarts from 'echarts'
import type { EChartsOption } from 'echarts'

interface Props {
  data: {
    current: Record<string, number>
    standard?: Record<string, number>
  }
  dimensions: Array<{ key: string; label: string; max: number }>
  width?: string
  height?: string
  theme?: 'light' | 'dark'
}

const props = withDefaults(defineProps<Props>(), {
  width: '100%',
  height: '400px',
  theme: 'light'
})

const chartRef = ref<HTMLDivElement>()
let chartInstance: echarts.ECharts | null = null

const indicator = props.dimensions.map(d => ({
  name: d.label,
  max: d.max
}))

const currentData = props.dimensions.map(d => props.data.current[d.key] || 0)
const standardData = props.dimensions.map(d => props.data.standard?.[d.key] || d.max * 0.7)

function initChart() {
  if (!chartRef.value) return

  chartInstance = echarts.init(chartRef.value, props.theme)

  const option: EChartsOption = {
    tooltip: {
      trigger: 'item',
      formatter: (params: any) => {
        if (params.componentSubType === 'radar') {
          const value = params.value
          const indicator = props.dimensions
          let result = params.seriesName + '<br/>'
          indicator.forEach((item, index) => {
            result += `${item.label}: ${value[index]}<br/>`
          })
          return result
        }
        return ''
      }
    },
    legend: {
      data: ['当前评分', '标准值'],
      bottom: 10
    },
    radar: {
      indicator,
      shape: 'polygon',
      splitNumber: 4,
      axisName: {
        color: '#606266',
        fontSize: 12
      },
      splitLine: {
        lineStyle: {
          color: '#EBEEF5'
        }
      },
      splitArea: {
        show: true,
        areaStyle: {
          color: ['rgba(64, 158, 255, 0.05)', 'rgba(64, 158, 255, 0.1)']
        }
      },
      axisLine: {
        lineStyle: {
          color: '#DCDFE6'
        }
      }
    },
    series: [
      {
        name: '风险评分',
        type: 'radar',
        data: [
          {
            value: currentData,
            name: '当前评分',
            itemStyle: {
              color: '#409EFF'
            },
            areaStyle: {
              color: 'rgba(64, 158, 255, 0.3)'
            },
            lineStyle: {
              width: 2
            }
          },
          {
            value: standardData,
            name: '标准值',
            itemStyle: {
              color: '#67C23A'
            },
            areaStyle: {
              color: 'rgba(103, 194, 58, 0.2)'
            },
            lineStyle: {
              width: 2,
              type: 'dashed'
            }
          }
        ],
        emphasis: {
          lineStyle: {
            width: 4
          }
        }
      }
    ]
  }

  chartInstance.setOption(option)
}

function updateChart() {
  if (!chartInstance) return

  const newData = props.dimensions.map(d => props.data.current[d.key] || 0)
  const newStandard = props.dimensions.map(d => props.data.standard?.[d.key] || d.max * 0.7)

  chartInstance.setOption({
    series: [
      {
        data: [
          {
            value: newData,
            name: '当前评分'
          },
          {
            value: newStandard,
            name: '标准值'
          }
        ]
      }
    ]
  })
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
.risk-radar-chart {
  min-height: 300px;
}
</style>
