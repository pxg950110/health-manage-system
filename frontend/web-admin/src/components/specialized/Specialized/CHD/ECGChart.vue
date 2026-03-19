<template>
  <div class="ecg-chart">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>心电图趋势分析</span>
          <el-radio-group v-model="viewType" size="small">
            <el-radio-button label="month">月视图</el-radio-button>
            <el-radio-button label="quarter">季视图</el-radio-button>
          </el-radio-group>
        </div>
      </template>
      
      <div ref="chartRef" style="width: 100%; height: 400px;"></div>
      
      <div class="stats-row">
        <el-statistic title="总检查数" :value="stats.total" />
        <el-statistic title="异常数" :value="stats.abnormal" />
        <el-statistic title="异常率" :value="stats.abnormalRate" suffix="%" />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import * as echarts from 'echarts'

const chartRef = ref<HTMLElement>()
const viewType = ref('month')
const stats = ref({
  total: 12,
  abnormal: 3,
  abnormalRate: 25.0
})

let chart: echarts.ECharts | null = null

const initChart = () => {
  if (!chartRef.value) return
  
  chart = echarts.init(chartRef.value)
  
  const option = {
    title: { text: '心电图检查趋势' },
    tooltip: { trigger: 'axis' },
    legend: { data: ['检查数', '异常数'] },
    xAxis: {
      type: 'category',
      data: ['1月', '2月', '3月', '4月', '5月', '6月']
    },
    yAxis: { type: 'value' },
    series: [
      {
        name: '检查数',
        type: 'line',
        data: [2, 1, 3, 2, 2, 2],
        smooth: true,
        itemStyle: { color: '#409EFF' }
      },
      {
        name: '异常数',
        type: 'bar',
        data: [0, 1, 0, 1, 0, 1],
        itemStyle: { color: '#F56C6C' }
      }
    ]
  }
  
  chart.setOption(option)
}

watch(viewType, () => {
  // 切换视图类型时更新图表
  initChart()
})

onMounted(() => {
  initChart()
})
</script>

<style scoped>
.ecg-chart {
  padding: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.stats-row {
  margin-top: 20px;
  display: flex;
  gap: 40px;
  justify-content: center;
}
</style>
