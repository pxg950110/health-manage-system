<template>
  <div class="dashboard">
    <div class="welcome-section">
      <div class="welcome-content">
        <h1 class="welcome-title">{{ $t('dashboard.welcome', { name: authStore.user?.username || 'User' }) }}</h1>
        <p class="welcome-subtitle">{{ $t('dashboard.overview') }}</p>
      </div>
      <div class="quick-actions">
        <button class="action-btn primary" @click="$router.push('/questionnaires')">
          <el-icon><Document /></el-icon>
          <span>{{ $t('questionnaire.fillQuestionnaire') }}</span>
        </button>
        <button class="action-btn success" @click="$router.push('/health-records')">
          <el-icon><Plus /></el-icon>
          <span>{{ $t('health.addRecord') }}</span>
        </button>
        <button class="action-btn warning" @click="$router.push('/ai-analysis')">
          <el-icon><MagicStick /></el-icon>
          <span>{{ $t('ai.aiAnalysis') }}</span>
        </button>
      </div>
    </div>

    <div class="stats-grid">
      <div class="stat-card" v-for="(stat, index) in statsCards" :key="index" :class="stat.class">
        <div class="stat-icon-wrapper">
          <el-icon class="stat-icon"><component :is="stat.icon" /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stat.value }}</div>
          <div class="stat-label">{{ $t(stat.label) }}</div>
        </div>
        <div class="stat-trend" v-if="stat.trend">
          <el-icon :class="stat.trend > 0 ? 'up' : 'down'">
            <component :is="stat.trend > 0 ? 'Top' : 'Bottom'" />
          </el-icon>
          <span>{{ Math.abs(stat.trend) }}%</span>
        </div>
      </div>
    </div>

    <div class="content-grid">
      <div class="content-card recommendations-card">
        <div class="card-header">
          <h3>{{ $t('dashboard.recommendations') }}</h3>
          <el-icon class="header-icon"><TrendCharts /></el-icon>
        </div>
        <div class="recommendations-list">
          <div class="recommendation-item" v-for="(rec, index) in recommendations" :key="index">
            <div class="rec-icon" :class="rec.type">
              <el-icon><component :is="rec.icon" /></el-icon>
            </div>
            <div class="rec-content">
              <div class="rec-title">{{ rec.title }}</div>
              <div class="rec-desc">{{ rec.description }}</div>
            </div>
            <button class="rec-action">
              <el-icon><ArrowRight /></el-icon>
            </button>
          </div>
        </div>
      </div>

      <div class="content-card activities-card">
        <div class="card-header">
          <h3>{{ $t('dashboard.recentActivities') }}</h3>
          <el-icon class="header-icon"><Clock /></el-icon>
        </div>
        <div class="activities-timeline">
          <div class="activity-item" v-for="activity in recentActivities" :key="activity.id">
            <div class="activity-dot"></div>
            <div class="activity-content">
              <div class="activity-text">{{ activity.description }}</div>
              <div class="activity-time">{{ activity.timestamp }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { questionnairesApi } from '@/api/questionnaires'
import { healthApi, aiApi } from '@/api/health'
import { useAuthStore } from '@/stores/auth'

const { t } = useI18n()
const authStore = useAuthStore()

const stats = ref({
  questionnaires: 0,
  healthRecords: 0,
  aiAnalyses: 0,
  riskLevel: t('questionnaire.low')
})

const statsCards = ref([
  { icon: 'Document', value: 0, label: 'nav.questionnaires', class: 'blue', trend: 12 },
  { icon: 'Files', value: 0, label: 'nav.healthRecords', class: 'green', trend: 8 },
  { icon: 'MagicStick', value: 0, label: 'ai.aiAnalysis', class: 'purple', trend: -3 },
  { icon: 'TrendCharts', value: t('questionnaire.low'), label: 'ai.riskAssessment', class: 'orange', trend: null }
])

const recommendations = ref([
  { type: 'primary', icon: 'CalendarCheck', title: '定期体检', description: '建议每年进行一次全面体检' },
  { type: 'success', icon: 'Apple', title: '健康饮食', description: '保持均衡的饮食习惯' },
  { type: 'warning', icon: 'AlarmClock', title: '规律作息', description: '保证充足的睡眠时间' }
])

const recentActivities = ref([
  { id: 1, description: t('questionnaire.submitQuestionnaire'), timestamp: t('time.hour', { n: 2 }) + ' ' + t('time.ago') },
  { id: 2, description: t('ai.analysisCompleted'), timestamp: t('time.hour', { n: 5 }) + ' ' + t('time.ago') },
  { id: 3, description: t('health.addRecord'), timestamp: t('time.day', { n: 1 }) + ' ' + t('time.ago') },
  { id: 4, description: t('questionnaire.submitQuestionnaire'), timestamp: t('time.day', { n: 2 }) + ' ' + t('time.ago') }
])

onMounted(async () => {
  try {
    const [questionnaires, records, analyses] = await Promise.all([
      questionnairesApi.getMyQuestionnaires(),
      healthApi.getRecords(),
      aiApi.getMyAnalyses()
    ])

    stats.value = {
      questionnaires: questionnaires.data.length,
      healthRecords: records.data.length,
      aiAnalyses: analyses.data.length,
      riskLevel: t('questionnaire.low')
    }

    statsCards.value = [
      { icon: 'Document', value: stats.value.questionnaires, label: 'nav.questionnaires', class: 'blue', trend: 12 },
      { icon: 'Files', value: stats.value.healthRecords, label: 'nav.healthRecords', class: 'green', trend: 8 },
      { icon: 'MagicStick', value: stats.value.aiAnalyses, label: 'ai.aiAnalysis', class: 'purple', trend: -3 },
      { icon: 'TrendCharts', value: stats.value.riskLevel, label: 'ai.riskAssessment', class: 'orange', trend: null }
    ]
  } catch (error) {
    console.error('Error fetching dashboard data:', error)
  }
})
</script>

<style scoped>
.dashboard {
  max-width: 1400px;
  margin: 0 auto;
}

.welcome-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
  padding: 32px;
  background: linear-gradient(135deg, #1a1f36 0%, #252d4a 100%);
  border-radius: 20px;
  color: #fff;
}

.welcome-title {
  font-family: 'Outfit', sans-serif;
  font-size: 28px;
  font-weight: 600;
  margin-bottom: 8px;
}

.welcome-subtitle {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.7);
}

