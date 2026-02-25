<template>
  <div class="health-records">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>Health Records</span>
          <el-button type="primary" @click="showAddDialog = true">
            <el-icon><Plus /></el-icon>
            Add Record
          </el-button>
        </div>
      </template>

      <el-table :data="records" stripe>
        <el-table-column prop="data_type" label="Type" width="150" />
        <el-table-column prop="source" label="Source" width="120" />
        <el-table-column prop="recorded_at" label="Date" width="180">
          <template #default="{ row }">
            {{ new Date(row.recorded_at).toLocaleString() }}
          </template>
        </el-table-column>
        <el-table-column prop="ai_analyzed" label="AI Analyzed" width="120">
          <template #default="{ row }">
            <el-tag :type="row.ai_analyzed ? 'success' : 'info'" size="small">
              {{ row.ai_analyzed ? 'Yes' : 'No' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="Actions" width="200">
          <template #default="{ row }">
            <el-button size="small" @click="viewRecord(row)">View</el-button>
            <el-button
              v-if="!row.ai_analyzed"
              size="small"
              type="primary"
              @click="analyzeRecord(row)"
            >
              AI Analyze
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- Add Record Dialog -->
    <el-dialog v-model="showAddDialog" title="Add Health Record" width="500px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="Data Type">
          <el-select v-model="form.data_type" placeholder="Select type">
            <el-option label="Vital Signs" value="vital_signs" />
            <el-option label="Symptoms" value="symptoms" />
            <el-option label="Lab Results" value="lab_results" />
            <el-option label="Medications" value="medications" />
            <el-option label="Other" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="Data">
          <el-input
            v-model="form.data_str"
            type="textarea"
            :rows="6"
            placeholder="Enter health data (JSON format or natural language)"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">Cancel</el-button>
        <el-button type="primary" :loading="adding" @click="addRecord">Add</el-button>
      </template>
    </el-dialog>

    <!-- View Record Dialog -->
    <el-dialog v-model="showViewDialog" title="Health Record Details">
      <pre>{{ JSON.stringify(currentRecord, null, 2) }}</pre>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { healthApi, type HealthRecord } from '@/api/health'
import { aiApi } from '@/api/health'

const records = ref<HealthRecord[]>([])
const showAddDialog = ref(false)
const showViewDialog = ref(false)
const adding = ref(false)
const currentRecord = ref<any>(null)

const form = ref({
  data_type: '',
  data_str: ''
})

onMounted(async () => {
  await loadRecords()
})

async function loadRecords() {
  try {
    const response = await healthApi.getRecords()
    records.value = response.data
  } catch (error) {
    ElMessage.error('Failed to load records')
  }
}

async function addRecord() {
  adding.value = true
  try {
    let data: any = {}

    // Try to parse as JSON
    try {
      data = JSON.parse(form.value.data_str)
    } catch {
      // Use as plain text
      data = { notes: form.value.data_str }
    }

    await healthApi.createRecord({
      data_type: form.value.data_type,
      data,
      source: 'manual'
    })

    showAddDialog.value = false
    form.value = { data_type: '', data_str: '' }
    ElMessage.success('Record added successfully!')
    await loadRecords()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.detail || 'Failed to add record')
  } finally {
    adding.value = false
  }
}

function viewRecord(record: HealthRecord) {
  currentRecord.value = record
  showViewDialog.value = true
}

async function analyzeRecord(record: HealthRecord) {
  try {
    await aiApi.analyzeRecord(record.id)
    ElMessage.success('Analysis completed!')
    await loadRecords()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.detail || 'Analysis failed')
  }
}
</script>

<style scoped>
.health-records {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: bold;
}

pre {
  background: #f5f7fa;
  padding: 16px;
  border-radius: 4px;
  overflow-x: auto;
}
</style>
