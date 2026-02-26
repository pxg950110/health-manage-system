<template>
  <div class="patient-list-page">
    <PageHeader :title="$t('patient.title')" :subtitle="$t('patient.subtitle')">
      <template #actions>
        <el-button @click="handleImport">
          <el-icon><Upload /></el-icon>
          {{ $t('common.import') }}
        </el-button>
        <el-button type="primary" @click="handleCreate">
          <el-icon><Plus /></el-icon>
          {{ $t('patient.addPatient') }}
        </el-button>
      </template>
    </PageHeader>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-cards">
      <el-col :span="6" v-for="stat in statisticsCards" :key="stat.key">
        <el-card shadow="hover" class="stat-card" :class="stat.class">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="32"><component :is="stat.icon" /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stat.value }}</div>
              <div class="stat-label">{{ $t(stat.label) }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 搜索区域 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item :label="$t('patient.patientName')">
          <el-input v-model="searchForm.name" :placeholder="$t('common.pleaseInput')" clearable />
        </el-form-item>
        <el-form-item :label="$t('patient.patientNo')">
          <el-input v-model="searchForm.patientNo" :placeholder="$t('common.pleaseInput')" clearable />
        </el-form-item>
        <el-form-item :label="$t('patient.phone')">
          <el-input v-model="searchForm.phone" :placeholder="$t('common.pleaseInput')" clearable />
        </el-form-item>
        <el-form-item :label="$t('patient.status')">
          <el-select v-model="searchForm.status" :placeholder="$t('common.pleaseSelect')" clearable>
            <el-option :label="$t('patient.statusActive')" value="active" />
            <el-option :label="$t('patient.statusHospitalized')" value="hospitalized" />
            <el-option :label="$t('patient.statusDischarged')" value="discharged" />
            <el-option :label="$t('patient.statusArchived')" value="archived" />
          </el-select>
        </el-form-item>
        <el-form-item :label="$t('patient.riskLevel')">
          <el-select v-model="searchForm.riskLevel" :placeholder="$t('common.pleaseSelect')" clearable>
            <el-option :label="$t('patient.riskLow')" value="low" />
            <el-option :label="$t('patient.riskMedium')" value="medium" />
            <el-option :label="$t('patient.riskHigh')" value="high" />
            <el-option :label="$t('patient.riskCritical')" value="critical" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            {{ $t('common.search') }}
          </el-button>
          <el-button @click="handleReset">{{ $t('common.reset') }}</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 数据表格 -->
    <el-card shadow="never" class="table-card">
      <DataTable
        :data="tableData"
        :loading="loading"
        :total="pagination.total"
        :page="pagination.page"
        :limit="pagination.size"
        @pagination="handlePagination"
      >
        <el-table-column prop="patientNo" :label="$t('patient.patientNo')" width="120" />
        <el-table-column prop="name" :label="$t('patient.patientName')" width="100">
          <template #default="{ row }">
            <el-link type="primary" @click="handleView(row)">{{ row.name }}</el-link>
          </template>
        </el-table-column>
        <el-table-column :label="$t('patient.gender')" width="70">
          <template #default="{ row }">
            {{ row.gender === 'male' ? $t('common.male') : row.gender === 'female' ? $t('common.female') : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="age" :label="$t('patient.age')" width="70" />
        <el-table-column prop="phone" :label="$t('patient.phone')" width="130" />
        <el-table-column :label="$t('patient.status')" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="$t('patient.riskLevel')" width="100">
          <template #default="{ row }">
            <el-tag :type="getRiskType(row.riskLevel)" size="small" effect="dark">
              {{ getRiskLabel(row.riskLevel) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="$t('patient.tags')" min-width="150">
          <template #default="{ row }">
            <el-tag
              v-for="tag in row.tags?.slice(0, 3)"
              :key="tag.id"
              :style="{ backgroundColor: tag.color, borderColor: tag.color, color: '#fff' }"
              size="small"
              class="tag-item"
            >
              {{ tag.name }}
            </el-tag>
            <el-tag v-if="row.tags?.length > 3" size="small" type="info">
              +{{ row.tags.length - 3 }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="departmentName" :label="$t('patient.department')" width="120" />
        <el-table-column :label="$t('common.operation')" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">
              <el-icon><View /></el-icon>
              {{ $t('common.view') }}
            </el-button>
            <el-button type="primary" link size="small" @click="handleEdit(row)">
              <el-icon><Edit /></el-icon>
              {{ $t('common.edit') }}
            </el-button>
            <el-dropdown trigger="click" @command="(cmd: string) => handleCommand(cmd, row)">
              <el-button type="primary" link size="small">
                {{ $t('common.more') }}
                <el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="chronic">
                    <el-icon><FirstAidKit /></el-icon>
                    {{ $t('patient.viewChronic') }}
                  </el-dropdown-item>
                  <el-dropdown-item command="followUp">
                    <el-icon><Calendar /></el-icon>
                    {{ $t('patient.addFollowUp') }}
                  </el-dropdown-item>
                  <el-dropdown-item command="tags">
                    <el-icon><PriceTag /></el-icon>
                    {{ $t('patient.manageTags') }}
                  </el-dropdown-item>
                  <el-dropdown-item command="export" divided>
                    <el-icon><Download /></el-icon>
                    {{ $t('common.export') }}
                  </el-dropdown-item>
                  <el-dropdown-item command="archive" v-if="row.status !== 'archived'">
                    <el-icon><FolderOpened /></el-icon>
                    {{ $t('patient.archive') }}
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </DataTable>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <FormDialog
      v-model="dialogVisible"
      :title="isEdit ? $t('patient.editPatient') : $t('patient.addPatient')"
      width="800px"
      :show-footer="true"
      :confirm-loading="submitting"
      @confirm="handleSubmit"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
        class="patient-form"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('patient.patientName')" prop="name">
              <el-input v-model="formData.name" :placeholder="$t('common.pleaseInput')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('patient.patientNo')">
              <el-input v-model="formData.patientNo" :placeholder="$t('patient.autoGenerate')" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('patient.gender')" prop="gender">
              <el-radio-group v-model="formData.gender">
                <el-radio value="male">{{ $t('common.male') }}</el-radio>
                <el-radio value="female">{{ $t('common.female') }}</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('patient.birthDate')">
              <el-date-picker
                v-model="formData.birthDate"
                type="date"
                :placeholder="$t('common.pleaseSelect')"
                style="width: 100%"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('patient.phone')">
              <el-input v-model="formData.phone" :placeholder="$t('common.pleaseInput')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('patient.idCard')">
              <el-input v-model="formData.idCard" :placeholder="$t('common.pleaseInput')" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('patient.bloodType')">
              <el-select v-model="formData.bloodType" :placeholder="$t('common.pleaseSelect')" style="width: 100%">
                <el-option label="A" value="A" />
                <el-option label="B" value="B" />
                <el-option label="AB" value="AB" />
                <el-option label="O" value="O" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('patient.riskLevel')">
              <el-select v-model="formData.riskLevel" :placeholder="$t('common.pleaseSelect')" style="width: 100%">
                <el-option :label="$t('patient.riskLow')" value="low" />
                <el-option :label="$t('patient.riskMedium')" value="medium" />
                <el-option :label="$t('patient.riskHigh')" value="high" />
                <el-option :label="$t('patient.riskCritical')" value="critical" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('patient.emergencyContact')">
              <el-input v-model="formData.emergencyContact" :placeholder="$t('common.pleaseInput')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('patient.emergencyPhone')">
              <el-input v-model="formData.emergencyPhone" :placeholder="$t('common.pleaseInput')" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item :label="$t('patient.address')">
          <el-input v-model="formData.address" type="textarea" :rows="2" :placeholder="$t('common.pleaseInput')" />
        </el-form-item>
        <el-form-item :label="$t('patient.allergies')">
          <el-select v-model="formData.allergies" multiple filterable allow-create :placeholder="$t('common.pleaseSelect')" style="width: 100%">
            <el-option label="青霉素" value="青霉素" />
            <el-option label="磺胺类" value="磺胺类" />
            <el-option label="头孢类" value="头孢类" />
          </el-select>
        </el-form-item>
      </el-form>
    </FormDialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Plus, Upload, Search, View, Edit, ArrowDown, 
  FirstAidKit, Calendar, PriceTag, Download, FolderOpened,
  User, CircleCheck, Warning, Timer
} from '@element-plus/icons-vue'
import PageHeader from '@/components/common/PageHeader.vue'
import DataTable from '@/components/common/DataTable.vue'
import FormDialog from '@/components/common/FormDialog.vue'
import { patientApi, type Patient, type PatientFormData, type PatientStatistics } from '@/api/patient'

const { t } = useI18n()
const router = useRouter()

// 状态
const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentPatient = ref<Patient | null>(null)
const tableData = ref<Patient[]>([])
const statistics = ref<PatientStatistics>({
  total: 0,
  active: 0,
  hospitalized: 0,
  discharged: 0,
  highRisk: 0,
  criticalRisk: 0
})

// 搜索表单
const searchForm = reactive({
  name: '',
  patientNo: '',
  phone: '',
  status: '',
  riskLevel: ''
})

// 分页
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 表单
const formRef = ref()
const formData = reactive<PatientFormData>({
  name: '',
  gender: 'male',
  riskLevel: 'low'
})

const formRules = {
  name: [{ required: true, message: t('patient.nameRequired'), trigger: 'blur' }],
  gender: [{ required: true, message: t('patient.genderRequired'), trigger: 'change' }]
}

// 统计卡片
const statisticsCards = computed(() => [
  { key: 'total', icon: User, label: 'patient.totalPatients', value: statistics.value.total, class: 'card-blue' },
  { key: 'active', icon: CircleCheck, label: 'patient.activePatients', value: statistics.value.active, class: 'card-green' },
  { key: 'hospitalized', icon: Timer, label: 'patient.hospitalizedPatients', value: statistics.value.hospitalized, class: 'card-orange' },
  { key: 'highRisk', icon: Warning, label: 'patient.highRiskPatients', value: statistics.value.highRisk + statistics.value.criticalRisk, class: 'card-red' }
])

// 获取状态类型
function getStatusType(status: string) {
  const map: Record<string, string> = {
    active: 'success',
    hospitalized: 'warning',
    discharged: 'info',
    archived: 'info'
  }
  return map[status] || 'info'
}

// 获取状态标签
function getStatusLabel(status: string) {
  const map: Record<string, string> = {
    active: t('patient.statusActive'),
    hospitalized: t('patient.statusHospitalized'),
    discharged: t('patient.statusDischarged'),
    archived: t('patient.statusArchived')
  }
  return map[status] || status
}

// 获取风险类型
function getRiskType(risk: string) {
  const map: Record<string, string> = {
    low: 'success',
    medium: 'warning',
    high: 'danger',
    critical: 'danger'
  }
  return map[risk] || 'info'
}

// 获取风险标签
function getRiskLabel(risk: string) {
  const map: Record<string, string> = {
    low: t('patient.riskLow'),
    medium: t('patient.riskMedium'),
    high: t('patient.riskHigh'),
    critical: t('patient.riskCritical')
  }
  return map[risk] || risk
}

// 加载数据
async function loadData() {
  loading.value = true
  try {
    const params = {
      ...searchForm,
      page: pagination.page - 1,
      size: pagination.size
    }
    const response = await patientApi.getPatients(params)
    // PageResult 直接返回 {page, size, total, records, ...} 结构
    tableData.value = response.data?.records || []
    pagination.total = response.data?.total || 0
  } catch (error) {
    console.error('Failed to load patients:', error)
    ElMessage.error(t('messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

// 加载统计
async function loadStatistics() {
  try {
    const response = await patientApi.getStatistics()
    statistics.value = response.data
  } catch (error) {
    console.error('Failed to load statistics:', error)
  }
}

// 搜索
function handleSearch() {
  pagination.page = 1
  loadData()
}

// 重置
function handleReset() {
  Object.assign(searchForm, {
    name: '',
    patientNo: '',
    phone: '',
    status: '',
    riskLevel: ''
  })
  handleSearch()
}

// 分页
function handlePagination(page: number, size: number) {
  pagination.page = page
  pagination.size = size
  loadData()
}

// 新增
function handleCreate() {
  isEdit.value = false
  currentPatient.value = null
  Object.assign(formData, {
    name: '',
    patientNo: '',
    gender: 'male',
    birthDate: '',
    phone: '',
    idCard: '',
    bloodType: '',
    riskLevel: 'low',
    emergencyContact: '',
    emergencyPhone: '',
    address: '',
    allergies: []
  })
  dialogVisible.value = true
}

// 编辑
function handleEdit(row: Patient) {
  isEdit.value = true
  currentPatient.value = row
  Object.assign(formData, {
    name: row.name,
    patientNo: row.patientNo,
    gender: row.gender || 'male',
    birthDate: row.birthDate,
    phone: row.phone,
    idCard: row.idCard,
    bloodType: row.bloodType,
    riskLevel: row.riskLevel || 'low',
    emergencyContact: row.emergencyContact,
    emergencyPhone: row.emergencyPhone,
    address: row.address,
    allergies: row.allergies || []
  })
  dialogVisible.value = true
}

// 查看
function handleView(row: Patient) {
  router.push(`/patient/${row.id}`)
}

// 提交
async function handleSubmit() {
  try {
    await formRef.value?.validate()
    submitting.value = true
    
    if (isEdit.value && currentPatient.value) {
      await patientApi.updatePatient(currentPatient.value.id, formData)
      ElMessage.success(t('messages.updateSuccess'))
    } else {
      await patientApi.createPatient(formData)
      ElMessage.success(t('messages.createSuccess'))
    }
    
    dialogVisible.value = false
    loadData()
    loadStatistics()
  } catch (error: any) {
    if (error !== false) {
      ElMessage.error(error.response?.data?.message || t('messages.operationFailed'))
    }
  } finally {
    submitting.value = false
  }
}

// 更多操作
async function handleCommand(command: string, row: Patient) {
  switch (command) {
    case 'chronic':
      router.push({ path: '/chronic', query: { patientId: row.id } })
      break
    case 'followUp':
      router.push({ path: '/followup', query: { patientId: row.id, action: 'create' } })
      break
    case 'tags':
      ElMessage.info(t('patient.tagsManagementComing'))
      break
    case 'export':
      try {
        const response = await patientApi.exportPatient(row.id)
        const blob = new Blob([response.data], { type: 'application/pdf' })
        const url = URL.createObjectURL(blob)
        const a = document.createElement('a')
        a.href = url
        a.download = `patient_${row.patientNo}.pdf`
        a.click()
        URL.revokeObjectURL(url)
      } catch (error) {
        ElMessage.error(t('messages.operationFailed'))
      }
      break
    case 'archive':
      try {
        await ElMessageBox.confirm(t('patient.archiveConfirm'), t('common.tip'), {
          type: 'warning'
        })
        await patientApi.updateStatus(row.id, 'archived')
        ElMessage.success(t('messages.operationSuccess'))
        loadData()
        loadStatistics()
      } catch (error) {
        // 取消操作
      }
      break
  }
}

// 导入
function handleImport() {
  ElMessage.info(t('patient.importComing'))
}

onMounted(() => {
  loadData()
  loadStatistics()
})
</script>

<style scoped>
.patient-list-page {
  padding: 0;
}

.stat-cards {
  margin-bottom: 16px;
}

.stat-card {
  border-radius: 12px;
}

.stat-card.card-blue :deep(.el-card__body) {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
}

.stat-card.card-green :deep(.el-card__body) {
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
  color: #fff;
}

.stat-card.card-orange :deep(.el-card__body) {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: #fff;
}

.stat-card.card-red :deep(.el-card__body) {
  background: linear-gradient(135deg, #eb3349 0%, #f45c43 100%);
  color: #fff;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 56px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 12px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  line-height: 1.2;
}

.stat-label {
  font-size: 14px;
  opacity: 0.9;
  margin-top: 4px;
}

.search-card {
  margin-bottom: 16px;
  border-radius: 12px;
}

/* 搜索表单中的输入框和下拉框宽度 */
.search-card :deep(.el-form-item) {
  margin-bottom: 0;
}

.search-card :deep(.el-input) {
  width: 160px;
}

.search-card :deep(.el-select) {
  width: 140px;
}

.table-card {
  border-radius: 12px;
}

.tag-item {
  margin-right: 4px;
}

.patient-form :deep(.el-form-item) {
  margin-bottom: 18px;
}

/* 表单中的下拉框宽度 */
.patient-form :deep(.el-select) {
  width: 100%;
}
</style>