.quick-actions {
  display: flex;
  gap: 12px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  border: none;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.action-btn.primary {
  background: linear-gradient(135deg, #00d4aa 0%, #00b894 100%);
  color: #fff;
}

.action-btn.success {
  background: rgba(255, 255, 255, 0.15);
  color: #fff;
}

.action-btn.warning {
  background: rgba(255, 255, 255, 0.15);
  color: #fff;
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
  overflow: hidden;
}

.stat-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  border-radius: 16px 16px 0 0;
}

.stat-card.blue::before { background: linear-gradient(90deg, #409eff, #66b1ff); }
.stat-card.green::before { background: linear-gradient(90deg, #00d4aa, #00b894); }
.stat-card.purple::before { background: linear-gradient(90deg, #a855f7, #c084fc); }
.stat-card.orange::before { background: linear-gradient(90deg, #f59e0b, #fbbf24); }

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.stat-icon-wrapper {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.stat-card.blue .stat-icon-wrapper { background: rgba(64, 158, 255, 0.1); }
.stat-card.green .stat-icon-wrapper { background: rgba(0, 212, 170, 0.1); }
.stat-card.purple .stat-icon-wrapper { background: rgba(168, 85, 247, 0.1); }
.stat-card.orange .stat-icon-wrapper { background: rgba(245, 158, 11, 0.1); }

.stat-icon {
  font-size: 28px;
}

.stat-card.blue .stat-icon { color: #409eff; }
.stat-card.green .stat-icon { color: #00d4aa; }
.stat-card.purple .stat-icon { color: #a855f7; }
.stat-card.orange .stat-icon { color: #f59e0b; }

.stat-content {
  flex: 1;
}

.stat-value {
  font-family: 'Outfit', sans-serif;
  font-size: 32px;
  font-weight: 700;
  color: #1a1f36;
  line-height: 1;
}

.stat-label {
  font-size: 13px;
  color: #6b7280;
  margin-top: 4px;
}

.stat-trend {
  display: flex;
  align-items: center;
  gap: 2px;
  font-size: 12px;
  font-weight: 600;
}

.stat-trend .up { color: #00d4aa; }
.stat-trend .down { color: #ff6b6b; }

.content-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
}

.content-card {
  background: #fff;
  border-radius: 16px;
  padding: 24px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.card-header h3 {
  font-family: 'Outfit', sans-serif;
  font-size: 18px;
  font-weight: 600;
  color: #1a1f36;
}

.header-icon {
  font-size: 20px;
  color: #00d4aa;
}

.recommendations-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.recommendation-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 12px;
  transition: all 0.2s;
}

.recommendation-item:hover {
  background: #f0f1f3;
}

.rec-icon {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
}

.rec-icon.primary { background: rgba(0, 212, 170, 0.15); color: #00d4aa; }
.rec-icon.success { background: rgba(34, 197, 94, 0.15); color: #22c55e; }
.rec-icon.warning { background: rgba(245, 158, 11, 0.15); color: #f59e0b; }

.rec-content {
  flex: 1;
}

.rec-title {
  font-weight: 600;
  color: #1a1f36;
  margin-bottom: 2px;
}

.rec-desc {
  font-size: 13px;
  color: #6b7280;
}

.rec-action {
  width: 32px;
  height: 32px;
  border: none;
  background: transparent;
  border-radius: 8px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #9ca3af;
  transition: all 0.2s;
}

.rec-action:hover {
  background: #e5e7eb;
  color: #1a1f36;
}

.activities-timeline {
  position: relative;
  padding-left: 24px;
}

.activities-timeline::before {
  content: '';
  position: absolute;
  left: 6px;
  top: 8px;
  bottom: 8px;
  width: 2px;
  background: #e5e7eb;
  border-radius: 1px;
}

.activity-item {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 12px 0;
  position: relative;
}

.activity-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: #00d4aa;
  position: absolute;
  left: -20px;
  top: 16px;
  box-shadow: 0 0 0 3px rgba(0, 212, 170, 0.2);
}

.activity-content {
  flex: 1;
}

.activity-text {
  font-size: 14px;
  color: #1a1f36;
  margin-bottom: 4px;
}

.activity-time {
  font-size: 12px;
  color: #9ca3af;
}

@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .content-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .welcome-section {
    flex-direction: column;
    text-align: center;
    gap: 20px;
  }
  
  .quick-actions {
    flex-wrap: wrap;
    justify-content: center;
  }
  
  .stats-grid {
    grid-template-columns: 1fr;
  }
}
</style>
