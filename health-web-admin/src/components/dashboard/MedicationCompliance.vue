<template>
  <div class="medication-compliance">
    <div class="compliance-ring">
      <svg :width="size" :height="size" viewBox="0 0 100 100">
        <!-- 背景圆环 -->
        <circle
          cx="50"
          cy="50"
          :r="radius"
          fill="none"
          :stroke="backgroundColor"
          :stroke-width="strokeWidth"
        />
        <!-- 进度圆环 -->
        <circle
          cx="50"
          cy="50"
          :r="radius"
          fill="none"
          :stroke="strokeColor"
          :stroke-width="strokeWidth"
          stroke-linecap="round"
          :stroke-dasharray="circumference"
          :stroke-dashoffset="dashOffset"
          transform="rotate(-90 50 50)"
          class="progress-circle"
        />
      </svg>
      <div class="compliance-content">
        <div class="compliance-value" :style="{ color: strokeColor }">
          {{ percentage }}%
        </div>
        <div class="compliance-label">{{ label }}</div>
      </div>
    </div>
    <div v-if="showLegend" class="compliance-legend">
      <div class="legend-item">
        <span class="legend-dot" :style="{ backgroundColor: getColor('good') }"></span>
        <span class="legend-text">优 (≥80%)</span>
      </div>
      <div class="legend-item">
        <span class="legend-dot" :style="{ backgroundColor: getColor('fair') }"></span>
        <span class="legend-text">良 (60-79%)</span>
      </div>
      <div class="legend-item">
        <span class="legend-dot" :style="{ backgroundColor: getColor('poor') }"></span>
        <span class="legend-text">差 (&lt;60%)</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface Props {
  percentage: number
  label?: string
  size?: number
  strokeWidth?: number
  showLegend?: boolean
  customColors?: {
    good: string
    fair: string
    poor: string
  }
}

const props = withDefaults(defineProps<Props>(), {
  label: '依从性',
  size: 120,
  strokeWidth: 8,
  showLegend: true
})

const radius = 40
const circumference = 2 * Math.PI * radius

const dashOffset = computed(() => {
  const progress = Math.max(0, Math.min(100, props.percentage))
  return circumference * (1 - progress / 100)
})

const backgroundColor = '#EBEEF5'

const strokeColor = computed(() => {
  return getColorByLevel(props.percentage)
})

function getColorByLevel(value: number): string {
  if (value >= 80) return props.customColors?.good || '#67C23A'
  if (value >= 60) return props.customColors?.fair || '#E6A23C'
  return props.customColors?.poor || '#F56C6C'
}

function getColor(level: 'good' | 'fair' | 'poor'): string {
  return props.customColors?.[level] || getColorByLevel(level === 'good' ? 90 : level === 'fair' ? 70 : 40)
}
</script>

<style scoped>
.medication-compliance {
  display: inline-flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

.compliance-ring {
  position: relative;
}

.compliance-content {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
}

.compliance-value {
  font-size: 24px;
  font-weight: 700;
  line-height: 1;
}

.compliance-label {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.progress-circle {
  transition: stroke-dashoffset 0.6s ease;
}

.compliance-legend {
  display: flex;
  gap: 12px;
  font-size: 12px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.legend-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.legend-text {
  color: #606266;
}
</style>
