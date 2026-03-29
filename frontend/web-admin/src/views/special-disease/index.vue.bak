<template>
  <div class="special-disease-page">
    <!-- 页面头部 -->
    <PageHeader
      :title="pageTitle"
      :subtitle="currentDiseaseCode ? '' : $t('specialDisease.subtitle')"
    >
      <template #extra>
        <el-button type="primary" @click="handleCreate">
          <el-icon><Plus /></el-icon>
          {{ $t('specialDisease.createRecord') }}
        </el-button>
      </template>
    </PageHeader>

    <!-- 统计卡片区域 -->
    <div class="stats-grid">
      <div
        v-for="stat in statisticsCards"
        :key="stat.key"
        class="stat-card"
        :class="stat.class"
        @click="handleStatClick(stat.key)"
      >
        <div class="stat-icon" :style="{ background: stat.gradient }">
          <el-icon :size="28"><component :is="stat.icon" /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-value">{{ stat.value }}</div>
          <div class="stat-label">{{ $t(`specialDisease.stats.${stat.key}`) }}</div>
        </div>
      </div>
    </div>

    <!-- 专病类型快捷入口（仅在总览页面显示） -->
    <div class="disease-types-section" v-if="!currentDiseaseCode">
      <h3 class="section-title">{{ $t('specialDisease.quickAccess') }}</h3>
      <div class="disease-types-grid">
        <div
          v-for="type in diseaseTypes"
          :key="type.id"
          class="disease-type-card"
          :style="{ '--type-color': type.color || '#667eea' }"
          @click="handleTypeClick(type)"
        >
          <div class="type-icon">
            <span class="icon-emoji">{{ getTypeEmoji(type.diseaseCode) }}</span>
          </div>
          <div class="type-info">
            <div class="type-name">{{ type.diseaseName }}</div>
            <div class="type-count">{{ getTypeCount(type.diseaseCode) }} {{ $t('specialDisease.patients') }}</div>
          </div>
          <el-icon class="type-arrow"><ArrowRight /></el-icon>
        </div>
      </div>
    </div>

    <!-- 搜索筛选区域 -->
    <el-card shadow="never" class="search-card">
      <div class="search-form">
        <el-input
          v-model="searchParams.patientName"
          :placeholder="$t('specialDisease.searchPatient')"
          clearable
          class="search-input"
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>

        <el-select
          v-model="searchParams.diseaseTypeId"
          :placeholder="$t('specialDisease.selectDiseaseType')"
          clearable
          class="search-select"
        >
          <el-option
            v-for="type in diseaseTypes"
            :key="type.id"
            :label="type.diseaseName"
            :value="type.id"
          />
        </el-select>

        <el-select
          v-model="searchParams.riskLevel"
          :placeholder="$t('specialDisease.selectRiskLevel')"
          clearable
          class="search-select"
        >
          <el-option label="低危" value="low" />
          <el-option label="中危" value="medium" />
          <el-option label="高危" value="high" />
          <el-option label="极高危" value="very_high" />
        </el-select>

        <el-select
          v-model="searchParams.status"
          :placeholder="$t('specialDisease.selectStatus')"
          clearable
          class="search-select"
        >
          <el-option :label="$t('specialDisease.statusActive')" value="active" />
          <el-option :label="$t('specialDisease.statusStable')" value="stable" />
          <el-option :label="$t('specialDisease.statusControlled')" value="controlled" />
          <el-option :label="$t('specialDisease.statusWorsening')" value="worsening" />
        </el-select>

        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>
          {{ $t('common.search') }}
        </el-button>

        <el-button @click="handleReset">
          <el-icon><Refresh /></el-icon>
          {{ $t('common.reset') }}
        </el-button>
      </div>
    </el-card>

    <!-- 数据表格 -->
    <el-card shadow="never" class="table-card">
      <el-table
        :data="records"
        v-loading="loading"
        stripe
        class="data-table"
        @row-click="handleRowClick"
      >
        <el-table-column prop="patientName" :label="$t('specialDisease.patientName')" width="120">
          <template #default="{ row }">
            <div class="patient-cell">
              <el-avatar :size="36" class="patient-avatar">
                {{ row.patientName?.charAt(0) }}
              </el-avatar>
              <div class="patient-info">
                <div class="patient-name">{{ row.patientName }}</div>
                <div class="patient-no">{{ row.patientNo }}</div>
              </div>
            </div>
          </template>
        </el-table-column>

        <el-table-column :label="$t('specialDisease.diseaseType')" width="150">
          <template #default="{ row }">
            <div class="disease-cell">
              <el-tag
                :style="{ background: getDiseaseColor(row.diseaseCode), borderColor: getDiseaseColor(row.diseaseCode) }"
                effect="dark"
                size="small"
              >
                {{ row.diseaseName }}
              </el-tag>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="diagnosisDate" :label="$t('specialDisease.diagnosisDate')" width="120" />

        <el-table-column :label="$t('specialDisease.severity')" width="100">
          <template #default="{ row }">
            <el-tag :type="getSeverityType(row.severity)" size="small" effect="light">
              {{ getSeverityLabel(row.severity) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column :label="$t('specialDisease.riskLevel')" width="100">
          <template #default="{ row }">
            <div class="risk-level" :class="`risk-${row.riskLevel}`">
              <span class="risk-dot"></span>
              {{ getRiskLevelLabel(row.riskLevel) }}
            </div>
          </template>
        </el-table-column>

        <el-table-column :label="$t('specialDisease.status')" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column :label="$t('specialDisease.nextFollowUp')" width="120">
          <template #default="{ row }">
            <div :class="{ 'overdue': isOverdue(row.nextFollowUp) }">
              {{ row.nextFollowUp || '-' }}
              <el-icon v-if="isOverdue(row.nextFollowUp)" class="overdue-icon"><WarningFilled /></el-icon>
            </div>
          </template>
        </el-table-column>

        <el-table-column :label="$t('common.operation')" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click.stop="handleView(row)">
              {{ $t('common.view') }}
            </el-button>
            <el-button type="primary" link size="small" @click.stop="handleEdit(row)">
              {{ $t('common.edit') }}
            </el-button>
            <el-button type="success" link size="small" @click.stop="handleAddAssessment(row)">
              {{ $t('specialDisease.addAssessment') }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="searchParams.page"
          v-model:page-size="searchParams.size"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSearch"
          @current-change="handleSearch"
        />
      </div>
    </el-card>

    <!-- 创建/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? $t('specialDisease.editRecord') : $t('specialDisease.createRecord')"
      width="640px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
        class="record-form"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('specialDisease.patientName')" prop="patientId">
              <el-select
                v-model="formData.patientId"
                :placeholder="$t('specialDisease.selectPatient')"
                filterable
                remote
                :remote-method="searchPatients"
                :loading="patientLoading"
                style="width: 100%"
              >
                <el-option
                  v-for="patient in patientOptions"
                  :key="patient.id"
                  :label="`${patient.name} (${patient.patientNo})`"
                  :value="patient.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('specialDisease.diseaseType')" prop="diseaseTypeId">
              <el-select
                v-model="formData.diseaseTypeId"
                :placeholder="$t('specialDisease.selectDiseaseType')"
                style="width: 100%"
                @change="handleDiseaseTypeChange"
              >
                <el-option
                  v-for="type in diseaseTypes"
                  :key="type.id"
                  :label="type.diseaseName"
                  :value="type.id"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('specialDisease.diagnosisDate')">
              <el-date-picker
                v-model="formData.diagnosisDate"
                type="date"
                :placeholder="$t('specialDisease.selectDate')"
                style="width: 100%"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('specialDisease.icdCode')">
              <el-input v-model="formData.icdCode" :placeholder="$t('specialDisease.enterIcdCode')" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('specialDisease.diagnosisHospital')">
              <el-input v-model="formData.diagnosisHospital" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('specialDisease.diagnosisDoctor')">
              <el-input v-model="formData.diagnosisDoctor" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('specialDisease.severity')">
              <el-select v-model="formData.severity" style="width: 100%">
                <el-option label="轻度" value="mild" />
                <el-option label="中度" value="moderate" />
                <el-option label="重度" value="severe" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('specialDisease.riskLevel')">
              <el-select v-model="formData.riskLevel" style="width: 100%">
                <el-option label="低危" value="low" />
                <el-option label="中危" value="medium" />
                <el-option label="高危" value="high" />
                <el-option label="极高危" value="very_high" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="$t('specialDisease.stage')">
              <el-input v-model="formData.stage" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="$t('specialDisease.followUpFrequency')">
              <el-input-number v-model="formData.followUpFrequency" :min="1" :max="365" />
              <span class="unit-label">{{ $t('specialDisease.days') }}</span>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item :label="$t('specialDisease.managementPlan')">
          <el-input
            v-model="formData.managementPlan"
            type="textarea"
            :rows="3"
            :placeholder="$t('specialDisease.enterManagementPlan')"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">{{ $t('common.cancel') }}</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          {{ $t('common.confirm') }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import {
  Plus, Search, Refresh, ArrowRight, WarningFilled,
  User, DataAnalysis, Warning, Calendar, Document
} from '@element-plus/icons-vue'
import PageHeader from '@/components/common/PageHeader.vue'
import {
  specialDiseaseApi,
  specialDiseaseTypeApi,
  type SpecialDiseaseRecord,
  type SpecialDiseaseType,
  type CreateSpecialDiseaseRequest,
  type SpecialDiseaseStatistics,
} from '@/api/special-disease'
import { patientApi } from '@/api/patient'

// 定义 props
const props = defineProps<{
  diseaseCode?: string
}>()

const { t } = useI18n()
const router = useRouter()
const route = useRoute()

// 当前专病类型编码（优先使用props，其次使用路由参数）
const currentDiseaseCode = ref<string>(props.diseaseCode || '')

// 状态
const loading = ref(false)
const submitting = ref(false)
const patientLoading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const records = ref<SpecialDiseaseRecord[]>([])
const diseaseTypes = ref<SpecialDiseaseType[]>([])
const patientOptions = ref<any[]>([])
const statistics = ref<SpecialDiseaseStatistics | null>(null)
const total = ref(0)

const searchParams = reactive({
  patientName: '',
  diseaseTypeId: undefined as number | undefined,
  riskLevel: '',
  status: '',
  page: 1,
  size: 10
})

const formData = reactive<CreateSpecialDiseaseRequest>({
  patientId: 0,
  diseaseTypeId: 0,
  diagnosisDate: '',
  diagnosisHospital: '',
  diagnosisDoctor: '',
  icdCode: '',
  severity: 'mild',
  riskLevel: 'low',
  stage: '',
  managementPlan: '',
  followUpFrequency: 30,
  status: 'active'
})

const formRef = ref()
const formRules = {
  patientId: [{ required: true, message: t('specialDisease.selectPatient'), trigger: 'change' }],
  diseaseTypeId: [{ required: true, message: t('specialDisease.selectDiseaseType'), trigger: 'change' }]
}

// 统计卡片配置
const statisticsCards = computed(() => [
  {
    key: 'total',
    value: statistics.value?.total || 0,
    icon: User,
    gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    class: 'card-primary'
  },
  {
    key: 'active',
    value: statistics.value?.active || 0,
    icon: DataAnalysis,
    gradient: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
    class: 'card-danger'
  },
  {
    key: 'highRisk',
    value: statistics.value?.highRisk || 0,
    icon: Warning,
    gradient: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)',
    class: 'card-warning'
  },
  {
    key: 'pendingFollowUp',
    value: statistics.value?.pendingFollowUp || 0,
    icon: Calendar,
    gradient: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
    class: 'card-info'
  }
])

// 疾病类型对应颜色
const diseaseColors: Record<string, string> = {
  DIABETES: '#E74C3C',
  HYPERTENSION: '#3498DB',
  CHD: '#9B59B6',
  STROKE: '#1ABC9C',
  COPD: '#F39C12'
}

// 疾病类型对应emoji
const diseaseEmojis: Record<string, string> = {
  DIABETES: '🩺',
  HYPERTENSION: '💓',
  CHD: '❤️',
  STROKE: '🧠',
  COPD: '🫁'
}

// 辅助函数
function getDiseaseColor(code?: string) {
  return diseaseColors[code || ''] || '#667eea'
}

function getTypeEmoji(code?: string) {
  return diseaseEmojis[code || ''] || '🏥'
}

function getTypeCount(code?: string) {
  return statistics.value?.byDiseaseType?.[code || ''] || 0
}

function getSeverityType(severity?: string) {
  const map: Record<string, string> = {
    mild: 'success',
    moderate: 'warning',
    severe: 'danger'
  }
  return map[severity || ''] || 'info'
}

function getSeverityLabel(severity?: string) {
  const map: Record<string, string> = {
    mild: t('specialDisease.severityMild'),
    moderate: t('specialDisease.severityModerate'),
    severe: t('specialDisease.severitySevere')
  }
  return map[severity || ''] || severity
}

function getRiskLevelLabel(level?: string) {
  const map: Record<string, string> = {
    low: t('specialDisease.riskLow'),
    medium: t('specialDisease.riskMedium'),
    high: t('specialDisease.riskHigh'),
    very_high: t('specialDisease.riskVeryHigh')
  }
  return map[level || ''] || level
}

function getStatusType(status?: string) {
  const map: Record<string, string> = {
    active: 'danger',
    stable: 'success',
    controlled: 'primary',
    worsening: 'warning',
    resolved: 'info'
  }
  return map[status || ''] || 'info'
}

function getStatusLabel(status?: string) {
  const map: Record<string, string> = {
    active: t('specialDisease.statusActive'),
    stable: t('specialDisease.statusStable'),
    controlled: t('specialDisease.statusControlled'),
    worsening: t('specialDisease.statusWorsening'),
    resolved: t('specialDisease.statusResolved')
  }
  return map[status || ''] || status
}

function isOverdue(date?: string) {
  if (!date) return false
  return new Date(date) < new Date()
}

// 加载数据
async function loadDiseaseTypes() {
  try {
    const response = await specialDiseaseTypeApi.getTypes({ status: 'active' })
    diseaseTypes.value = response.data || []
  } catch (error) {
    console.error('Failed to load disease types:', error)
  }
}

async function loadStatistics() {
  try {
    const response = await specialDiseaseApi.getStatistics()
    statistics.value = response.data
  } catch (error) {
    console.error('Failed to load statistics:', error)
  }
}

async function loadRecords() {
  loading.value = true
  try {
    const params = { ...searchParams }
    // 移除空值参数
    Object.keys(params).forEach(key => {
      if (!params[key as keyof typeof params]) {
        delete params[key as keyof typeof params]
      }
    })
    const response = await specialDiseaseApi.getRecords(params as any)
    records.value = response.data?.data || response.data || []
    total.value = response.data?.total || 0
  } catch (error) {
    console.error('Failed to load records:', error)
    ElMessage.error(t('messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

async function searchPatients(query: string) {
  if (!query) return
  patientLoading.value = true
  try {
    const response = await patientApi.searchPatients({ name: query, size: 20 })
    patientOptions.value = response.data?.data || response.data || []
  } catch (error) {
    console.error('Failed to search patients:', error)
  } finally {
    patientLoading.value = false
  }
}

// 事件处理
function handleSearch() {
  searchParams.page = 1
  loadRecords()
}

function handleReset() {
  searchParams.patientName = ''
  searchParams.diseaseTypeId = undefined
  searchParams.riskLevel = ''
  searchParams.status = ''
  searchParams.page = 1
  loadRecords()
}

function handleStatClick(key: string) {
  if (key === 'highRisk') {
    searchParams.riskLevel = 'high'
  } else if (key === 'pendingFollowUp') {
    searchParams.status = 'active'
  }
  handleSearch()
}

function handleTypeClick(type: SpecialDiseaseType) {
  searchParams.diseaseTypeId = type.id
  handleSearch()
}

function handleCreate() {
  isEdit.value = false
  Object.assign(formData, {
    patientId: 0,
    diseaseTypeId: 0,
    diagnosisDate: '',
    diagnosisHospital: '',
    diagnosisDoctor: '',
    icdCode: '',
    severity: 'mild',
    riskLevel: 'low',
    stage: '',
    managementPlan: '',
    followUpFrequency: 30,
    status: 'active'
  })
  dialogVisible.value = true
}

function handleView(row: SpecialDiseaseRecord) {
  router.push(`/special-disease/${row.id}`)
}

function handleEdit(row: SpecialDiseaseRecord) {
  isEdit.value = true
  Object.assign(formData, row)
  dialogVisible.value = true
}

function handleRowClick(row: SpecialDiseaseRecord) {
  handleView(row)
}

function handleAddAssessment(row: SpecialDiseaseRecord) {
  router.push({
    path: `/special-disease/${row.id}`,
    query: { tab: 'assessment', action: 'create' }
  })
}

async function handleDiseaseTypeChange(typeId: number) {
  const type = diseaseTypes.value.find(t => t.id === typeId)
  if (type) {
    formData.followUpFrequency = type.followUpTemplateId ? 30 : 30
  }
}

async function handleSubmit() {
  try {
    await formRef.value?.validate()
    submitting.value = true

    if (isEdit.value) {
      await specialDiseaseApi.updateRecord(formData.id!, formData)
      ElMessage.success(t('messages.updateSuccess'))
    } else {
      await specialDiseaseApi.createRecord(formData)
      ElMessage.success(t('messages.createSuccess'))
    }

    dialogVisible.value = false
    loadRecords()
    loadStatistics()
  } catch (error) {
    console.error('Failed to save record:', error)
    ElMessage.error(t('messages.saveFailed'))
  } finally {
    submitting.value = false
  }
}

// 专病类型映射（编码 -> 名称）
const diseaseNameMap: Record<string, string> = {
  DIABETES: '2型糖尿病',
  HYPERTENSION: '原发性高血压',
  CHD: '冠状动脉粥样硬化性心脏病',
  STROKE: '脑卒中',
  COPD: '慢性阻塞性肺疾病'
}

// 页面标题（根据路由参数动态显示）
const pageTitle = computed(() => {
  const code = currentDiseaseCode.value
  if (code && diseaseNameMap[code]) {
    return diseaseNameMap[code] + '管理'
  }
  return t('specialDisease.title')
})

// 根据疾病编码获取类型ID
function getDiseaseTypeIdByCode(code: string): number | undefined {
  const type = diseaseTypes.value.find(t => t.diseaseCode === code)
  return type?.id
}

// 监听 props 变化
watch(() => props.diseaseCode, (code) => {
  if (code) {
    currentDiseaseCode.value = code
    // 设置筛选条件
    const typeId = getDiseaseTypeIdByCode(code)
    if (typeId) {
      searchParams.diseaseTypeId = typeId
    }
    handleSearch()
  }
}, { immediate: true })

onMounted(async () => {
  await loadDiseaseTypes()

  // 检查 props 传入的疾病编码
  if (props.diseaseCode) {
    currentDiseaseCode.value = props.diseaseCode
    // 设置筛选条件
    const typeId = getDiseaseTypeIdByCode(props.diseaseCode)
    if (typeId) {
      searchParams.diseaseTypeId = typeId
    }
  }

  loadStatistics()
  loadRecords()
})
</script>

<style scoped lang="scss">
.special-disease-page {
  padding: 0;
}

// 统计卡片网格
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px 24px;
  background: var(--el-bg-color);
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid var(--el-border-color-light);

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 12px 24px rgba(0, 0, 0, 0.1);
  }
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--el-text-color-primary);
  line-height: 1.2;
}

.stat-label {
  font-size: 13px;
  color: var(--el-text-color-secondary);
  margin-top: 4px;
}

// 专病类型快捷入口
.disease-types-section {
  margin-bottom: 24px;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  margin-bottom: 16px;
}

.disease-types-grid {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 16px;
}

.disease-type-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  background: var(--el-bg-color);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;

  &:hover {
    border-color: var(--type-color);
    transform: translateX(4px);

    .type-arrow {
      opacity: 1;
      transform: translateX(4px);
    }
  }
}

.type-icon {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  background: linear-gradient(135deg, var(--type-color) 0%, color-mix(in srgb, var(--type-color) 70%, white) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.icon-emoji {
  font-size: 22px;
}

.type-info {
  flex: 1;
}

.type-name {
  font-size: 14px;
  font-weight: 600;
  color: var(--el-text-color-primary);
}

.type-count {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  margin-top: 2px;
}

.type-arrow {
  opacity: 0;
  color: var(--type-color);
  transition: all 0.3s ease;
}

// 搜索卡片
.search-card {
  margin-bottom: 20px;
  border-radius: 12px;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  align-items: center;
}

.search-input {
  width: 200px;
}

.search-select {
  width: 160px;
}

// 表格卡片
.table-card {
  border-radius: 12px;
}

.data-table {
  width: 100%;
}

.patient-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.patient-avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  font-weight: 600;
}

.patient-name {
  font-weight: 500;
}

.patient-no {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

// 风险等级样式
.risk-level {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;

  &.risk-low {
    color: #67c23a;
    .risk-dot { background: #67c23a; }
  }
  &.risk-medium {
    color: #e6a23c;
    .risk-dot { background: #e6a23c; }
  }
  &.risk-high {
    color: #f56c6c;
    .risk-dot { background: #f56c6c; }
  }
  &.risk-very_high {
    color: #c45656;
    .risk-dot { background: #c45656; }
  }
}

.risk-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.overdue {
  color: #f56c6c;
  font-weight: 500;
}

.overdue-icon {
  margin-left: 4px;
  animation: pulse 1s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

// 分页
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  padding: 16px 0;
}

// 表单
.record-form {
  padding: 10px 20px;
}

.unit-label {
  margin-left: 8px;
  color: var(--el-text-color-secondary);
}

// 响应式
@media (max-width: 1400px) {
  .disease-types-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
  .disease-types-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .search-form {
    flex-direction: column;
  }
  .search-input,
  .search-select {
    width: 100%;
  }
}
</style>
