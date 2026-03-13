<template>
  <div class="alert-statistics">
    <div class="alert-statistics__summary">
      <div class="stat-item stat-item--critical">
        <div class="stat-icon">
          <el-icon><Warning /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ summary.critical_alerts }}</div>
          <div class="stat-label">紧急预警</div>
        </div>
      </div>

      <div class="stat-item stat-item--warning">
        <div class="stat-icon">
          <el-icon><WarningFilled /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ summary.warning_alerts }}</div>
          <div class="stat-label">高级预警</div>
        </div>
      </div>

      <div class="stat-item stat-item--unread">
        <div class="stat-icon">
          <el-icon><Bell /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ summary.unread_alerts }}</div>
          <div class="stat-label">未读消息</div>
        </div>
      </div>

      <div class="stat-item stat-item--total">
        <div class="stat-icon">
          <el-icon><DataAnalysis /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ summary.total_alerts }}</div>
          <div class="stat-label">总计预警</div>
        </div>
      </div>
    </div>

    <div v-if="showChart" class="alert-statistics__chart">
      <div ref="chartRef" class="chart-container"></div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { Warning, WarningFilled, Bell, DataAnalysis } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import type { AlertSummary } from '@/api/healthAlert'

interface Props {
  summary: AlertSummary
  showChart?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  showChart: true
})

const chartRef = ref<HTMLDivElement>()
let chartInstance: echarts.ECharts | null = null

function initChart() {
  if (!chartRef.value || !props.showChart) return

  chartInstance = echarts.init(chartRef.value)

  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: 10,
      top: 'center'
    },
    series: [
      {
        type: 'pie',
        radius: ['50%', '70%'],
        center: ['35%', '50%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false
        },
        data: [
          { value: props.summary.critical_alerts, name: '紧急', itemStyle: { color: '#f56c6c' } },
          { value: props.summary.warning_alerts, name: '高级', itemStyle: { color: '#e6a23c' } },
          { value: props.summary.info_alerts, name: '普通', itemStyle: { color: '#409eff' } }
        ].filter(d => d.value > 0)
      }
    ]
  }

  chartInstance.setOption(option)
}

onMounted(() => {
  initChart()
})

onBeforeUnmount(() => {
  chartInstance?.dispose()
})
</script>

<style scoped>
.alert-statistics {
  padding: 16px;
}

.alert-statistics__summary {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 16px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  background: #fff;
  border-radius: 8px;
  border: 1px solid #e4e7ed;
}

.stat-icon {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  font-size: 24px;
}

.stat-item--critical .stat-icon {
  background: #fef0f0;
  color: #f56c6c;
}

.stat-item--warning .stat-icon {
  background: #fdf6ec;
  color: #e6a23c;
}

.stat-item--unread .stat-icon {
  background: #f0f9ff;
  color: #409eff;
}

.stat-item--total .stat-icon {
  background: #f4f4f5;
  color: #909399;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.stat-label {
  font-size: 12px;
  color: #909399;
}

.alert-statistics__chart {
  background: #fff;
  border-radius: 8px;
  padding: 16px;
  border: 1px solid #e4e7ed;
}

.chart-container {
  height: 200px;
}
</style>
