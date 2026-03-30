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
  low: { color: '#22C55E', label: '低危' },
  medium: { color: '#F59E0B', label: '中危' },
  high: { color: '#EF4444', label: '高危' },
  very_high: { color: '#DC2626', label: '极高危' },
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
  color: #22C55E;
}

.risk-medium {
  color: #F59E0B;
}

.risk-high {
  color: #EF4444;
}

.risk-very_high {
  color: #DC2626;
}
</style>
