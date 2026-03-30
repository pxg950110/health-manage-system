<template>
  <div class="special-disease-records">
    <!-- 页面头部 -->
    <PageHeader
      title="专病档案列表"
      :subtitle="t('specialDisease.subtitle')"
    >
      <template #actions>
        <el-button type="primary" @click="handleCreate">
          <el-icon><Plus /></el-icon>
          {{ t('specialDisease.createRecord') }}
        </el-button>
      </template>
    </PageHeader>

    <!-- 搜索筛选区域 -->
    <el-card shadow="never" class="search-card">
      <div class="search-form">
        <el-input
          v-model="searchParams.patientName"
          :placeholder="t('specialDisease.searchPatient')"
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
          :placeholder="t('specialDisease.selectDiseaseType')"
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
          :placeholder="t('specialDisease.selectRiskLevel')"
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
          :placeholder="t('specialDisease.selectStatus')"
          clearable
          class="search-select"
        >
          <el-option :label="t('specialDisease.statusActive')" value="active" />
          <el-option :label="t('specialDisease.statusStable')" value="stable" />
          <el-option :label="t('specialDisease.statusControlled')" value="controlled" />
          <el-option :label="t('specialDisease.statusWorsening')" value="worsening" />
        </el-select>

        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>
          {{ t('common.search') }}
        </el-button>

        <el-button @click="handleReset">
          <el-icon><Refresh /></el-icon>
          {{ t('common.reset') }}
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
        :row-class-name="rowClassName"
        @row-click="handleRowClick"
      >
        <!-- 患者信息 -->
        <el-table-column prop="patientName" :label="t('specialDisease.patientName')" width="180">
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

        <!-- 病种标签 -->
        <el-table-column :label="t('specialDisease.diseaseType')" width="150">
          <template #default="{ row }">
            <el-tag
              :style="{
                background: getDiseaseColor(row.diseaseCode),
                borderColor: getDiseaseColor(row.diseaseCode)
              }"
              effect="dark"
              size="small"
            >
              {{ row.diseaseName }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 确诊日期 -->
        <el-table-column prop="diagnosisDate" :label="t('specialDisease.diagnosisDate')" width="120" />

        <!-- 严重度 -->
        <el-table-column :label="t('specialDisease.severity')" width="100">
          <template #default="{ row }">
            <el-tag :type="getSeverityInfo(row.severity).type" size="small" effect="light">
              {{ getSeverityInfo(row.severity).label }}
            </el-tag>
          </template>
        </el-table-column>

        <!-- 风险等级 -->
        <el-table-column :label="t('specialDisease.riskLevel')" width="100">
          <template #default="{ row }">
            <RiskBadge :level="row.riskLevel || 'low'" />
          </template>
        </el-table-column>

        <!-- 下次随访 -->
        <el-table-column :label="t('specialDisease.nextFollowUp')" width="130">
          <template #default="{ row }">
            <div :class="{ 'overdue-text': isOverdue(row.nextFollowUp) }">
              {{ row.nextFollowUp || '-' }}
              <el-icon v-if="isOverdue(row.nextFollowUp)" class="overdue-icon"><WarningFilled /></el-icon>
            </div>
          </template>
        </el-table-column>

        <!-- 最近指标 -->
        <el-table-column label="最近指标" min-width="160">
          <template #default="{ row }">
            <div class="indicator-tags" v-if="row.lastIndicators?.length">
              <el-tag
                v-for="ind in row.lastIndicators.slice(0, 3)"
                :key="ind.code"
                :type="ind.isAbnormal ? 'danger' : 'success'"
                size="small"
                effect="plain"
                class="indicator-tag"
              >
                {{ ind.indicatorName }}: {{ ind.indicatorValue }}{{ ind.unit }}
              </el-tag>
            </div>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>

        <!-- 操作 -->
        <el-table-column :label="t('common.operation')" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click.stop="handleView(row)">
              {{ t('common.view') }}
            </el-button>
            <el-button type="primary" link size="small" @click.stop="handleEdit(row)">
              {{ t('common.edit') }}
            </el-button>
            <el-button type="success" link size="small" @click.stop="handleAddAssessment(row)">
              {{ t('specialDisease.addAssessment') }}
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
          @current-change="loadRecords"
        />
      </div>
    </el-card>

    <!-- 创建/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? t('specialDisease.editRecord') : t('specialDisease.createRecord')"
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
            <el-form-item :label="t('specialDisease.patientName')" prop="patientId">
              <el-select
                v-model="formData.patientId"
                :placeholder="t('specialDisease.selectPatient')"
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
            <el-form-item :label="t('specialDisease.diseaseType')" prop="diseaseTypeId">
              <el-select
                v-model="formData.diseaseTypeId"
                :placeholder="t('specialDisease.selectDiseaseType')"
                style="width: 100%"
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
            <el-form-item :label="t('specialDisease.diagnosisDate')">
              <el-date-picker
                v-model="formData.diagnosisDate"
                type="date"
                :placeholder="t('specialDisease.selectDate')"
                style="width: 100%"
                value-format="YYYY-MM-DD"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="t('specialDisease.icdCode')">
              <el-input v-model="formData.icdCode" :placeholder="t('specialDisease.enterIcdCode')" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item :label="t('specialDisease.severity')">
              <el-select v-model="formData.severity" style="width: 100%">
                <el-option label="轻度" value="mild" />
                <el-option label="中度" value="moderate" />
                <el-option label="重度" value="severe" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="t('specialDisease.riskLevel')">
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
            <el-form-item :label="t('specialDisease.stage')">
              <el-input v-model="formData.stage" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item :label="t('specialDisease.followUpFrequency')">
              <el-input-number v-model="formData.followUpFrequency" :min="1" :max="365" />
              <span class="unit-label">{{ t('specialDisease.days') }}</span>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item :label="t('specialDisease.managementPlan')">
          <el-input
            v-model="formData.managementPlan"
            type="textarea"
            :rows="3"
            :placeholder="t('specialDisease.enterManagementPlan')"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitting">
          {{ t('common.confirm') }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { Plus, Search, Refresh, WarningFilled } from '@element-plus/icons-vue'
import PageHeader from '@/components/common/PageHeader.vue'
import RiskBadge from '../components/RiskBadge.vue'
import {
  specialDiseaseApi,
  specialDiseaseTypeApi,
  type SpecialDiseaseRecord,
  type SpecialDiseaseType,
  type CreateSpecialDiseaseRequest,
} from '@/api/special-disease'
import { patientApi } from '@/api/patient'
import { getDiseaseColor } from '../composables/diseaseConfigs'
import { useSpecialDisease } from '../composables/useSpecialDisease'

const router = useRouter()
const route = useRoute()
const { t } = useI18n()
const { getSeverityInfo, isOverdue } = useSpecialDisease()

// 状态
const loading = ref(false)
const submitting = ref(false)
const patientLoading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const records = ref<SpecialDiseaseRecord[]>([])
const diseaseTypes = ref<SpecialDiseaseType[]>([])
const patientOptions = ref<any[]>([])
const total = ref(0)

const searchParams = reactive({
  patientName: '',
  diseaseTypeId: undefined as number | undefined,
  riskLevel: '',
  status: '',
  page: 1,
  size: 10,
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
  status: 'active',
})

const formRef = ref()
const formRules = {
  patientId: [{ required: true, message: t('specialDisease.selectPatient'), trigger: 'change' }],
  diseaseTypeId: [{ required: true, message: t('specialDisease.selectDiseaseType'), trigger: 'change' }],
}

// 加载病种列表
async function loadDiseaseTypes() {
  try {
    const response = await specialDiseaseTypeApi.getTypes({ status: 'active' })
    diseaseTypes.value = response.data || []
  } catch (error) {
    console.error('Failed to load disease types:', error)
  }
}

// 加载档案列表
async function loadRecords() {
  loading.value = true
  try {
    const params: Record<string, any> = {}
    if (searchParams.patientName) params.patientName = searchParams.patientName
    if (searchParams.diseaseTypeId) params.diseaseTypeId = searchParams.diseaseTypeId
    if (searchParams.riskLevel) params.riskLevel = searchParams.riskLevel
    if (searchParams.status) params.status = searchParams.status
    params.page = searchParams.page - 1
    params.size = searchParams.size

    const response = await specialDiseaseApi.getRecords(params as any)
    const pageData = response.data ?? response
    records.value = pageData?.content || []
    total.value = pageData?.totalElements || 0
  } catch (error) {
    console.error('Failed to load records:', error)
    ElMessage.error(t('messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

// 搜索患者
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
    status: 'active',
  })
  dialogVisible.value = true
}

function handleView(row: SpecialDiseaseRecord) {
  router.push(`/special-disease/records/${row.id}`)
}

function handleEdit(row: SpecialDiseaseRecord) {
  isEdit.value = true
  Object.assign(formData, row)
  dialogVisible.value = true
}

function handleRowClick(row: SpecialDiseaseRecord) {
  router.push(`/special-disease/records/${row.id}`)
}

function handleAddAssessment(row: SpecialDiseaseRecord) {
  router.push({
    path: `/special-disease/records/${row.id}`,
    query: { tab: 'assessment', action: 'create' },
  })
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
  } catch (error) {
    console.error('Failed to save record:', error)
    ElMessage.error(t('messages.saveFailed'))
  } finally {
    submitting.value = false
  }
}

// 随访超期行样式
function rowClassName({ row }: { row: SpecialDiseaseRecord }): string {
  return isOverdue(row.nextFollowUp) ? 'overdue-row' : ''
}

// 从路由 query 初始化筛选条件
function initFromQuery() {
  const q = route.query
  if (q.riskLevel) searchParams.riskLevel = q.riskLevel as string
  if (q.status) searchParams.status = q.status as string
  if (q.diseaseTypeId) searchParams.diseaseTypeId = Number(q.diseaseTypeId)
  if (q.patientName) searchParams.patientName = q.patientName as string
}

onMounted(async () => {
  initFromQuery()
  await loadDiseaseTypes()
  loadRecords()
})
</script>

<style scoped lang="scss">
.special-disease-records {
  padding: 0;
}

// 搜索卡片
.search-card {
  margin-bottom: 20px;
  border-radius: var(--radius-lg);
  border: 1px solid var(--color-border-light);
  box-shadow: var(--shadow-sm);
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
  border-radius: var(--radius-lg);
  border: 1px solid var(--color-border-light);
  box-shadow: var(--shadow-sm);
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
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
  color: white;
  font-weight: 600;
  flex-shrink: 0;
}

.patient-name {
  font-weight: 500;
}

.patient-no {
  font-size: 12px;
  color: var(--color-text-secondary);
}

// 指标标签
.indicator-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.indicator-tag {
  font-size: 12px;
}

.text-muted {
  color: var(--color-text-tertiary);
}

// 超期
.overdue-text {
  color: var(--color-danger);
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
  color: var(--color-text-secondary);
}

// 响应式
@media (max-width: 768px) {
  .search-form {
    flex-direction: column;
  }
  .search-input,
  .search-select {
    width: 100%;
  }
}
</style>

<style lang="scss">
// 超期行红色高亮（非scoped）
.el-table .overdue-row {
  --el-table-tr-bg-color: rgba(239, 68, 68, 0.06);
  td {
    background: rgba(239, 68, 68, 0.06) !important;
  }
}
</style>
