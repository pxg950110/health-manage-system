<template>
  <div class="chronic-detail-page" v-loading="loading">
    <PageActions class="page-actions-top">
      <el-button @click="handleBack">
        <el-icon><ArrowLeft /></el-icon>
        {{ $t('common.back') }}
      </el-button>
      <el-button type="primary" @click="handleEdit">
        <el-icon><Edit /></el-icon>
        {{ $t('common.edit') }}
      </el-button>
      <el-button type="success" @click="handleAddFollowUp">
        <el-icon><Calendar /></el-icon>
        {{ $t('chronic.addFollowUp') }}
      </el-button>
    </PageActions>
    <template v-if="chronic">
      <!-- 慢病基本信息 -->
      <el-card shadow="never" class="info-card">
        <div class="chronic-header">
          <div class="disease-icon">
            <el-icon :size="40"><FirstAidKit /></el-icon>
          </div>
          <div class="basic-info">
            <h2>{{ chronic.diseaseName }}</h2>
            <div class="info-row">
              <span class="info-item">
                <el-icon><User /></el-icon>
                <el-link type="primary" @click="viewPatient">{{ chronic.patientName }}</el-link>
                ({{ chronic.patientNo }})
              </span>
            </div>
            <div class="status-tags">
              <el-tag :type="getSeverityType(chronic.severity)" effect="dark">
                {{ getSeverityLabel(chronic.severity) }}
              </el-tag>
              <el-tag :type="getChronicStatusType(chronic.status)">
                {{ getChronicStatusLabel(chronic.status) }}
              </el-tag>
            </div>
          </div>
          <div class="follow-up-info">
            <div class="info-block">
              <span class="label">{{ $t('chronic.followUpCount') }}</span>
              <span class="value">{{ chronic.followUpCount || 0 }}</span>
            </div>
            <div class="info-block">
              <span class="label">{{ $t('chronic.lastFollowUp') }}</span>
              <span class="value">{{ chronic.lastFollowUpDate || '-' }}</span>
            </div>
            <div class="info-block" :class="{ 'text-danger': isOverdue(chronic.nextFollowUp) }">
              <span class="label">{{ $t('chronic.nextFollowUp') }}</span>
              <span class="value">{{ chronic.nextFollowUp || '-' }}</span>
            </div>
          </div>
        </div>

        <el-descriptions :column="4" border class="detail-descriptions">
          <el-descriptions-item :label="$t('chronic.diseaseCategory')">{{ chronic.diseaseCategory || '-' }}</el-descriptions-item>
          <el-descriptions-item :label="$t('chronic.icdCode')">{{ chronic.icdCode || '-' }}</el-descriptions-item>
          <el-descriptions-item :label="$t('chronic.stage')">{{ chronic.stage || '-' }}</el-descriptions-item>
          <el-descriptions-item :label="$t('chronic.followUpFrequency')">
            {{ chronic.followUpFrequency ? `${chronic.followUpFrequency} ${$t('chronic.daysUnit')}` : '-' }}
          </el-descriptions-item>
          <el-descriptions-item :label="$t('chronic.diagnosisDate')">{{ chronic.diagnosisDate || '-' }}</el-descriptions-item>
          <el-descriptions-item :label="$t('chronic.diagnosisHospital')">{{ chronic.diagnosisHospital || '-' }}</el-descriptions-item>
          <el-descriptions-item :label="$t('chronic.diagnosisDoctor')">{{ chronic.diagnosisDoctor || '-' }}</el-descriptions-item>
          <el-descriptions-item :label="$t('chronic.riskScore')">{{ chronic.riskScore || '-' }}</el-descriptions-item>
          <el-descriptions-item :label="$t('chronic.complications')" :span="4">
            <template v-if="chronic.complications?.length">
              <el-tag v-for="comp in chronic.complications" :key="comp" type="warning" size="small" class="mr-1">
                {{ comp }}
              </el-tag>
            </template>
            <template v-else>-</template>
          </el-descriptions-item>
          <el-descriptions-item :label="$t('chronic.managementPlan')" :span="4">
            {{ chronic.managementPlan || '-' }}
          </el-descriptions-item>
          <el-descriptions-item :label="$t('chronic.notes')" :span="4">
            {{ chronic.notes || '-' }}
          </el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- 用药信息 -->
      <el-card shadow="never" class="medication-card" v-if="chronic.medications?.length">
        <template #header>
          <div class="card-header">
            <span>{{ $t('chronic.medications') }}</span>
          </div>
        </template>
        <el-table :data="chronic.medications" stripe>
          <el-table-column prop="name" :label="$t('chronic.medicationName')" />
          <el-table-column prop="dosage" :label="$t('chronic.dosage')" width="120" />
          <el-table-column prop="frequency" :label="$t('chronic.frequency')" width="120" />
          <el-table-column prop="startDate" :label="$t('chronic.startDate')" width="120" />
          <el-table-column prop="notes" :label="$t('chronic.medNotes')" />
        </el-table>
      </el-card>

      <!-- 随访记录 -->
      <el-card shadow="never" class="follow-up-card">
        <template #header>
          <div class="card-header">
            <span>{{ $t('chronic.followUpRecords') }}</span>
            <el-button type="primary" size="small" @click="handleAddFollowUp">
              <el-icon><Plus /></el-icon>
              {{ $t('chronic.addFollowUp') }}
            </el-button>
          </div>
        </template>
        <el-table :data="followUps" v-loading="followUpLoading" stripe>
          <el-table-column prop="followUpDate" :label="$t('followup.followUpDate')" width="120" />
          <el-table-column :label="$t('followup.followUpType')" width="100">
            <template #default="{ row }">
              {{ getFollowUpTypeLabel(row.followUpType) }}
            </template>
          </el-table-column>
          <el-table-column prop="followerName" :label="$t('followup.follower')" width="100" />
          <el-table-column :label="$t('followup.conditionAssessment')" width="100">
            <template #default="{ row }">
              <el-tag :type="getAssessmentType(row.conditionAssessment)" size="small">
                {{ getAssessmentLabel(row.conditionAssessment) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="symptoms" :label="$t('followup.symptoms')" min-width="150" show-overflow-tooltip />
          <el-table-column prop="intervention" :label="$t('followup.intervention')" min-width="150" show-overflow-tooltip />
          <el-table-column :label="$t('common.operation')" width="100">
            <template #default="{ row }">
              <el-button type="primary" link size="small" @click="viewFollowUp(row)">
                {{ $t('common.view') }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Edit, Calendar, FirstAidKit, User, Plus } from '@element-plus/icons-vue'
import { chronicApi, type ChronicDisease } from '@/api/chronic'
import { followUpApi, type FollowUpRecord } from '@/api/followup'
import PageActions from '@/components/common/PageActions.vue'

const { t } = useI18n()
const route = useRoute()
const router = useRouter()

// 状态
const loading = ref(false)
const followUpLoading = ref(false)
const chronic = ref<ChronicDisease | null>(null)
const followUps = ref<FollowUpRecord[]>([])

// 获取慢病ID
const chronicId = Number(route.params.id)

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
  const map: Record<string, string> = {
    mild: t('chronic.severityMild'),
    moderate: t('chronic.severityModerate'),
    severe: t('chronic.severitySevere')
  }
  return map[severity] || severity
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
  const map: Record<string, string> = {
    active: t('chronic.statusActive'),
    stable: t('chronic.statusStable'),
    controlled: t('chronic.statusControlled'),
    worsening: t('chronic.statusWorsening'),
    resolved: t('chronic.statusResolved')
  }
  return map[status] || status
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

function isOverdue(date: string) {
  if (!date) return false
  return new Date(date) < new Date()
}

// 加载慢病详情
async function loadChronic() {
  loading.value = true
  try {
    const response = await chronicApi.getChronicDisease(chronicId)
    chronic.value = response.data
  } catch (error) {
    console.error('Failed to load chronic disease:', error)
    ElMessage.error(t('messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

// 加载随访记录
async function loadFollowUps() {
  followUpLoading.value = true
  try {
    const response = await chronicApi.getFollowUpRecords(chronicId)
    followUps.value = response.data?.data || []
  } catch (error) {
    console.error('Failed to load follow-ups:', error)
  } finally {
    followUpLoading.value = false
  }
}

// 操作处理
function handleBack() {
  router.back()
}

function handleEdit() {
  router.push({ path: '/chronic', query: { edit: chronicId } })
}

function handleAddFollowUp() {
  router.push({ path: '/followup', query: { chronicId, patientId: chronic.value?.patientId, action: 'create' } })
}

function viewPatient() {
  if (chronic.value) {
    router.push(`/patient/${chronic.value.patientId}`)
  }
}

function viewFollowUp(row: FollowUpRecord) {
  router.push(`/followup/${row.id}`)
}

onMounted(async () => {
  await loadChronic()
  loadFollowUps()
})
</script>

<style scoped lang="scss">
.chronic-detail-page {
  padding: 0;
}

.info-card {
  margin-bottom: 16px;
  border-radius: 12px;
}

.chronic-header {
  display: flex;
  align-items: center;
  gap: 24px;
  margin-bottom: 24px;
  padding-bottom: 24px;
  border-bottom: 1px solid var(--color-border-light);
}

.disease-icon {
  width: 80px;
  height: 80px;
  border-radius: 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
}

.basic-info {
  flex: 1;
}

.basic-info h2 {
  margin: 0 0 8px;
  font-size: 24px;
  font-weight: 600;
}

.info-row {
  display: flex;
  gap: 16px;
  margin-bottom: 8px;
  color: var(--color-text-secondary);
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

.follow-up-info {
  display: flex;
  gap: 32px;
}

.info-block {
  text-align: center;
}

.info-block .label {
  display: block;
  font-size: 12px;
  color: var(--color-text-tertiary);
  margin-bottom: 4px;
}

.info-block .value {
  font-size: 20px;
  font-weight: 600;
  color: var(--color-text-primary);
}

.info-block.text-danger .value {
  color: #f56c6c;
}

.detail-descriptions {
  margin-top: 16px;
}

.medication-card,
.follow-up-card {
  margin-bottom: 16px;
  border-radius: 12px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.mr-1 {
  margin-right: 4px;
}

.page-actions-top {
  margin-bottom: 16px;
}
</style>
