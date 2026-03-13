<template>
  <div class="disease-center">
    <el-page-header @back="$router.go(-1)">
      <template #content>
        <span>Disease Center: {{ disease }}</span>
      </template>
    </el-page-header>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>Overview</span>
          </template>
          <el-statistic title="Questionnaires" :value="dashboardData.questionnaires_count" />
          <el-statistic title="Health Records" :value="dashboardData.health_records_count" style="margin-top: 16px" />
          <el-statistic title="Risk Trend" style="margin-top: 16px">
            <template #suffix>
              <el-tag type="success">{{ dashboardData.risk_trend }}</el-tag>
            </template>
          </el-statistic>
        </el-card>
      </el-col>

      <el-col :span="16">
        <el-card>
          <template #header>
            <span>AI Recommendations</span>
          </template>
          <ul class="recommendations">
            <li v-for="rec in dashboardData.recommendations" :key="rec">
              <el-icon color="#67c23a"><Check /></el-icon>
              {{ rec }}
            </li>
          </ul>
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top: 20px">
      <template #header>
        <span>Recent Analyses</span>
      </template>
      <el-table :data="dashboardData.recent_analyses" stripe>
        <el-table-column prop="analysis_type" label="Type" />
        <el-table-column prop="created_at" label="Date">
          <template #default="{ row }">
            {{ new Date(row.created_at).toLocaleString() }}
          </template>
        </el-table-column>
        <el-table-column prop="confidence_score" label="Confidence">
          <template #default="{ row }">
            {{ (row.confidence_score * 100).toFixed(0) }}%
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { aiApi } from '@/api/health'

const route = useRoute()
const disease = ref(route.params.disease)

const dashboardData = ref({
  disease_type: '',
  questionnaires_count: 0,
  health_records_count: 0,
  recent_analyses: [],
  risk_trend: 'Low',
  recommendations: []
})

onMounted(async () => {
  await loadDashboard()
})

async function loadDashboard() {
  try {
    const response = await aiApi.getDiseaseDashboard(disease.value)
    dashboardData.value = response.data
  } catch (error) {
    ElMessage.error('Failed to load dashboard data')
  }
}
</script>

<style scoped>
.disease-center {
  padding: 0;
}

.recommendations {
  list-style: none;
  padding: 0;
}

.recommendations li {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 0;
  border-bottom: 1px solid #eee;
}

.recommendations li:last-child {
  border-bottom: none;
}
</style>
