<template>
  <div class="config-dashboard">
    <!-- Header -->
    <div class="dashboard-header">
      <div class="header-left">
        <h1 class="page-title">{{ t('configCenter.dashboardPage.title') }}</h1>
        <p class="page-date">{{ formatDate(new Date()) }}</p>
      </div>
      <div class="header-right">
        <el-button :icon="Refresh" @click="handleRefresh" :loading="loading">
          {{ t('common.refresh') }}
        </el-button>
      </div>
    </div>

    <!-- Statistics Cards -->
    <el-row :gutter="24" class="stats-row" v-loading="loading">
      <el-col :xs="24" :sm="12" :lg="6" v-for="stat in statsCards" :key="stat.key">
        <el-card class="stat-card" :class="`stat-card--${stat.color}`" shadow="hover" @click="handleStatClick(stat)">
          <div class="stat-card__content">
            <div class="stat-card__icon" :style="{ backgroundColor: stat.iconBg }">
              <el-icon :size="28" :color="stat.iconColor">
                <component :is="stat.icon" />
              </el-icon>
            </div>
            <div class="stat-card__info">
              <div class="stat-card__value">{{ stat.value }}</div>
              <div class="stat-card__label">{{ stat.label }}</div>
              <div class="stat-card__trend" v-if="stat.trend">
                <el-icon :size="12">
                  <component :is="stat.trend > 0 ? 'Top' : 'Bottom'" />
                </el-icon>
                <span>{{ stat.trend > 0 ? '+' : '' }}{{ stat.trend }} {{ t('configCenter.dashboardPage.thisMonth') }}</span>
              </div>
              <div class="stat-card__status" v-else-if="stat.status">
                {{ stat.status }}
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- Recent Changes Section -->
    <el-card class="section-card recent-changes-card" shadow="never">
      <template #header>
        <div class="card-header">
          <div class="card-header__left">
            <el-icon :size="20"><Clock /></el-icon>
            <span class="card-title">{{ t('configCenter.dashboardPage.recentChanges') }}</span>
          </div>
          <el-button link type="primary" @click="handleViewAllChanges">
            {{ t('common.more') }}
            <el-icon class="el-icon--right"><ArrowRight /></el-icon>
          </el-button>
        </div>
      </template>
      <div class="recent-changes-list" v-loading="loading">
        <el-empty v-if="recentChanges.length === 0" :description="t('common.noData')" />
        <div
          v-for="change in recentChanges"
          :key="change.id"
          class="change-item"
          @click="handleChangeClick(change)"
        >
          <div class="change-item__type" :class="`change-type--${change.type}`">
            {{ change.typeLabel }}
          </div>
          <div class="change-item__content">
            <div class="change-item__name">
              {{ change.name }}
              <span class="change-item__action">{{ change.actionLabel }}</span>
              <span class="change-item__version" v-if="change.version">{{ change.version }}</span>
            </div>
            <div class="change-item__meta">
              <span class="change-item__user" v-if="change.user">{{ change.user }}</span>
              <span class="change-item__time">{{ change.timeAgo }}</span>
            </div>
          </div>
          <el-icon class="change-item__arrow"><ArrowRight /></el-icon>
        </div>
      </div>
    </el-card>

    <!-- Quick Actions Section -->
    <el-card class="section-card quick-actions-card" shadow="never">
      <template #header>
        <div class="card-header">
          <div class="card-header__left">
            <el-icon :size="20"><Operation /></el-icon>
            <span class="card-title">{{ t('configCenter.dashboardPage.quickActions') }}</span>
          </div>
        </div>
      </template>
      <div class="quick-actions-grid">
        <el-button
          v-for="action in quickActions"
          :key="action.id"
          :type="action.type || 'default'"
          class="quick-action-btn"
          @click="handleQuickAction(action)"
        >
          <el-icon :size="20">
            <component :is="action.icon" />
          </el-icon>
          <span>{{ action.label }}</span>
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import {
  Refresh,
  Clock,
  ArrowRight,
  Operation,
  Collection,
  Document,
  Bell,
  Top,
  Bottom,
  Upload,
  FirstAidKit,
  Checked
} from '@element-plus/icons-vue'
import { configCenterDashboardApi } from '@/api/config-center'
import type { DashboardStats, RecentChange, QuickAction } from '@/api/config-center/types'

