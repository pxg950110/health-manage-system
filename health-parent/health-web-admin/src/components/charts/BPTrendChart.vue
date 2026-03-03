<template>
  <div class="bp-trend-chart">
    <div class="chart-header">
      <span class="chart-title">血压趋势</span>
      <el-radio-group v-model="period" size="small">
        <el-radio-button label="week">周</el-radio-button>
        <el-radio-button label="month">月</el-radio-button>
        <el-radio-button label="quarter">季</el-radio-button>
      </el-radio-group>
    </div>
    <v-chart :option="chartOption" style="height: 300px" />
    <div class="chart-legend">
      <div class="legend-item">
        <span class="legend-dot sys"></span>
        <span>收缩压</span>
        <span class="legend-value">{{ latestData.sys }} mmHg</span>
      </div>
      <div class="legend-item">
        <span class="legend-dot dia"></span>
        <span>舒张压</span>
        <span class="legend-value">{{ latestData.dia }} mmHg</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { GridComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import { LineChart } from 'echarts/charts'
import { CanvasRenderer } from 'echarts/renderers'

use([GridComponent, TooltipComponent, LegendComponent, LineChart, CanvasRenderer])

const period = ref('week')

const latestData = ref({
  sys: 125,
  dia: 82
})

const chartOption = computed(() => ({
  tooltip: {
    trigger: 'axis',
    axisPointer: {
      type: 'cross'
    }
  },
  legend: {
    data: ['收缩压', '舒张压']
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    containLabel: true
  },
  xAxis: {
    type: 'category',
    data: ['06-01', '06-02', '06-03', '06-04', '06-05', '06-06', '06-07']
  },
  yAxis: {
    type: 'value',
    name: 'mmHg',
    min: 40,
    max: 200
  },
  series: [
    {
      name: '收缩压',
      type: 'line',
      data: [120, 118, 125, 122, 130, 125, 128],
      smooth: true,
      itemStyle: { color: '#f56c6c' },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 0,
          y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(245, 108, 108, 0.3)' },
            { offset: 1, color: 'rgba(245, 108, 108, 0.05)' }
          ]
        }
      }
    },
    {
      name: '舒张压',
      type: 'line',
      data: [80, 78, 82, 80, 85, 82, 83],
      smooth: true,
      itemStyle: { color: '#409eff' },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 0,
          y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
          ]
        }
      }
    }
  ]
}))
</script>

<style lang="scss" scoped>
.bp-trend-chart {
  .chart-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;

    .chart-title {
      font-size: 16px;
      font-weight: 500;
      color: $text-primary;
    }
  }

  .chart-legend {
    display: flex;
    justify-content: center;
    gap: 24px;
    margin-top: 16px;

    .legend-item {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 14px;
      color: $text-secondary;

      .legend-dot {
        width: 10px;
        height: 10px;
        border-radius: 50%;

        &.sys {
          background-color: #f56c6c;
        }

        &.dia {
          background-color: #409eff;
        }
      }

      .legend-value {
        font-weight: 500;
        color: $text-primary;
      }
    }
  }
}
</style>
