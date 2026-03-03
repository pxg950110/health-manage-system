<template>
  <main-layout>
    <div class="dashboard">
      <div class="stats-row">
        <div class="stat-card" v-for="stat in stats" :key="stat.key">
          <div class="stat-icon" :style="{ backgroundColor: stat.color }">
            <el-icon :size="24"><component :is="stat.icon" /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stat.value }}</div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
          <div class="stat-trend" :class="stat.trend > 0 ? 'up' : 'down'">
            <el-icon><component :is="stat.trend > 0 ? 'CaretTop' : 'CaretBottom'" /></el-icon>
            <span>{{ Math.abs(stat.trend) }}%</span>
          </div>
        </div>
      </div>

      <div class="charts-row">
        <div class="chart-card">
          <div class="card-header">
            <span class="card-title">预警趋势</span>
            <el-radio-group v-model="alertTrendPeriod" size="small">
              <el-radio-button label="week">周</el-radio-button>
              <el-radio-button label="month">月</el-radio-button>
              <el-radio-button label="year">年</el-radio-button>
            </el-radio-group>
          </div>
          <v-chart :option="alertTrendOption" style="height: 300px" />
        </div>

        <div class="chart-card">
          <div class="card-header">
            <span class="card-title">预警类型分布</span>
          </div>
          <v-chart :option="alertTypeOption" style="height: 300px" />
        </div>
      </div>

      <div class="table-row">
        <div class="table-card">
          <div class="card-header">
            <span class="card-title">待处理预警</span>
            <el-button link type="primary" @click="$router.push('/alert/list')">
              查看全部
            </el-button>
          </div>
          <h-table
            :data="pendingAlerts"
            :columns="alertColumns"
            :show-pagination="false"
          >
            <template #level="{ row }">
              <el-tag :type="getLevelType(row.level)" size="small">
                {{ getLevelText(row.level) }}
              </el-tag>
            </template>
            <template #action="{ row }">
              <el-button link type="primary" @click="viewAlert(row)">查看</el-button>
            </template>
          </h-table>
        </div>
      </div>
    </div>
  </main-layout>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import MainLayout from '@/components/layout/MainLayout.vue'
import HTable from '@/components/common/HTable.vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { GridComponent, TooltipComponent, LegendComponent, TitleComponent } from 'echarts/components'
import { LineChart, PieChart } from 'echarts/charts'
import { CanvasRenderer } from 'echarts/renderers'
import {
  User,
  DataAnalysis,
  Warning,
  TrendCharts,
  CaretTop,
  CaretBottom
} from '@element-plus/icons-vue'

use([GridComponent, TooltipComponent, LegendComponent, TitleComponent, LineChart, PieChart, CanvasRenderer])

const alertTrendPeriod = ref('week')

const stats = ref([
  {
    key: 'patients',
    label: '管理患者',
    value: '1,234',
    trend: 8.5,
    color: 'rgba(64, 158, 255, 0.1)',
    icon: User
  },
  {
    key: 'alerts',
    label: '今日预警',
    value: '56',
    trend: -12.3,
    color: 'rgba(230, 162, 60, 0.1)',
    icon: Warning
  },
  {
    key: 'handled',
    label: '已处理',
    value: '42',
    trend: 15.2,
    color: 'rgba(103, 194, 58, 0.1)',
    icon: TrendCharts
  },
  {
    key: 'completion',
    label: '处理率',
    value: '75%',
    trend: 5.8,
    color: 'rgba(144, 147, 153, 0.1)',
    icon: DataAnalysis
  }
])

const alertColumns = [
  { prop: 'patientName', label: '患者姓名', width: 100 },
  { prop: 'alertType', label: '预警类型', width: 120 },
  { prop: 'level', label: '级别', width: 80, slot: true },
  { prop: 'alertValue', label: '预警值', width: 100 },
  { prop: 'createdAt', label: '时间', width: 160 },
  { prop: 'action', label: '操作', slot: true }
]

