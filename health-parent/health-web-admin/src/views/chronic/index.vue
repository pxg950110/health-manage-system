<template>
  <div class="chronic-list-page">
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
        <el-form-item :label="$t('chronic.patientName')">
          <el-input v-model="searchForm.patientName" :placeholder="$t('common.pleaseInput')" clearable />
        </el-form-item>
        <el-form-item :label="$t('chronic.diseaseName')">
          <el-select v-model="searchForm.diseaseName" :placeholder="$t('common.pleaseSelect')" filterable clearable>
            <el-option v-for="dt in diseaseTypes" :key="dt.id" :label="dt.name" :value="dt.name" />
          </el-select>
        </el-form-item>
        <el-form-item :label="$t('chronic.diseaseCategory')">
          <el-select v-model="searchForm.diseaseCategory" :placeholder="$t('common.pleaseSelect')" clearable>
            <el-option v-for="cat in categories" :key="cat" :label="cat" :value="cat" />
          </el-select>
        </el-form-item>
        <el-form-item :label="$t('chronic.status')">
          <el-select v-model="searchForm.status" :placeholder="$t('common.pleaseSelect')" clearable>
            <el-option :label="$t('chronic.statusActive')" value="active" />
            <el-option :label="$t('chronic.statusStable')" value="stable" />
            <el-option :label="$t('chronic.statusControlled')" value="controlled" />
            <el-option :label="$t('chronic.statusWorsening')" value="worsening" />
            <el-option :label="$t('chronic.statusResolved')" value="resolved" />
          </el-select>
        </el-form-item>
        <el-form-item :label="$t('chronic.severity')">
          <el-select v-model="searchForm.severity" :placeholder="$t('common.pleaseSelect')" clearable>
            <el-option :label="$t('chronic.severityMild')" value="mild" />
            <el-option :label="$t('chronic.severityModerate')" value="moderate" />
            <el-option :label="$t('chronic.severitySevere')" value="severe" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-checkbox v-model="searchForm.hasFollowUpDue">{{ $t('chronic.hasFollowUpDue') }}</el-checkbox>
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
      <PageActions class="table-actions">
        <el-button type="primary" @click="handleCreate">
          <el-icon><Plus /></el-icon>
          {{ $t('chronic.addChronic') }}
        </el-button>
      </PageActions>

      <DataTable
        :data="tableData"
        :loading="loading"
        :total="pagination.total"
        :page="pagination.page"
        :limit="pagination.size"
        @pagination="handlePagination"
      >
        <el-table-column prop="patientNo" :label="$t('chronic.patientNo')" width="120" />
        <el-table-column prop="patientName" :label="$t('chronic.patientName')" width="100">
          <template #default="{ row }">
            <el-link type="primary" @click="viewPatient(row)">{{ row.patientName }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="diseaseName" :label="$t('chronic.diseaseName')" min-width="150" />
        <el-table-column prop="diseaseCategory" :label="$t('chronic.diseaseCategory')" width="100" />
        <el-table-column :label="$t('chronic.severity')" width="80">
          <template #default="{ row }">
            <el-tag v-if="getSeverityLabel(row.severity)" :type="getSeverityType(row.severity)" size="small" effect="dark">
              {{ getSeverityLabel(row.severity) }}
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column :label="$t('chronic.status')" width="100">
          <template #default="{ row }">
            <el-tag v-if="getChronicStatusLabel(row.status)" :type="getChronicStatusType(row.status)" size="small">
              {{ getChronicStatusLabel(row.status) }}
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="diagnosisDate" :label="$t('chronic.diagnosisDate')" width="120" />
        <el-table-column :label="$t('chronic.followUpCount')" width="80">
          <template #default="{ row }">
            <el-badge :value="row.followUpCount" :type="row.followUpCount > 0 ? 'primary' : 'info'" />
          </template>
        </el-table-column>
        <el-table-column prop="nextFollowUp" :label="$t('chronic.nextFollowUp')" width="120">
          <template #default="{ row }">
            <span :class="{ 'text-danger': isOverdue(row.nextFollowUp) }">
              {{ row.nextFollowUp || '-' }}
            </span>
          </template>
        </el-table-column>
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
            <el-button type="success" link size="small" @click="handleAddFollowUp(row)">
              <el-icon><Calendar /></el-icon>
              {{ $t('chronic.addFollowUp') }}
            </el-button>
          </template>
        </el-table-column>
      </DataTable>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <FormDialog
      v-model="dialogVisible"
      :title="isEdit ? $t('chronic.editChronic') : $t('chronic.addChronic')"
      width="900px"
      :show-footer="true"
      :confirm-loading="submitting"
      @confirm="handleSubmit"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
        class="chronic-form"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('chronic.patientName')" prop="patientId">
              <el-select
                v-model="formData.patientId"
                :placeholder="$t('common.pleaseSelect')"
                filterable
                remote
                :remote-method="searchPatients"
                style="width: 100%"
              >
                <el-option
                  v-for="p in patientOptions"
                  :key="p.id"
                  :label="`${p.name} (${p.patientNo})`"
                  :value="p.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('chronic.diseaseName')" prop="diseaseName">
              <el-select
                v-model="formData.diseaseName"
                :placeholder="$t('common.pleaseSelect')"
                filterable
                allow-create
                style="width: 100%"
                @change="handleDiseaseChange"
              >
                <el-option v-for="dt in diseaseTypes" :key="dt.id" :label="dt.name" :value="dt.name" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('chronic.diseaseCategory')">
              <el-select v-model="formData.diseaseCategory" :placeholder="$t('common.pleaseSelect')" style="width: 100%">
                <el-option v-for="cat in categories" :key="cat" :label="cat" :value="cat" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('chronic.icdCode')">
              <el-input v-model="formData.icdCode" :placeholder="$t('common.pleaseInput')" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('chronic.diagnosisDate')">
              <el-date-picker
                v-model="formData.diagnosisDate"
                type="date"
                :placeholder="$t('common.pleaseSelect')"
                style="width: 100%"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('chronic.diagnosisHospital')">
              <el-input v-model="formData.diagnosisHospital" :placeholder="$t('common.pleaseInput')" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('chronic.severity')">
              <el-select v-model="formData.severity" :placeholder="$t('common.pleaseSelect')" style="width: 100%">
                <el-option :label="$t('chronic.severityMild')" value="mild" />
                <el-option :label="$t('chronic.severityModerate')" value="moderate" />
                <el-option :label="$t('chronic.severitySevere')" value="severe" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('chronic.stage')">
              <el-input v-model="formData.stage" :placeholder="$t('common.pleaseInput')" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('chronic.status')">
              <el-select v-model="formData.status" :placeholder="$t('common.pleaseSelect')" style="width: 100%">
                <el-option :label="$t('chronic.statusActive')" value="active" />
                <el-option :label="$t('chronic.statusStable')" value="stable" />
                <el-option :label="$t('chronic.statusControlled')" value="controlled" />
                <el-option :label="$t('chronic.statusWorsening')" value="worsening" />
                <el-option :label="$t('chronic.statusResolved')" value="resolved" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('chronic.followUpFrequency')">
              <el-input-number v-model="formData.followUpFrequency" :min="0" :max="365" style="width: 100%" />
              <span class="unit">{{ $t('chronic.daysUnit') }}</span>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item :label="$t('chronic.complications')">
          <el-select v-model="formData.complications" multiple filterable allow-create :placeholder="$t('common.pleaseSelect')" style="width: 100%">
            <el-option v-for="comp in commonComplications" :key="comp" :label="comp" :value="comp" />
          </el-select>
        </el-form-item>
        <el-form-item :label="$t('chronic.managementPlan')">
          <el-input v-model="formData.managementPlan" type="textarea" :rows="3" :placeholder="$t('common.pleaseInput')" />
        </el-form-item>
        <el-form-item :label="$t('chronic.notes')">
          <el-input v-model="formData.notes" type="textarea" :rows="2" :placeholder="$t('common.pleaseInput')" />
        </el-form-item>
      </el-form>
    </FormDialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { Plus, Search, View, Edit, Calendar, FirstAidKit, CircleCheck, Warning, Timer } from '@element-plus/icons-vue'
import DataTable from '@/components/common/DataTable.vue'
import FormDialog from '@/components/common/FormDialog.vue'
import { chronicApi, type ChronicDisease, type ChronicDiseaseFormData, type DiseaseType } from '@/api/chronic'
import { patientApi, type Patient } from '@/api/patient'
import PageActions from '@/components/common/PageActions.vue'

const { t } = useI18n()
const router = useRouter()
const route = useRoute()

// 状态
const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentChronic = ref<ChronicDisease | null>(null)
const tableData = ref<ChronicDisease[]>([])
const diseaseTypes = ref<DiseaseType[]>([])
const categories = ref<string[]>([])
const patientOptions = ref<Patient[]>([])

// 统计
const statistics = ref({
  total: 0,
  active: 0,
  stable: 0,
  controlled: 0,
  worsening: 0,
  pendingFollowUp: 0,
  highRisk: 0,
  byCategory: {}
})

// 搜索表单
const searchForm = reactive({
  patientName: '',
  diseaseName: '',
  diseaseCategory: '',
  status: '',
  severity: '',
  hasFollowUpDue: false
})

// 分页
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 表单
const formRef = ref()
const formData = reactive<ChronicDiseaseFormData>({
  patientId: 0,
  diseaseName: '',
  status: 'active',
  severity: 'moderate',
  followUpFrequency: 30
})

const formRules = {
  patientId: [{ required: true, message: t('chronic.patientRequired'), trigger: 'change' }],
  diseaseName: [{ required: true, message: t('chronic.diseaseRequired'), trigger: 'blur' }]
}

// 常见并发症
const commonComplications = [
  '糖尿病肾病', '糖尿病视网膜病变', '糖尿病神经病变',
  '高血压肾病', '冠心病', '脑卒中',
  '慢性阻塞性肺疾病', '肺心病'
]

// 统计卡片
const statisticsCards = computed(() => [
  { key: 'total', icon: FirstAidKit, label: 'chronic.totalRecords', value: statistics.value.total, class: 'card-blue' },
  { key: 'active', icon: Warning, label: 'chronic.activeRecords', value: statistics.value.active, class: 'card-orange' },
  { key: 'controlled', icon: CircleCheck, label: 'chronic.controlledRecords', value: statistics.value.controlled, class: 'card-green' },
  { key: 'pendingFollowUp', icon: Timer, label: 'chronic.pendingFollowUp', value: statistics.value.pendingFollowUp, class: 'card-red' }
])

// 辅助函数
function getSeverityType(severity: string) {
  const map: Record<string, string> = {
    mild: 'success',
    moderate: 'warning',
    severe: 'danger'
  }
  return map[severity] || 'info'
}

function getSeverityLabel(severity: string) {
  if (!severity || severity.trim() === '') return ''
  const map: Record<string, string> = {
    mild: t('chronic.severityMild'),
    moderate: t('chronic.severityModerate'),
    severe: t('chronic.severitySevere')
  }
  return map[severity] || ''
}

function getChronicStatusType(status: string) {
  const map: Record<string, string> = {
    active: 'danger',
    stable: 'success',
    controlled: 'primary',
    worsening: 'warning',
    resolved: 'info'
  }
  return map[status] || 'info'
}

function getChronicStatusLabel(status: string) {
  if (!status || status.trim() === '') return ''
  const map: Record<string, string> = {
    active: t('chronic.statusActive'),
    stable: t('chronic.statusStable'),
    controlled: t('chronic.statusControlled'),
    worsening: t('chronic.statusWorsening'),
    resolved: t('chronic.statusResolved')
  }
  return map[status] || ''
}

function isOverdue(date: string) {
  if (!date) return false
  return new Date(date) < new Date()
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
    const response = await chronicApi.getChronicDiseases(params)
    // Spring Data Page 对象使用 content 和 totalElements
    let records = response?.content || []

    // 为每条记录获取患者信息
    if (records.length > 0) {
      const patientIds = records.map(r => r.patientId).filter(id => id)
      if (patientIds.length > 0) {
        try {
          // 批量获取患者信息
          const patientPromises = patientIds.map(id => patientApi.getById(id))
          const patients = await Promise.allSettled(patientPromises)

          // 创建患者信息映射
          const patientMap = new Map<number, Patient>()
          patients.forEach(p => {
            if (p.status === 'fulfilled' && p.value?.data) {
              patientMap.set(p.value.data.id, p.value.data)
            }
          })

          // 填充患者信息到慢病记录中
          records = records.map(record => {
            const patient = patientMap.get(record.patientId)
            return {
              ...record,
              patientNo: patient?.patientNo || '',
              patientName: patient?.name || ''
            }
          })
        } catch (err) {
          console.error('Failed to load patient info:', err)
        }
      }
    }

    tableData.value = records
    pagination.total = response?.totalElements || 0
  } catch (error) {
    console.error('Failed to load chronic diseases:', error)
    ElMessage.error(t('messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

// 加载统计
async function loadStatistics() {
  try {
    const response = await chronicApi.getStatistics()
    statistics.value = response || statistics.value
  } catch (error) {
    console.error('Failed to load statistics:', error)
  }
}

// 加载疾病类型
async function loadDiseaseTypes() {
  try {
    const response = await chronicApi.getDiseaseTypes()
    diseaseTypes.value = response.data || []
  } catch (error) {
    console.error('Failed to load disease types:', error)
  }
}

// 加载分类
async function loadCategories() {
  try {
    const response = await chronicApi.getCategories()
    categories.value = response.data || []
  } catch (error) {
    console.error('Failed to load categories:', error)
  }
}

// 搜索患者
async function searchPatients(query: string) {
  if (!query) return
  try {
    const response = await patientApi.getPatients({ name: query, size: 20 })
    patientOptions.value = response.data?.data || []
  } catch (error) {
    console.error('Failed to search patients:', error)
  }
}

// 疾病选择变化
function handleDiseaseChange(name: string) {
  const disease = diseaseTypes.value.find(d => d.name === name)
  if (disease) {
    formData.diseaseCategory = disease.category
    formData.icdCode = disease.icdCode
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
    patientName: '',
    diseaseName: '',
    diseaseCategory: '',
    status: '',
    severity: '',
    hasFollowUpDue: false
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
  currentChronic.value = null
  Object.assign(formData, {
    patientId: 0,
    diseaseName: '',
    diseaseCategory: '',
    icdCode: '',
    diagnosisDate: '',
    diagnosisHospital: '',
    severity: 'moderate',
    stage: '',
    status: 'active',
    followUpFrequency: 30,
    complications: [],
    managementPlan: '',
    notes: ''
  })
  
  // 如果从患者页面跳转过来
  if (route.query.patientId) {
    formData.patientId = Number(route.query.patientId)
    searchPatients('')
  }
  
  dialogVisible.value = true
}

// 编辑
function handleEdit(row: ChronicDisease) {
  isEdit.value = true
  currentChronic.value = row
  Object.assign(formData, {
    patientId: row.patientId,
    diseaseName: row.diseaseName,
    diseaseCategory: row.diseaseCategory,
    icdCode: row.icdCode,
    diagnosisDate: row.diagnosisDate,
    diagnosisHospital: row.diagnosisHospital,
    severity: row.severity,
    stage: row.stage,
    status: row.status,
    followUpFrequency: row.followUpFrequency,
    complications: row.complications || [],
    managementPlan: row.managementPlan,
    notes: row.notes
  })
  dialogVisible.value = true
}

// 查看
function handleView(row: ChronicDisease) {
  router.push(`/chronic/${row.id}`)
}

// 查看患者
function viewPatient(row: ChronicDisease) {
  router.push(`/patient/${row.patientId}`)
}

// 添加随访
function handleAddFollowUp(row: ChronicDisease) {
  router.push({ path: '/followup', query: { chronicId: row.id, patientId: row.patientId, action: 'create' } })
}

// 提交
async function handleSubmit() {
  try {
    await formRef.value?.validate()
    submitting.value = true
    
    if (isEdit.value && currentChronic.value) {
      await chronicApi.updateChronicDisease(currentChronic.value.id, formData)
      ElMessage.success(t('messages.updateSuccess'))
    } else {
      await chronicApi.createChronicDisease(formData)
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

onMounted(() => {
  loadData()
  loadStatistics()
  loadDiseaseTypes()
  loadCategories()

  // 如果有 patientId 参数，自动打开新增弹窗
  if (route.query.patientId && route.query.action === 'create') {
    handleCreate()
  }
})
</script>

<style scoped lang="scss">
.chronic-list-page {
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

.table-card {
  border-radius: 12px;
}

.text-danger {
  color: #f56c6c;
}

.chronic-form :deep(.el-form-item) {
  margin-bottom: 18px;
}

.unit {
  margin-left: 8px;
  color: var(--color-text-tertiary);
}

.table-actions {
  margin-bottom: 16px;
}
</style>
