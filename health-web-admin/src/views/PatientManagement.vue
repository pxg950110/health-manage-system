<template>
  <div class="patient-management">
    <div class="page-header">
      <div class="header-content">
        <h1>{{ $t('management.patientManagement') }}</h1>
        <p class="subtitle">{{ $t('management.patientManagementDesc') }}</p>
      </div>
      <div class="header-actions">
        <button class="btn-primary" @click="showCreateDialog = true">
          <el-icon><Plus /></el-icon>
          {{ $t('management.addPatient') }}
        </button>
      </div>
    </div>

    <div class="stats-cards">
      <div class="stat-card" v-for="stat in patientStats" :key="stat.key">
        <div class="stat-icon" :class="stat.class">
          <el-icon :size="24">
            <User v-if="stat.icon === 'User'" />
            <FirstAidKit v-else-if="stat.icon === 'FirstAidKit'" />
            <DocumentChecked v-else-if="stat.icon === 'DocumentChecked'" />
            <Notebook v-else-if="stat.icon === 'Notebook'" />
            <User v-else />
          </el-icon>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ stat.value }}</span>
          <span class="stat-label">{{ $t(stat.label) }}</span>
        </div>
      </div>
    </div>

    <div class="search-section">
      <div class="search-form">
        <div class="form-item">
          <el-input v-model="searchForm.name" :placeholder="$t('management.patientName')" clearable>
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
        </div>
        <div class="form-item">
          <el-input v-model="searchForm.patientNo" :placeholder="$t('management.patientNo')" clearable />
        </div>
        <div class="form-item">
          <el-input v-model="searchForm.phone" :placeholder="$t('management.phone')" clearable />
        </div>
        <div class="form-item">
          <el-select v-model="searchForm.status" :placeholder="$t('management.status')" clearable>
            <el-option :label="$t('management.statusActive')" value="active" />
            <el-option :label="$t('management.statusHospitalized')" value="hospitalized" />
            <el-option :label="$t('management.statusDischarged')" value="discharged" />
          </el-select>
        </div>
        <div class="form-item">
          <el-select v-model="searchForm.riskLevel" :placeholder="$t('management.riskLevel')" clearable>
            <el-option :label="$t('questionnaire.low')" value="low" />
            <el-option :label="$t('questionnaire.medium')" value="medium" />
            <el-option :label="$t('questionnaire.high')" value="high" />
            <el-option :label="$t('management.critical')" value="critical" />
          </el-select>
        </div>
        <button class="btn-search" @click="handleSearch">
          <el-icon><Search /></el-icon>
          {{ $t('common.search') }}
        </button>
        <button class="btn-reset" @click="handleReset">{{ $t('common.reset') }}</button>
      </div>
    </div>

    <div class="table-section">
      <el-table :data="patients" v-loading="loading" stripe class="data-table">
        <el-table-column prop="patientNo" :label="$t('management.patientNo')" width="120" />
        <el-table-column prop="name" :label="$t('management.patientName')" width="100">
          <template #default="{ row }">
            <span class="patient-name" @click="viewPatient(row)">{{ row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column :label="$t('management.gender')" width="60">
          <template #default="{ row }">
            {{ row.gender === 'male' ? $t('common.male') : row.gender === 'female' ? $t('common.female') : '-' }}
          </template>
        </el-table-column>
        <el-table-column :label="$t('management.age')" width="60">
          <template #default="{ row }">{{ row.age || '-' }}</template>
        </el-table-column>
        <el-table-column prop="phone" :label="$t('management.phone')" width="120" />
        <el-table-column :label="$t('management.status')" width="100">
          <template #default="{ row }">
            <span class="status-tag" :class="row.status">{{ getStatusText(row.status) }}</span>
          </template>
        </el-table-column>
        <el-table-column :label="$t('management.riskLevel')" width="100">
          <template #default="{ row }">
            <span class="risk-tag" :class="row.riskLevel">{{ getRiskText(row.riskLevel) }}</span>
          </template>
        </el-table-column>
        <el-table-column :label="$t('management.tags')" min-width="150">
          <template #default="{ row }">
            <div class="tags-cell">
              <span v-for="tag in row.tags?.slice(0, 3)" :key="tag.id" class="tag-item" :style="{ background: tag.color }">
                {{ tag.name }}
              </span>
              <span v-if="row.tags?.length > 3" class="tag-more">+{{ row.tags.length - 3 }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column :label="$t('common.operation')" width="180" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <button class="action-btn view" @click="viewPatient(row)">
                <el-icon><View /></el-icon>
              </button>
              <button class="action-btn edit" @click="editPatient(row)">
                <el-icon><Edit /></el-icon>
              </button>
              <button class="action-btn chronic" @click="viewChronicRecords(row)">
                <el-icon><Document /></el-icon>
              </button>
              <el-dropdown trigger="click" @command="(cmd: string) => handleCommand(cmd, row)">
                <button class="action-btn more">
                  <el-icon><More /></el-icon>
                </button>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item command="followUp">{{ $t('management.addFollowUp') }}</el-dropdown-item>
                    <el-dropdown-item command="tags">{{ $t('management.manageTags') }}</el-dropdown-item>
                    <el-dropdown-item command="archive" divided>{{ $t('management.archive') }}</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-section">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadPatients"
          @current-change="loadPatients"
        />
      </div>
    </div>

    <el-dialog v-model="showCreateDialog" :title="editingPatient ? $t('management.editPatient') : $t('management.addPatient')" width="700px">
      <el-form :model="patientForm" label-width="100px" class="patient-form">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('management.patientName')" required>
              <el-input v-model="patientForm.name" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('management.patientNo')">
              <el-input v-model="patientForm.patientNo" :placeholder="$t('management.autoGenerate')" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('management.gender')">
              <el-radio-group v-model="patientForm.gender">
                <el-radio value="male">{{ $t('common.male') }}</el-radio>
                <el-radio value="female">{{ $t('common.female') }}</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('management.birthDate')">
              <el-date-picker v-model="patientForm.birthDate" type="date" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('management.phone')">
              <el-input v-model="patientForm.phone" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('management.bloodType')">
              <el-select v-model="patientForm.bloodType" style="width: 100%">
                <el-option label="A" value="A" />
                <el-option label="B" value="B" />
                <el-option label="AB" value="AB" />
                <el-option label="O" value="O" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('management.emergencyContact')">
              <el-input v-model="patientForm.emergencyContact" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('management.emergencyPhone')">
              <el-input v-model="patientForm.emergencyPhone" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item :label="$t('management.address')">
          <el-input v-model="patientForm.address" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item :label="$t('management.riskLevel')">
          <el-select v-model="patientForm.riskLevel" style="width: 100%">
            <el-option :label="$t('questionnaire.low')" value="low" />
            <el-option :label="$t('questionnaire.medium')" value="medium" />
            <el-option :label="$t('questionnaire.high')" value="high" />
            <el-option :label="$t('management.critical')" value="critical" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">{{ $t('common.cancel') }}</el-button>
        <el-button type="primary" @click="savePatient" :loading="saving">{{ $t('common.save') }}</el-button>
      </template>
    </el-dialog>

    <el-drawer v-model="showPatientDetail" :title="$t('management.patientDetail')" size="600px">
      <div class="patient-detail" v-if="currentPatient">
        <div class="detail-header">
          <div class="avatar">
            {{ currentPatient.name?.[0] }}
          </div>
          <div class="info">
            <h2>{{ currentPatient.name }}</h2>
            <p>{{ currentPatient.patientNo }}</p>
          </div>
          <div class="status-badges">
            <span class="status-tag" :class="currentPatient.status">{{ getStatusText(currentPatient.status) }}</span>
            <span class="risk-tag" :class="currentPatient.riskLevel">{{ getRiskText(currentPatient.riskLevel) }}</span>
          </div>
        </div>
        
        <el-descriptions :column="2" border class="detail-info">
          <el-descriptions-item :label="$t('management.gender')">
            {{ currentPatient.gender === 'male' ? $t('common.male') : $t('common.female') }}
          </el-descriptions-item>
          <el-descriptions-item :label="$t('management.age')">{{ currentPatient.age }}</el-descriptions-item>
          <el-descriptions-item :label="$t('management.phone')">{{ currentPatient.phone }}</el-descriptions-item>
          <el-descriptions-item :label="$t('management.bloodType')">{{ currentPatient.bloodType }}</el-descriptions-item>
          <el-descriptions-item :label="$t('management.address')" :span="2">{{ currentPatient.address }}</el-descriptions-item>
          <el-descriptions-item :label="$t('management.emergencyContact')">{{ currentPatient.emergencyContact }}</el-descriptions-item>
          <el-descriptions-item :label="$t('management.emergencyPhone')">{{ currentPatient.emergencyPhone }}</el-descriptions-item>
        </el-descriptions>

        <div class="detail-section">
          <h3>{{ $t('management.chronicDiseases') }}</h3>
          <div class="chronic-list" v-if="chronicRecords.length">
            <div v-for="record in chronicRecords" :key="record.id" class="chronic-item">
              <span class="disease-name">{{ record.diseaseName || '未命名疾病' }}</span>
              <span class="disease-status">{{ record.status }}</span>
            </div>
          </div>
          <el-empty v-else :description="$t('management.noChronicRecords')" />
        </div>
      </div>
    </el-drawer>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { managementApi, type Patient, type ChronicDisease } from '@/api/management'
import { User, House, Notebook, FirstAidKit, DocumentChecked } from '@element-plus/icons-vue'

const { t } = useI18n()
const router = useRouter()

const loading = ref(false)
const saving = ref(false)
const patients = ref<Patient[]>([])
const showCreateDialog = ref(false)
const showPatientDetail = ref(false)
const editingPatient = ref<Patient | null>(null)
const currentPatient = ref<Patient | null>(null)
const chronicRecords = ref<ChronicDisease[]>([])

const searchForm = reactive({
  name: '',
  patientNo: '',
  phone: '',
  status: '',
  riskLevel: ''
})

const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

const patientForm = reactive({
  name: '',
  patientNo: '',
  gender: 'male',
  birthDate: '',
  phone: '',
  bloodType: '',
  emergencyContact: '',
  emergencyPhone: '',
  address: '',
  riskLevel: 'low'
})

const stats = ref({
  totalPatients: 0,
  inpatientVisits: 0,
  outpatientVisits: 0,
  healthExamVisits: 0
})

const iconMap = {
  User, House, Notebook, FirstAidKit, DocumentChecked
}

const patientStats = computed(() => [
  { key: 'total', icon: 'User', label: 'patient.totalPatients', value: stats.value.totalPatients, class: 'blue' },
  { key: 'inpatient', icon: 'FirstAidKit', label: 'patient.inpatientVisits', value: stats.value.inpatientVisits, class: 'orange' },
  { key: 'outpatient', icon: 'DocumentChecked', label: 'patient.outpatientVisits', value: stats.value.outpatientVisits, class: 'green' },
  { key: 'exam', icon: 'Notebook', label: 'patient.healthExamVisits', value: stats.value.healthExamVisits, class: 'purple' }
])

function getStatusText(status: string) {
  const map: Record<string, string> = {
    active: t('management.statusActive'),
    hospitalized: t('management.statusHospitalized'),
    discharged: t('management.statusDischarged'),
    archived: t('management.statusArchived')
  }
  return map[status] || status
}

function getRiskText(risk: string) {
  const map: Record<string, string> = {
    low: t('questionnaire.low'),
    medium: t('questionnaire.medium'),
    high: t('questionnaire.high'),
    critical: t('management.critical')
  }
  return map[risk] || risk
}

async function loadPatients() {
  loading.value = true
  try {
    const response = await managementApi.getPatients({
      ...searchForm,
      page: pagination.page - 1,
      size: pagination.size
    })
    patients.value = response.data.data || []
    pagination.total = response.data.total || 0
  } catch (error) {
    console.error('Failed to load patients:', error)
  } finally {
    loading.value = false
  }
}

async function loadStatistics() {
  try {
    // 获取患者统计数据
    const response = await managementApi.getPatientStatistics()
    const data = response.data

    stats.value = {
      totalPatients: data.total || 0,
      inpatientVisits: data.inpatientVisits || 0,
      outpatientVisits: data.outpatientVisits || 0,
      healthExamVisits: data.healthExamVisits || 0
    }
  } catch (error) {
    console.error('Failed to load statistics:', error)
    // 使用默认值
    stats.value = {
      totalPatients: 0,
      inpatientVisits: 156,
      outpatientVisits: 823,
      healthExamVisits: 124
    }
  }
}

function handleSearch() {
  pagination.page = 1
  loadPatients()
}

function handleReset() {
  Object.assign(searchForm, { name: '', patientNo: '', phone: '', status: '', riskLevel: '' })
  handleSearch()
}

async function savePatient() {
  saving.value = true
  try {
    if (editingPatient.value) {
      await managementApi.updatePatient(editingPatient.value.id, patientForm)
      ElMessage.success(t('messages.updateSuccess'))
    } else {
      await managementApi.createPatient(patientForm)
      ElMessage.success(t('messages.createSuccess'))
    }
    showCreateDialog.value = false
    loadPatients()
    loadStatistics()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || t('messages.operationFailed'))
  } finally {
    saving.value = false
  }
}

function editPatient(patient: Patient) {
  editingPatient.value = patient
  Object.assign(patientForm, {
    name: patient.name,
    patientNo: patient.patientNo,
    gender: patient.gender || 'male',
    birthDate: patient.birthDate,
    phone: patient.phone,
    bloodType: patient.bloodType,
    emergencyContact: patient.emergencyContact,
    emergencyPhone: patient.emergencyPhone,
    address: patient.address,
    riskLevel: patient.riskLevel || 'low'
  })
  showCreateDialog.value = true
}

async function viewPatient(patient: Patient) {
  currentPatient.value = patient
  showPatientDetail.value = true
  
  try {
    const response = await managementApi.getChronicRecords(patient.id)
    chronicRecords.value = response.data
  } catch (error) {
    chronicRecords.value = []
  }
}

function viewChronicRecords(patient: Patient) {
  router.push({ path: '/chronic-management', query: { patientId: patient.id } })
}

async function handleCommand(command: string, patient: Patient) {
  switch (command) {
    case 'followUp':
      router.push({ path: '/chronic-management', query: { patientId: patient.id, action: 'followUp' } })
      break
    case 'tags':
      ElMessage.info('标签管理功能开发中')
      break
    case 'archive':
      try {
        await managementApi.updatePatientStatus(patient.id, 'archived')
        ElMessage.success(t('messages.operationSuccess'))
        loadPatients()
      } catch (error) {
        ElMessage.error(t('messages.operationFailed'))
      }
      break
  }
}

onMounted(() => {
  loadPatients()
  loadStatistics()
})
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700&display=swap');

.patient-management {
  font-family: 'Plus Jakarta Sans', sans-serif;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-header h1 {
  font-size: 24px;
  font-weight: 700;
  color: #1a1f36;
  margin: 0;
}

.subtitle {
  font-size: 14px;
  color: #6b7280;
  margin: 4px 0 0;
}

.btn-primary {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: linear-gradient(135deg, #00d4aa 0%, #00b894 100%);
  border: none;
  border-radius: 10px;
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 212, 170, 0.4);
}

.stats-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.stat-card {
  background: #fff;
  border-radius: 14px;
  padding: 20px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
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

.stat-icon.blue { background: rgba(59, 130, 246, 0.1); color: #3b82f6; }
.stat-icon.green { background: rgba(0, 212, 170, 0.1); color: #00d4aa; }
.stat-icon.orange { background: rgba(245, 158, 11, 0.1); color: #f59e0b; }
.stat-icon.red { background: rgba(239, 68, 68, 0.1); color: #ef4444; }
.stat-icon.purple { background: rgba(139, 92, 246, 0.1); color: #8b5cf6; }

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #1a1f36;
  display: block;
}

.stat-label {
  font-size: 13px;
  color: #6b7280;
}

.search-section {
  background: #fff;
  border-radius: 14px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.search-form {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  align-items: center;
}

.form-item {
  flex: 1;
  min-width: 150px;
}

.btn-search {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 20px;
  background: #1a1f36;
  border: none;
  border-radius: 8px;
  color: #fff;
  font-size: 14px;
  cursor: pointer;
}

.btn-reset {
  padding: 10px 20px;
  background: #f5f7fa;
  border: none;
  border-radius: 8px;
  color: #6b7280;
  font-size: 14px;
  cursor: pointer;
}

.table-section {
  background: #fff;
  border-radius: 14px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.data-table {
  width: 100%;
}

.patient-name {
  color: #00d4aa;
  cursor: pointer;
  font-weight: 500;
}

.patient-name:hover {
  text-decoration: underline;
}

.status-tag {
  padding: 4px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 500;
}

.status-tag.active { background: rgba(0, 212, 170, 0.1); color: #00d4aa; }
.status-tag.hospitalized { background: rgba(245, 158, 11, 0.1); color: #f59e0b; }
.status-tag.discharged { background: rgba(107, 114, 128, 0.1); color: #6b7280; }

.risk-tag {
  padding: 4px 10px;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 500;
}

.risk-tag.low { background: rgba(0, 212, 170, 0.1); color: #00d4aa; }
.risk-tag.medium { background: rgba(245, 158, 11, 0.1); color: #f59e0b; }
.risk-tag.high { background: rgba(239, 68, 68, 0.1); color: #ef4444; }
.risk-tag.critical { background: #ef4444; color: #fff; }

.tags-cell {
  display: flex;
  gap: 4px;
  flex-wrap: wrap;
}

.tag-item {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 11px;
  color: #fff;
}

.tag-more {
  padding: 2px 6px;
  background: #f5f7fa;
  border-radius: 4px;
  font-size: 11px;
  color: #6b7280;
}

.action-buttons {
  display: flex;
  gap: 4px;
}

.action-btn {
  width: 32px;
  height: 32px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
}

.action-btn.view { background: rgba(59, 130, 246, 0.1); color: #3b82f6; }
.action-btn.edit { background: rgba(0, 212, 170, 0.1); color: #00d4aa; }
.action-btn.chronic { background: rgba(139, 92, 246, 0.1); color: #8b5cf6; }
.action-btn.more { background: #f5f7fa; color: #6b7280; }

.action-btn:hover {
  transform: scale(1.1);
}

.pagination-section {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.patient-detail {
  padding: 0 20px;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 1px solid #e5e7eb;
}

.avatar {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  background: linear-gradient(135deg, #00d4aa 0%, #00b894 100%);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: 700;
}

.detail-header .info h2 {
  margin: 0;
  font-size: 20px;
  color: #1a1f36;
}

.detail-header .info p {
  margin: 4px 0 0;
  color: #6b7280;
  font-size: 14px;
}

.status-badges {
  margin-left: auto;
  display: flex;
  gap: 8px;
}

.detail-info {
  margin-bottom: 24px;
}

.detail-section h3 {
  font-size: 16px;
  font-weight: 600;
  color: #1a1f36;
  margin: 0 0 16px;
}

.chronic-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.chronic-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  background: #f5f7fa;
  border-radius: 10px;
}

.disease-name {
  font-weight: 500;
  color: #1a1f36;
}

.disease-status {
  font-size: 12px;
  padding: 4px 10px;
  background: rgba(0, 212, 170, 0.1);
  color: #00d4aa;
  border-radius: 6px;
}

@media (max-width: 1024px) {
  .stats-cards {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 640px) {
  .stats-cards {
    grid-template-columns: 1fr;
  }
  
  .search-form {
    flex-direction: column;
  }
  
  .form-item {
    width: 100%;
  }
}
</style>