const pendingAlerts = ref([
  {
    alertId: 'ALT001',
    patientName: '张三',
    alertType: '血压偏高',
    level: 'high',
    alertValue: '150/95 mmHg',
    createdAt: '2026-03-03 10:30:00'
  },
  {
    alertId: 'ALT002',
    patientName: '李四',
    alertType: '血糖异常',
    level: 'critical',
    alertValue: '12.5 mmol/L',
    createdAt: '2026-03-03 09:15:00'
  },
  {
    alertId: 'ALT003',
    patientName: '王五',
    alertType: '心率过快',
    level: 'medium',
    alertValue: '105 bpm',
    createdAt: '2026-03-03 08:45:00'
  }
])

const alertTrendOption = ref({
  tooltip: {
    trigger: 'axis'
  },
  legend: {
    data: ['新增预警', '处理预警']
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    containLabel: true
  },
  xAxis: {
    type: 'category',
    data: ['周一', '周二', '周三', '周四', '周五', '周六', '周日']
  },
  yAxis: {
    type: 'value'
  },
  series: [
    {
      name: '新增预警',
      type: 'line',
      data: [45, 52, 38, 65, 48, 56, 42],
      smooth: true,
      itemStyle: { color: '#409eff' }
    },
    {
      name: '处理预警',
      type: 'line',
      data: [40, 48, 35, 58, 42, 50, 38],
      smooth: true,
      itemStyle: { color: '#67c23a' }
    }
  ]
})

const alertTypeOption = ref({
  tooltip: {
    trigger: 'item',
    formatter: '{a} <br/>{b}: {c} ({d}%)'
  },
  legend: {
    orient: 'vertical',
    right: '10%',
    top: 'center'
  },
  series: [
    {
      name: '预警类型',
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      data: [
        { value: 35, name: '血压异常', itemStyle: { color: '#f56c6c' } },
        { value: 28, name: '血糖异常', itemStyle: { color: '#e6a23c' } },
        { value: 20, name: '心率异常', itemStyle: { color: '#409eff' } },
        { value: 12, name: '用药异常', itemStyle: { color: '#67c23a' } },
        { value: 5, name: '其他', itemStyle: { color: '#909399' } }
      ]
    }
  ]
})

function viewAlert(row: any) {
  // 跳转到详情页
}

function getLevelType(level: string) {
  const typeMap: Record<string, string> = {
    critical: 'danger',
    high: 'warning',
    medium: '',
    low: 'info'
  }
  return typeMap[level] || ''
}

function getLevelText(level: string) {
  const textMap: Record<string, string> = {
    critical: '严重',
    high: '高',
    medium: '中',
    low: '低'
  }
  return textMap[level] || level
}
</script>

<style lang="scss" scoped>
.dashboard {
  .stats-row {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 20px;
    margin-bottom: 20px;

    .stat-card {
      display: flex;
      align-items: center;
      gap: 20px;
      padding: 20px;
      background-color: #fff;
      border-radius: $border-radius-base;
      box-shadow: $box-shadow-base;

      .stat-icon {
        width: 56px;
        height: 56px;
        display: flex;
        align-items: center;
        justify-content: center;
        border-radius: $border-radius-base;
        color: $primary-color;
      }

      .stat-content {
        flex: 1;

        .stat-value {
          font-size: 24px;
          font-weight: bold;
          color: $text-primary;
        }

        .stat-label {
          font-size: 14px;
          color: $text-secondary;
          margin-top: 4px;
        }
      }

      .stat-trend {
        display: flex;
        align-items: center;
        gap: 4px;
        font-size: 12px;

        &.up {
          color: $success-color;
        }

        &.down {
          color: $danger-color;
        }
      }
    }
  }

  .charts-row {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 20px;
    margin-bottom: 20px;

    .chart-card {
      background-color: #fff;
      border-radius: $border-radius-base;
      padding: 20px;
      box-shadow: $box-shadow-base;

      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 16px;

        .card-title {
          font-size: 16px;
          font-weight: 500;
          color: $text-primary;
        }
      }
    }
  }

  .table-row {
    .table-card {
      background-color: #fff;
      border-radius: $border-radius-base;
      padding: 20px;
      box-shadow: $box-shadow-base;

      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 16px;

        .card-title {
          font-size: 16px;
          font-weight: 500;
          color: $text-primary;
        }
      }
    }
  }
}
</style>
