<template>
  <div class="health-records">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>{{ $t('nav.healthRecords') }}</span>
          <el-button type="primary" @click="showAddDialog = true">
            <el-icon><Plus /></el-icon>
            {{ $t('health.addRecord') }}
          </el-button>
        </div>
      </template>

      <el-table :data="records" stripe>
        <el-table-column prop="data_type" :label="$t('health.recordType')" width="150" />
        <el-table-column prop="source" :label="$t('health.source')" width="120" />
        <el-table-column prop="recorded_at" :label="$t('health.recordTime')" width="180">
          <template #default="{ row }">
            {{ new Date(row.recorded_at).toLocaleString() }}
          </template>
        </el-table-column>
        <el-table-column prop="ai_analyzed" :label="$t('health.aiAnalyzed')" width="120">
          <template #default="{ row }">
            <el-tag :type="row.ai_analyzed ? 'success' : 'info'" size="small">
              {{ row.ai_analyzed ? $t('common.yes') : $t('common.no') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="$t('common.operation')" width="200">
          <template #default="{ row }">
            <el-button size="small" @click="viewRecord(row)">{{ $t('common.view') }}</el-button>
            <el-button
              v-if="!row.ai_analyzed"
              size="small"
              type="primary"
              @click="analyzeRecord(row)"
            >
              {{ $t('health.analyzeNow') }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- Add Record Dialog -->
    <el-dialog v-model="showAddDialog" :title="$t('health.addRecord')" width="500px">
      <el-form :model="form" label-width="120px">
        <el-form-item :label="$t('health.recordType')">
          <el-select v-model="form.data_type" :placeholder="$t('common.pleaseSelect') + ' ' + $t('health.recordType')">
            <el-option :label="$t('health.vitalSigns')" value="vital_signs" />
            <el-option :label="$t('health.symptoms')" value="symptoms" />
            <el-option :label="$t('health.labResults')" value="lab_results" />
            <el-option :label="$t('health.medication')" value="medications" />
            <el-option :label="$t('common.other')" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item :label="$t('health.data')">
          <el-input
            v-model="form.data_str"
            type="textarea"
            :rows="6"
            :placeholder="$t('health.dataRequired')"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">{{ $t('common.cancel') }}</el-button>
        <el-button type="primary" :loading="adding" @click="addRecord">{{ $t('common.add') }}</el-button>
      </template>
    </el-dialog>

    <!-- View Record Dialog -->
    <el-dialog v-model="showViewDialog" :title="$t('health.recordDetail')">
      <pre>{{ JSON.stringify(currentRecord, null, 2) }}</pre>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { healthApi, type HealthRecord } from '@/api/health'
import { aiApi } from '@/api/health'
import { useThrottleClick } from '@/hooks'

const { t } = useI18n()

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
    ElMessage.error(t('messages.operationFailed'))
  }
}

// 使用节流防止重复提交
const { throttledClick: throttledAddRecord } = useThrottleClick(async () => {
  await addRecordInternal()
}, 1000)

const { throttledClick: throttledAnalyzeRecord } = useThrottleClick(async (record: HealthRecord) => {
  try {
    await aiApi.analyzeRecord(record.id)
    ElMessage.success(t('ai.analysisCompleted'))
    await loadRecords()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.detail || t('ai.analysisFailed'))
  }
}, 2000)

async function addRecord() {
  await throttledAddRecord()
}

async function addRecordInternal() {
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
    ElMessage.success(t('messages.saveSuccess'))
    await loadRecords()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.detail || t('messages.operationFailed'))
  } finally {
    adding.value = false
  }
}

function viewRecord(record: HealthRecord) {
  currentRecord.value = record
  showViewDialog.value = true
}

function analyzeRecord(record: HealthRecord) {
  throttledAnalyzeRecord(record)
}
</script>

<style scoped lang="scss">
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
  background: var(--color-bg-page);
  padding: 16px;
  border-radius: 4px;
  overflow-x: auto;
}
</style>
