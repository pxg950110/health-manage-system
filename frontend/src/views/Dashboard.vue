<template>
  <div class="dashboard">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <el-icon class="stat-icon blue"><Document /></el-icon>
            <div>
              <div class="stat-value">{{ stats.questionnaires }}</div>
              <div class="stat-label">{{ $t('nav.questionnaires') }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <el-icon class="stat-icon green"><Files /></el-icon>
            <div>
              <div class="stat-value">{{ stats.healthRecords }}</div>
              <div class="stat-label">{{ $t('nav.healthRecords') }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <el-icon class="stat-icon purple"><MagicStick /></el-icon>
            <div>
              <div class="stat-value">{{ stats.aiAnalyses }}</div>
              <div class="stat-label">{{ $t('ai.aiAnalysis') }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <el-icon class="stat-icon orange"><TrendCharts /></el-icon>
            <div>
              <div class="stat-value">{{ stats.riskLevel }}</div>
              <div class="stat-label">{{ $t('ai.riskAssessment') }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>{{ $t('dashboard.recommendations') }}</span>
            </div>
          </template>
          <div class="quick-actions">
            <el-button type="primary" @click="$router.push('/questionnaires')">
              <el-icon><Document /></el-icon>
              {{ $t('questionnaire.fillQuestionnaire') }}
            </el-button>
            <el-button type="success" @click="$router.push('/health-records')">
              <el-icon><Plus /></el-icon>
              {{ $t('health.addRecord') }}
            </el-button>
            <el-button type="warning" @click="$router.push('/ai-analysis')">
              <el-icon><MagicStick /></el-icon>
              {{ $t('ai.aiAnalysis') }}
            </el-button>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>{{ $t('dashboard.recentActivities') }}</span>
            </div>
          </template>
          <el-timeline>
            <el-timeline-item
              v-for="activity in recentActivities"
              :key="activity.id"
              :timestamp="activity.timestamp"
            >
              {{ activity.description }}
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { questionnairesApi } from '@/api/questionnaires'
import { healthApi, aiApi } from '@/api/health'

const { t } = useI18n()

const stats = ref({
  questionnaires: 0,
  healthRecords: 0,
  aiAnalyses: 0,
  riskLevel: t('questionnaire.low')
})

const recentActivities = ref([
  { id: 1, description: t('questionnaire.submitQuestionnaire'), timestamp: t('time.hour', { n: 2 }) + ' ' + t('time.ago') },
  { id: 2, description: t('ai.analysisCompleted'), timestamp: t('time.hour', { n: 5 }) + ' ' + t('time.ago') },
  { id: 3, description: t('health.addRecord'), timestamp: t('time.day', { n: 1 }) + ' ' + t('time.ago') }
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
  } catch (error) {
    console.error('Error fetching dashboard data:', error)
  }
})
</script>

<style scoped>
.dashboard {
  padding: 0;
}

.stat-card {
  cursor: pointer;
  transition: transform 0.2s, box-shadow 0.2s;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  font-size: 48px;
  opacity: 0.8;
}

.stat-icon.blue {
  color: #409eff;
}

.stat-icon.green {
  color: #67c23a;
}

.stat-icon.purple {
  color: #909399;
}

.stat-icon.orange {
  color: #e6a23c;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.card-header {
  font-weight: bold;
  color: #303133;
}

.quick-actions {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.quick-actions .el-button {
  width: 100%;
  justify-content: flex-start;
}
</style>
