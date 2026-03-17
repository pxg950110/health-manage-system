<template>
  <div class="special-disease-detail" v-loading="loading">
    <PageActions class="page-actions-top">
      <el-button @click="handleBack">
        <el-icon><ArrowLeft /></el-icon>
        {{ $t('common.back') }}
      </el-button>
      <el-button type="primary" @click="handleEdit">
        <el-icon><Edit /></el-icon>
        {{ $t('common.edit') }}
      </el-button>
      <el-button type="success" @click="handleAddAssessment">
        <el-icon><DocumentChecked /></el-icon>
        {{ $t('specialDisease.addAssessment') }}
      </el-button>
      <el-button type="warning" @click="handleAddIndicator">
        <el-icon><TrendCharts /></el-icon>
        {{ $t('specialDisease.addIndicator') }}
      </el-button>
    </PageActions>

    <template v-if="record">
      <!-- 档案头部信息卡片 -->
      <el-card shadow="never" class="header-card">
        <div class="record-header">
          <div class="disease-badge" :style="{ background: getDiseaseGradient(record.diseaseCode) }">
            <span class="badge-emoji">{{ getTypeEmoji(record.diseaseCode) }}</span>
          </div>
          <div class="header-info">
            <div class="title-row">
              <h2 class="disease-name">{{ record.diseaseName }}</h2>
              <el-tag :type="getSeverityType(record.severity)" effect="dark" size="large">
                {{ getSeverityLabel(record.severity) }}
              </el-tag>
              <div class="risk-badge" :class="`risk-${record.riskLevel}`">
                <span class="risk-dot"></span>
                {{ getRiskLevelLabel(record.riskLevel) }}
              </div>
            </div>
            <div class="patient-row">
              <el-icon><User /></el-icon>
              <el-link type="primary" @click="viewPatient">{{ record.patientName }}</el-link>
              <span class="patient-no">({{ record.patientNo }})</span>
              <el-divider direction="vertical" />
              <span class="info-item">
                <el-icon><Calendar /></el-icon>
                {{ $t('specialDisease.diagnosisDate') }}: {{ record.diagnosisDate || '-' }}
              </span>
              <el-divider direction="vertical" />
              <span class="info-item">
                <el-icon><OfficeBuilding /></el-icon>
                {{ record.diagnosisHospital || '-' }}
              </span>
            </div>
          </div>
          <div class="header-stats">
            <div class="stat-item">
              <div class="stat-value">{{ record.assessmentScore || '-' }}</div>
              <div class="stat-label">{{ $t('specialDisease.assessmentScore') }}</div>
            </div>
            <div class="stat-item" :class="{ 'text-danger': isOverdue(record.nextFollowUp) }">
              <div class="stat-value">{{ record.nextFollowUp || '-' }}</div>
              <div class="stat-label">{{ $t('specialDisease.nextFollowUp') }}</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ record.followUpFrequency || '-' }}{{ $t('specialDisease.daysUnit') }}</div>
              <div class="stat-label">{{ $t('specialDisease.followUpFrequency') }}</div>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 内容区域 -->
      <div class="content-wrapper">
        <!-- 左侧：基本信息和Tab内容 -->
        <div class="main-content">
          <el-card shadow="never" class="tab-card">
            <el-tabs v-model="activeTab" class="content-tabs">
              <!-- 基本信息 Tab -->
              <el-tab-pane name="info" :label="$t('specialDisease.basicInfo')">
                <el-descriptions :column="2" border class="info-descriptions">
                  <el-descriptions-item :label="$t('specialDisease.icdCode')">
                    {{ record.icdCode || '-' }}
                  </el-descriptions-item>
                  <el-descriptions-item :label="$t('specialDisease.stage')">
                    {{ record.stage || '-' }}
                  </el-descriptions-item>
                  <el-descriptions-item :label="$t('specialDisease.diagnosisDoctor')">
                    {{ record.diagnosisDoctor || '-' }}
                  </el-descriptions-item>
                  <el-descriptions-item :label="$t('specialDisease.lastAssessmentDate')">
                    {{ record.lastAssessmentDate || '-' }}
                  </el-descriptions-item>
                  <el-descriptions-item :label="$t('specialDisease.complications')" :span="2">
                    <template v-if="record.complications?.length">
                      <el-tag
                        v-for="comp in record.complications"
                        :key="comp"
                        type="warning"
                        size="small"
                        class="complication-tag"
                      >
                        {{ comp }}
                      </el-tag>
                    </template>
                    <template v-else>-</template>
                  </el-descriptions-item>
                  <el-descriptions-item :label="$t('specialDisease.managementPlan')" :span="2">
                    <div class="plan-content">{{ record.managementPlan || '-' }}</div>
                  </el-descriptions-item>
                </el-descriptions>

                <!-- 目标值配置 -->
                <div class="target-values-section" v-if="diseaseType?.coreIndicators?.length">
                  <h4 class="section-title">{{ $t('specialDisease.targetValues') }}</h4>
                  <div class="indicators-grid">
                    <div
                      v-for="indicator in diseaseType.coreIndicators"
                      :key="indicator.code"
                      class="indicator-card"
                    >
                      <div class="indicator-header">
                        <span class="indicator-name">{{ indicator.name }}</span>
                        <span class="indicator-unit">({{ indicator.unit }})</span>
                      </div>
                      <div class="indicator-targets">
                        <div class="target-item">
                          <span class="target-label">{{ $t('specialDisease.normalRange') }}:</span>
                          <span class="target-value">{{ indicator.normalRange }}</span>
                        </div>
                        <div class="target-item">
                          <span class="target-label">{{ $t('specialDisease.targetRange') }}:</span>
                          <span class="target-value primary">{{ indicator.targetRange }}</span>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </el-tab-pane>

              <!-- 评估记录 Tab -->
              <el-tab-pane name="assessment" :label="$t('specialDisease.assessments')">
                <div class="tab-header">
                  <el-button type="primary" size="small" @click="handleAddAssessment">
                    <el-icon><Plus /></el-icon>
                    {{ $t('specialDisease.addAssessment') }}
                  </el-button>
                </div>
                <el-timeline class="assessment-timeline">
                  <el-timeline-item
                    v-for="assessment in assessments"
                    :key="assessment.id"
                    :timestamp="assessment.assessmentDate"
                    placement="top"
                    :color="getAssessmentColor(assessment.riskLevel)"
                  >
                    <el-card shadow="hover" class="assessment-card">
                      <div class="assessment-header">
                        <span class="assessment-type">{{ assessment.assessmentType }}</span>
                        <el-tag :type="getRiskTagType(assessment.riskLevel)" size="small">
                          {{ getRiskLevelLabel(assessment.riskLevel) }}
                        </el-tag>
                        <span class="assessment-score">{{ $t('specialDisease.score') }}: {{ assessment.totalScore }}</span>
                      </div>
                      <div class="assessment-assessor">
                        {{ $t('specialDisease.assessor') }}: {{ assessment.assessorName || '-' }}
                      </div>
                      <div class="assessment-recommendations" v-if="assessment.recommendations">
                        {{ $t('specialDisease.recommendations') }}: {{ assessment.recommendations }}
                      </div>
                    </el-card>
                  </el-timeline-item>
                  <el-empty v-if="!assessments.length" :description="$t('specialDisease.noAssessments')" />
                </el-timeline>
              </el-tab-pane>

              <!-- 指标监测 Tab -->
              <el-tab-pane name="indicator" :label="$t('specialDisease.indicators')">
                <div class="tab-header">
                  <el-button type="primary" size="small" @click="handleAddIndicator">
                    <el-icon><Plus /></el-icon>
                    {{ $t('specialDisease.addIndicator') }}
                  </el-button>
                </div>

                <!-- 异常指标预警 -->
                <div class="abnormal-alert" v-if="abnormalIndicators.length">
                  <el-alert
                    :title="$t('specialDisease.abnormalIndicators')"
                    type="warning"
                    show-icon
                    :closable="false"
                  >
                    <template #default>
                      <div class="abnormal-list">
                        <el-tag
                          v-for="indicator in abnormalIndicators"
                          :key="indicator.id"
                          type="danger"
                          class="abnormal-tag"
                        >
                          {{ indicator.indicatorName }}: {{ indicator.indicatorValue }}{{ indicator.unit }}
                        </el-tag>
                      </div>
                    </template>
                  </el-alert>
                </div>

                <!-- 指标趋势图表区域 -->
                <div class="charts-section" v-if="diseaseType?.coreIndicators?.length">
                  <div
                    v-for="indicator in diseaseType.coreIndicators.slice(0, 4)"
                    :key="indicator.code"
                    class="chart-card"
                  >
                    <div class="chart-header">
                      <span class="chart-title">{{ indicator.name }}</span>
                      <span class="chart-target">目标: {{ indicator.targetRange }} {{ indicator.unit }}</span>
                    </div>
                    <div class="chart-placeholder">
                      <el-icon :size="48" color="#c0c4cc"><TrendCharts /></el-icon>
                      <span>{{ $t('specialDisease.chartPlaceholder') }}</span>
                    </div>
                  </div>
                </div>

                <!-- 指标记录表格 -->
                <el-table :data="indicators" stripe class="indicator-table">
                  <el-table-column prop="measureDate" :label="$t('specialDisease.measureDate')" width="160" />
                  <el-table-column prop="indicatorName" :label="$t('specialDisease.indicatorName')" width="150" />
                  <el-table-column :label="$t('specialDisease.indicatorValue')" width="120">
                    <template #default="{ row }">
                      <span :class="{ 'text-danger': row.isAbnormal }">
                        {{ row.indicatorValue }} {{ row.unit }}
                      </span>
                    </template>
                  </el-table-column>
                  <el-table-column prop="referenceRange" :label="$t('specialDisease.referenceRange')" width="120" />
                  <el-table-column prop="measureMethod" :label="$t('specialDisease.measureMethod')" />
                  <el-table-column :label="$t('specialDisease.isAbnormal')" width="100">
                    <template #default="{ row }">
                      <el-tag :type="row.isAbnormal ? 'danger' : 'success'" size="small">
                        {{ row.isAbnormal ? $t('specialDisease.abnormal') : $t('specialDisease.normal') }}
                      </el-tag>
                    </template>
                  </el-table-column>
                </el-table>
              </el-tab-pane>

              <!-- 随访记录 Tab -->
              <el-tab-pane name="followup" :label="$t('specialDisease.followUps')">
                <div class="tab-header">
                  <el-button type="primary" size="small" @click="handleAddFollowUp">
                    <el-icon><Plus /></el-icon>
                    {{ $t('specialDisease.addFollowUp') }}
                  </el-button>
                </div>
                <el-table :data="followUps" stripe>
                  <el-table-column prop="followUpDate" :label="$t('specialDisease.followUpDate')" width="120" />
                  <el-table-column :label="$t('specialDisease.followUpType')" width="100">
                    <template #default="{ row }">
                      {{ getFollowUpTypeLabel(row.followUpType) }}
                    </template>
                  </el-table-column>
                  <el-table-column prop="followerName" :label="$t('specialDisease.follower')" width="100" />
                  <el-table-column :label="$t('specialDisease.conditionAssessment')" width="100">
                    <template #default="{ row }">
                      <el-tag :type="getAssessmentType(row.conditionAssessment)" size="small">
                        {{ getAssessmentLabel(row.conditionAssessment) }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="intervention" :label="$t('specialDisease.intervention')" show-overflow-tooltip />
                  <el-table-column :label="$t('common.operation')" width="100">
                    <template #default="{ row }">
                      <el-button type="primary" link size="small" @click="viewFollowUp(row)">
                        {{ $t('common.view') }}
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </el-tab-pane>
            </el-tabs>
          </el-card>
        </div>

        <!-- 右侧：快捷操作和摘要 -->
        <div class="side-panel">
          <!-- 管理指南卡片 -->
          <el-card shadow="never" class="guide-card" v-if="diseaseType?.managementGuidelines">
            <template #header>
              <div class="card-header">
                <el-icon><Reading /></el-icon>
                <span>{{ $t('specialDisease.managementGuidelines') }}</span>
              </div>
            </template>
            <div class="guide-content">
              {{ diseaseType.managementGuidelines }}
            </div>
          </el-card>

          <!-- 快捷操作卡片 -->
          <el-card shadow="never" class="actions-card">
            <template #header>
              <div class="card-header">
                <el-icon><Operation /></el-icon>
                <span>{{ $t('specialDisease.quickActions') }}</span>
              </div>
            </template>
            <div class="quick-actions">
              <el-button type="primary" class="action-btn" @click="handleAddAssessment">
                <el-icon><DocumentChecked /></el-icon>
                {{ $t('specialDisease.newAssessment') }}
              </el-button>
              <el-button type="success" class="action-btn" @click="handleAddIndicator">
                <el-icon><TrendCharts /></el-icon>
                {{ $t('specialDisease.recordIndicator') }}
              </el-button>
              <el-button type="warning" class="action-btn" @click="handleAddFollowUp">
                <el-icon><Calendar /></el-icon>
                {{ $t('specialDisease.newFollowUp') }}
              </el-button>
              <el-button class="action-btn" @click="handleExport">
                <el-icon><Download /></el-icon>
                {{ $t('specialDisease.exportRecord') }}
              </el-button>
            </div>
          </el-card>

          <!-- 状态更新卡片 -->
          <el-card shadow="never" class="status-card">
            <template #header>
              <div class="card-header">
                <el-icon><Refresh /></el-icon>
                <span>{{ $t('specialDisease.updateStatus') }}</span>
              </div>
            </template>
            <el-select v-model="currentStatus" @change="handleStatusChange" style="width: 100%">
              <el-option label="活动期" value="active" />
              <el-option label="稳定" value="stable" />
              <el-option label="控制良好" value="controlled" />
              <el-option label="恶化" value="worsening" />
              <el-option label="缓解" value="resolved" />
            </el-select>
          </el-card>
        </div>
      </div>
    </template>

    <!-- 添加指标对话框 -->
    <el-dialog
      v-model="indicatorDialogVisible"
      :title="$t('specialDisease.addIndicator')"
      width="500px"
      destroy-on-close
    >
      <el-form :model="indicatorForm" label-width="100px">
        <el-form-item :label="$t('specialDisease.indicatorName')" required>
          <el-select v-model="indicatorForm.indicatorCode" style="width: 100%" @change="handleIndicatorChange">
            <el-option
              v-for="indicator in diseaseType?.coreIndicators || []"
              :key="indicator.code"
              :label="indicator.name"
              :value="indicator.code"
            />
          </el-select>
        </el-form-item>
        <el-form-item :label="$t('specialDisease.indicatorValue')" required>
          <el-input-number v-model="indicatorForm.indicatorValue" :precision="2" style="width: 200px" />
          <span class="unit-label">{{ selectedIndicator?.unit }}</span>
        </el-form-item>
        <el-form-item :label="$t('specialDisease.measureDate')">
          <el-date-picker
            v-model="indicatorForm.measureDate"
            type="datetime"
            :placeholder="$t('specialDisease.selectDateTime')"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item :label="$t('specialDisease.measureMethod')">
          <el-input v-model="indicatorForm.measureMethod" />
        </el-form-item>
        <el-form-item :label="$t('specialDisease.notes')">
          <el-input v-model="indicatorForm.notes" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="indicatorDialogVisible = false">{{ $t('common.cancel') }}</el-button>
        <el-button type="primary" @click="handleSubmitIndicator">{{ $t('common.confirm') }}</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import {
  ArrowLeft, Edit, DocumentChecked, TrendCharts, User, Calendar,
  OfficeBuilding, Plus, Reading, Operation, Download, Refresh
} from '@element-plus/icons-vue'
import PageActions from '@/components/common/PageActions.vue'
import {
  specialDiseaseApi,
  specialDiseaseTypeApi,
  specialDiseaseAssessmentApi,
  specialDiseaseIndicatorApi,
  type SpecialDiseaseRecord,
  type SpecialDiseaseType,
  type SpecialDiseaseAssessment,
  type SpecialDiseaseIndicator,
  type CreateIndicatorRequest,
} from '@/api/special-disease'

const { t } = useI18n()
const route = useRoute()
const router = useRouter()

// 状态
const loading = ref(false)
const record = ref<SpecialDiseaseRecord | null>(null)
const diseaseType = ref<SpecialDiseaseType | null>(null)
const assessments = ref<SpecialDiseaseAssessment[]>([])
const indicators = ref<SpecialDiseaseIndicator[]>([])
const abnormalIndicators = ref<SpecialDiseaseIndicator[]>([])
const followUps = ref<any[]>([])
const activeTab = ref('info')
const currentStatus = ref('')
const indicatorDialogVisible = ref(false)

const recordId = Number(route.params.id)

const indicatorForm = reactive<CreateIndicatorRequest>({
  indicatorCode: '',
  indicatorName: '',
  indicatorValue: undefined,
  unit: '',
  measureDate: '',
  measureMethod: '',
  notes: ''
})

const selectedIndicator = computed(() => {
  return diseaseType.value?.coreIndicators?.find(i => i.code === indicatorForm.indicatorCode)
})

// 疾病类型颜色配置
const diseaseGradients: Record<string, string> = {
  DIABETES: 'linear-gradient(135deg, #E74C3C 0%, #C0392B 100%)',
  HYPERTENSION: 'linear-gradient(135deg, #3498DB 0%, #2980B9 100%)',
  CHD: 'linear-gradient(135deg, #9B59B6 0%, #8E44AD 100%)',
  STROKE: 'linear-gradient(135deg, #1ABC9C 0%, #16A085 100%)',
  COPD: 'linear-gradient(135deg, #F39C12 0%, #E67E22 100%)'
}

const diseaseEmojis: Record<string, string> = {
  DIABETES: '🩺',
  HYPERTENSION: '💓',
  CHD: '❤️',
  STROKE: '🧠',
  COPD: '🫁'
}

// 辅助函数
function getDiseaseGradient(code?: string) {
  return diseaseGradients[code || ''] || 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
}

function getTypeEmoji(code?: string) {
  return diseaseEmojis[code || ''] || '🏥'
}

function getSeverityType(severity?: string) {
  const map: Record<string, any> = { mild: 'success', moderate: 'warning', severe: 'danger' }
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

function getRiskTagType(level?: string) {
  const map: Record<string, any> = { low: 'success', medium: 'warning', high: 'danger', very_high: 'danger' }
  return map[level || ''] || 'info'
}

function getAssessmentColor(level?: string) {
  const map: Record<string, string> = { low: '#67c23a', medium: '#e6a23c', high: '#f56c6c', very_high: '#c45656' }
  return map[level || ''] || '#909399'
}

function isOverdue(date?: string) {
  if (!date) return false
  return new Date(date) < new Date()
}

function getFollowUpTypeLabel(type: string) {
  const map: Record<string, string> = {
    outpatient: t('followup.typeOutpatient'),
    phone: t('followup.typePhone'),
    home: t('followup.typeHome'),
    wechat: t('followup.typeWechat')
  }
  return map[type] || type
}

function getAssessmentType(assessment: string) {
  const map: Record<string, any> = { improved: 'success', stable: 'primary', worsened: 'danger' }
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
async function loadRecord() {
  loading.value = true
  try {
    const response = await specialDiseaseApi.getRecord(recordId)
    record.value = response.data
    currentStatus.value = record.value?.status || 'active'

    if (record.value?.diseaseTypeId) {
      loadDiseaseType(record.value.diseaseTypeId)
    }
  } catch (error) {
    console.error('Failed to load record:', error)
    ElMessage.error(t('messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

async function loadDiseaseType(typeId: number) {
  try {
    const response = await specialDiseaseTypeApi.getType(typeId)
    diseaseType.value = response.data
  } catch (error) {
    console.error('Failed to load disease type:', error)
  }
}

async function loadAssessments() {
  try {
    const response = await specialDiseaseAssessmentApi.getAssessments(recordId)
    assessments.value = response.data?.data || response.data || []
  } catch (error) {
    console.error('Failed to load assessments:', error)
  }
}

async function loadIndicators() {
  try {
    const [allRes, abnormalRes] = await Promise.all([
      specialDiseaseIndicatorApi.getIndicators(recordId),
      specialDiseaseIndicatorApi.getAbnormalIndicators(recordId)
    ])
    indicators.value = allRes.data?.data || allRes.data || []
    abnormalIndicators.value = abnormalRes.data?.data || abnormalRes.data || []
  } catch (error) {
    console.error('Failed to load indicators:', error)
  }
}

// 事件处理
function handleBack() {
  router.back()
}

function handleEdit() {
  router.push({ path: '/special-disease', query: { edit: recordId } })
}

function viewPatient() {
  if (record.value) {
    router.push(`/patient/${record.value.patientId}`)
  }
}

function handleAddAssessment() {
  activeTab.value = 'assessment'
  ElMessage.info(t('specialDisease.assessmentFormTip'))
}

function handleAddIndicator() {
  indicatorDialogVisible.value = true
}

function handleAddFollowUp() {
  router.push({
    path: '/followup',
    query: { specialDiseaseId: recordId, patientId: record.value?.patientId, action: 'create' }
  })
}

function handleIndicatorChange(code: string) {
  const indicator = diseaseType.value?.coreIndicators?.find(i => i.code === code)
  if (indicator) {
    indicatorForm.indicatorName = indicator.name
    indicatorForm.unit = indicator.unit
    indicatorForm.referenceRange = indicator.normalRange
  }
}

async function handleSubmitIndicator() {
  try {
    await specialDiseaseIndicatorApi.addIndicator(recordId, indicatorForm)
    ElMessage.success(t('messages.createSuccess'))
    indicatorDialogVisible.value = false
    loadIndicators()

    // 重置表单
    Object.assign(indicatorForm, {
      indicatorCode: '',
      indicatorName: '',
      indicatorValue: undefined,
      unit: '',
      measureDate: '',
      measureMethod: '',
      notes: ''
    })
  } catch (error) {
    console.error('Failed to add indicator:', error)
    ElMessage.error(t('messages.saveFailed'))
  }
}

async function handleStatusChange(status: string) {
  try {
    await specialDiseaseApi.updateStatus(recordId, status)
    ElMessage.success(t('messages.updateSuccess'))
    if (record.value) {
      record.value.status = status
    }
  } catch (error) {
    console.error('Failed to update status:', error)
    ElMessage.error(t('messages.saveFailed'))
  }
}

function viewFollowUp(row: any) {
  router.push(`/followup/${row.id}`)
}

function handleExport() {
  ElMessage.info(t('specialDisease.exportTip'))
}

// 监听Tab变化加载数据
watch(activeTab, (tab) => {
  if (tab === 'assessment' && !assessments.value.length) {
    loadAssessments()
  } else if (tab === 'indicator' && !indicators.value.length) {
    loadIndicators()
  } else if (tab === 'followup' && !followUps.value.length) {
    // loadFollowUps()
  }
})

// 监听路由查询参数
watch(() => route.query, (query) => {
  if (query.tab) {
    activeTab.value = query.tab as string
  }
}, { immediate: true })

onMounted(() => {
  loadRecord()
})
</script>

<style scoped lang="scss">
.special-disease-detail {
  padding: 0;
}

.page-actions-top {
  margin-bottom: 16px;
}

// 头部卡片
.header-card {
  margin-bottom: 20px;
  border-radius: 16px;
  overflow: hidden;
}

.record-header {
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 8px 0;
}

.disease-badge {
  width: 80px;
  height: 80px;
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.badge-emoji {
  font-size: 40px;
}

.header-info {
  flex: 1;
}

.title-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.disease-name {
  font-size: 24px;
  font-weight: 700;
  margin: 0;
  color: var(--el-text-color-primary);
}

.risk-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 4px 12px;
  border-radius: 16px;
  font-size: 13px;
  font-weight: 500;

  &.risk-low { background: #f0f9eb; color: #67c23a; .risk-dot { background: #67c23a; } }
  &.risk-medium { background: #fdf6ec; color: #e6a23c; .risk-dot { background: #e6a23c; } }
  &.risk-high { background: #fef0f0; color: #f56c6c; .risk-dot { background: #f56c6c; } }
  &.risk-very_high { background: #fde2e2; color: #c45656; .risk-dot { background: #c45656; } }
}

.risk-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.patient-row {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--el-text-color-secondary);
  font-size: 14px;
}

.patient-no {
  color: var(--el-text-color-placeholder);
}

.info-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.header-stats {
  display: flex;
  gap: 32px;
}

.stat-item {
  text-align: center;
  padding: 8px 16px;
  border-radius: 12px;
  background: var(--el-fill-color-light);

  &.text-danger .stat-value {
    color: #f56c6c;
  }
}

.stat-value {
  font-size: 20px;
  font-weight: 700;
  color: var(--el-text-color-primary);
}

.stat-label {
  font-size: 12px;
  color: var(--el-text-color-secondary);
  margin-top: 2px;
}

// 内容区域布局
.content-wrapper {
  display: flex;
  gap: 20px;
}

.main-content {
  flex: 1;
  min-width: 0;
}

.side-panel {
  width: 300px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

// Tab卡片
.tab-card {
  border-radius: 12px;
}

.content-tabs {
  :deep(.el-tabs__header) {
    margin-bottom: 20px;
  }
}

.tab-header {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 16px;
}

// 信息描述
.info-descriptions {
  margin-bottom: 24px;
}

.complication-tag {
  margin-right: 8px;
  margin-bottom: 4px;
}

.plan-content {
  white-space: pre-wrap;
  line-height: 1.6;
}

// 目标值区域
.target-values-section {
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px solid var(--el-border-color-light);
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 16px;
  color: var(--el-text-color-primary);
}

.indicators-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.indicator-card {
  padding: 16px;
  background: var(--el-fill-color-light);
  border-radius: 12px;
  border: 1px solid var(--el-border-color-lighter);
}

.indicator-header {
  margin-bottom: 12px;
}

.indicator-name {
  font-weight: 600;
  font-size: 15px;
}

.indicator-unit {
  color: var(--el-text-color-secondary);
  font-size: 13px;
}

.target-item {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  margin-bottom: 4px;
}

.target-label {
  color: var(--el-text-color-secondary);
}

.target-value {
  font-weight: 500;

  &.primary {
    color: var(--el-color-primary);
  }
}

// 评估时间线
.assessment-timeline {
  padding: 16px 0;
}

.assessment-card {
  margin-top: 0;
}

.assessment-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.assessment-type {
  font-weight: 600;
  font-size: 15px;
}

.assessment-score {
  margin-left: auto;
  color: var(--el-text-color-secondary);
  font-size: 13px;
}

.assessment-assessor {
  font-size: 13px;
  color: var(--el-text-color-secondary);
  margin-bottom: 8px;
}

.assessment-recommendations {
  font-size: 14px;
  color: var(--el-text-color-primary);
  padding: 8px 12px;
  background: var(--el-fill-color-light);
  border-radius: 8px;
}

// 异常指标预警
.abnormal-alert {
  margin-bottom: 20px;
}

.abnormal-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 8px;
}

.abnormal-tag {
  font-size: 13px;
}

// 图表区域
.charts-section {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.chart-card {
  padding: 16px;
  background: var(--el-fill-color-lighter);
  border-radius: 12px;
}

.chart-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
}

.chart-title {
  font-weight: 600;
}

.chart-target {
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.chart-placeholder {
  height: 150px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: var(--el-text-color-placeholder);
  font-size: 13px;
}

.indicator-table {
  margin-top: 16px;
}

// 侧边栏卡片
.guide-card,
.actions-card,
.status-card {
  border-radius: 12px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
}

.guide-content {
  font-size: 13px;
  line-height: 1.8;
  color: var(--el-text-color-secondary);
  white-space: pre-wrap;
}

.quick-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.action-btn {
  width: 100%;
  justify-content: flex-start;
}

// 文本颜色
.text-danger {
  color: #f56c6c;
}

.unit-label {
  margin-left: 8px;
  color: var(--el-text-color-secondary);
}

// 响应式
@media (max-width: 1200px) {
  .content-wrapper {
    flex-direction: column;
  }
  .side-panel {
    width: 100%;
    flex-direction: row;
    flex-wrap: wrap;
  }
  .side-panel > * {
    flex: 1;
    min-width: 280px;
  }
}

@media (max-width: 768px) {
  .record-header {
    flex-direction: column;
    text-align: center;
  }
  .header-stats {
    width: 100%;
    justify-content: space-around;
  }
  .indicators-grid,
  .charts-section {
    grid-template-columns: 1fr;
  }
}
</style>
