<template>
  <div class="assessment-timeline">
    <el-empty v-if="!assessments.length" :description="t('specialDisease.noAssessments')" />

    <el-timeline v-else>
      <el-timeline-item
        v-for="item in assessments"
        :key="item.id"
        :timestamp="item.assessmentDate"
        :color="timelineColor(item.riskLevel)"
        placement="top"
      >
        <div class="timeline-content">
          <div class="timeline-header">
            <span class="assessment-type">{{ item.assessmentType || t('specialDisease.assessment') }}</span>
            <RiskBadge :level="item.riskLevel || 'low'" />
          </div>

          <div v-if="item.totalScore !== undefined && item.totalScore !== null" class="timeline-score">
            {{ t('specialDisease.totalScore') }}: {{ item.totalScore }}
          </div>

          <div v-if="item.recommendations" class="timeline-recommendations">
            {{ item.recommendations }}
          </div>
        </div>
      </el-timeline-item>
    </el-timeline>
  </div>
</template>

<script setup lang="ts">
import { useI18n } from 'vue-i18n'
import { ElTimeline, ElTimelineItem, ElEmpty } from 'element-plus'
import type { SpecialDiseaseAssessment } from '@/api/special-disease'
import RiskBadge from './RiskBadge.vue'

const props = defineProps<{
  assessments: SpecialDiseaseAssessment[]
}>()

const { t } = useI18n()

function timelineColor(level?: string): string {
  const map: Record<string, string> = {
    low: '#22C55E',
    medium: '#F59E0B',
    high: '#EF4444',
  }
  return map[level || ''] || '#9CA3AF'
}
</script>

<style scoped lang="scss">
.assessment-timeline {
  padding: 8px 0;
}

.timeline-content {
  background: var(--color-bg-elevated);
  border-radius: var(--radius-md);
  padding: 12px 16px;
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.timeline-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.assessment-type {
  font-size: 15px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.timeline-score {
  font-size: 13px;
  color: var(--color-text-secondary);
  margin-bottom: 6px;
}

.timeline-recommendations {
  font-size: 13px;
  color: var(--color-text-secondary);
  line-height: 1.6;
}
</style>
