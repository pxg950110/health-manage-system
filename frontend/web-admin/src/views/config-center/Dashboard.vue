<template>
  <div class="config-center-dashboard">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1 class="page-title">{{ $t('configCenter.title') }}</h1>
      <p class="page-subtitle">{{ $t('configCenter.dashboard') }}</p>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card" @click="navigateTo('/config-center/dictionary')">
        <div class="stat-icon dictionary">
          <el-icon><Collection /></el-icon>
        </div>
        <div class="stat-content">
          <span class="stat-value">{{ stats.totalDictionaries }}</span>
          <span class="stat-label">{{ $t('configCenter.stats.totalDictionaries') }}</span>
        </div>
      </div>

      <div class="stat-card" @click="navigateTo('/config-center/guideline')">
        <div class="stat-icon guideline">
          <el-icon><Notebook /></el-icon>
        </div>
        <div class="stat-content">
          <span class="stat-value">{{ stats.totalGuidelines }}</span>
          <span class="stat-label">{{ $t('configCenter.stats.totalGuidelines') }}</span>
        </div>
      </div>

      <div class="stat-card" @click="navigateTo('/config-center/chronic-disease')">
        <div class="stat-icon chronic">
          <el-icon><FirstAidKit /></el-icon>
        </div>
        <div class="stat-content">
          <span class="stat-value">{{ stats.totalChronicDiseases }}</span>
          <span class="stat-label">{{ $t('configCenter.stats.totalChronicDiseases') }}</span>
        </div>
      </div>

      <div class="stat-card">
        <div class="stat-icon pending">
          <el-icon><Clock /></el-icon>
        </div>
        <div class="stat-content">
          <span class="stat-value">{{ stats.pendingReview }}</span>
          <span class="stat-label">{{ $t('configCenter.stats.pendingReview') }}</span>
        </div>
      </div>
    </div>

    <!-- 主要内容区域 -->
    <div class="main-content">
      <!-- 最近更新 -->
      <div class="recent-changes card">
        <div class="card-header">
          <h3 class="card-title">
            <el-icon><Clock /></el-icon>
            {{ $t('configCenter.recentChanges') }}
          </h3>
        </div>
        <div class="card-body">
          <div v-if="recentChanges.length > 0" class="changes-list">
            <div
              v-for="change in recentChanges"
              :key="change.id"
              class="change-item"
            >
              <div class="change-icon" :class="change.action">
                <el-icon v-if="change.action === 'create'"><Plus /></el-icon>
                <el-icon v-else-if="change.action === 'update'"><Edit /></el-icon>
                <el-icon v-else-if="change.action === 'delete'"><Delete /></el-icon>
                <el-icon v-else-if="change.action === 'publish'"><Promotion /></el-icon>
              </div>
              <div class="change-content">
                <div class="change-title">
                  <span class="change-module">{{ $t(change.moduleTitle) }}</span>
                  <span class="change-action">{{ change.actionTitle }}</span>
                </div>
                <div class="change-entity">{{ change.entityName }}</div>
                <div class="change-meta">
                  <span class="change-operator">{{ change.operator }}</span>
                  <span class="change-time">{{ formatTime(change.operatedAt) }}</span>
                </div>
              </div>
            </div>
          </div>
          <el-empty v-else :description="$t('common.noData')" />
        </div>
      </div>

      <!-- 快捷操作 -->
      <div class="quick-actions card">
        <div class="card-header">
          <h3 class="card-title">
            <el-icon><Operation /></el-icon>
            {{ $t('configCenter.quickActions') }}
          </h3>
        </div>
        <div class="card-body">
          <div class="actions-grid">
            <div class="action-item" @click="navigateTo('/config-center/dictionary')">
              <el-icon class="action-icon"><Collection /></el-icon>
              <span class="action-text">{{ $t('configCenter.createDictionary') }}</span>
            </div>
            <div class="action-item" @click="navigateTo('/config-center/guideline')">
              <el-icon class="action-icon"><Notebook /></el-icon>
              <span class="action-text">{{ $t('configCenter.createGuideline') }}</span>
            </div>
            <div class="action-item" @click="navigateTo('/config-center/dictionary')">
              <el-icon class="action-icon"><List /></el-icon>
              <span class="action-text">{{ $t('configCenter.viewAllDictionaries') }}</span>
            </div>
            <div class="action-item" @click="navigateTo('/config-center/guideline')">
              <el-icon class="action-icon"><Document /></el-icon>
              <span class="action-text">{{ $t('configCenter.viewAllGuidelines') }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import {
  Collection,
  Notebook,
  FirstAidKit,
  Clock,
  Plus,
  Edit,
  Delete,
  Promotion,
  Operation,
  List,
  Document
} from '@element-plus/icons-vue'
import { getDashboardStats, getRecentChanges, type DashboardStats, type RecentChange } from '@/api/config-center'

const router = useRouter()
const { t } = useI18n()

const stats = ref<DashboardStats>({
  totalDictionaries: 0,
  totalGuidelines: 0,
  totalChronicDiseases: 0,
  pendingReview: 0
})

const recentChanges = ref<RecentChange[]>([])
const loading = ref(false)

async function loadDashboardData() {
  loading.value = true
  try {
    const [statsData, changesData] = await Promise.all([
      getDashboardStats(),
      getRecentChanges(10)
    ])
    stats.value = statsData
    recentChanges.value = changesData
  } catch (error) {
    console.error('Failed to load dashboard data:', error)
  } finally {
    loading.value = false
  }
}

function navigateTo(path: string) {
  router.push(path)
}

function formatTime(isoString: string): string {
  const date = new Date(isoString)
  const now = new Date()
  const diff = now.getTime() - date.getTime()

  const minutes = Math.floor(diff / (1000 * 60))
  const hours = Math.floor(diff / (1000 * 60 * 60))
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))

  if (minutes < 60) {
    return t('time.justNow')
  } else if (hours < 24) {
    return t('time.hour') + ' ' + hours + ' ' + t('time.ago')
  } else {
    return t('time.day') + ' ' + days + ' ' + t('time.ago')
  }
}

