<template>
  <div class="glucose-chart">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>血糖趋势分析</span>
          <el-radio-group v-model="viewType" size="small">
            <el-radio-button label="day">日视图</el-radio-button>
            <el-radio-button label="week">周视图</el-radio-button>
            <el-radio-button label="month">月视图</el-radio-button>
          </el-radio-group>
        </div>
      </template>
      
      <div ref="chartRef" style="width: 100%; height: 400px;"></div>
      
      <div class="stats-row">
        <el-statistic title="平均血糖" :value="stats.avgValue" suffix=" mmol/L" />
        <el-statistic title="达标率" :value="stats.passRate" suffix="%" />
        <el-statistic title="低血糖次数" :value="stats.lowCount" />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import * as echarts from 'echarts'

const chartRef = ref<HTMLElement>()
const viewType = ref('week')
const stats = ref({
  avgValue: 7.2,
  passRate: 75.0,
  lowCount: 2
})

let chart: echarts.ECharts | null = null

const initChart = () => {
  if (!chartRef.value) return
  
  chart = echarts.init(chartRef.value)
  
  const option = {
    title: { text: '血糖趋势图' },
    tooltip: { trigger: 'axis' },
    legend: { data: ['空腹血糖', '餐后血糖'] },
    xAxis: {
      type: 'category',
      data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
    },
    yAxis: { 
      type: 'value',
      name: 'mmol/L'
    },
    series: [
      {
        name: '空腹血糖',
        type: 'line',
        data: [5.5, 5.8, 6.2, 5.6, 5.9, 6.1, 5.7],
        smooth: true,
        itemStyle: { color: '#409EFF' },
        markLine: {
          data: [
            { yAxis: 7.0, name: '空腹上限', lineStyle: { color: '#E6A23C' } }
          ]
        }
      },
      {
        name: '餐后血糖',
        type: 'line',
        data: [8.5, 9.2, 7.8, 8.9, 9.5, 8.2, 8.8],
        smooth: true,
        itemStyle: { color: '#67C23A' },
        markLine: {
          data: [
            { yAxis: 10.0, name: '餐后上限', lineStyle: { color: '#F56C6C' } }
          ]
        }
      }
    ]
  }
  
  chart.setOption(option)
}

watch(viewType, () => {
  initChart()
})

onMounted(() => {
  initChart()
})
</script>

<style scoped>
.glucose-chart {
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
