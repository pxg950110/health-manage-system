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
    gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    class: 'card-purple',
  },
  {
    key: 'active',
    icon: DataAnalysis,
    gradient: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
    class: 'card-pink',
  },
  {
    key: 'highRisk',
    icon: Warning,
    gradient: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)',
    class: 'card-red',
  },
  {
    key: 'pendingFollowUp',
    icon: Calendar,
    gradient: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
    class: 'card-blue',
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
  background: var(--el-bg-color);
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid var(--el-border-color-light);

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 12px 24px rgba(0, 0, 0, 0.1);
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

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--el-text-color-primary);
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  color: var(--el-text-color-secondary);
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