const router = useRouter()
const { t } = useI18n()

// State
const loading = ref(false)
const stats = ref<DashboardStats | null>(null)
const recentChanges = ref<RecentChange[]>([])

// Computed stats cards
const statsCards = computed(() => {
  if (!stats.value) return []

  return [
    {
      key: 'dictionary',
      icon: Collection,
      iconColor: '#409EFF',
      iconBg: 'rgba(64, 158, 255, 0.1)',
      color: 'primary',
      value: stats.value.dictionaryCount,
      label: t('configCenter.dashboardPage.stats.dictionaryCount'),
      trend: stats.value.dictionaryChange,
      path: '/config-center/dictionary'
    },
    {
      key: 'guideline',
      icon: Document,
      iconColor: '#67C23A',
      iconBg: 'rgba(103, 194, 58, 0.1)',
      color: 'success',
      value: stats.value.guidelineCount,
      label: t('configCenter.dashboardPage.stats.guidelineCount'),
      trend: stats.value.guidelineChange,
      path: '/config-center/guideline'
    },
    {
      key: 'chronic-disease',
      icon: FirstAidKit,
      iconColor: '#E6A23C',
      iconBg: 'rgba(230, 162, 60, 0.1)',
      color: 'warning',
      value: stats.value.chronicDiseaseCount,
      label: t('configCenter.dashboardPage.stats.chronicDiseaseCount'),
      status: stats.value.chronicDiseaseStatus === 'published'
        ? t('configCenter.dashboardPage.status.published')
        : t('configCenter.dashboardPage.status.draft'),
      path: '/config-center/chronic-disease'
    },
    {
      key: 'pending',
      icon: Bell,
      iconColor: '#F56C6C',
      iconBg: 'rgba(245, 108, 108, 0.1)',
      color: 'danger',
      value: stats.value.pendingReviewCount,
      label: t('configCenter.dashboardPage.stats.pendingReviewCount'),
      status: stats.value.pendingDescription,
      path: '/config-center/settings'
    }
  ]
})

// Quick actions
const quickActions = computed<QuickAction[]>(() => [
  {
    id: 'new-dictionary',
    label: t('configCenter.dashboardPage.actions.newDictionary'),
    icon: Collection,
    path: '/config-center/dictionary?action=create',
    type: 'primary'
  },
  {
    id: 'upload-guideline',
    label: t('configCenter.dashboardPage.actions.uploadGuideline'),
    icon: Upload,
    path: '/config-center/guideline?action=upload',
    type: 'success'
  },
  {
    id: 'config-chronic-disease',
    label: t('configCenter.dashboardPage.actions.configChronicDisease'),
    icon: FirstAidKit,
    path: '/config-center/chronic-disease',
    type: 'warning'
  },
  {
    id: 'view-reviews',
    label: t('configCenter.dashboardPage.actions.viewReviews'),
    icon: Checked,
    path: '/config-center/settings?tab=reviews',
    type: 'info'
  }
])

// Methods
const formatDate = (date: Date): string => {
  const year = date.getFullYear()
  const month = date.getMonth() + 1
  const day = date.getDate()
  const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  const weekday = weekdays[date.getDay()]
  return `${year}年${month}月${day}日 ${weekday}`
}

const fetchData = async () => {
  loading.value = true
  try {
    const [statsData, changesData] = await Promise.all([
      configCenterDashboardApi.getDashboardStats(),
      configCenterDashboardApi.getRecentChanges(8)
    ])
    stats.value = statsData
    recentChanges.value = changesData
  } catch (error) {
    console.error('Failed to fetch dashboard data:', error)
    ElMessage.error(t('common.loadError'))
  } finally {
    loading.value = false
  }
}

const handleRefresh = () => {
  fetchData()
}

type StatCard = typeof statsCards.value[0]
const handleStatClick = (stat: StatCard) => {
  if (stat.path) {
    router.push(stat.path)
  }
}

const handleChangeClick = (change: RecentChange) => {
  const pathMap: Record<string, string> = {
    'dictionary': '/config-center/dictionary',
    'guideline': '/config-center/guideline',
    'chronic-disease': '/config-center/chronic-disease',
    'cdr-model': '/config-center/cdr-model',
    'ai-model': '/config-center/ai-model'
  }
  const path = pathMap[change.type]
  if (path) {
    router.push(path)
  }
}

