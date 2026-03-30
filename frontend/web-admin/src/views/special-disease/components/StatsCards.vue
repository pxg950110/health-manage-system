<template>
  <div class="stats-grid">
    <div
      v-for="card in cards"
      :key="card.key"
      class="stat-card"
      :class="card.class"
      @click="emit('click', card.key)"
    >
      <div class="stat-icon" :style="{ background: card.gradient }">
        <el-icon :size="28"><component :is="card.icon" /></el-icon>
      </div>
      <div class="stat-content">
        <div class="stat-value">{{ statistics?.[card.key as keyof SpecialDiseaseStatistics] ?? 0 }}</div>
        <div class="stat-label">{{ t(`specialDisease.stats.${card.key}`) }}</div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElIcon } from 'element-plus'
import { User, DataAnalysis, Warning, Calendar } from '@element-plus/icons-vue'
import type { SpecialDiseaseStatistics } from '@/api/special-disease'

const props = defineProps<{
  statistics: SpecialDiseaseStatistics | null
}>()

const emit = defineEmits<{
  click: [key: string]
}>()

const { t } = useI18n()

const cards = computed(() => [
  {
    key: 'total',
    icon: User,
    gradient: 'linear-gradient(135deg, #3B82F6 0%, #2563EB 100%)',
    class: 'card-blue',
  },
  {
    key: 'active',
    icon: DataAnalysis,
    gradient: 'linear-gradient(135deg, #22C55E 0%, #16A34A 100%)',
    class: 'card-green',
  },
  {
    key: 'highRisk',
    icon: Warning,
    gradient: 'linear-gradient(135deg, #EF4444 0%, #DC2626 100%)',
    class: 'card-red',
  },
  {
    key: 'pendingFollowUp',
    icon: Calendar,
    gradient: 'linear-gradient(135deg, #F59E0B 0%, #D97706 100%)',
    class: 'card-warning',
  },
])
</script>

<style scoped lang="scss">
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 24px;
  background: var(--color-bg-elevated);
  border-radius: var(--radius-xl);
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid var(--color-border-light);
  box-shadow: var(--shadow-sm);

  &:hover {
    transform: translateY(-4px);
    box-shadow: var(--shadow-lg);
    border-color: var(--color-primary);
  }
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  flex-shrink: 0;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text-primary);
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  color: var(--color-text-secondary);
  margin-top: 4px;
}

@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
}
</style>
