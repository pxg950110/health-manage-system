<template>
  <div class="risk-score" :class="riskClass">
    <div class="score-container">
      <span class="score-value">{{ displayScore }}</span>
      <span class="score-unit">分</span>
    </div>
    <div v-if="showLabel" class="risk-label">{{ riskLabel }}</div>
    <div v-if="showDescription" class="risk-description">{{ riskDescription }}</div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface Props {
  score: number
  maxScore?: number
  showLabel?: boolean
  showDescription?: boolean
  customThresholds?: {
    high?: number
    medium?: number
  }
}

const props = withDefaults(defineProps<Props>(), {
  maxScore: 100,
  showLabel: true,
  showDescription: false
})

// 风险等级计算
const riskLevel = computed<'high' | 'medium' | 'low'>(() => {
  const highThreshold = props.customThresholds?.high ?? 70
  const mediumThreshold = props.customThresholds?.medium ?? 40

  if (props.score >= highThreshold) return 'high'
  if (props.score >= mediumThreshold) return 'medium'
  return 'low'
})

// 风险类名
const riskClass = computed(() => `risk-${riskLevel.value}`)

// 显示分数
const displayScore = computed(() => {
  return props.score.toFixed(1)
})

// 风险标签
const riskLabel = computed(() => {
  const labels = {
    high: '高风险',
    medium: '中风险',
    low: '低风险'
  }
  return labels[riskLevel.value]
})

// 风险描述
const riskDescription = computed(() => {
  const descriptions = {
    high: '需要立即干预',
    medium: '需要关注',
    low: '风险可控'
  }
  return descriptions[riskLevel.value]
})
</script>

<style scoped>
.risk-score {
  display: inline-flex;
  flex-direction: column;
  align-items: center;
  padding: 8px 16px;
  border-radius: 8px;
  font-weight: 500;
}

.score-container {
  display: flex;
  align-items: baseline;
  gap: 2px;
}

.score-value {
  font-size: 28px;
  font-weight: 700;
  line-height: 1;
}

.score-unit {
  font-size: 12px;
  opacity: 0.8;
}

.risk-label {
  font-size: 14px;
  margin-top: 4px;
}

.risk-description {
  font-size: 12px;
  opacity: 0.8;
  margin-top: 2px;
}

/* 高风险样式 */
.risk-high {
  background: linear-gradient(135deg, #fee 0%, #fde8e8 100%);
  color: #f56c6c;
  border: 1px solid #fbc4c4;
}

.risk-high .score-value {
  color: #f56c6c;
}

/* 中风险样式 */
.risk-medium {
  background: linear-gradient(135deg, #fef9e7 0%, #fef3cd 100%);
  color: #e6a23c;
  border: 1px solid #f5dab1;
}

.risk-medium .score-value {
  color: #e6a23c;
}

/* 低风险样式 */
.risk-low {
  background: linear-gradient(135deg, #f0f9ff 0%, #e1f3d8 100%);
  color: #67c23a;
  border: 1px solid #c2e7b0;
}

.risk-low .score-value {
  color: #67c23a;
}

/* 紧凑模式（用于表格等场景） */
.risk-score.compact {
  flex-direction: row;
  padding: 4px 8px;
  gap: 8px;
}

.risk-score.compact .score-value {
  font-size: 18px;
}

.risk-score.compact .risk-label {
  font-size: 12px;
  margin-top: 0;
}
</style>
