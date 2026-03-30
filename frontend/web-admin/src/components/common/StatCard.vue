<template>
  <div class="stat-card" :class="[`stat-card--${colorType}`]">
    <div class="stat-icon" :style="{ backgroundColor: iconBgColor }">
      <el-icon :size="28">
        <component :is="icon" />
      </el-icon>
    </div>
    <div class="stat-content">
      <div class="stat-value">{{ formattedValue }}</div>
      <div class="stat-label">{{ label }}</div>
    </div>
    <div v-if="trend !== undefined" class="stat-trend" :class="trendClass">
      <el-icon><component :is="trendIcon" /></el-icon>
      <span>{{ Math.abs(trend) }}%</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { TrendCharts, CaretTop, CaretBottom, Minus } from '@element-plus/icons-vue'

const props = withDefaults(defineProps<{
  value: number | string
  label: string
  icon: any
  colorType?: 'primary' | 'info' | 'warning' | 'success' | 'danger'
  bgColor?: string
  iconBgColor?: string
  trend?: number
  format?: 'number' | 'currency' | 'percent'
}>(), {
  colorType: 'primary'
})

const formattedValue = computed(() => {
  if (typeof props.value === 'string') return props.value
  
  switch (props.format) {
    case 'currency':
      return `¥${props.value.toLocaleString()}`
    case 'percent':
      return `${props.value}%`
    default:
      return props.value.toLocaleString()
  }
})

const trendClass = computed(() => {
  if (props.trend === undefined || props.trend === 0) return 'neutral'
  return props.trend > 0 ? 'up' : 'down'
})

const trendIcon = computed(() => {
  if (props.trend === undefined || props.trend === 0) return Minus
  return props.trend > 0 ? CaretTop : CaretBottom
})
</script>

<style scoped>
.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  border-radius: 12px;
  background: var(--color-bg-elevated);
  border: 1px solid var(--color-border-light);
  box-shadow: var(--shadow-sm);
  border-left: 4px solid var(--color-primary);
  position: relative;
  overflow: hidden;
  transition: box-shadow var(--transition-base), transform var(--transition-base);
}

.stat-card:hover {
  box-shadow: var(--shadow-md);
  transform: translateY(-2px);
}

/* Color variants */
.stat-card--primary {
  border-left-color: var(--color-primary);
}
.stat-card--info {
  border-left-color: var(--color-info);
}
.stat-card--warning {
  border-left-color: var(--color-warning);
}
.stat-card--success {
  border-left-color: var(--color-success);
}
.stat-card--danger {
  border-left-color: var(--color-danger);
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-primary-bg);
  color: var(--color-primary);
  margin-right: 16px;
  flex-shrink: 0;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-family: 'Space Grotesk', 'Inter', sans-serif;
  font-size: 28px;
  font-weight: 700;
  line-height: 1.2;
  color: var(--color-text-primary);
}

.stat-label {
  font-size: 12px;
  color: var(--color-text-tertiary);
  margin-top: 4px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.stat-trend {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  font-weight: 600;
  padding: 4px 10px;
  border-radius: 6px;
  background: var(--color-bg-secondary);
}

.stat-trend.up {
  color: var(--color-success);
}

.stat-trend.down {
  color: var(--color-danger);
}

.stat-trend.neutral {
  color: var(--color-text-tertiary);
}
</style>