const handleViewAllChanges = () => {
  // Navigate to a full history page or show a dialog
  ElMessage.info(t('common.comingSoon'))
}

const handleQuickAction = (action: QuickAction) => {
  router.push(action.path)
}

// Lifecycle
onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.config-dashboard {
  padding: 24px;
  background-color: var(--el-bg-color-page, #f5f7fa);
  min-height: 100%;
}

/* Header */
.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 24px;
}

.header-left {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  margin: 0;
}

.page-date {
  font-size: 14px;
  color: var(--el-text-color-secondary);
  margin: 0;
}

.header-right {
  display: flex;
  gap: 12px;
}

/* Statistics Cards */
.stats-row {
  margin-bottom: 24px;
}

.stat-card {
  cursor: pointer;
  transition: all 0.3s ease;
  border-radius: 8px;
}

.stat-card:hover {
  transform: translateY(-4px);
}

.stat-card--primary {
  border-left: 4px solid #409EFF;
}

.stat-card--success {
  border-left: 4px solid #67C23A;
}

.stat-card--warning {
  border-left: 4px solid #E6A23C;
}

.stat-card--danger {
  border-left: 4px solid #F56C6C;
}

.stat-card__content {
  display: flex;
  align-items: flex-start;
  gap: 16px;
}

.stat-card__icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-card__info {
  flex: 1;
  min-width: 0;
}

.stat-card__value {
  font-size: 28px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  line-height: 1.2;
}

.stat-card__label {
  font-size: 14px;
  color: var(--el-text-color-secondary);
  margin-top: 4px;
}

.stat-card__trend {
  font-size: 12px;
  color: #67C23A;
  display: flex;
  align-items: center;
  gap: 4px;
  margin-top: 8px;
}

.stat-card__status {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  margin-top: 8px;
}

/* Section Cards */
.section-card {
  margin-bottom: 24px;
  border-radius: 8px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header__left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

/* Recent Changes */
.recent-changes-list {
  display: flex;
  flex-direction: column;
}

.change-item {
  display: flex;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid var(--el-border-color-lighter);
  cursor: pointer;
  transition: background-color 0.2s ease;
}

.change-item:last-child {
  border-bottom: none;
}

.change-item:hover {
  background-color: var(--el-fill-color-light);
  margin: 0 -20px;
  padding: 12px 20px;
}

.change-item__type {
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 4px;
  flex-shrink: 0;
  margin-right: 12px;
}

.change-type--dictionary {
  background-color: rgba(64, 158, 255, 0.1);
  color: #409EFF;
}

.change-type--guideline {
  background-color: rgba(103, 194, 58, 0.1);
  color: #67C23A;
}

.change-type--chronic-disease {
  background-color: rgba(230, 162, 60, 0.1);
  color: #E6A23C;
}

.change-type--cdr-model {
  background-color: rgba(144, 147, 153, 0.1);
  color: #909399;
}

.change-type--ai-model {
  background-color: rgba(168, 85, 247, 0.1);
  color: #A855F7;
}

.change-item__content {
  flex: 1;
  min-width: 0;
}

.change-item__name {
  font-size: 14px;
  color: var(--el-text-color-primary);
  display: flex;
  align-items: center;
  gap: 6px;
  flex-wrap: wrap;
}

.change-item__action {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.change-item__version {
  font-size: 12px;
  color: #409EFF;
  background-color: rgba(64, 158, 255, 0.1);
  padding: 1px 6px;
  border-radius: 3px;
}

.change-item__meta {
  font-size: 12px;
  color: var(--el-text-color-placeholder);
  margin-top: 4px;
  display: flex;
  gap: 12px;
}

.change-item__arrow {
  color: var(--el-text-color-placeholder);
  flex-shrink: 0;
}

/* Quick Actions */
.quick-actions-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(160px, 1fr));
  gap: 16px;
}

.quick-action-btn {
  height: auto;
  padding: 16px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  border-radius: 8px;
}

.quick-action-btn span {
  font-size: 14px;
}

/* Responsive */
@media (max-width: 768px) {
  .config-dashboard {
    padding: 16px;
  }

  .dashboard-header {
    flex-direction: column;
    gap: 16px;
  }

  .header-right {
    width: 100%;
  }

  .header-right .el-button {
    flex: 1;
  }

  .stat-card__value {
    font-size: 24px;
  }

  .quick-actions-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
