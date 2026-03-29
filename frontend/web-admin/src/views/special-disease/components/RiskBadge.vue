<template>
  <span class="risk-badge" :class="`risk-${level}`">
    <span class="risk-dot" :style="{ background: colorMap[level]?.color }"></span>
    <span class="risk-text">{{ colorMap[level]?.label }}</span>
  </span>
</template>

<script setup lang="ts">
const props = defineProps<{
  level: string
}>()

const colorMap: Record<string, { color: string; label: string }> = {
  low: { color: '#67c23a', label: '低危' },
  medium: { color: '#e6a23c', label: '中危' },
  high: { color: '#f56c6c', label: '高危' },
  very_high: { color: '#c45656', label: '极高危' },
}
</script>

<style scoped lang="scss">
.risk-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  line-height: 1;
}

.risk-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  flex-shrink: 0;
}

.risk-text {
  white-space: nowrap;
}

.risk-low {
  color: #67c23a;
}

.risk-medium {
  color: #e6a23c;
}

.risk-high {
  color: #f56c6c;
}

.risk-very_high {
  color: #c45656;
}
</style>
