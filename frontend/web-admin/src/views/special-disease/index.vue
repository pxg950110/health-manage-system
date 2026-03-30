<template>
  <div class="special-disease-dashboard">
    <!-- 页面头部 -->
    <PageHeader
      title="专病管理中心"
      :subtitle="t('specialDisease.subtitle')"
    >
      <template #actions>
        <el-button type="primary" @click="handleCreate">
          <el-icon><Plus /></el-icon>
          {{ t('specialDisease.createRecord') }}
        </el-button>
        <el-button @click="goTypeConfig">
          <el-icon><Setting /></el-icon>
          类型配置
        </el-button>
      </template>
    </PageHeader>

    <!-- 统计卡片 -->
    <StatsCards
      :statistics="statistics"
      @click="handleStatClick"
    />

    <!-- 专病类型快捷入口 -->
    <div class="section-block">
      <h3 class="section-title">{{ t('specialDisease.quickAccess') }}</h3>
      <DiseaseTypeGrid
        :disease-types="diseaseTypes"
        :records-by-type="recordsByType"
        @select="handleTypeSelect"
      />
    </div>

    <!-- 下方两栏：最近活动 + 风险预警摘要 -->
    <div class="bottom-grid">
      <!-- 最近活动 -->
      <el-card shadow="never" class="activity-card">
        <template #header>
          <div class="card-header">
            <span class="card-title">最近活动</span>
            <el-button type="primary" link @click="goRecords">查看全部</el-button>
          </div>
        </template>
        <el-timeline v-if="activityItems.length">
          <el-timeline-item
            v-for="(item, idx) in activityItems"
            :key="idx"
            :timestamp="item.time"
            placement="top"
            :color="item.color"
          >
            <div class="activity-text">{{ item.text }}</div>
          </el-timeline-item>
        </el-timeline>
        <el-empty v-else description="暂无活动记录" :image-size="80" />
      </el-card>

      <!-- 风险预警摘要 -->
      <el-card shadow="never" class="risk-summary-card">
        <template #header>
          <div class="card-header">
            <span class="card-title">风险预警摘要</span>
          </div>
        </template>
        <div class="risk-summary-grid">
          <div class="risk-summary-item risk-item-danger">
            <div class="risk-summary-icon">
              <el-icon :size="28"><Warning /></el-icon>
            </div>
            <div class="risk-summary-value">{{ statistics?.highRisk || 0 }}</div>
            <div class="risk-summary-label">高危患者</div>
          </div>
          <div class="risk-summary-item risk-item-warning">
            <div class="risk-summary-icon">
              <el-icon :size="28"><WarningFilled /></el-icon>
            </div>
            <div class="risk-summary-value">{{ statistics?.worsening || 0 }}</div>
            <div class="risk-summary-label">指标异常</div>
          </div>
          <div class="risk-summary-item risk-item-info">
            <div class="risk-summary-icon">
              <el-icon :size="28"><Clock /></el-icon>
            </div>
            <div class="risk-summary-value">{{ statistics?.pendingFollowUp || 0 }}</div>
            <div class="risk-summary-label">随访即将到期</div>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { Plus, Setting, Warning, WarningFilled, Clock } from '@element-plus/icons-vue'
import PageHeader from '@/components/common/PageHeader.vue'
import StatsCards from './components/StatsCards.vue'
import DiseaseTypeGrid from './components/DiseaseTypeGrid.vue'
import { useSpecialDisease } from './composables/useSpecialDisease'
import { specialDiseaseApi } from '@/api/special-disease'
import type { SpecialDiseaseType } from '@/api/special-disease'

const router = useRouter()
const { t } = useI18n()
const { loading, statistics, diseaseTypes, loadStatistics, loadDiseaseTypes } = useSpecialDisease()

// 加载records用于按病种统计患者数
const allRecords = ref<any[]>([])
const recordsByType = computed(() => {
  const map: Record<string, number> = {}
  for (const r of allRecords.value) {
    const code = r.diseaseCode
    map[code] = (map[code] || 0) + 1
  }
  return map
})

