<template>
  <div class="health-metric-card">
    <div class="metric-icon" :style="{ backgroundColor: color }">
      <el-icon :size="24"><component :is="icon" /></el-icon>
    </div>
    <div class="metric-content">
      <div class="metric-label">{{ label }}</div>
      <div class="metric-value">{{ value }}</div>
      <div class="metric-unit">{{ unit }}</div>
    </div>
    <div v-if="trend !== undefined" class="metric-trend" :class="trend > 0 ? 'up' : 'down'">
      <el-icon><component :is="trend > 0 ? 'CaretTop' : 'CaretBottom'" /></el-icon>
      <span>{{ Math.abs(trend) }}%</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { CaretTop, CaretBottom } from '@element-plus/icons-vue'

interface Props {
  label: string
  value: string | number
  unit: string
  icon: any
  color: string
  trend?: number
}

defineProps<Props>()
</script>

<style lang="scss" scoped>
.health-metric-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background-color: #fff;
  border-radius: $border-radius-base;
  box-shadow: $box-shadow-base;
  transition: all 0.3s;

  &:hover {
    box-shadow: $box-shadow-light;
    transform: translateY(-2px);
  }

  .metric-icon {
    width: 56px;
    height: 56px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: $border-radius-base;
    color: $primary-color;
  }

  .metric-content {
    flex: 1;

    .metric-label {
      font-size: 14px;
      color: $text-secondary;
      margin-bottom: 4px;
    }

    .metric-value {
      font-size: 24px;
      font-weight: bold;
      color: $text-primary;
    }

    .metric-unit {
      font-size: 12px;
      color: $text-placeholder;
      margin-left: 4px;
    }
  }

  .metric-trend {
    display: flex;
    align-items: center;
    gap: 4px;
    font-size: 14px;
    font-weight: 500;

    &.up {
      color: $success-color;
    }

    &.down {
      color: $danger-color;
    }
  }
}
</style>
