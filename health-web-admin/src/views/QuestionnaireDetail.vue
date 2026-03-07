<template>
  <div class="questionnaire-detail">
    <el-card v-if="questionnaire">
      <template #header>
        <div class="card-header">
          <span>Questionnaire #{{ questionnaire.id }}</span>
          <el-tag :type="questionnaire.status === 'completed' ? 'success' : 'info'">
            {{ questionnaire.status }}
          </el-tag>
        </div>
      </template>

      <el-descriptions :column="2" border>
        <el-descriptions-item label="Template ID">
          {{ questionnaire.template_id }}
        </el-descriptions-item>
        <el-descriptions-item label="Status">
          {{ questionnaire.status }}
        </el-descriptions-item>
        <el-descriptions-item label="Completed At">
          {{ questionnaire.completed_at ? new Date(questionnaire.completed_at).toLocaleString() : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="Created At">
          {{ new Date(questionnaire.created_at).toLocaleString() }}
        </el-descriptions-item>
      </el-descriptions>

      <h3 style="margin-top: 20px">Answers</h3>
      <pre class="answers-box">{{ JSON.stringify(questionnaire.answers, null, 2) }}</pre>

      <div v-if="questionnaire.ai_analysis" style="margin-top: 20px">
        <h3>AI Analysis</h3>
        <el-descriptions :column="1" border>
          <el-descriptions-item label="Risk Level">
            <el-tag :type="getRiskTagType(questionnaire.ai_analysis.risk_level)">
              {{ questionnaire.ai_analysis.risk_level }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="Confidence">
            {{ (questionnaire.ai_analysis.confidence_score * 100).toFixed(0) }}%
          </el-descriptions-item>
        </el-descriptions>

        <h4 style="margin-top: 16px">Key Findings</h4>
        <ul class="findings-list">
          <li v-for="finding in questionnaire.ai_analysis.key_findings" :key="finding">
            {{ finding }}
          </li>
        </ul>

        <h4 style="margin-top: 16px">Recommendations</h4>
        <ul class="findings-list">
          <li v-for="rec in questionnaire.ai_analysis.recommendations" :key="rec">
            {{ rec }}
          </li>
        </ul>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { questionnairesApi } from '@/api/questionnaires'

const route = useRoute()
const questionnaire = ref<any>(null)

onMounted(async () => {
  await loadQuestionnaire()
})

async function loadQuestionnaire() {
  try {
    const response = await questionnairesApi.getQuestionnaire(Number(route.params.id))
    questionnaire.value = response.data
  } catch (error) {
    ElMessage.error('Failed to load questionnaire')
  }
}

function getRiskTagType(level: string) {
  const types: Record<string, any> = {
    low: 'success',
    medium: 'warning',
    high: 'danger'
  }
  return types[level] || 'info'
}
</script>

<style scoped lang="scss">
.questionnaire-detail {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: bold;
}

.answers-box {
  background: var(--color-bg-page);
  padding: 16px;
  border-radius: 4px;
  overflow-x: auto;
}

.findings-list {
  padding-left: 20px;
}

.findings-list li {
  margin-bottom: 8px;
}
</style>
