<template>
  <div class="followup-detail-page" v-loading="loading">
    <PageActions class="page-actions-top">
      <el-button @click="handleBack">
        <el-icon><ArrowLeft /></el-icon>
        {{ $t('common.back') }}
      </el-button>
      <el-button
        v-if="followUp?.status === 'scheduled'"
        type="primary"
        @click="handleComplete"
      >
        <el-icon><CircleCheck /></el-icon>
        {{ $t('followup.complete') }}
      </el-button>
      <el-button
        v-if="followUp?.status === 'completed'"
        type="primary"
        @click="handleEdit"
      >
        <el-icon><Edit /></el-icon>
        {{ $t('common.edit') }}
      </el-button>
    </PageActions>
    <template v-if="followUp">
      <!-- 基本信息 -->
      <el-card shadow="never" class="info-card">
        <div class="followup-header">
          <div class="followup-icon" :class="`type-${followUp.followUpType}`">
            <el-icon :size="40"><component :is="getFollowUpIcon(followUp.followUpType)" /></el-icon>
          </div>
          <div class="basic-info">
            <h2>{{ getFollowUpTypeLabel(followUp.followUpType) }} {{ $t('followup.followUp') }}</h2>
            <div class="info-row">
              <span class="info-item">
                <el-icon><User /></el-icon>
                <el-link type="primary" @click="viewPatient">{{ followUp.patientName }}</el-link>
                ({{ followUp.patientNo }})
              </span>
              <span class="info-item">
                <el-icon><FirstAidKit /></el-icon>
                {{ followUp.diseaseName || '-' }}
              </span>
            </div>
            <div class="status-tags">
              <el-tag :type="getStatusType(followUp.status)" effect="dark">
                {{ getStatusLabel(followUp.status) }}
              </el-tag>
              <el-tag v-if="followUp.conditionAssessment" :type="getAssessmentType(followUp.conditionAssessment)" effect="dark">
                {{ getAssessmentLabel(followUp.conditionAssessment) }}
              </el-tag>
            </div>
          </div>
          <div class="followup-meta">
            <div class="meta-item">
              <span class="label">{{ $t('followup.followUpDate') }}</span>
              <span class="value">{{ formatDate(followUp.followUpDate) }}</span>
            </div>
            <div class="meta-item">
              <span class="label">{{ $t('followup.follower') }}</span>
              <span class="value">{{ followUp.followerName || '-' }}</span>
            </div>
          </div>
        </div>

        <el-descriptions :column="4" border class="detail-descriptions">
          <el-descriptions-item :label="$t('followup.followUpType')">
            {{ getFollowUpTypeLabel(followUp.followUpType) }}
          </el-descriptions-item>
          <el-descriptions-item :label="$t('followup.medicationCompliance')">
            {{ getComplianceLabel(followUp.medicationCompliance) }}
          </el-descriptions-item>
          <el-descriptions-item :label="$t('followup.conditionAssessment')">
            <el-tag v-if="followUp.conditionAssessment" :type="getAssessmentType(followUp.conditionAssessment)" size="small">
              {{ getAssessmentLabel(followUp.conditionAssessment) }}
            </el-tag>
            <span v-else>-</span>
          </el-descriptions-item>
          <el-descriptions-item :label="$t('followup.nextFollowUpDate')">
            {{ followUp.nextFollowUpDate ? formatDate(followUp.nextFollowUpDate) : '-' }}
          </el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- 生命体征 -->
      <el-card shadow="never" class="vital-signs-card" v-if="hasVitalSigns">
        <template #header>
          <div class="card-header">
            <span>{{ $t('followup.vitalSigns') }}</span>
          </div>
        </template>
        <el-row :gutter="20">
          <el-col :span="6" v-if="followUp.vitalSigns?.bloodPressureSystolic">
            <div class="vital-item">
              <div class="vital-icon blood-pressure">
                <el-icon><Odometer /></el-icon>
              </div>
              <div class="vital-info">
                <span class="label">{{ $t('followup.bloodPressure') }}</span>
                <span class="value">
                  {{ followUp.vitalSigns.bloodPressureSystolic }}/{{ followUp.vitalSigns.bloodPressureDiastolic }}
                  <span class="unit">mmHg</span>
                </span>
              </div>
            </div>
          </el-col>
          <el-col :span="6" v-if="followUp.vitalSigns?.heartRate">
            <div class="vital-item">
              <div class="vital-icon heart-rate">
                <el-icon><Promotion /></el-icon>
              </div>
              <div class="vital-info">
                <span class="label">{{ $t('followup.heartRate') }}</span>
                <span class="value">{{ followUp.vitalSigns.heartRate }} <span class="unit">bpm</span></span>
              </div>
            </div>
          </el-col>
          <el-col :span="6" v-if="followUp.vitalSigns?.bloodSugar">
            <div class="vital-item">
              <div class="vital-icon blood-sugar">
                <el-icon><Sugar /></el-icon>
              </div>
              <div class="vital-info">
                <span class="label">{{ $t('followup.bloodSugar') }}</span>
                <span class="value">{{ followUp.vitalSigns.bloodSugar }} <span class="unit">mmol/L</span></span>
              </div>
            </div>
          </el-col>
          <el-col :span="6" v-if="followUp.vitalSigns?.weight">
            <div class="vital-item">
              <div class="vital-icon weight">
                <el-icon><Scale /></el-icon>
              </div>
              <div class="vital-info">
                <span class="label">{{ $t('followup.weight') }}</span>
                <span class="value">{{ followUp.vitalSigns.weight }} <span class="unit">kg</span></span>
              </div>
            </div>
          </el-col>
        </el-row>
      </el-card>

      <!-- 随访内容 -->
      <el-card shadow="never" class="content-card">
        <template #header>
          <div class="card-header">
            <span>{{ $t('followup.followUpContent') }}</span>
          </div>
        </template>
        <el-descriptions :column="1" border>
          <el-descriptions-item :label="$t('followup.symptoms')">
            {{ followUp.symptoms || '-' }}
          </el-descriptions-item>
          <el-descriptions-item :label="$t('followup.intervention')">
            {{ followUp.intervention || '-' }}
          </el-descriptions-item>
          <el-descriptions-item :label="$t('followup.nextPlan')">
            {{ followUp.nextPlan || '-' }}
          </el-descriptions-item>
          <el-descriptions-item :label="$t('followup.notes')">
            {{ followUp.notes || '-' }}
          </el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- 生活方式 -->
      <el-card shadow="never" class="lifestyle-card" v-if="hasLifestyle">
        <template #header>
          <div class="card-header">
            <span>{{ $t('followup.lifestyle') }}</span>
          </div>
        </template>
        <el-descriptions :column="3" border>
          <el-descriptions-item :label="$t('followup.diet')">
            {{ followUp.lifestyle?.diet || '-' }}
          </el-descriptions-item>
          <el-descriptions-item :label="$t('followup.exercise')">
            {{ followUp.lifestyle?.exercise || '-' }}
          </el-descriptions-item>
          <el-descriptions-item :label="$t('followup.stress')">
            {{ getStressLabel(followUp.lifestyle?.stress) }}
          </el-descriptions-item>
          <el-descriptions-item :label="$t('followup.smoking')">
            {{ followUp.lifestyle?.smoking ? $t('common.yes') : $t('common.no') }}
          </el-descriptions-item>
          <el-descriptions-item :label="$t('followup.drinking')">
            {{ followUp.lifestyle?.drinking ? $t('common.yes') : $t('common.no') }}
          </el-descriptions-item>
          <el-descriptions-item :label="$t('followup.sleep')">
            {{ followUp.lifestyle?.sleep || '-' }}
          </el-descriptions-item>
        </el-descriptions>
      </el-card>
    </template>

    <!-- 完成随访弹窗 -->
    <FormDialog
      v-model="completeDialogVisible"
      :title="$t('followup.completeFollowUp')"
      width="800px"
      :show-footer="true"
      :confirm-loading="submitting"
      @confirm="handleCompleteSubmit"
    >
      <el-form ref="completeFormRef" :model="completeForm" label-width="120px">
        <el-form-item :label="$t('followup.conditionAssessment')">
          <el-select v-model="completeForm.conditionAssessment" :placeholder="$t('common.pleaseSelect')" style="width: 100%">
            <el-option :label="$t('followup.assessmentImproved')" value="improved" />
            <el-option :label="$t('followup.assessmentStable')" value="stable" />
            <el-option :label="$t('followup.assessmentWorsened')" value="worsened" />
          </el-select>
        </el-form-item>
        <el-form-item :label="$t('followup.symptoms')">
          <el-input v-model="completeForm.symptoms" type="textarea" :rows="2" :placeholder="$t('followup.symptomsPlaceholder')" />
        </el-form-item>
        <el-form-item :label="$t('followup.intervention')">
          <el-input v-model="completeForm.intervention" type="textarea" :rows="2" :placeholder="$t('common.pleaseInput')" />
        </el-form-item>
        <el-form-item :label="$t('followup.nextPlan')">
          <el-input v-model="completeForm.nextPlan" type="textarea" :rows="2" :placeholder="$t('common.pleaseInput')" />
        </el-form-item>
        <el-form-item :label="$t('followup.nextFollowUpDate')">
          <el-date-picker
            v-model="completeForm.nextFollowUpDate"
            type="date"
            :placeholder="$t('common.pleaseSelect')"
            style="width: 100%"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
      </el-form>
    </FormDialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Edit, CircleCheck, User, FirstAidKit, Phone, House, ChatDotRound, VideoCamera, More, Odometer, Promotion, Sugar } from '@element-plus/icons-vue'
