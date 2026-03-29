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
    low: '#67c23a',
    medium: '#e6a23c',
    high: '#f56c6c',
  }
  return map[level || ''] || '#909399'
}
</script>

<style scoped lang="scss">
.assessment-timeline {
  padding: 8px 0;
}

.timeline-content {
  background: var(--el-bg-color);
  border-radius: 8px;
  padding: 12px 16px;
  border: 1px solid var(--el-border-color-lighter);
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
  color: var(--el-text-color-primary);
}

.timeline-score {
  font-size: 13px;
  color: var(--el-text-color-regular);
  margin-bottom: 6px;
}

.timeline-recommendations {
  font-size: 13px;
  color: var(--el-text-color-secondary);
  line-height: 1.6;
}
</style>