async function loadAllRecords() {
  try {
    const res = await specialDiseaseApi.getRecords({ size: 1000, page: 0 })
    const pageData = res.data ?? res
    allRecords.value = pageData?.content || []
  } catch (e) {
    console.error('Failed to load records for count:', e)
  }
}

// 最近活动：基于统计数据生成摘要
const activityItems = computed(() => {
  const stats = statistics.value
  if (!stats) return []

  const items: { text: string; time: string; color: string }[] = []

  if (stats.total > 0) {
    items.push({
      text: `当前共管理 ${stats.total} 名专病患者`,
      time: '刚刚更新',
      color: '#3B82F6',
    })
  }
  if (stats.highRisk > 0) {
    items.push({
      text: `${stats.highRisk} 名患者处于高危状态，请及时关注`,
      time: '系统提示',
      color: '#EF4444',
    })
  }
  if (stats.pendingFollowUp > 0) {
    items.push({
      text: `${stats.pendingFollowUp} 名患者待随访`,
      time: '系统提示',
      color: '#F59E0B',
    })
  }
  if (stats.worsening > 0) {
    items.push({
      text: `${stats.worsening} 名患者病情进展中`,
      time: '系统提示',
      color: '#EF4444',
    })
  }
  if (stats.controlled > 0) {
    items.push({
      text: `${stats.controlled} 名患者病情已控制`,
      time: '系统提示',
      color: '#22C55E',
    })
  }

  return items
})

// 事件处理
function handleStatClick(key: string) {
  if (key === 'highRisk') {
    router.push({ path: '/special-disease/records', query: { riskLevel: 'high' } })
  } else if (key === 'pendingFollowUp') {
    router.push({ path: '/special-disease/records', query: { status: 'active' } })
  } else {
    router.push('/special-disease/records')
  }
}

function handleTypeSelect(type: SpecialDiseaseType) {
  router.push(`/special-disease/disease/${type.diseaseCode}`)
}

function handleCreate() {
  router.push({ path: '/special-disease/records', query: { action: 'create' } })
}

function goTypeConfig() {
  router.push('/special-disease/types')
}

function goRecords() {
  router.push('/special-disease/records')
}

onMounted(async () => {
  await loadDiseaseTypes()
  loadStatistics()
  loadAllRecords()
})
</script>

<style scoped lang="scss">
.special-disease-dashboard {
  padding: 0;
}

.section-block {
  margin-bottom: 24px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin-bottom: 16px;
}

// 底部两栏布局
.bottom-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-top: 24px;
}

.activity-card,
.risk-summary-card {
  border-radius: var(--radius-lg);
  border: 1px solid var(--color-border-light);
  box-shadow: var(--shadow-sm);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.activity-text {
  font-size: 14px;
  color: var(--color-text-secondary);
  line-height: 1.6;
}

// 风险预警摘要
.risk-summary-grid {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.risk-summary-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 20px;
  border-radius: var(--radius-lg);
  transition: all 0.2s;

  &:hover {
    transform: translateX(4px);
  }
}

.risk-item-danger {
  background: linear-gradient(135deg, rgba(239, 68, 68, 0.1) 0%, rgba(239, 68, 68, 0.05) 100%);
  .risk-summary-icon { color: var(--color-danger); }
  .risk-summary-value { color: var(--color-danger); }
}

.risk-item-warning {
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.1) 0%, rgba(245, 158, 11, 0.05) 100%);
  .risk-summary-icon { color: var(--color-warning); }
  .risk-summary-value { color: var(--color-warning); }
}

.risk-item-info {
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.1) 0%, rgba(59, 130, 246, 0.05) 100%);
  .risk-summary-icon { color: var(--color-primary); }
  .risk-summary-value { color: var(--color-primary); }
}

.risk-summary-icon {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-lg);
  background: rgba(255, 255, 255, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.risk-summary-value {
  font-size: 28px;
  font-weight: 700;
  line-height: 1;
}

.risk-summary-label {
  font-size: 13px;
  color: var(--color-text-secondary);
  margin-top: 4px;
}

// 响应式
@media (max-width: 1200px) {
  .bottom-grid {
    grid-template-columns: 1fr;
  }
}
</style>