import FormDialog from '@/components/common/FormDialog.vue'
import { followUpApi, type FollowUpRecord } from '@/api/followup'
import PageActions from '@/components/common/PageActions.vue'
import { formatDate } from '@/utils/date'

const { t } = useI18n()
const route = useRoute()
const router = useRouter()

// 状态
const loading = ref(false)
const submitting = ref(false)
const completeDialogVisible = ref(false)
const followUp = ref<FollowUpRecord | null>(null)

// 完成表单
const completeFormRef = ref()
const completeForm = reactive({
  conditionAssessment: '',
  symptoms: '',
  intervention: '',
  nextPlan: '',
  nextFollowUpDate: ''
})

// 获取随访ID
const followUpId = Number(route.params.id)

// 检查是否有生命体征数据
const hasVitalSigns = computed(() => {
  if (!followUp.value?.vitalSigns) return false
  const vs = followUp.value.vitalSigns
  return vs.bloodPressureSystolic || vs.heartRate || vs.bloodSugar || vs.weight || vs.temperature || vs.spo2
})

// 检查是否有生活方式数据
const hasLifestyle = computed(() => {
  if (!followUp.value?.lifestyle) return false
  const ls = followUp.value.lifestyle
  return ls.diet || ls.exercise || ls.sleep || ls.smoking !== undefined || ls.drinking !== undefined || ls.stress
})

