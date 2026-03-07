<template>
  <div class="empi-management">
    <div class="page-header">
      <h1>{{ t('empi.title') }}</h1>
      <p class="subtitle">{{ t('empi.subtitle') }}</p>
    </div>

    <div class="stats-cards">
      <div class="stat-card">
        <div class="stat-icon total-icon">
          <el-icon><User /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.total }}</div>
          <div class="stat-label">{{ t('empi.totalPatients') }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon active-icon">
          <el-icon><CircleCheck /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.active }}</div>
          <div class="stat-label">{{ t('empi.activePatients') }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon matched-icon">
          <el-icon><Connection /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.matched }}</div>
          <div class="stat-label">{{ t('empi.matchedRecords') }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon merged-icon">
          <el-icon><Switch /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stats.merged }}</div>
          <div class="stat-label">{{ t('empi.mergedRecords') }}</div>
        </div>
      </div>
    </div>

    <div class="content-card">
      <div class="toolbar">
        <div class="search-area">
          <el-input
            v-model="searchKeyword"
            :placeholder="t('empi.searchPlaceholder')"
            prefix-icon="Search"
            clearable
            style="width: 300px"
            @keyup.enter="handleSearch"
          />
          <el-button type="primary" style="margin-left: 12px" @click="handleSearch">
            {{ t('common.search') }}
          </el-button>
        </div>
        <div class="action-area">
          <el-button type="primary" @click="handleCreateEmpi">
            <el-icon><Plus /></el-icon>
            {{ t('empi.createEmpi') }}
          </el-button>
          <el-button @click="handleShowMerge">
            <el-icon><Switch /></el-icon>
            {{ t('empi.mergeRecords') }}
          </el-button>
        </div>
      </div>

      <el-table :data="empiList" style="width: 100%" border v-loading="loading">
        <el-table-column prop="empiId" :label="t('empi.empiId')" width="150" />
        <el-table-column prop="name" :label="t('empi.name')" width="100" />
        <el-table-column prop="gender" :label="t('empi.gender')" width="80" align="center">
          <template #default="{ row }">
            {{ row.gender === 'MALE' ? t('common.male') : t('common.female') }}
          </template>
        </el-table-column>
        <el-table-column prop="birthDate" :label="t('empi.birthDate')" width="120" />
        <el-table-column prop="phone" :label="t('empi.phone')" width="130" />
        <el-table-column prop="matchStatus" :label="t('empi.matchStatus')" width="100" align="center">
          <template #default="{ row }">
            <el-tag :type="getMatchStatusType(row.matchStatus)" size="small">
              {{ getMatchStatusLabel(row.matchStatus) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="sourceCount" :label="t('empi.sourceCount')" width="100" align="center" />
        <el-table-column prop="isActive" :label="t('common.status')" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.isActive ? 'success' : 'info'" size="small">
              {{ row.isActive ? t('common.active') : t('common.inactive') }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="t('common.actions')" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleViewDetail(row)">
              {{ t('common.view') }}
            </el-button>
            <el-button type="primary" link size="small" @click="handleFindMatches(row)">
              {{ t('empi.findMatches') }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog v-model="createDialogVisible" :title="t('empi.createEmpi')" width="600px">
      <el-form ref="createFormRef" :model="createForm" :rules="createRules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="t('empi.name')" prop="name">
              <el-input v-model="createForm.name" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="t('empi.gender')" prop="gender">
              <el-select v-model="createForm.gender" style="width: 100%">
                <el-option :label="t('common.male')" value="MALE" />
                <el-option :label="t('common.female')" value="FEMALE" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="t('empi.birthDate')" prop="birthDate">
              <el-date-picker v-model="createForm.birthDate" type="date" style="width: 100%" value-format="YYYY-MM-DD" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="t('empi.phone')">
              <el-input v-model="createForm.phone" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item :label="t('empi.idCard')">
          <el-input v-model="createForm.idCard" />
        </el-form-item>
        <el-form-item :label="t('empi.sourceSystem')">
          <el-input v-model="createForm.sourceSystem" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmitCreate">
          {{ t('common.confirm') }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailDialogVisible" :title="t('empi.detailTitle')" width="700px">
      <el-descriptions :column="2" border v-if="currentEmpi">
        <el-descriptions-item :label="t('empi.empiId')">{{ currentEmpi.empiId }}</el-descriptions-item>
        <el-descriptions-item :label="t('empi.matchStatus')">
          <el-tag :type="getMatchStatusType(currentEmpi.matchStatus)" size="small">
            {{ getMatchStatusLabel(currentEmpi.matchStatus) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item :label="t('empi.name')">{{ currentEmpi.name }}</el-descriptions-item>
        <el-descriptions-item :label="t('empi.gender')">
          {{ currentEmpi.gender === 'MALE' ? t('common.male') : t('common.female') }}
        </el-descriptions-item>
        <el-descriptions-item :label="t('empi.birthDate')">{{ currentEmpi.birthDate }}</el-descriptions-item>
        <el-descriptions-item :label="t('empi.phone')">{{ currentEmpi.phone || '-' }}</el-descriptions-item>
        <el-descriptions-item :label="t('empi.sourceCount')">{{ currentEmpi.sourceCount || 0 }}</el-descriptions-item>
        <el-descriptions-item :label="t('empi.matchConfidence')">
          {{ currentEmpi.matchConfidence ? `${(currentEmpi.matchConfidence * 100).toFixed(1)}%` : '-' }}
        </el-descriptions-item>
      </el-descriptions>

      <div class="sources-section" v-if="currentEmpi?.sources?.length">
        <h4>{{ t('empi.sourceSystems') }}</h4>
        <el-table :data="currentEmpi.sources" size="small" border>
          <el-table-column prop="sourceSystem" :label="t('empi.sourceSystem')" width="120" />
          <el-table-column prop="sourceOrg" :label="t('empi.sourceOrg')" width="120" />
          <el-table-column prop="sourcePatientId" :label="t('empi.sourcePatientId')" width="120" />
          <el-table-column prop="sourcePatientNo" :label="t('empi.sourcePatientNo')" width="120" />
          <el-table-column prop="matchType" :label="t('empi.matchType')" width="100" />
          <el-table-column prop="matchConfidence" :label="t('empi.confidence')" width="100">
            <template #default="{ row }">
              {{ row.matchConfidence ? `${(row.matchConfidence * 100).toFixed(1)}%` : '-' }}
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>

    <el-dialog v-model="mergeDialogVisible" :title="t('empi.mergeRecords')" width="600px">
      <el-form :model="mergeForm" label-width="100px">
        <el-form-item :label="t('empi.masterEmpiId')">
          <el-input v-model="mergeForm.masterEmpiId" :placeholder="t('empi.masterEmpiIdPlaceholder')" />
        </el-form-item>
        <el-form-item :label="t('empi.mergedEmpiId')">
          <el-input v-model="mergeForm.mergedEmpiId" :placeholder="t('empi.mergedEmpiIdPlaceholder')" />
        </el-form-item>
        <el-form-item :label="t('empi.mergeReason')">
          <el-input v-model="mergeForm.mergeReason" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="mergeDialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmitMerge">
          {{ t('empi.confirmMerge') }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="matchesDialogVisible" :title="t('empi.potentialMatches')" width="800px">
      <el-table :data="potentialMatches" border>
        <el-table-column prop="empiId" :label="t('empi.empiId')" width="150" />
        <el-table-column prop="name" :label="t('empi.name')" width="100" />
        <el-table-column prop="gender" :label="t('empi.gender')" width="80" />
        <el-table-column prop="birthDate" :label="t('empi.birthDate')" width="120" />
        <el-table-column prop="phone" :label="t('empi.phone')" width="130" />
        <el-table-column prop="matchConfidence" :label="t('empi.confidence')" width="100">
          <template #default="{ row }">
            {{ row.matchConfidence ? `${(row.matchConfidence * 100).toFixed(1)}%` : '-' }}
          </template>
        </el-table-column>
        <el-table-column :label="t('common.actions')" width="100">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleMergeWith(row)">
              {{ t('empi.merge') }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { User, CircleCheck, Connection, Plus, Switch } from '@element-plus/icons-vue'
import { useI18n } from 'vue-i18n'
import { empiApi, type EmpiMaster, type CreateEmpiRequest, type MergeEmpiRequest } from '@/api/empi'

const { t } = useI18n()

const empiList = ref<EmpiMaster[]>([])
const potentialMatches = ref<EmpiMaster[]>([])
const searchKeyword = ref('')
const loading = ref(false)
const submitLoading = ref(false)

const createDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const mergeDialogVisible = ref(false)
const matchesDialogVisible = ref(false)
const currentEmpi = ref<EmpiMaster | null>(null)

const createFormRef = ref<FormInstance>()

const stats = reactive({
  total: 0,
  active: 0,
  matched: 0,
  merged: 0
})

const createForm = reactive<CreateEmpiRequest>({
  name: '',
  gender: 'MALE',
  birthDate: '',
  idCard: '',
  phone: '',
  sourceSystem: 'MANUAL'
})

const mergeForm = reactive<MergeEmpiRequest & { masterEmpiIdStr?: string; mergedEmpiIdStr?: string }>({
  masterEmpiId: 0,
  mergedEmpiId: 0,
  mergeReason: ''
})

const createRules: FormRules = {
  name: [{ required: true, message: t('empi.nameRequired'), trigger: 'blur' }],
  gender: [{ required: true, message: t('empi.genderRequired'), trigger: 'change' }],
  birthDate: [{ required: true, message: t('empi.birthDateRequired'), trigger: 'change' }]
}

function getMatchStatusType(status?: string): string {
  const types: Record<string, string> = {
    'EXACT': 'success',
    'PROBABLE': 'warning',
    'PENDING': 'info',
    'MANUAL': 'primary'
  }
  return types[status || ''] || 'info'
}

function getMatchStatusLabel(status?: string): string {
  const labels: Record<string, string> = {
    'EXACT': t('empi.matchExact'),
    'PROBABLE': t('empi.matchProbable'),
    'PENDING': t('empi.matchPending'),
    'MANUAL': t('empi.matchManual')
  }
  return labels[status || ''] || status || '-'
}

async function loadEmpiList() {
  loading.value = true
  try {
    if (searchKeyword.value) {
      empiList.value = await empiApi.search(searchKeyword.value)
    } else {
      empiList.value = await empiApi.search('')
    }
    updateStats(empiList.value)
  } catch (error) {
    ElMessage.error(t('common.loadFailed'))
  } finally {
    loading.value = false
  }
}

function updateStats(data: EmpiMaster[]) {
  stats.total = data.length
  stats.active = data.filter(e => e.isActive).length
  stats.matched = data.filter(e => e.matchStatus === 'EXACT' || e.matchStatus === 'PROBABLE').length
  stats.merged = data.filter(e => e.mergeStatus === 'MERGED').length
}

function handleSearch() {
  loadEmpiList()
}

function handleCreateEmpi() {
  createForm.name = ''
  createForm.gender = 'MALE'
  createForm.birthDate = ''
  createForm.idCard = ''
  createForm.phone = ''
  createForm.sourceSystem = 'MANUAL'
  createDialogVisible.value = true
}

async function handleSubmitCreate() {
  if (!createFormRef.value) return

  await createFormRef.value.validate(async (valid) => {
    if (!valid) return

    submitLoading.value = true
    try {
      await empiApi.create(createForm)
      ElMessage.success(t('common.addSuccess'))
      createDialogVisible.value = false
      loadEmpiList()
    } catch (error: any) {
      ElMessage.error(error.response?.data?.message || t('common.operationFailed'))
    } finally {
      submitLoading.value = false
    }
  })
}

async function handleViewDetail(row: EmpiMaster) {
  try {
    currentEmpi.value = await empiApi.getById(row.empiId)
    detailDialogVisible.value = true
  } catch (error) {
    ElMessage.error(t('common.loadFailed'))
  }
}

async function handleFindMatches(row: EmpiMaster) {
  try {
    potentialMatches.value = await empiApi.findMatches({
      name: row.name,
      gender: row.gender,
      birthDate: row.birthDate,
      phone: row.phone
    })
    currentEmpi.value = row
    matchesDialogVisible.value = true
  } catch (error) {
    ElMessage.error(t('common.operationFailed'))
  }
}

function handleShowMerge() {
  mergeForm.masterEmpiId = 0
  mergeForm.mergedEmpiId = 0
  mergeForm.mergeReason = ''
  mergeDialogVisible.value = true
}

async function handleSubmitMerge() {
  if (!mergeForm.masterEmpiId || !mergeForm.mergedEmpiId) {
    ElMessage.warning(t('empi.mergeIdsRequired'))
    return
  }

  try {
    await ElMessageBox.confirm(t('empi.mergeConfirm'), t('common.confirm'), { type: 'warning' })
    submitLoading.value = true
    await empiApi.merge(mergeForm)
    ElMessage.success(t('common.success'))
    mergeDialogVisible.value = false
    loadEmpiList()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.response?.data?.message || t('common.operationFailed'))
    }
  } finally {
    submitLoading.value = false
  }
}

function handleMergeWith(row: EmpiMaster) {
  if (!currentEmpi.value) return
  mergeForm.masterEmpiId = currentEmpi.value.id
  mergeForm.mergedEmpiId = row.id
  mergeForm.mergeReason = t('empi.mergeReasonDefault')
  matchesDialogVisible.value = false
  mergeDialogVisible.value = true
}

onMounted(() => {
  loadEmpiList()
})
</script>

<style scoped lang="scss">
.empi-management {
  padding: 24px;
  background: var(--color-bg-page);
}

.page-header {
  margin-bottom: 24px;
}

.page-header h1 {
  font-size: 24px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 8px 0;
}

.subtitle {
  color: var(--color-text-secondary);
  font-size: 14px;
  margin: 0;
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  background: var(--color-bg-elevated);
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
}

.total-icon {
  background: #eff6ff;
  color: #3b82f6;
}

.active-icon {
  background: #f0fdf4;
  color: #22c55e;
}

.matched-icon {
  background: #fef3c7;
  color: #f59e0b;
}

.merged-icon {
  background: #f3e8ff;
  color: #a855f7;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.stat-label {
  font-size: 14px;
  color: var(--color-text-secondary);
  margin-top: 4px;
}

.content-card {
  background: var(--color-bg-elevated);
  border-radius: 12px;
  padding: 24px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.05);
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.search-area {
  display: flex;
  align-items: center;
}

.action-area {
  display: flex;
  gap: 12px;
}

.sources-section {
  margin-top: 24px;
}

.sources-section h4 {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 12px 0;
}

@media (max-width: 1200px) {
  .stats-cards {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .stats-cards {
    grid-template-columns: 1fr;
  }

  .toolbar {
    flex-direction: column;
    gap: 12px;
    align-items: stretch;
  }

  .search-area {
    flex-wrap: wrap;
  }

  .search-area .el-input {
    width: 100% !important;
  }
}
</style>
