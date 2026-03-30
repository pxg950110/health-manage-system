<template>
  <div class="disease-types-grid">
    <div
      v-for="type in diseaseTypes"
      :key="type.id"
      class="disease-type-card"
      :style="{ '--type-color': type.color || getDiseaseColor(type.diseaseCode) }"
      @click="emit('select', type)"
    >
      <div class="type-icon" :style="{ background: getIconGradient(type.diseaseCode) }">
        <span class="icon-emoji">{{ getDiseaseEmoji(type.diseaseCode) }}</span>
      </div>
      <div class="type-info">
        <div class="type-name">{{ type.diseaseName }}</div>
        <div class="type-count">
          {{ recordsByType[type.diseaseCode] || 0 }}
          {{ t('specialDisease.patients') }}
        </div>
      </div>
      <el-icon class="type-arrow"><ArrowRight /></el-icon>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useI18n } from 'vue-i18n'
import { ElIcon } from 'element-plus'
import { ArrowRight } from '@element-plus/icons-vue'
import type { SpecialDiseaseType } from '@/api/special-disease'
import { getDiseaseColor, getDiseaseEmoji, getDiseaseConfig } from '../composables/diseaseConfigs'

const props = defineProps<{
  diseaseTypes: SpecialDiseaseType[]
  recordsByType: Record<string, number>
}>()

const emit = defineEmits<{
  select: [type: SpecialDiseaseType]
}>()

const { t } = useI18n()

function getIconGradient(code: string): string {
  const config = getDiseaseConfig(code)
  return config?.gradient || 'linear-gradient(135deg, #3B82F6 0%, #2563EB 100%)'
}
</script>

<style scoped lang="scss">
.disease-types-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
}

.disease-type-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  background: var(--color-bg-elevated);
  border-radius: var(--radius-lg);
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid var(--color-border-light);
  box-shadow: var(--shadow-sm);

  &:hover {
    border-color: var(--type-color);
    box-shadow: var(--shadow-md);

    .type-arrow {
      opacity: 1;
      transform: translateX(4px);
    }
  }
}

.type-icon {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.icon-emoji {
  font-size: 22px;
}

.type-info {
  flex: 1;
  min-width: 0;
}

.type-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.type-count {
  font-size: 12px;
  color: var(--color-text-secondary);
  margin-top: 2px;
}

.type-arrow {
  opacity: 0;
  color: var(--type-color);
  transition: all 0.3s ease;
  flex-shrink: 0;
}

@media (max-width: 1400px) {
  .disease-types-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .disease-types-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