// 辅助函数
function getFollowUpIcon(type: string) {
  const map: Record<string, any> = {
    outpatient: FirstAidKit,
    phone: Phone,
    home: House,
    wechat: ChatDotRound,
    video: VideoCamera,
    other: More
  }
  return map[type] || More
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

function getComplianceLabel(compliance: string) {
  const map: Record<string, string> = {
    good: t('followup.complianceGood'),
    fair: t('followup.complianceFair'),
    poor: t('followup.compliancePoor'),
    none: t('followup.complianceNone')
  }
  return map[compliance] || compliance || '-'
}

function getStressLabel(stress?: string) {
  if (!stress) return '-'
  const map: Record<string, string> = {
    low: t('followup.stressLow'),
    medium: t('followup.stressMedium'),
    high: t('followup.stressHigh')
  }
  return map[stress] || stress
}

// 加载随访详情
async function loadFollowUp() {
  loading.value = true
  try {
    const response = await followUpApi.getFollowUp(followUpId)
    followUp.value = response.data
  } catch (error) {
    console.error('Failed to load follow-up:', error)
    ElMessage.error(t('messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

// 操作处理
function handleBack() {
  router.back()
}

function handleEdit() {
  router.push({ path: '/followup', query: { edit: followUpId } })
}

function handleComplete() {
  Object.assign(completeForm, {
    conditionAssessment: '',
    symptoms: '',
    intervention: '',
    nextPlan: '',
    nextFollowUpDate: ''
  })
  completeDialogVisible.value = true
}

function viewPatient() {
  if (followUp.value) {
    router.push(`/patient/${followUp.value.patientId}`)
  }
}

// 提交完成
async function handleCompleteSubmit() {
  submitting.value = true
  try {
    await followUpApi.completeFollowUp(followUpId, completeForm)
    ElMessage.success(t('messages.operationSuccess'))
    completeDialogVisible.value = false
    loadFollowUp()
  } catch (error: any) {
    ElMessage.error(error.response?.data?.message || t('messages.operationFailed'))
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadFollowUp()
})
</script>

<style scoped lang="scss">
.followup-detail-page {
  padding: 0;
}

.info-card,
.vital-signs-card,
.content-card,
.lifestyle-card {
  margin-bottom: 16px;
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.followup-header {
  display: flex;
  align-items: center;
  gap: 24px;
  margin-bottom: 24px;
  padding-bottom: 24px;
  border-bottom: 1px solid var(--color-border-light);
}

.followup-icon {
  width: 72px;
  height: 72px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.followup-icon.type-outpatient { background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%); }
.followup-icon.type-phone { background: linear-gradient(135deg, #06B6D4 0%, #0891B2 100%); }
.followup-icon.type-home { background: linear-gradient(135deg, #22C55E 0%, #16A34A 100%); }
.followup-icon.type-wechat { background: linear-gradient(135deg, #8B5CF6 0%, #7C3AED 100%); }
.followup-icon.type-video { background: linear-gradient(135deg, #EC4899 0%, #DB2777 100%); }
.followup-icon.type-other { background: linear-gradient(135deg, #F59E0B 0%, #D97706 100%); }

.basic-info {
  flex: 1;
}

.basic-info h2 {
  margin: 0 0 8px;
  font-size: 22px;
  font-weight: 700;
  color: var(--color-text-primary);
  font-family: 'Space Grotesk', 'Inter', sans-serif;
}

.info-row {
  display: flex;
  gap: 16px;
  margin-bottom: 8px;
  color: var(--color-text-secondary);
  font-size: 14px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.status-tags {
  display: flex;
  gap: 8px;
}

.followup-meta {
  display: flex;
  gap: 32px;
}

.meta-item {
  text-align: center;
}

.meta-item .label {
  display: block;
  font-size: 12px;
  color: var(--color-text-tertiary);
  margin-bottom: 4px;
}

.meta-item .value {
  font-size: 16px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.detail-descriptions {
  margin-top: 16px;
}

.card-header {
  font-weight: 600;
  color: var(--color-text-primary);
  font-size: 16px;
}

.vital-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
  background: var(--color-bg-page);
  border-radius: 12px;
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.vital-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 20px;
  flex-shrink: 0;
}

.vital-icon.blood-pressure { background: linear-gradient(135deg, #EF4444 0%, #DC2626 100%); }
.vital-icon.heart-rate { background: linear-gradient(135deg, #EC4899 0%, #DB2777 100%); }
.vital-icon.blood-sugar { background: linear-gradient(135deg, #F59E0B 0%, #D97706 100%); }
.vital-icon.weight { background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%); }

.vital-info {
  flex: 1;
}

.vital-info .label {
  display: block;
  font-size: 12px;
  color: var(--color-text-tertiary);
  margin-bottom: 4px;
}

.vital-info .value {
  font-size: 20px;
  font-weight: 600;
  color: var(--color-text-primary);
  font-family: 'Space Grotesk', 'Inter', sans-serif;
}

.vital-info .unit {
  font-size: 12px;
  font-weight: 400;
  color: var(--color-text-tertiary);
  margin-left: 4px;
}

.page-actions-top {
  margin-bottom: 16px;
}
</style>