onMounted(loadDashboardData)
</script>

<style scoped lang="scss">
.config-center-dashboard {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.page-header {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.page-subtitle {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin: 0;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 600px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: var(--color-bg-elevated);
  border-radius: 12px;
  border: 1px solid var(--color-border-light);
  cursor: pointer;
  transition: all 0.2s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
  border-color: var(--color-primary-light-5);
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  flex-shrink: 0;
}

.stat-icon.dictionary {
  background: var(--color-primary-light-9);
  color: var(--color-primary);
}

.stat-icon.guideline {
  background: #e8f5e9;
  color: #4caf50;
}

.stat-icon.chronic {
  background: #fff3e0;
  color: #ff9800;
}

.stat-icon.pending {
  background: #fce4ec;
  color: #e91e63;
}

.stat-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text-primary);
  line-height: 1;
}

.stat-label {
  font-size: 13px;
  color: var(--color-text-secondary);
}

.main-content {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
}

@media (max-width: 900px) {
  .main-content {
    grid-template-columns: 1fr;
  }
}

.card {
  background: var(--color-bg-elevated);
  border-radius: 12px;
  border: 1px solid var(--color-border-light);
  overflow: hidden;
}

.card-header {
  padding: 16px 20px;
  border-bottom: 1px solid var(--color-border-light);
}

.card-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.card-body {
  padding: 16px 20px;
}

.changes-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.change-item {
  display: flex;
  gap: 12px;
  padding: 12px;
  background: var(--color-bg-page);
  border-radius: 8px;
  transition: background 0.2s;
}

.change-item:hover {
  background: var(--color-bg-secondary);
}

.change-icon {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  flex-shrink: 0;
}

.change-icon.create {
  background: #e3f2fd;
  color: #1976d2;
}

.change-icon.update {
  background: #fff3e0;
  color: #ff9800;
}

.change-icon.delete {
  background: #ffebee;
  color: #f44336;
}

.change-icon.publish {
  background: #e8f5e9;
  color: #4caf50;
}

.change-content {
  flex: 1;
  min-width: 0;
}

.change-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.change-module {
  font-size: 12px;
  color: var(--color-primary);
  background: var(--color-primary-light-9);
  padding: 2px 8px;
  border-radius: 4px;
}

.change-action {
  font-size: 12px;
  color: var(--color-text-secondary);
}

.change-entity {
  font-size: 14px;
  font-weight: 500;
  color: var(--color-text-primary);
  margin-bottom: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.change-meta {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: var(--color-text-tertiary);
}

.actions-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 20px 16px;
  background: var(--color-bg-page);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  border: 1px solid transparent;
}

.action-item:hover {
  background: var(--color-primary-light-9);
  border-color: var(--color-primary-light-5);
}

.action-icon {
  font-size: 24px;
  color: var(--color-primary);
}

.action-text {
  font-size: 13px;
  color: var(--color-text-primary);
  text-align: center;
}
</style>
