<template>
  <div class="statistics-cards-widget">
    <div class="stats-grid">
      <div class="stat-card total">
        <div class="stat-icon">
          <el-icon><User /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.totalPatients }}</div>
          <div class="stat-label">在管患者</div>
        </div>
        <div class="stat-trend up">
          <el-icon><Top /></el-icon>
          <span>{{ stats.totalTrend }}%</span>
        </div>
      </div>

      <div class="stat-card new">
        <div class="stat-icon">
          <el-icon><Plus /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.newPatients }}</div>
          <div class="stat-label">本月新增</div>
        </div>
        <div class="stat-trend" :class="stats.newTrend >= 0 ? 'up' : 'down'">
          <el-icon><component :is="stats.newTrend >= 0 ? 'Top' : 'Bottom'" /></el-icon>
          <span>{{ Math.abs(stats.newTrend) }}%</span>
        </div>
      </div>

      <div class="stat-card high-risk">
        <div class="stat-icon">
          <el-icon><Warning /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.highRiskPatients }}</div>
          <div class="stat-label">高危患者</div>
        </div>
        <div class="stat-badge danger">
          {{ stats.highRiskPercent }}%
        </div>
      </div>

      <div class="stat-card pending">
        <div class="stat-icon">
          <el-icon><Clock /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.pendingFollowUp }}</div>
          <div class="stat-label">待随访</div>
        </div>
        <div class="stat-badge warning">
          需处理
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { User, Plus, Warning, Clock, Top, Bottom } from '@element-plus/icons-vue'

interface Stats {
  totalPatients: number
  totalTrend: number
  newPatients: number
  newTrend: number
  highRiskPatients: number
  highRiskPercent: number
  pendingFollowUp: number
}

const props = defineProps<{
  diseaseType?: string
  config?: Record<string, any>
}>()

const stats = ref<Stats>({
  totalPatients: 256,
  totalTrend: 12,
  newPatients: 18,
  newTrend: 8,
  highRiskPatients: 23,
  highRiskPercent: 9,
  pendingFollowUp: 15
})

onMounted(async () => {
  // TODO: Load actual statistics from API based on diseaseType
})
</script>

<style scoped lang="scss">
.statistics-cards-widget {
  --disease-color: var(--disease-copd);
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;

  @media (max-width: 1200px) {
    grid-template-columns: repeat(2, 1fr);
  }

  @media (max-width: 600px) {
    grid-template-columns: 1fr;
  }
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 24px;
  background: var(--color-bg-elevated);
  border: 1px solid var(--color-border-light);
  border-radius: var(--radius-lg);
  transition: all var(--transition-base);

  &:hover {
    transform: translateY(-2px);
    box-shadow: var(--shadow-md);
  }

  &.total {
    border-left: 4px solid var(--color-primary);

    .stat-icon { background: var(--color-primary-bg); color: var(--color-primary); }
  }

  &.new {
    border-left: 4px solid var(--color-info);

    .stat-icon { background: rgba(59, 130, 246, 0.1); color: var(--color-info); }
  }

  &.high-risk {
    border-left: 4px solid var(--color-danger);

    .stat-icon { background: rgba(239, 68, 68, 0.1); color: var(--color-danger); }
  }

  &.pending {
    border-left: 4px solid var(--color-warning);

    .stat-icon { background: rgba(245, 158, 11, 0.1); color: var(--color-warning); }
  }
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;

  .el-icon {
    font-size: 24px;
  }
}

.stat-content {
  flex: 1;
  min-width: 0;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text-primary);
  line-height: 1;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 13px;
  color: var(--color-text-secondary);
}

.stat-trend {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  font-weight: 600;
  padding: 4px 8px;
  border-radius: 4px;

  &.up {
    color: var(--color-success);
    background: rgba(16, 185, 129, 0.1);
  }

  &.down {
    color: var(--color-danger);
    background: rgba(239, 68, 68, 0.1);
  }

  .el-icon {
    font-size: 14px;
  }
}

.stat-badge {
  font-size: 12px;
  font-weight: 600;
  padding: 4px 10px;
  border-radius: 12px;

  &.danger {
    color: var(--color-danger);
    background: rgba(239, 68, 68, 0.1);
  }

  &.warning {
    color: var(--color-warning);
    background: rgba(245, 158, 11, 0.1);
  }
}
</style>
