<template>
  <div class="special-disease-detail" v-loading="loading">
    <!-- 顶部操作栏 -->
    <PageActions class="page-actions-top">
      <el-button @click="handleBack">
        <el-icon><ArrowLeft /></el-icon>
        {{ t('common.back') }}
      </el-button>
      <el-button type="primary" @click="handleEdit">
        <el-icon><Edit /></el-icon>
        {{ t('common.edit') }}
      </el-button>
      <el-button type="success" @click="handleAddAssessment">
        <el-icon><DocumentChecked /></el-icon>
        {{ t('specialDisease.addAssessment') }}
      </el-button>
      <el-button type="warning" @click="handleAddIndicator">
        <el-icon><TrendCharts /></el-icon>
        {{ t('specialDisease.addIndicator') }}
      </el-button>
    </PageActions>

    <template v-if="record">
      <!-- 档案头部卡片 -->
      <el-card shadow="never" class="header-card">
        <div class="record-header">
          <!-- 左侧: 疾病图标 + 名称 + 严重度 + 风险 -->
          <div class="header-left">
            <div class="disease-badge" :style="{ background: getDiseaseGradient(record.diseaseCode) }">
              <span class="badge-emoji">{{ getTypeEmoji(record.diseaseCode) }}</span>
            </div>
            <div class="header-info">
              <div class="title-row">
                <h2 class="disease-name">{{ record.diseaseName }}</h2>
                <el-tag :type="severityInfo.type" effect="dark" size="large">
                  {{ severityInfo.label }}
                </el-tag>
                <RiskBadge :level="record.riskLevel || 'low'" />
              </div>
              <div class="patient-row">
                <el-icon><User /></el-icon>
                <el-link type="primary" @click="viewPatient">{{ record.patientName }}</el-link>
                <span class="patient-no">({{ record.patientNo }})</span>
                <el-divider direction="vertical" />
                <span class="info-item">
                  <el-icon><Calendar /></el-icon>
                  {{ t('specialDisease.diagnosisDate') }}: {{ record.diagnosisDate || '-' }}
                </span>
                <el-divider direction="vertical" />
                <span class="info-item">
                  <el-icon><OfficeBuilding /></el-icon>
                  {{ record.diagnosisHospital || '-' }}
                </span>
              </div>
            </div>
          </div>

          <!-- 右侧: 统计小卡片 -->
          <div class="header-stats">
            <div class="stat-item">
              <div class="stat-value">{{ record.assessmentScore ?? '-' }}</div>
              <div class="stat-label">{{ t('specialDisease.assessmentScore') }}</div>
            </div>
            <div class="stat-item" :class="{ 'text-danger': isOverdue(record.nextFollowUp) }">
              <div class="stat-value">{{ record.nextFollowUp || '-' }}</div>
              <div class="stat-label">{{ t('specialDisease.nextFollowUp') }}</div>
            </div>
            <div class="stat-item">
              <div class="stat-value">{{ record.followUpFrequency || '-' }}{{ t('specialDisease.daysUnit') }}</div>
              <div class="stat-label">{{ t('specialDisease.followUpFrequency') }}</div>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 主内容区: 左右布局 -->
      <div class="content-wrapper">
        <!-- 左侧 Tabs -->
        <div class="main-content">
          <el-card shadow="never" class="tab-card">
            <el-tabs v-model="activeTab" class="content-tabs">
              <!-- Tab 1 - 基本信息 -->
              <el-tab-pane name="info" :label="t('specialDisease.basicInfo')">
                <el-descriptions :column="2" border class="info-descriptions">
                  <el-descriptions-item :label="t('specialDisease.icdCode')">
                    {{ record.icdCode || '-' }}
                  </el-descriptions-item>
                  <el-descriptions-item :label="t('specialDisease.stage')">
                    {{ record.stage || '-' }}
                  </el-descriptions-item>
                  <el-descriptions-item :label="t('specialDisease.diagnosisDoctor')">
                    {{ record.diagnosisDoctor || '-' }}
                  </el-descriptions-item>
                  <el-descriptions-item :label="t('specialDisease.lastAssessmentDate')">
                    {{ record.lastAssessmentDate || '-' }}
                  </el-descriptions-item>
                  <el-descriptions-item :label="t('specialDisease.complications')" :span="2">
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
                  <el-descriptions-item :label="t('specialDisease.managementPlan')" :span="2">
                    <div class="plan-content">{{ record.managementPlan || '-' }}</div>
                  </el-descriptions-item>
                </el-descriptions>

                <!-- 目标值网格 -->
                <div class="target-values-section" v-if="diseaseType?.coreIndicators?.length">
                  <h4 class="section-title">{{ t('specialDisease.targetValues') }}</h4>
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
                          <span class="target-label">{{ t('specialDisease.normalRange') }}:</span>
                          <span class="target-value">{{ indicator.normalRange }}</span>
                        </div>
                        <div class="target-item">
                          <span class="target-label">{{ t('specialDisease.targetRange') }}:</span>
                          <span class="target-value primary">{{ indicator.targetRange }}</span>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </el-tab-pane>

              <!-- Tab 2 - 评估记录 -->
              <el-tab-pane name="assessment" :label="t('specialDisease.assessments')">
                <div class="tab-header">
                  <el-button type="primary" size="small" @click="handleAddAssessment">
                    <el-icon><Plus /></el-icon>
                    {{ t('specialDisease.addAssessment') }}
                  </el-button>
                </div>
                <AssessmentTimeline :assessments="assessments" />
              </el-tab-pane>

              <!-- Tab 3 - 指标监测 (增强) -->
              <el-tab-pane name="indicator" :label="t('specialDisease.indicators')">
                <div class="tab-header">
                  <el-button type="primary" size="small" @click="handleAddIndicator">
                    <el-icon><Plus /></el-icon>
                    {{ t('specialDisease.addIndicator') }}
                  </el-button>
                </div>

                <!-- 异常指标预警条 -->
                <div class="abnormal-alert" v-if="abnormalIndicators.length">
                  <el-alert
                    :title="t('specialDisease.abnormalIndicators')"
                    type="warning"
                    show-icon
                    :closable="false"
                  >
                    <template #default>
                      <div class="abnormal-list">
                        <el-tag
                          v-for="abn in abnormalIndicators"
                          :key="abn.id"
                          type="danger"
                          class="abnormal-tag"
                        >
                          {{ abn.indicatorName }}: {{ abn.indicatorValue }}{{ abn.unit }}
                        </el-tag>
                      </div>
                    </template>
                  </el-alert>
                </div>

                <!-- 核心指标趋势图 2x2 网格 (使用 IndicatorTrendChart) -->
                <div class="charts-section" v-if="coreIndicatorConfigs.length">
                  <div
                    v-for="cfg in coreIndicatorConfigs.slice(0, 4)"
                    :key="cfg.code"
                    class="chart-card"
                  >
                    <div class="chart-header">
                      <span class="chart-title">{{ cfg.name }}</span>
                      <span class="chart-target">{{ t('specialDisease.targetRange') }}: {{ cfg.targetRange }} {{ cfg.unit }}</span>
                    </div>
                    <IndicatorTrendChart
                      :indicator-name="cfg.name"
                      :unit="cfg.unit"
                      :data="indicatorTrendData[cfg.code] || []"
                      :normal-range="cfg.normalRange"
                      :target-range="cfg.targetRange"
                      :height="200"
                      :show-legend="true"
                    />
                  </div>
                </div>

                <!-- 指标记录表格 -->
                <el-table :data="indicators" stripe class="indicator-table">
                  <el-table-column prop="measureDate" :label="t('specialDisease.measureDate')" width="160" />
                  <el-table-column prop="indicatorName" :label="t('specialDisease.indicatorName')" width="150" />
                  <el-table-column :label="t('specialDisease.indicatorValue')" width="120">
                    <template #default="{ row }">
                      <span :class="{ 'text-danger': row.isAbnormal }">
                        {{ row.indicatorValue }} {{ row.unit }}
                      </span>
                    </template>
                  </el-table-column>
                  <el-table-column prop="referenceRange" :label="t('specialDisease.referenceRange')" width="120" />
                  <el-table-column prop="measureMethod" :label="t('specialDisease.measureMethod')" />
                  <el-table-column :label="t('specialDisease.isAbnormal')" width="100">
                    <template #default="{ row }">
                      <el-tag :type="row.isAbnormal ? 'danger' : 'success'" size="small">
                        {{ row.isAbnormal ? t('specialDisease.abnormal') : t('specialDisease.normal') }}
                      </el-tag>
                    </template>
                  </el-table-column>
                </el-table>
              </el-tab-pane>

              <!-- Tab 4 - 随访记录 -->
              <el-tab-pane name="followup" :label="t('specialDisease.followUps')">
                <div class="tab-header">
                  <el-button type="primary" size="small" @click="handleAddFollowUp">
                    <el-icon><Plus /></el-icon>
                    {{ t('specialDisease.addFollowUp') }}
                  </el-button>
                </div>
                <el-table :data="followUps" stripe>
                  <el-table-column prop="followUpDate" :label="t('specialDisease.followUpDate')" width="120" />
                  <el-table-column :label="t('specialDisease.followUpType')" width="100">
                    <template #default="{ row }">
                      {{ getFollowUpTypeLabel(row.followUpType) }}
                    </template>
                  </el-table-column>
                  <el-table-column prop="followerName" :label="t('specialDisease.follower')" width="100" />
                  <el-table-column :label="t('specialDisease.conditionAssessment')" width="100">
                    <template #default="{ row }">
                      <el-tag :type="getAssessmentType(row.conditionAssessment)" size="small">
                        {{ getAssessmentLabel(row.conditionAssessment) }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="intervention" :label="t('specialDisease.intervention')" show-overflow-tooltip />
                  <el-table-column :label="t('common.operation')" width="100">
                    <template #default="{ row }">
                      <el-button type="primary" link size="small" @click="viewFollowUp(row)">
                        {{ t('common.view') }}
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </el-tab-pane>
            </el-tabs>
          </el-card>
        </div>

        <!-- 右侧边栏 -->
        <div class="side-panel">
          <!-- 管理指南卡片 -->
          <el-card shadow="never" class="guide-card" v-if="diseaseType?.managementGuidelines">
            <template #header>
              <div class="card-header">
                <el-icon><Reading /></el-icon>
                <span>{{ t('specialDisease.managementGuidelines') }}</span>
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
                <span>{{ t('specialDisease.quickActions') }}</span>
              </div>
            </template>
            <div class="quick-actions">
              <el-button type="primary" class="action-btn" @click="handleAddAssessment">
                <el-icon><DocumentChecked /></el-icon>
                {{ t('specialDisease.newAssessment') }}
              </el-button>
              <el-button type="success" class="action-btn" @click="handleAddIndicator">
                <el-icon><TrendCharts /></el-icon>
                {{ t('specialDisease.recordIndicator') }}
              </el-button>
              <el-button type="warning" class="action-btn" @click="handleAddFollowUp">
                <el-icon><Calendar /></el-icon>
                {{ t('specialDisease.newFollowUp') }}
              </el-button>
              <el-button class="action-btn" @click="handleExport">
                <el-icon><Download /></el-icon>
                {{ t('specialDisease.exportRecord') }}
              </el-button>
            </div>
          </el-card>

          <!-- 状态更新卡片 -->
          <el-card shadow="never" class="status-card">
            <template #header>
              <div class="card-header">
                <el-icon><Refresh /></el-icon>
                <span>{{ t('specialDisease.updateStatus') }}</span>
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
      :title="t('specialDisease.addIndicator')"
      width="500px"
      destroy-on-close
    >
      <el-form :model="indicatorForm" label-width="100px">
        <el-form-item :label="t('specialDisease.indicatorName')" required>
          <el-select v-model="indicatorForm.indicatorCode" style="width: 100%" @change="handleIndicatorChange">
            <el-option
              v-for="indicator in diseaseType?.coreIndicators || []"
              :key="indicator.code"
              :label="indicator.name"
              :value="indicator.code"
            />
          </el-select>
        </el-form-item>
        <el-form-item :label="t('specialDisease.indicatorValue')" required>
          <el-input-number v-model="indicatorForm.indicatorValue" :precision="2" style="width: 200px" />
          <span class="unit-label">{{ selectedIndicator?.unit }}</span>
        </el-form-item>
        <el-form-item :label="t('specialDisease.measureDate')">
          <el-date-picker
            v-model="indicatorForm.measureDate"
            type="datetime"
            :placeholder="t('specialDisease.selectDateTime')"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item :label="t('specialDisease.measureMethod')">
          <el-input v-model="indicatorForm.measureMethod" />
        </el-form-item>
        <el-form-item :label="t('specialDisease.notes')">
          <el-input v-model="indicatorForm.notes" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="indicatorDialogVisible = false">{{ t('common.cancel') }}</el-button>
        <el-button type="primary" @click="handleSubmitIndicator">{{ t('common.confirm') }}</el-button>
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
import IndicatorTrendChart from '../components/IndicatorTrendChart.vue'
import RiskBadge from '../components/RiskBadge.vue'
import AssessmentTimeline from '../components/AssessmentTimeline.vue'
import { useSpecialDisease } from '../composables/useSpecialDisease'
import { getDiseaseConfig } from '../composables/diseaseConfigs'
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
const { getSeverityInfo, isOverdue } = useSpecialDisease()

// -------------------- State --------------------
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

// 指标趋势数据: code -> TrendDataItem[]
const indicatorTrendData = ref<Record<string, { date: string; value: number }[]>>({})

const recordId = Number(route.params.id)

// 表单
const indicatorForm = reactive<CreateIndicatorRequest>({
  indicatorCode: '',
  indicatorName: '',
  indicatorValue: undefined,
  unit: '',
  measureDate: '',
  measureMethod: '',
  notes: ''
})

// -------------------- Computed --------------------

const selectedIndicator = computed(() => {
  return diseaseType.value?.coreIndicators?.find(i => i.code === indicatorForm.indicatorCode)
})

const severityInfo = computed(() => {
  return getSeverityInfo(record.value?.severity || '')
})

/**
 * 核心指标配置列表:
 * 优先从 diseaseConfigs 获取丰富配置(frequency等), 回退到 diseaseType.coreIndicators
 */
const coreIndicatorConfigs = computed(() => {
  const diseaseCode = record.value?.diseaseCode
  if (diseaseCode) {
    const cfg = getDiseaseConfig(diseaseCode)
    if (cfg?.coreIndicators?.length) return cfg.coreIndicators
  }
  return diseaseType.value?.coreIndicators || []
})

// -------------------- Helpers --------------------

function getDiseaseGradient(code?: string) {
  if (code) {
    const cfg = getDiseaseConfig(code)
    if (cfg?.gradient) return cfg.gradient
  }
  const fallbacks: Record<string, string> = {
    DIABETES: 'linear-gradient(135deg, #EF4444 0%, #DC2626 100%)',
    HYPERTENSION: 'linear-gradient(135deg, #3B82F6 0%, #2563EB 100%)',
    CHD: 'linear-gradient(135deg, #8B5CF6 0%, #7C3AED 100%)',
    STROKE: 'linear-gradient(135deg, #EC4899 0%, #DB2777 100%)',
    COPD: 'linear-gradient(135deg, #F59E0B 0%, #D97706 100%)',
  }
  return fallbacks[code || ''] || 'linear-gradient(135deg, #3B82F6 0%, #2563EB 100%)'
}

function getTypeEmoji(code?: string) {
  if (code) {
    const cfg = getDiseaseConfig(code)
    if (cfg?.emoji) return cfg.emoji
  }
  return '\u{1FA7A}'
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

// -------------------- Data loaders --------------------

async function loadRecord() {
  loading.value = true
  try {
    const response = await specialDiseaseApi.getRecord(recordId)
    record.value = response.data
    currentStatus.value = record.value?.status || 'active'

    if (record.value?.diseaseTypeId) {
      await loadDiseaseType(record.value.diseaseTypeId)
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

    // 加载核心指标趋势数据
    await loadIndicatorTrends()
  } catch (error) {
    console.error('Failed to load indicators:', error)
  }
}

async function loadIndicatorTrends() {
  const configs = coreIndicatorConfigs.value.slice(0, 4)
  const trendMap: Record<string, { date: string; value: number }[]> = {}

  await Promise.all(
    configs.map(async (cfg) => {
      try {
        const res = await specialDiseaseIndicatorApi.getIndicatorTrend(recordId, cfg.code, { days: 90 })
        const data = res.data?.data || res.data || []
        trendMap[cfg.code] = Array.isArray(data) ? data : []
      } catch {
        trendMap[cfg.code] = []
      }
    })
  )

  indicatorTrendData.value = trendMap
}

// -------------------- Event handlers --------------------

function handleBack() {
  router.back()
}

function handleEdit() {
  router.push({ path: '/special-disease', query: { edit: String(recordId) } })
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
    query: {
      specialDiseaseId: String(recordId),
      patientId: String(record.value?.patientId),
      action: 'create'
    }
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
  if (!indicatorForm.indicatorCode) {
    ElMessage.warning(t('specialDisease.selectIndicator'))
    return
  }
  if (indicatorForm.indicatorValue === undefined || indicatorForm.indicatorValue === null) {
    ElMessage.warning(t('specialDisease.enterValue'))
    return
  }

  try {
    await specialDiseaseIndicatorApi.addIndicator(recordId, { ...indicatorForm })
    ElMessage.success(t('messages.createSuccess'))
    indicatorDialogVisible.value = false
    loadIndicators()

    // Reset form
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
      record.value.status = status as SpecialDiseaseRecord['status']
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

// -------------------- Watchers --------------------

// Tab 切换时懒加载数据
watch(activeTab, (tab) => {
  if (tab === 'assessment' && !assessments.value.length) {
    loadAssessments()
  } else if (tab === 'indicator' && !indicators.value.length) {
    loadIndicators()
  }
  // followup 数据暂无独立加载接口，预留
})

// 路由查询参数控制初始 Tab
watch(() => route.query, (query) => {
  if (query.tab) {
    activeTab.value = query.tab as string
  }
}, { immediate: true })

// -------------------- Lifecycle --------------------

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

// ===== 头部卡片 =====
.header-card {
  margin-bottom: 20px;
  border-radius: var(--radius-xl);
  overflow: hidden;
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.record-header {
  display: flex;
  align-items: center;
  gap: 24px;
  padding: 8px 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 24px;
  flex: 1;
  min-width: 0;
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
  min-width: 0;
}

.title-row {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
  flex-wrap: wrap;
}

.disease-name {
  font-size: 24px;
  font-weight: 700;
  margin: 0;
  color: var(--color-text-primary);
}

.patient-row {
  display: flex;
  align-items: center;
  gap: 8px;
  color: var(--color-text-secondary);
  font-size: 14px;
  flex-wrap: wrap;
}

.patient-no {
  color: var(--color-text-tertiary);
}

.info-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.header-stats {
  display: flex;
  gap: 32px;
  flex-shrink: 0;
}

.stat-item {
  text-align: center;
  padding: 8px 16px;
  border-radius: var(--radius-lg);
  background: var(--color-bg-secondary);

  &.text-danger .stat-value {
    color: var(--color-danger);
  }
}

.stat-value {
  font-size: 20px;
  font-weight: 700;
  color: var(--color-text-primary);
}

.stat-label {
  font-size: 12px;
  color: var(--color-text-secondary);
  margin-top: 2px;
}

// ===== 内容区域布局 =====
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

// ===== Tab 卡片 =====
.tab-card {
  border-radius: var(--radius-lg);
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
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

// ===== 基本信息 =====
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

// ===== 目标值区域 =====
.target-values-section {
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px solid var(--color-border-light);
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 16px;
  color: var(--color-text-primary);
}

.indicators-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.indicator-card {
  padding: 16px;
  background: var(--color-bg-secondary);
  border-radius: var(--radius-lg);
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.indicator-header {
  margin-bottom: 12px;
}

.indicator-name {
  font-weight: 600;
  font-size: 15px;
}

.indicator-unit {
  color: var(--color-text-secondary);
  font-size: 13px;
}

.target-item {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  margin-bottom: 4px;
}

.target-label {
  color: var(--color-text-secondary);
}

.target-value {
  font-weight: 500;

  &.primary {
    color: var(--color-primary);
  }
}

// ===== 异常指标预警 =====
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

// ===== 图表区域 =====
.charts-section {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.chart-card {
  padding: 16px;
  background: var(--color-bg-secondary);
  border-radius: var(--radius-lg);
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.chart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.chart-title {
  font-weight: 600;
  font-size: 14px;
  color: var(--color-text-primary);
}

.chart-target {
  font-size: 12px;
  color: var(--color-text-secondary);
}

.indicator-table {
  margin-top: 16px;
}

// ===== 侧边栏卡片 =====
.guide-card,
.actions-card,
.status-card {
  border-radius: var(--radius-lg);
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  box-shadow: var(--shadow-sm);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.guide-content {
  font-size: 13px;
  line-height: 1.8;
  color: var(--color-text-secondary);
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

// ===== 通用 =====
.text-danger {
  color: var(--color-danger);
}

.unit-label {
  margin-left: 8px;
  color: var(--color-text-secondary);
}

// ===== 响应式 =====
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

  .header-left {
    flex-direction: column;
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
