<template>
  <div class="ai-analysis">
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>AI Data Collection</span>
            </div>
          </template>
          <el-form :model="form">
            <el-form-item label="Describe your health">
              <el-input
                v-model="form.conversation"
                type="textarea"
                :rows="6"
                placeholder="Describe your symptoms, medications, or any health concerns in natural language..."
              />
            </el-form-item>
          </el-form>
          <el-button type="primary" :loading="collecting" @click="collectData">
            <el-icon><MagicStick /></el-icon>
            Extract & Save
          </el-button>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card>
          <template #header>
            <span>Recent AI Analyses</span>
          </template>
          <el-table :data="analyses" stripe max-height="400">
            <el-table-column prop="analysis_type" label="Type" width="150" />
            <el-table-column prop="created_at" label="Date" width="160">
              <template #default="{ row }">
                {{ new Date(row.created_at).toLocaleString() }}
              </template>
            </el-table-column>
            <el-table-column label="Score" width="80">
              <template #default="{ row }">
                {{ (row.confidence_score * 100).toFixed(0) }}%
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top: 20px">
      <template #header>
        <span>Analysis Results</span>
      </template>
      <div v-if="selectedAnalysis">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="Type">
            {{ selectedAnalysis.analysis_type }}
          </el-descriptions-item>
          <el-descriptions-item label="Confidence">
            {{ (selectedAnalysis.confidence_score * 100).toFixed(0) }}%
          </el-descriptions-item>
          <el-descriptions-item label="Model" :span="2">
            {{ selectedAnalysis.model_used }}
          </el-descriptions-item>
        </el-descriptions>

        <h4 style="margin-top: 20px">Result</h4>
        <pre class="result-box">{{ JSON.stringify(selectedAnalysis.result, null, 2) }}</pre>

        <h4 style="margin-top: 20px">Recommendations</h4>
        <ul class="recommendations">
          <li v-for="rec in selectedAnalysis.recommendations?.recommendations" :key="rec">
            {{ rec }}
          </li>
        </ul>
      </div>
      <el-empty v-else description="Select an analysis to view details" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { aiApi, type AIAnalysis } from '@/api/health'

const analyses = ref<AIAnalysis[]>([])
const selectedAnalysis = ref<AIAnalysis | null>(null)
const collecting = ref(false)

const form = ref({
  conversation: ''
})

onMounted(async () => {
  await loadAnalyses()
})

async function loadAnalyses() {
  try {
    const response = await aiApi.getMyAnalyses()
    analyses.value = response.data
    if (analyses.value.length > 0) {
      selectedAnalysis.value = analyses.value[0]
    }
  } catch (error) {
    ElMessage.error('Failed to load analyses')
  }
}

async function collectData() {
  if (!form.value.conversation) {
    ElMessage.warning('Please enter some text')
    return
  }

  collecting.value = true
  try {
    const response = await aiApi.collectData(form.value.conversation)
    ElMessage.success('Data extracted and saved successfully!')
    form.value.conversation = ''
    await loadAnalyses()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.detail || 'Failed to collect data')
  } finally {
    collecting.value = false
  }
}
</script>

<style scoped>
.ai-analysis {
  padding: 0;
}

.card-header {
  font-weight: bold;
}

.result-box {
  background: #f5f7fa;
  padding: 16px;
  border-radius: 4px;
  overflow-x: auto;
}

.recommendations {
  padding-left: 20px;
}

.recommendations li {
  margin-bottom: 8px;
}
</style>
