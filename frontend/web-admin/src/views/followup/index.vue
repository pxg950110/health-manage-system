<template>
  <div class="followup-list-page">
    <!-- 页面标题 -->
    <div class="page-header">
      <div class="page-header-content">
        <h1 class="page-title">{{ $t('followup.title') }}</h1>
        <p class="page-subtitle">{{ $t('followup.subtitle') }}</p>
      </div>
      <el-button type="primary" @click="handleCreate">
        <el-icon><Plus /></el-icon>
        {{ $t('followup.addFollowUp') }}
      </el-button>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-cards">
      <el-col :span="6" v-for="stat in statisticsCards" :key="stat.key">
        <div class="stat-card" :class="stat.class">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon :size="28"><component :is="stat.icon" /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stat.value }}</div>
              <div class="stat-label">{{ $t(stat.label) }}</div>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 搜索区域 -->
    <el-card shadow="never" class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item :label="$t('followup.patientName')">
          <el-input v-model="searchForm.patientName" :placeholder="$t('common.pleaseInput')" clearable />
        </el-form-item>
        <el-form-item :label="$t('followup.relatedDisease')">
          <el-input v-model="searchForm.diseaseName" :placeholder="$t('common.pleaseInput')" clearable />
        </el-form-item>
        <el-form-item :label="$t('followup.followUpType')">
          <el-select v-model="searchForm.followUpType" :placeholder="$t('common.pleaseSelect')" clearable>
            <el-option :label="$t('followup.typeOutpatient')" value="outpatient" />
            <el-option :label="$t('followup.typePhone')" value="phone" />
            <el-option :label="$t('followup.typeHome')" value="home" />
            <el-option :label="$t('followup.typeWechat')" value="wechat" />
            <el-option :label="$t('followup.typeVideo')" value="video" />
            <el-option :label="$t('followup.typeOther')" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item :label="$t('followup.status')">
          <el-select v-model="searchForm.status" :placeholder="$t('common.pleaseSelect')" clearable>
            <el-option :label="$t('followup.statusScheduled')" value="scheduled" />
            <el-option :label="$t('followup.statusCompleted')" value="completed" />
            <el-option :label="$t('followup.statusMissed')" value="missed" />
            <el-option :label="$t('followup.statusCancelled')" value="cancelled" />
          </el-select>
        </el-form-item>
        <el-form-item :label="$t('followup.conditionAssessment')">
          <el-select v-model="searchForm.conditionAssessment" :placeholder="$t('common.pleaseSelect')" clearable>
            <el-option :label="$t('followup.assessmentImproved')" value="improved" />
            <el-option :label="$t('followup.assessmentStable')" value="stable" />
            <el-option :label="$t('followup.assessmentWorsened')" value="worsened" />
          </el-select>
        </el-form-item>
        <el-form-item :label="$t('followup.followUpDate')">
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            :start-placeholder="$t('common.startDate')"
            :end-placeholder="$t('common.endDate')"
            value-format="YYYY-MM-DD"
            style="width: 240px"
          />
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
        <el-table-column prop="patientNo" :label="$t('followup.patientNo')" width="120" />
        <el-table-column prop="patientName" :label="$t('followup.patientName')" width="100">
          <template #default="{ row }">
            <el-link type="primary" @click="viewPatient(row)">{{ row.patientName }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="diseaseName" :label="$t('followup.relatedDisease')" min-width="120" />
        <el-table-column prop="followUpDate" :label="$t('followup.followUpDate')" width="120">
          <template #default="{ row }">
            {{ formatDate(row.followUpDate) }}
          </template>
        </el-table-column>
        <el-table-column :label="$t('followup.followUpType')" width="100">
          <template #default="{ row }">
            {{ getFollowUpTypeLabel(row.followUpType) }}
          </template>
        </el-table-column>
        <el-table-column :label="$t('followup.status')" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column :label="$t('followup.conditionAssessment')" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.conditionAssessment" :type="getAssessmentType(row.conditionAssessment)" size="small" effect="dark">
              {{ getAssessmentLabel(row.conditionAssessment) }}
            </el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="followerName" :label="$t('followup.follower')" width="100" />
        <el-table-column :label="$t('common.operation')" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleView(row)">
              <el-icon><View /></el-icon>
              {{ $t('common.view') }}
            </el-button>
            <el-button type="primary" link size="small" @click="handleEdit(row)" v-if="row.status === 'scheduled'">
              <el-icon><Edit /></el-icon>
              {{ $t('common.edit') }}
            </el-button>
            <el-button
              v-if="row.status === 'scheduled'"
              type="success"
              link
              size="small"
              @click="handleComplete(row)"
            >
              {{ $t('followup.complete') }}
            </el-button>
          </template>
        </el-table-column>
      </DataTable>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <FormDialog
      v-model="dialogVisible"
      :title="isEdit ? $t('followup.editFollowUp') : $t('followup.addFollowUp')"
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
        class="followup-form"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('followup.patientName')" prop="patientId">
              <el-select
                v-model="formData.patientId"
                :placeholder="$t('common.pleaseSelect')"
                filterable
                remote
                :remote-method="searchPatients"
                style="width: 100%"
                @change="handlePatientChange"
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
            <el-form-item :label="$t('followup.relatedChronic')" prop="chronicRecordId">
              <el-select v-model="formData.chronicRecordId" :placeholder="$t('common.pleaseSelect')" style="width: 100%">
                <el-option v-for="c in chronicOptions" :key="c.id" :label="c.diseaseName" :value="c.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('followup.followUpType')" prop="followUpType">
              <el-select v-model="formData.followUpType" :placeholder="$t('common.pleaseSelect')" style="width: 100%">
                <el-option :label="$t('followup.typeOutpatient')" value="outpatient" />
                <el-option :label="$t('followup.typePhone')" value="phone" />
                <el-option :label="$t('followup.typeHome')" value="home" />
                <el-option :label="$t('followup.typeWechat')" value="wechat" />
                <el-option :label="$t('followup.typeVideo')" value="video" />
                <el-option :label="$t('followup.typeOther')" value="other" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('followup.followUpDate')" prop="followUpDate">
              <el-date-picker
                v-model="formData.followUpDate"
                type="date"
                :placeholder="$t('common.pleaseSelect')"
                style="width: 100%"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">{{ $t('followup.vitalSigns') }}</el-divider>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item :label="$t('followup.bloodPressureSystolic')">
              <el-input-number v-model="formData.vitalSigns.bloodPressureSystolic" :min="60" :max="250" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item :label="$t('followup.bloodPressureDiastolic')">
              <el-input-number v-model="formData.vitalSigns.bloodPressureDiastolic" :min="40" :max="150" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item :label="$t('followup.heartRate')">
              <el-input-number v-model="formData.vitalSigns.heartRate" :min="30" :max="200" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item :label="$t('followup.bloodSugar')">
              <el-input-number v-model="formData.vitalSigns.bloodSugar" :min="0" :max="30" :precision="1" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item :label="$t('followup.bloodSugarType')">
              <el-select v-model="formData.vitalSigns.bloodSugarType" :placeholder="$t('common.pleaseSelect')" style="width: 100%">
                <el-option :label="$t('followup.sugarFasting')" value="fasting" />
                <el-option :label="$t('followup.sugarPostprandial')" value="postprandial" />
                <el-option :label="$t('followup.sugarRandom')" value="random" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item :label="$t('followup.weight')">
              <el-input-number v-model="formData.vitalSigns.weight" :min="20" :max="300" :precision="1" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-divider content-position="left">{{ $t('followup.followUpContent') }}</el-divider>

        <el-form-item :label="$t('followup.symptoms')">
          <el-input v-model="formData.symptoms" type="textarea" :rows="2" :placeholder="$t('followup.symptomsPlaceholder')" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('followup.medicationCompliance')">
              <el-select v-model="formData.medicationCompliance" :placeholder="$t('common.pleaseSelect')" style="width: 100%">
                <el-option :label="$t('followup.complianceGood')" value="good" />
                <el-option :label="$t('followup.complianceFair')" value="fair" />
                <el-option :label="$t('followup.compliancePoor')" value="poor" />
                <el-option :label="$t('followup.complianceNone')" value="none" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('followup.conditionAssessment')">
              <el-select v-model="formData.conditionAssessment" :placeholder="$t('common.pleaseSelect')" style="width: 100%">
                <el-option :label="$t('followup.assessmentImproved')" value="improved" />
                <el-option :label="$t('followup.assessmentStable')" value="stable" />
                <el-option :label="$t('followup.assessmentWorsened')" value="worsened" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item :label="$t('followup.intervention')">
          <el-input v-model="formData.intervention" type="textarea" :rows="2" :placeholder="$t('common.pleaseInput')" />
        </el-form-item>
        <el-form-item :label="$t('followup.nextPlan')">
          <el-input v-model="formData.nextPlan" type="textarea" :rows="2" :placeholder="$t('common.pleaseInput')" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('followup.nextFollowUpDate')">
              <el-date-picker
                v-model="formData.nextFollowUpDate"
                type="date"
                :placeholder="$t('common.pleaseSelect')"
                style="width: 100%"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item :label="$t('followup.notes')">
          <el-input v-model="formData.notes" type="textarea" :rows="2" :placeholder="$t('common.pleaseInput')" />
        </el-form-item>
      </el-form>
    </FormDialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { Plus, Search, View, Edit, Calendar, Timer, CircleCheck, Warning } from '@element-plus/icons-vue'
import DataTable from '@/components/common/DataTable.vue'
import FormDialog from '@/components/common/FormDialog.vue'
import { followUpApi, type FollowUpRecord, type FollowUpFormData, type FollowUpStatistics } from '@/api/followup'
import { patientApi, type Patient } from '@/api/patient'
const { t } = useI18n()
const router = useRouter()
const route = useRoute()

// 状态
const loading = ref(false)
const submitting = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const currentFollowUp = ref<FollowUpRecord | null>(null)
const tableData = ref<FollowUpRecord[]>([])
const patientOptions = ref<Patient[]>([])
const chronicOptions = ref<any[]>([])
const dateRange = ref<string[]>([])

// 统计
const statistics = ref<FollowUpStatistics>({
  total: 0,
  completed: 0,
  scheduled: 0,
  missed: 0,
  overdue: 0,
  completionRate: 0,
  byType: {},
  byAssessment: {}
})

// 搜索表单
const searchForm = reactive({
  patientName: '',
  diseaseName: '',
  followUpType: '',
  status: '',
  conditionAssessment: '',
  startDate: '',
  endDate: ''
})

// 分页
const pagination = reactive({
  page: 1,
  size: 10,
  total: 0
})

// 表单数据
const formRef = ref()
const formData = reactive<FollowUpFormData>({
  chronicRecordId: 0,
  patientId: 0,
  followUpType: 'phone',
  followUpDate: '',
  vitalSigns: {},
  symptoms: '',
  medicationCompliance: '',
  conditionAssessment: '',
  intervention: '',
  nextPlan: '',
  nextFollowUpDate: '',
  notes: ''
})

const formRules = {
  patientId: [{ required: true, message: t('followup.patientRequired'), trigger: 'change' }],
  followUpType: [{ required: true, message: t('followup.typeRequired'), trigger: 'change' }],
  followUpDate: [{ required: true, message: t('followup.dateRequired'), trigger: 'change' }]
}

// 统计卡片
const statisticsCards = computed(() => [
  { key: 'total', icon: Calendar, label: 'followup.totalRecords', value: statistics.value.total, class: 'card-blue' },
  { key: 'completed', icon: CircleCheck, label: 'followup.completedRecords', value: statistics.value.completed, class: 'card-green' },
  { key: 'scheduled', icon: Timer, label: 'followup.scheduledRecords', value: statistics.value.scheduled, class: 'card-orange' },
  { key: 'overdue', icon: Warning, label: 'followup.overdueRecords', value: statistics.value.overdue, class: 'card-red' }
])

// 监听日期范围变化
watch(dateRange, (val) => {
  if (val && val.length === 2) {
    searchForm.startDate = val[0]
    searchForm.endDate = val[1]
  } else {
    searchForm.startDate = ''
    searchForm.endDate = ''
  }
})

// 辅助函数
function formatDate(dateStr: string): string {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  if (isNaN(date.getTime())) return dateStr
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

function getFollowUpTypeLabel(type: string) {
  const map: Record<string, string> = {
    outpatient: t('followup.typeOutpatient'),
    phone: t('followup.typePhone'),
    home: t('followup.typeHome'),
    wechat: t('followup.typeWechat'),
    video: t('followup.typeVideo'),
    other: t('followup.typeOther')
  }
  return map[type] || type
}

function getStatusType(status: string) {
  const map: Record<string, string> = {
    scheduled: 'primary',
    completed: 'success',
    missed: 'danger',
    cancelled: 'info'
  }
  return map[status] || 'info'
}

function getStatusLabel(status: string) {
  const map: Record<string, string> = {
    scheduled: t('followup.statusScheduled'),
    completed: t('followup.statusCompleted'),
    missed: t('followup.statusMissed'),
    cancelled: t('followup.statusCancelled')
  }
  return map[status] || status
}

function getAssessmentType(assessment: string) {
  const map: Record<string, string> = {
    improved: 'success',
    stable: 'primary',
    worsened: 'danger'
  }
  return map[assessment] || 'info'
}

function getAssessmentLabel(assessment: string) {
  const map: Record<string, string> = {
    improved: t('followup.assessmentImproved'),
    stable: t('followup.assessmentStable'),
    worsened: t('followup.assessmentWorsened')
  }
  return map[assessment] || assessment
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
    const response = await followUpApi.getFollowUps(params)
    // Spring Data Page 对象使用 content 和 totalElements
    tableData.value = response?.content || []
    pagination.total = response?.totalElements || 0
  } catch (error) {
    console.error('Failed to load follow-ups:', error)
    ElMessage.error(t('messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

// 加载统计
async function loadStatistics() {
  try {
    const response = await followUpApi.getStatistics()
    statistics.value = response || statistics.value
  } catch (error) {
    console.error('Failed to load statistics:', error)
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

// 患者选择变化
async function handlePatientChange(patientId: number) {
  if (!patientId) {
    chronicOptions.value = []
    return
  }
  try {
    const response = await patientApi.getChronicDiseases(patientId)
    chronicOptions.value = response.data || []
    if (chronicOptions.value.length > 0 && !formData.chronicRecordId) {
      formData.chronicRecordId = chronicOptions.value[0].id
    }
  } catch (error) {
    console.error('Failed to load chronic diseases:', error)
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
    followUpType: '',
    status: '',
    conditionAssessment: '',
    startDate: '',
    endDate: ''
  })
  dateRange.value = []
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
  currentFollowUp.value = null
  Object.assign(formData, {
    chronicRecordId: 0,
    patientId: 0,
    followUpType: 'phone',
    followUpDate: new Date().toISOString().split('T')[0],
    vitalSigns: {},
    symptoms: '',
    medicationCompliance: '',
    conditionAssessment: '',
    intervention: '',
    nextPlan: '',
    nextFollowUpDate: '',
    notes: ''
  })
  
  // 如果有参数
  if (route.query.patientId) {
    formData.patientId = Number(route.query.patientId)
    handlePatientChange(formData.patientId)
  }
  if (route.query.chronicId) {
    formData.chronicRecordId = Number(route.query.chronicId)
  }
  
  dialogVisible.value = true
}

// 编辑
function handleEdit(row: FollowUpRecord) {
  isEdit.value = true
  currentFollowUp.value = row
  Object.assign(formData, {
    chronicRecordId: row.chronicRecordId,
    patientId: row.patientId,
    followUpType: row.followUpType,
    followUpDate: row.followUpDate,
    vitalSigns: row.vitalSigns || {},
    symptoms: row.symptoms || '',
    medicationCompliance: row.medicationCompliance || '',
    conditionAssessment: row.conditionAssessment || '',
    intervention: row.intervention || '',
    nextPlan: row.nextPlan || '',
    nextFollowUpDate: row.nextFollowUpDate || '',
    notes: row.notes || ''
  })
  
  handlePatientChange(row.patientId)
  dialogVisible.value = true
}

// 查看
function handleView(row: FollowUpRecord) {
  router.push(`/followup/${row.id}`)
}

// 查看患者
function viewPatient(row: FollowUpRecord) {
  router.push(`/patient/${row.patientId}`)
}

// 完成随访
function handleComplete(row: FollowUpRecord) {
  router.push({ path: `/followup/${row.id}`, query: { action: 'complete' } })
}

// 提交
async function handleSubmit() {
  try {
    await formRef.value?.validate()
    submitting.value = true
    
    if (isEdit.value && currentFollowUp.value) {
      await followUpApi.updateFollowUp(currentFollowUp.value.id, formData)
      ElMessage.success(t('messages.updateSuccess'))
    } else {
      await followUpApi.createFollowUp(formData)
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

  // 如果有 action=create 参数，自动打开新增弹窗
  if (route.query.action === 'create') {
    handleCreate()
  }
})
</script>

<style scoped lang="scss">
.followup-list-page {
  padding: 0;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
  padding: 0 4px;
}

.page-header-content {
  .page-title {
    font-size: 24px;
    font-weight: 700;
    color: var(--color-text-primary);
    margin: 0 0 4px 0;
    font-family: 'Space Grotesk', 'Inter', sans-serif;
  }

  .page-subtitle {
    font-size: 14px;
    color: var(--color-text-tertiary);
    margin: 0;
  }
}

.stat-cards {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 12px;
  padding: 20px 24px;
  background: var(--color-bg-elevated);
  border: 1px solid var(--color-border-light);
  box-shadow: var(--shadow-sm);
  transition: all 0.3s ease;

  &:hover {
    box-shadow: var(--shadow-md);
    transform: translateY(-2px);
  }
}

.stat-card.card-blue {
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
  color: #fff;
  border: none;
}

.stat-card.card-green {
  background: linear-gradient(135deg, #22C55E 0%, #16A34A 100%);
  color: #fff;
  border: none;
}

.stat-card.card-orange {
  background: linear-gradient(135deg, #F59E0B 0%, #D97706 100%);
  color: #fff;
  border: none;
}

.stat-card.card-red {
  background: linear-gradient(135deg, #EF4444 0%, #DC2626 100%);
  color: #fff;
  border: none;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon {
  width: 52px;
  height: 52px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 12px;
  flex-shrink: 0;
}

.stat-info {
  flex: 1;
  min-width: 0;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  line-height: 1.2;
  font-family: 'Space Grotesk', 'Inter', sans-serif;
}

.stat-label {
  font-size: 13px;
  opacity: 0.9;
  margin-top: 4px;
}

.search-card {
  margin-bottom: 20px;
  border-radius: 12px;
  border: 1px solid var(--color-border-light);
}

.table-card {
  border-radius: 12px;
  border: 1px solid var(--color-border-light);
}

.followup-form :deep(.el-form-item) {
  margin-bottom: 18px;
}
</style>
