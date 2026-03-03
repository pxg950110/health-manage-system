<template>
  <div class="medication-compliance">
    <div class="compliance-header">
      <span class="compliance-title">用药依从性</span>
      <span class="compliance-rate">{{ rate }}%</span>
    </div>
    <div class="compliance-circle">
      <svg :width="size" :height="size" viewBox="0 0 100 100">
        <!-- 背景圆 -->
        <circle
          cx="50"
          cy="50"
          :r="radius"
          fill="none"
          stroke="#f0f0f0"
          :stroke-width="strokeWidth"
        />
        <!-- 进度圆 -->
        <circle
          cx="50"
          cy="50"
          :r="radius"
          fill="none"
          :stroke="color"
          :stroke-width="strokeWidth"
          stroke-linecap="round"
          :stroke-dasharray="circumference"
          :stroke-dashoffset="dashOffset"
          transform="rotate(-90 50 50)"
          class="progress-circle"
        />
      </svg>
      <div class="compliance-center">
        <el-icon :size="32" :color="color"><component :is="icon" /></el-icon>
      </div>
    </div>
    <div class="compliance-detail">
      <div class="detail-item">
        <span class="detail-label">已服用</span>
        <span class="detail-value">{{ taken }}次</span>
      </div>
      <div class="detail-item">
        <span class="detail-label">应服用</span>
        <span class="detail-value">{{ total }}次</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { CircleCheck, CircleClose, Warning } from '@element-plus/icons-vue'

interface Props {
  taken: number
  total: number
  size?: number
  strokeWidth?: number
}

const props = withDefaults(defineProps<Props>(), {
  size: 120,
  strokeWidth: 8
})

const rate = computed(() => {
  if (props.total === 0) return 0
  return Math.round((props.taken / props.total) * 100)
})

const radius = computed(() => (props.size - props.strokeWidth) / 2)
const circumference = computed(() => 2 * Math.PI * radius.value)
const dashOffset = computed(() => circumference.value * (1 - rate.value / 100))

const color = computed(() => {
  if (rate.value >= 80) return '#67c23a'
  if (rate.value >= 60) return '#e6a23c'
  return '#f56c6c'
})

const icon = computed(() => {
  if (rate.value >= 80) return CircleCheck
  if (rate.value >= 60) return Warning
  return CircleClose
})
</script>

<style lang="scss" scoped>
.medication-compliance {
  .compliance-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;

    .compliance-title {
      font-size: 14px;
      color: $text-secondary;
    }

    .compliance-rate {
      font-size: 20px;
      font-weight: bold;
      color: $text-primary;
    }
  }

  .compliance-circle {
    position: relative;
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 16px;

    .progress-circle {
      transition: stroke-dashoffset 0.5s ease;
    }

    .compliance-center {
      position: absolute;
      top: 50%;
      left: 50%;
      transform: translate(-50%, -50%);
    }
  }

  .compliance-detail {
    display: flex;
    justify-content: space-around;

    .detail-item {
      text-align: center;

      .detail-label {
        font-size: 12px;
        color: $text-secondary;
      }

      .detail-value {
        font-size: 16px;
        font-weight: 500;
        color: $text-primary;
      }
    }
  }
}
</style>
