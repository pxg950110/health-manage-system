<template>
  <div ref="chartRef" class="glucose-chart" :style="{ width: width, height: height }"></div>
</template>

<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount, watch, computed } from 'vue'
import * as echarts from 'echarts'
import type { EChartsOption } from 'echarts'

interface GlucoseData {
  date: string
  value: number
  type?: 'fasting' | 'postprandial' | 'random'
}

interface Props {
  data: GlucoseData[]
  width?: string
  height?: string
  theme?: 'light' | 'dark'
}

const props = withDefaults(defineProps<Props>(), {
  width: '100%',
  height: '350px',
  theme: 'light'
})

const chartRef = ref<HTMLDivElement>()
let chartInstance: echarts.ECharts | null = null

// 计算血糖分布
const distribution = computed(() => {
  const low = props.data.filter(d => d.value < 3.9).length
  const normal = props.data.filter(d => d.value >= 3.9 && d.value <= 6.1).length
  const high = props.data.filter(d => d.value > 6.1).length
  return [
    { value: low, name: '偏低', itemStyle: { color: '#409EFF' } },
    { value: normal, name: '正常', itemStyle: { color: '#67C23A' } },
    { value: high, name: '偏高', itemStyle: { color: '#E6A23C' } }
  ]
})

function initChart() {
  if (!chartRef.value) return

  chartInstance = echarts.init(chartRef.value, props.theme)

  const option: EChartsOption = {
    tooltip: {
      trigger: 'item',
      formatter: (params: any) => {
        const percent = ((params.value / props.data.length) * 100).toFixed(1)
        return `${params.name}: ${params.value}次 (${percent}%)`
      }
    },
    legend: {
      orient: 'vertical',
      right: 10,
      top: 'center'
    },
    series: [
      {
        name: '血糖分布',
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['40%', '50%'],
        data: distribution.value,
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        },
        label: {
          formatter: '{b}: {c}次\n({d}%)'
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
      series: [{ data: distribution.value }]
    })
  }
}, { deep: true })

defineExpose({ resize })
</script>

<style scoped>
.glucose-chart {
  min-height: 250px;
}
</style>
