<template>
  <div class="patient-detail-page" v-loading="loading">
    <PageHeader :title="patient?.name || $t('patient.patientDetail')" :subtitle="patient?.patientNo">
      <template #actions>
        <el-button @click="handleBack">
          <el-icon><ArrowLeft /></el-icon>
          {{ $t('common.back') }}
        </el-button>
        <el-button type="primary" @click="handleEdit">
          <el-icon><Edit /></el-icon>
          {{ $t('common.edit') }}
        </el-button>
      </template>
    </PageHeader>

    <template v-if="patient">
      <!-- 患者基本信息卡片 -->
      <el-card shadow="never" class="info-card">
        <div class="patient-header">
          <div class="avatar">
            {{ patient.name?.charAt(0) }}
          </div>
          <div class="basic-info">
            <h2>{{ patient.name }}</h2>
            <div class="info-row">
              <span class="info-item">
                <el-icon><User /></el-icon>
                {{ patient.patientNo }}
              </span>
              <span class="info-item">
                {{ patient.gender === 'male' ? $t('common.male') : $t('common.female') }}
              </span>
              <span class="info-item">{{ patient.age ? `${patient.age}${$t('patient.ageUnit')}` : '-' }}</span>
            </div>
            <div class="status-tags">
              <el-tag :type="getStatusType(patient.status)" effect="dark">
                {{ getStatusLabel(patient.status) }}
              </el-tag>
              <el-tag :type="getRiskType(patient.riskLevel)" effect="dark">
                {{ getRiskLabel(patient.riskLevel) }}
              </el-tag>
            </div>
          </div>
          <div class="quick-actions">
            <el-button type="primary" @click="handleAddFollowUp">
              <el-icon><Calendar /></el-icon>
              {{ $t('patient.addFollowUp') }}
            </el-button>
            <el-button @click="handleViewChronic">
              <el-icon><FirstAidKit /></el-icon>
              {{ $t('patient.viewChronic') }}
            </el-button>
          </div>
        </div>

        <el-descriptions :column="4" border class="detail-descriptions">
          <el-descriptions-item :label="$t('patient.phone')">{{ patient.phone || '-' }}</el-descriptions-item>
          <el-descriptions-item :label="$t('patient.idCard')">{{ patient.idCard || '-' }}</el-descriptions-item>
          <el-descriptions-item :label="$t('patient.birthDate')">{{ patient.birthDate || '-' }}</el-descriptions-item>
          <el-descriptions-item :label="$t('patient.bloodType')">{{ patient.bloodType || '-' }}</el-descriptions-item>
          <el-descriptions-item :label="$t('patient.department')">{{ patient.departmentName || '-' }}</el-descriptions-item>
          <el-descriptions-item :label="$t('patient.primaryDoctor')">{{ patient.primaryDoctorName || '-' }}</el-descriptions-item>
          <el-descriptions-item :label="$t('patient.primaryNurse')">{{ patient.primaryNurseName || '-' }}</el-descriptions-item>
          <el-descriptions-item :label="$t('patient.emergencyContact')">
            {{ patient.emergencyContact }} {{ patient.emergencyPhone ? `(${patient.emergencyPhone})` : '' }}
          </el-descriptions-item>
          <el-descriptions-item :label="$t('patient.address')" :span="4">{{ patient.address || '-' }}</el-descriptions-item>
          <el-descriptions-item :label="$t('patient.allergies')" :span="4">
            <template v-if="patient.allergies?.length">
              <el-tag v-for="allergy in patient.allergies" :key="allergy" type="danger" size="small" class="mr-1">
                {{ allergy }}
              </el-tag>
            </template>
            <template v-else>-</template>
          </el-descriptions-item>
          <el-descriptions-item :label="$t('patient.tags')" :span="4">
            <template v-if="patient.tags?.length">
              <el-tag
                v-for="tag in patient.tags"
                :key="tag.id"
                :style="{ backgroundColor: tag.color, borderColor: tag.color, color: '#fff' }"
                size="small"
                class="mr-1"
              >
                {{ tag.name }}
              </el-tag>
            </template>
            <template v-else>-</template>
          </el-descriptions-item>
        </el-descriptions>
      </el-card>

      <!-- Tab 页签 -->
      <el-card shadow="never" class="tab-card">
        <el-tabs v-model="activeTab">
          <!-- 慢病记录 -->
          <el-tab-pane name="chronic" :label="$t('patient.chronicDiseases')">
            <div class="tab-header">
              <el-button type="primary" size="small" @click="handleAddChronic">
                <el-icon><Plus /></el-icon>
                {{ $t('patient.addChronic') }}
              </el-button>
            </div>
            <el-table :data="chronicDiseases" v-loading="chronicLoading" stripe>
              <el-table-column prop="diseaseName" :label="$t('chronic.diseaseName')" />
              <el-table-column :label="$t('chronic.severity')" width="100">
                <template #default="{ row }">
                  <el-tag :type="getSeverityType(row.severity)" size="small">
                    {{ getSeverityLabel(row.severity) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="diagnosisDate" :label="$t('chronic.diagnosisDate')" width="120" />
              <el-table-column :label="$t('chronic.status')" width="100">
                <template #default="{ row }">
                  <el-tag :type="getChronicStatusType(row.status)" size="small">
                    {{ getChronicStatusLabel(row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="followUpCount" :label="$t('chronic.followUpCount')" width="100" />
              <el-table-column prop="lastFollowUpDate" :label="$t('chronic.lastFollowUp')" width="120" />
              <el-table-column :label="$t('common.operation')" width="150">
                <template #default="{ row }">
                  <el-button type="primary" link size="small" @click="viewChronicDetail(row)">
                    {{ $t('common.view') }}
                  </el-button>
                  <el-button type="primary" link size="small" @click="addFollowUpForChronic(row)">
                    {{ $t('patient.addFollowUp') }}
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <!-- 随访记录 -->
          <el-tab-pane name="followup" :label="$t('patient.followUpRecords')">
            <el-table :data="followUps" v-loading="followUpLoading" stripe>
              <el-table-column prop="followUpDate" :label="$t('followup.followUpDate')" width="120" />
              <el-table-column prop="diseaseName" :label="$t('followup.relatedDisease')" />
              <el-table-column :label="$t('followup.followUpType')" width="100">
                <template #default="{ row }">
                  {{ getFollowUpTypeLabel(row.followUpType) }}
                </template>
              </el-table-column>
              <el-table-column :label="$t('followup.conditionAssessment')" width="100">
                <template #default="{ row }">
                  <el-tag :type="getAssessmentType(row.conditionAssessment)" size="small">
                    {{ getAssessmentLabel(row.conditionAssessment) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="followerName" :label="$t('followup.follower')" width="100" />
              <el-table-column :label="$t('common.operation')" width="100">
                <template #default="{ row }">
                  <el-button type="primary" link size="small" @click="viewFollowUpDetail(row)">
                    {{ $t('common.view') }}
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <!-- 健康档案 -->
          <el-tab-pane name="health" :label="$t('patient.healthRecords')">
            <el-table :data="healthRecords" v-loading="healthLoading" stripe>
              <el-table-column prop="recordDate" :label="$t('health.recordTime')" width="160" />
              <el-table-column prop="recordType" :label="$t('health.recordType')" width="120" />
              <el-table-column prop="source" :label="$t('health.source')" width="100" />
              <el-table-column :label="$t('common.operation')" width="100">
                <template #default="{ row }">
                  <el-button type="primary" link size="small" @click="viewHealthRecord(row)">
                    {{ $t('common.view') }}
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

          <!-- 时间线 -->
          <el-tab-pane name="timeline" :label="$t('patient.timeline')">
            <el-timeline>
              <el-timeline-item
                v-for="event in timeline"
                :key="event.id"
                :timestamp="event.timestamp"
                :type="event.type"
                placement="top"
              >
                <el-card shadow="hover">
                  <h4>{{ event.title }}</h4>
                  <p>{{ event.content }}</p>
                </el-card>
              </el-timeline-item>
            </el-timeline>
          </el-tab-pane>
        </el-tabs>
      </el-card>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Edit, User, Calendar, FirstAidKit, Plus } from '@element-plus/icons-vue'
import PageHeader from '@/components/common/PageHeader.vue'
import { patientApi, type Patient } from '@/api/patient'
import { chronicApi, type ChronicDisease } from '@/api/chronic'
import { followUpApi, type FollowUpRecord } from '@/api/followup'

const { t } = useI18n()
const route = useRoute()
const router = useRouter()

// 状态
const loading = ref(false)
const chronicLoading = ref(false)
const followUpLoading = ref(false)
const healthLoading = ref(false)
const patient = ref<Patient | null>(null)
const activeTab = ref('chronic')
const chronicDiseases = ref<ChronicDisease[]>([])
const followUps = ref<FollowUpRecord[]>([])
const healthRecords = ref<any[]>([])
const timeline = ref<any[]>([])

// 获取患者ID
const patientId = Number(route.params.id)

// 状态辅助函数
function getStatusType(status: string) {
  const map: Record<string, string> = {
    active: 'success',
    hospitalized: 'warning',
    discharged: 'info',
    archived: 'info'
  }
  return map[status] || 'info'
}

function getStatusLabel(status: string) {
  const map: Record<string, string> = {
    active: t('patient.statusActive'),
    hospitalized: t('patient.statusHospitalized'),
    discharged: t('patient.statusDischarged'),
    archived: t('patient.statusArchived')
  }
  return map[status] || status
}

function getRiskType(risk: string) {
  const map: Record<string, string> = {
    low: 'success',
    medium: 'warning',
    high: 'danger',
    critical: 'danger'
  }
  return map[risk] || 'info'
}

function getRiskLabel(risk: string) {
  const map: Record<string, string> = {
    low: t('patient.riskLow'),
    medium: t('patient.riskMedium'),
    high: t('patient.riskHigh'),
    critical: t('patient.riskCritical')
  }
  return map[risk] || risk
}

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

// 加载患者详情
async function loadPatient() {
  loading.value = true
  try {
    const response = await patientApi.getPatient(patientId)
    patient.value = response.data
  } catch (error) {
    console.error('Failed to load patient:', error)
    ElMessage.error(t('messages.loadFailed'))
  } finally {
    loading.value = false
  }
}

// 加载慢病记录
async function loadChronicDiseases() {
  chronicLoading.value = true
  try {
    const response = await patientApi.getChronicDiseases(patientId)
    chronicDiseases.value = response.data || []
  } catch (error) {
    console.error('Failed to load chronic diseases:', error)
  } finally {
    chronicLoading.value = false
  }
}

// 加载随访记录
async function loadFollowUps() {
  followUpLoading.value = true
  try {
    const response = await patientApi.getFollowUps(patientId)
    followUps.value = response.data?.data || []
  } catch (error) {
    console.error('Failed to load follow-ups:', error)
  } finally {
    followUpLoading.value = false
  }
}

// 加载健康档案
async function loadHealthRecords() {
  healthLoading.value = true
  try {
    const response = await patientApi.getHealthRecords(patientId)
    healthRecords.value = response.data?.data || []
  } catch (error) {
    console.error('Failed to load health records:', error)
  } finally {
    healthLoading.value = false
  }
}

// 生成时间线
function generateTimeline() {
  const events: any[] = []
  
  // 添加慢病诊断事件
  chronicDiseases.value.forEach(cd => {
    events.push({
      id: `chronic-${cd.id}`,
      timestamp: cd.diagnosisDate || cd.createdAt,
      type: 'primary',
      title: t('patient.diagnosedDisease', { disease: cd.diseaseName }),
      content: cd.diagnosisHospital ? `${t('patient.diagnosisHospital')}: ${cd.diagnosisHospital}` : ''
    })
  })
  
  // 添加随访事件
  followUps.value.forEach(fu => {
    events.push({
      id: `followup-${fu.id}`,
      timestamp: fu.followUpDate,
      type: fu.conditionAssessment === 'improved' ? 'success' : fu.conditionAssessment === 'worsened' ? 'danger' : 'primary',
      title: t('patient.followUpEvent'),
      content: `${getFollowUpTypeLabel(fu.followUpType)} - ${fu.diseaseName || ''}`
    })
  })
  
  // 按时间排序
  events.sort((a, b) => new Date(b.timestamp).getTime() - new Date(a.timestamp).getTime())
  timeline.value = events
}

// 操作处理
function handleBack() {
  router.back()
}

function handleEdit() {
  router.push({ path: '/patient', query: { edit: patientId } })
}

function handleAddFollowUp() {
  router.push({ path: '/followup', query: { patientId, action: 'create' } })
}

function handleViewChronic() {
  router.push({ path: '/chronic', query: { patientId } })
}

function handleAddChronic() {
  router.push({ path: '/chronic', query: { patientId, action: 'create' } })
}

function viewChronicDetail(row: ChronicDisease) {
  router.push(`/chronic/${row.id}`)
}

function addFollowUpForChronic(row: ChronicDisease) {
  router.push({ path: '/followup', query: { chronicId: row.id, patientId, action: 'create' } })
}

function viewFollowUpDetail(row: FollowUpRecord) {
  router.push(`/followup/${row.id}`)
}

function viewHealthRecord(row: any) {
  // TODO: 查看健康档案详情
  ElMessage.info(t('common.comingSoon'))
}

onMounted(async () => {
  await loadPatient()
  await Promise.all([
    loadChronicDiseases(),
    loadFollowUps(),
    loadHealthRecords()
  ])
  generateTimeline()
})
</script>

<style scoped>
.patient-detail-page {
  padding: 0;
}

.info-card {
  margin-bottom: 16px;
  border-radius: 12px;
}

.patient-header {
  display: flex;
  align-items: center;
  gap: 24px;
  margin-bottom: 24px;
  padding-bottom: 24px;
  border-bottom: 1px solid #ebeef5;
}

.avatar {
  width: 80px;
  height: 80px;
  border-radius: 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  font-weight: 700;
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
  color: #606266;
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

.quick-actions {
  display: flex;
  gap: 12px;
}

.detail-descriptions {
  margin-top: 16px;
}

.tab-card {
  border-radius: 12px;
}

.tab-header {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 16px;
}

.mr-1 {
  margin-right: 4px;
}

.el-timeline {
  padding: 16px 0;
}
</style>
