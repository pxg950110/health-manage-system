<template>
  <div class="health-metric-card" :class="`card-${type}`" @click="$emit('click')">
    <div class="card-header">
      <div class="metric-icon">
        <el-icon :size="24"><component :is="icon" /></el-icon>
      </div>
      <div class="metric-info">
        <div class="metric-value">
          <span class="value">{{ displayValue }}</span>
          <span v-if="unit" class="unit">{{ unit }}</span>
        </div>
        <div class="metric-label">{{ label }}</div>
      </div>
    </div>
    <div v-if="trend !== undefined" class="card-footer">
      <span class="trend" :class="trendClass">
        <el-icon><component :is="trendIcon" /></el-icon>
        <span>{{ Math.abs(trend) }}%</span>
      </span>
      <span class="trend-label">{{ trendLabel }}</span>
    </div>
    <div v-if="status" class="card-status">
      <el-tag :type="statusType" size="small">{{ status }}</el-tag>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { ArrowUp, ArrowDown, Minus } from '@element-plus/icons-vue'

interface Props {
  label: string
  value: number | string
  unit?: string
  icon: any
  type?: 'blood-pressure' | 'blood-sugar' | 'heart-rate' | 'weight' | 'temperature' | 'default'
  trend?: number // 正数上升，负数下降
  status?: string
  statusType?: 'success' | 'warning' | 'danger' | 'info'
  precision?: number
}

const props = withDefaults(defineProps<Props>(), {
  type: 'default',
  precision: 1
})

const emit = defineEmits<{
  click: []
}>()

const displayValue = computed(() => {
  if (typeof props.value === 'number') {
    return props.value.toFixed(props.precision)
  }
  return props.value
})

const trendClass = computed(() => {
  if (props.trend === undefined) return ''
  if (props.trend > 0) return 'trend-up'
  if (props.trend < 0) return 'trend-down'
  return 'trend-stable'
})

const trendIcon = computed(() => {
  if (props.trend === undefined) return Minus
  if (props.trend > 0) return ArrowUp
  if (props.trend < 0) return ArrowDown
  return Minus
})

const trendLabel = computed(() => {
  if (props.trend === undefined) return ''
  if (props.trend > 0) return '较上期'
  if (props.trend < 0) return '较上期'
  return '持平'
})
</script>

<style scoped>
.health-metric-card {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.health-metric-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
  transform: translateY(-2px);
}

.card-header {
  display: flex;
  gap: 12px;
}

.metric-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.card-blood-pressure .metric-icon {
  background: linear-gradient(135deg, #eb3349 0%, #f45c43 100%);
}

.card-blood-sugar .metric-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.card-heart-rate .metric-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.card-weight .metric-icon {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
}

.card-temperature .metric-icon {
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
  color: #333;
}

.card-default .metric-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.metric-info {
  flex: 1;
}

.metric-value {
  display: flex;
  align-items: baseline;
  gap: 2px;
  margin-bottom: 2px;
}

.metric-value .value {
  font-size: 24px;
  font-weight: 700;
  color: #303133;
}

.metric-value .unit {
  font-size: 12px;
  color: #909399;
  margin-left: 2px;
}

.metric-label {
  font-size: 13px;
  color: #909399;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #EBEEF5;
}

.trend {
  display: flex;
  align-items: center;
  gap: 2px;
  font-size: 12px;
  font-weight: 500;
}

.trend-up {
  color: #67C23A;
}

.trend-down {
  color: #F56C6C;
}

.trend-stable {
  color: #909399;
}

.trend-label {
  font-size: 12px;
  color: #909399;
}

.card-status {
  margin-top: 8px;
}
</style>
