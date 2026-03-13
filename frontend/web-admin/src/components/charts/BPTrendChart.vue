<template>
  <div ref="chartRef" class="bp-trend-chart" :style="{ width: width, height: height }"></div>
</template>

<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount, watch } from 'vue'
import * as echarts from 'echarts'
import type { EChartsOption } from 'echarts'

interface BPData {
  date: string
  systolic: number // 收缩压
  diastolic: number // 舒张压
  heartRate?: number
}

interface Props {
  data: BPData[]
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

const xAxisData = props.data.map(d => d.date)
const systolicData = props.data.map(d => d.systolic)
const diastolicData = props.data.map(d => d.diastolic)

function initChart() {
  if (!chartRef.value) return

  chartInstance = echarts.init(chartRef.value, props.theme)

  const option: EChartsOption = {
    tooltip: {
      trigger: 'axis',
      formatter: (params: any) => {
        if (!params || params.length === 0) return ''
        let result = `<strong>${params[0].axisValue}</strong><br/>`
        params.forEach((param: any) => {
          result += `${param.marker} ${param.seriesName}: ${param.value} mmHg<br/>`
        })
        return result
      }
    },
    legend: {
      data: ['收缩压', '舒张压'],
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
      axisLine: { lineStyle: { color: '#DCDFE6' } },
      axisLabel: {
        color: '#606266',
        rotate: xAxisData.length > 10 ? 45 : 0
      }
    },
    yAxis: {
      type: 'value',
      name: 'mmHg',
      min: (value: number) => Math.floor(value.min - 10),
      max: (value: number) => Math.ceil(value.max + 10),
      axisLine: { lineStyle: { color: '#DCDFE6' } },
      axisLabel: { color: '#606266' },
      splitLine: { lineStyle: { color: '#EBEEF5', type: 'dashed' } }
    },
    series: [
      {
        name: '收缩压',
        type: 'line',
        data: systolicData,
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        lineStyle: { width: 2, color: '#EB3349' },
        itemStyle: { color: '#EB3349' },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(235, 51, 73, 0.3)' },
              { offset: 1, color: 'rgba(235, 51, 73, 0)' }
            ]
          }
        }
      },
      {
        name: '舒张压',
        type: 'line',
        data: diastolicData,
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        lineStyle: { width: 2, color: '#409EFF' },
        itemStyle: { color: '#409EFF' },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
              { offset: 1, color: 'rgba(64, 158, 255, 0)' }
            ]
          }
        }
      }
    ]
  }

  chartInstance.setOption(option)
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

watch(() => props.data, () => {
  if (chartInstance) {
    chartInstance.setOption({
      xAxis: { data: props.data.map(d => d.date) },
      series: [
        { data: props.data.map(d => d.systolic) },
        { data: props.data.map(d => d.diastolic) }
      ]
    })
  }
}, { deep: true })

defineExpose({ resize })
</script>

<style scoped>
.bp-trend-chart {
  min-height: 300px;
}
</style>
