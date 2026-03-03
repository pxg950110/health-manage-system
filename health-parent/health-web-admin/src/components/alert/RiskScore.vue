<template>
  <div class="risk-score" :class="`risk-score--${level}`">
    <v-chart :option="chartOption" style="height: 100%; width: 100%" />
    <div class="score-display">
      <div class="score-value">{{ score }}</div>
      <div class="score-label">健康评分</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import VChart from 'vue-echarts'
import { use } from 'echarts/core'
import { RadarChart } from 'echarts/charts'
import { CanvasRenderer } from 'echarts/renderers'

use([RadarChart, CanvasRenderer])

interface Props {
  score: number
  dimensions: {
    bp: number
    glucose: number
    heartRate: number
    weight: number
    medication: number
    exercise: number
  }
}

const props = defineProps<Props>()

const level = computed(() => {
  if (props.score >= 80) return 'good'
  if (props.score >= 60) return 'medium'
  return 'poor'
})

const chartOption = computed(() => ({
  radar: {
    indicator: [
      { name: '血压', max: 100 },
      { name: '血糖', max: 100 },
      { name: '心率', max: 100 },
      { name: '体重', max: 100 },
      { name: '用药', max: 100 },
      { name: '运动', max: 100 }
    ],
    splitArea: {
      areaStyle: {
        color: ['rgba(64, 158, 255, 0.05)', 'rgba(64, 158, 255, 0.1)']
      }
    },
    axisLine: {
      lineStyle: {
        color: 'rgba(64, 158, 255, 0.2)'
      }
    },
    splitLine: {
      lineStyle: {
        color: 'rgba(64, 158, 255, 0.2)'
      }
    }
  },
  series: [
    {
      type: 'radar',
      data: [
        {
          value: [
            props.dimensions.bp,
            props.dimensions.glucose,
            props.dimensions.heartRate,
            props.dimensions.weight,
            props.dimensions.medication,
            props.dimensions.exercise
          ],
          name: '健康指标',
          areaStyle: {
            color: {
              type: 'linear',
              x: 0,
              y: 0,
              x2: 0,
              y2: 1,
              colorStops: [
                { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
                { offset: 1, color: 'rgba(64, 158, 255, 0.1)' }
              ]
            }
          },
          itemStyle: {
            color: '#409eff'
          },
          lineStyle: {
            color: '#409eff',
            width: 2
          }
        }
      ]
    }
  ]
}))
</script>

<style lang="scss" scoped>
.risk-score {
  position: relative;
  width: 280px;
  height: 280px;

  &--good {
    :deep(.score-value) {
      color: $success-color;
    }
  }

  &--medium {
    :deep(.score-value) {
      color: $warning-color;
    }
  }

  &--poor {
    :deep(.score-value) {
      color: $danger-color;
    }
  }

  .score-display {
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    text-align: center;

    .score-value {
      font-size: 48px;
      font-weight: bold;
      line-height: 1;
    }

    .score-label {
      font-size: 14px;
      color: $text-secondary;
      margin-top: 8px;
    }
  }
}
</style>
