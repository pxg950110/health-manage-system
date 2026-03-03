<template>
  <main-layout>
    <h-card class="health-data">
      <template #header>
        <span>健康数据</span>
      </template>

      <!-- 快捷统计 -->
      <div class="data-stats">
        <div class="stat-item" v-for="stat in dataStats" :key="stat.key">
          <div class="stat-icon" :style="{ backgroundColor: stat.color }">
            <el-icon><component :is="stat.icon" /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ stat.value }}</div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
        </div>
      </div>

      <!-- 图表区域 -->
      <div class="charts-container">
        <div class="chart-card">
          <bp-trend-chart />
        </div>
        <div class="chart-card">
          <div class="chart-header">
            <span class="chart-title">血糖分布</span>
          </div>
          <v-chart :option="glucoseOption" style="height: 280px" />
        </div>
      </div>

      <!-- 最近记录 -->
      <div class="recent-records">
        <div class="records-header">
          <span class="records-title">最近记录</span>
          <el-button link type="primary">查看全部</el-button>
        </div>
        <h-table
          :data="recentRecords"
          :columns="recordColumns"
          :show-pagination="false"
        >
          <template #status="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </h-table>
      </div>
    </h-card>
  </main-layout>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import MainLayout from '@/components/layout/MainLayout.vue'
import HCard from '@/components/common/HCard.vue'
import HTable from '@/components/common/HTable.vue'
import BPTrendChart from '@/components/charts/BPTrendChart.vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { PieChart } from 'echarts/charts'
import { CanvasRenderer } from 'echarts/renderers'
import { Monitor, TrendCharts, Heart, Sunny } from '@element-plus/icons-vue'

use([PieChart, CanvasRenderer])

const dataStats = ref([
  {
    key: 'bp',
    label: '血压记录',
    value: '156',
    color: 'rgba(245, 108, 108, 0.1)',
    icon: Monitor
  },
  {
    key: 'bs',
    label: '血糖记录',
    value: '89',
    color: 'rgba(230, 162, 60, 0.1)',
    icon: TrendCharts
  },
  {
    key: 'hr',
    label: '心率记录',
    value: '234',
    color: 'rgba(64, 158, 255, 0.1)',
    icon: Heart
  },
  {
    key: 'weight',
    label: '体重记录',
    value: '67',
    color: 'rgba(103, 194, 58, 0.1)',
    icon: Sunny
  }
])

const glucoseOption = ref({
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
      name: '血糖分布',
      type: 'pie',
      radius: ['40%', '70%'],
      data: [
        { value: 45, name: '正常', itemStyle: { color: '#67c23a' } },
        { value: 30, name: '偏高', itemStyle: { color: '#e6a23c' } },
        { value: 15, name: '偏低', itemStyle: { color: '#409eff' } },
        { value: 10, name: '异常', itemStyle: { color: '#f56c6c' } }
      ]
    }
  ]
})

const recentRecords = ref([
  {
    id: '1',
    recordType: '血压',
    recordValue: '125/82 mmHg',
    recordDate: '2026-03-03 08:30',
    status: 'normal'
  },
  {
    id: '2',
    recordType: '血糖',
    recordValue: '6.2 mmol/L',
    recordDate: '2026-03-03 07:00',
    status: 'normal'
  },
  {
    id: '3',
    recordType: '心率',
    recordValue: '75 bpm',
    recordDate: '2026-03-03 06:00',
    status: 'normal'
  }
])

const recordColumns = [
  { prop: 'recordType', label: '记录类型', width: 100 },
  { prop: 'recordValue', label: '数值', width: 150 },
  { prop: 'recordDate', label: '记录时间', width: 180 },
  { prop: 'status', label: '状态', width: 100, slot: true }
]

function getStatusType(status: string) {
  const typeMap: Record<string, string> = {
    normal: 'success',
    high: 'warning',
    low: 'info',
    abnormal: 'danger'
  }
  return typeMap[status] || ''
}

function getStatusText(status: string) {
  const textMap: Record<string, string> = {
    normal: '正常',
    high: '偏高',
    low: '偏低',
    abnormal: '异常'
  }
  return textMap[status] || status
}
</script>

<style lang="scss" scoped>
.health-data {
  .data-stats {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 16px;
    margin-bottom: 24px;

    .stat-item {
      display: flex;
      align-items: center;
      gap: 16px;
      padding: 16px;
      background-color: $bg-page;
      border-radius: $border-radius-base;

      .stat-icon {
        width: 48px;
        height: 48px;
        display: flex;
        align-items: center;
        justify-content: center;
        border-radius: $border-radius-base;
        color: $primary-color;
      }

      .stat-content {
        .stat-value {
          font-size: 20px;
          font-weight: bold;
          color: $text-primary;
        }

        .stat-label {
          font-size: 14px;
          color: $text-secondary;
        }
      }
    }
  }

  .charts-container {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 20px;
    margin-bottom: 24px;

    .chart-card {
      background-color: #fff;
      border: 1px solid $border-lighter;
      border-radius: $border-radius-base;
      padding: 20px;

      .chart-header {
        margin-bottom: 16px;

        .chart-title {
          font-size: 16px;
          font-weight: 500;
          color: $text-primary;
        }
      }
    }
  }

  .recent-records {
    .records-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 16px;
      padding-bottom: 12px;
      border-bottom: 1px solid $border-lighter;

      .records-title {
        font-size: 16px;
        font-weight: 500;
        color: $text-primary;
      }
    }
  }
}
</style>
