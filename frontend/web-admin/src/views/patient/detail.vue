<template>
  <div class="patient-detail-page" v-loading="loading">
    <PageActions class="page-actions-top">
      <el-button @click="handleBack">
        <el-icon><ArrowLeft /></el-icon>
        {{ $t('common.back') }}
      </el-button>
      <el-button type="primary" @click="handleEdit">
        <el-icon><Edit /></el-icon>
        {{ $t('common.edit') }}
      </el-button>
    </PageActions>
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
          <el-descriptions-item :label="$t('patient.emergencyContact')">
            {{ patient.emergencyContact }} {{ patient.emergencyPhone ? `(${patient.emergencyPhone})` : '' }}
          </el-descriptions-item>
          <el-descriptions-item :label="$t('patient.address')" :span="3">{{ patient.address || '-' }}</el-descriptions-item>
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

      <!-- 当前就诊信息卡片 -->
      <el-card class="current-visit-card" v-if="currentVisit" shadow="never">
        <template #header>
          <div class="card-header">
            <span>当前就诊</span>
            <el-button type="primary" link @click="viewVisitDetail(currentVisit)">
              查看详情
            </el-button>
          </div>
        </template>
        
        <el-descriptions :column="4" border>
          <el-descriptions-item label="就诊号">
            {{ currentVisit.visitNo }}
          </el-descriptions-item>
          <el-descriptions-item label="就诊类型">
            <el-tag :type="currentVisit.visitType === 'outpatient' ? 'success' : 'warning'">
              {{ currentVisit.visitTypeLabel || (currentVisit.visitType === 'outpatient' ? '门诊' : '住院') }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="就诊日期">
            {{ currentVisit.visitDate }}
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getVisitStatusType(currentVisit.status)">
              {{ currentVisit.statusLabel || getStatusLabel(currentVisit.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="风险等级">
            <el-tag :type="getRiskType(currentVisit.riskLevel)">
              {{ currentVisit.riskLevelLabel || getRiskLabel(currentVisit.riskLevel) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="科室">
            {{ currentVisit.departmentName || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="主治医生">
            {{ currentVisit.doctorName || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="责任护士">
            {{ currentVisit.nurseName || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="诊断" :span="4">
            {{ currentVisit.diagnosis || '-' }}
          </el-descriptions-item>
        </el-descriptions>
        
        <div class="visit-actions">
          <el-button type="primary" size="small" @click="addFollowUpForVisit(currentVisit)">
            添加随访
          </el-button>
          <el-button size="small" @click="updateVisitStatus(currentVisit)">
            更新状态
          </el-button>
        </div>
      </el-card>

      <!-- Tab 页签 -->
      <el-card shadow="never" class="tab-card">
        <el-tabs v-model="activeTab">
          <!-- 就诊历史 -->
          <el-tab-pane name="visits" label="就诊历史">
            <div class="tab-header">
              <el-button type="primary" size="small" @click="handleNewVisit">
                <el-icon><Plus /></el-icon>
                新建就诊
              </el-button>
            </div>
            
            <el-table :data="visits" v-loading="visitLoading" stripe>
              <el-table-column prop="visitNo" label="就诊号" width="140" />
              <el-table-column label="类型" width="80">
                <template #default="{ row }">
                  <el-tag :type="row.visitType === 'outpatient' ? 'success' : 'warning'" size="small">
                    {{ row.visitTypeLabel || (row.visitType === 'outpatient' ? '门诊' : '住院') }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="visitDate" label="就诊日期" width="120" />
              <el-table-column prop="departmentName" label="科室" width="120" />
              <el-table-column prop="doctorName" label="医生" width="100" />
              <el-table-column label="状态" width="100">
                <template #default="{ row }">
                  <el-tag :type="getVisitStatusType(row.status)" size="small">
                    {{ row.statusLabel || getStatusLabel(row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="风险" width="100">
                <template #default="{ row }">
                  <el-tag :type="getRiskType(row.riskLevel)" size="small">
                    {{ row.riskLevelLabel || getRiskLabel(row.riskLevel) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="150">
                <template #default="{ row }">
                  <el-button type="primary" link size="small" @click="viewVisitDetail(row)">
                    查看
                  </el-button>
                  <el-button type="primary" link size="small" @click="addFollowUpForVisit(row)">
                    随访
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </el-tab-pane>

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

          <!-- CDR 诊断历史 -->
          <el-tab-pane name="cdr-diagnosis" :label="$t('cdr.diagnosisHistory')">
            <el-table :data="cdrDiagnoses" v-loading="cdrDiagnosisLoading" stripe>
              <el-table-column prop="diagnosisDate" :label="$t('cdr.diagnosisDate')" width="120">
                <template #default="{ row }">
                  {{ formatDate(row.diagnosisDate) }}
                </template>
              </el-table-column>
              <el-table-column prop="diagnosisName" :label="$t('cdr.diagnosisName')" min-width="150" />
              <el-table-column prop="diagnosisCode" :label="$t('cdr.diagnosisCode')" width="100" />
              <el-table-column :label="$t('cdr.diagnosisType')" width="100">
                <template #default="{ row }">
                  <el-tag :type="row.diagnosisType === 'main' ? 'primary' : 'info'" size="small">
                    {{ row.diagnosisType === 'main' ? $t('cdr.mainDiagnosis') : $t('cdr.secondaryDiagnosis') }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="deptName" :label="$t('cdr.department')" width="120" />
              <el-table-column prop="doctorName" :label="$t('cdr.doctor')" width="100" />
              <el-table-column :label="$t('cdr.visitType')" width="80">
                <template #default="{ row }">
                  {{ row.visitType === 'outpatient' ? $t('cdr.outpatient') : $t('cdr.inpatient') }}
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-if="!cdrDiagnosisLoading && cdrDiagnoses.length === 0" :description="$t('common.noData')" />
          </el-tab-pane>

          <!-- CDR 检验报告 -->
          <el-tab-pane name="cdr-lab" :label="$t('cdr.labReports')">
            <div class="tab-header">
              <el-button type="primary" size="small" @click="viewLabTrend">
                <el-icon><TrendCharts /></el-icon>
                {{ $t('cdr.viewTrend') }}
              </el-button>
            </div>
            <el-table :data="cdrLabReports" v-loading="cdrLabLoading" stripe>
              <el-table-column prop="reportNo" :label="$t('cdr.reportNo')" width="160" />
              <el-table-column prop="examType" :label="$t('cdr.examType')" width="120" />
              <el-table-column prop="reportDate" :label="$t('cdr.reportDate')" width="160">
                <template #default="{ row }">
                  {{ formatDateTime(row.reportDate) }}
                </template>
              </el-table-column>
              <el-table-column :label="$t('cdr.abnormalItems')" min-width="200">
                <template #default="{ row }">
                  <template v-if="getAbnormalItems(row.results).length > 0">
                    <el-tag
                      v-for="item in getAbnormalItems(row.results).slice(0, 3)"
                      :key="item.itemCode"
                      type="warning"
                      size="small"
                      class="mr-1"
                    >
                      {{ item.itemName }} {{ item.resultIndicator }}
                    </el-tag>
                    <el-tag v-if="getAbnormalItems(row.results).length > 3" type="info" size="small">
                      +{{ getAbnormalItems(row.results).length - 3 }}
                    </el-tag>
                  </template>
                  <span v-else class="normal-text">{{ $t('cdr.allNormal') }}</span>
                </template>
              </el-table-column>
              <el-table-column :label="$t('common.operation')" width="100">
                <template #default="{ row }">
                  <el-button type="primary" link size="small" @click="viewLabReportDetail(row)">
                    {{ $t('common.view') }}
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-if="!cdrLabLoading && cdrLabReports.length === 0" :description="$t('common.noData')" />
          </el-tab-pane>

          <!-- CDR 处方用药 -->
          <el-tab-pane name="cdr-prescription" :label="$t('cdr.prescriptions')">
            <el-table :data="cdrPrescriptions" v-loading="cdrPrescriptionLoading" stripe>
              <el-table-column prop="prescriptionNo" :label="$t('cdr.prescriptionNo')" width="160" />
              <el-table-column prop="prescriptionDate" :label="$t('cdr.prescriptionDate')" width="160">
                <template #default="{ row }">
                  {{ formatDateTime(row.prescriptionDate) }}
                </template>
              </el-table-column>
              <el-table-column prop="deptName" :label="$t('cdr.department')" width="120" />
              <el-table-column prop="doctorName" :label="$t('cdr.doctor')" width="100" />
              <el-table-column :label="$t('cdr.drugList')" min-width="250">
                <template #default="{ row }">
                  <div class="drug-list">
                    <el-tag
                      v-for="item in row.items?.slice(0, 2)"
                      :key="item.drugCode"
                      size="small"
                      class="mr-1"
                    >
                      {{ item.drugName }}
                    </el-tag>
                    <el-tag v-if="row.items?.length > 2" type="info" size="small">
                      +{{ row.items.length - 2 }}
                    </el-tag>
                  </div>
                </template>
              </el-table-column>
              <el-table-column :label="$t('common.operation')" width="100">
                <template #default="{ row }">
                  <el-button type="primary" link size="small" @click="viewPrescriptionDetail(row)">
                    {{ $t('common.view') }}
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-if="!cdrPrescriptionLoading && cdrPrescriptions.length === 0" :description="$t('common.noData')" />
          </el-tab-pane>

          <!-- CDR 住院记录 -->
          <el-tab-pane name="cdr-inpatient" :label="$t('cdr.inpatientRecords')">
            <el-table :data="cdrInpatientRecords" v-loading="cdrInpatientLoading" stripe>
              <el-table-column prop="visitId" :label="$t('cdr.visitId')" width="140" />
              <el-table-column prop="admissionDate" :label="$t('cdr.admissionDate')" width="120">
                <template #default="{ row }">
                  {{ formatDate(row.admissionDate) }}
                </template>
              </el-table-column>
              <el-table-column prop="dischargeDate" :label="$t('cdr.dischargeDate')" width="120">
                <template #default="{ row }">
                  {{ row.dischargeDate ? formatDate(row.dischargeDate) : '-' }}
                </template>
              </el-table-column>
              <el-table-column prop="deptName" :label="$t('cdr.department')" width="120" />
              <el-table-column prop="wardName" :label="$t('cdr.ward')" width="100" />
              <el-table-column prop="dischargeDiagnosis" :label="$t('cdr.dischargeDiagnosis')" min-width="150" />
              <el-table-column :label="$t('cdr.dischargeType')" width="100">
                <template #default="{ row }">
                  <el-tag :type="getDischargeTypeColor(row.dischargeType)" size="small">
                    {{ getDischargeTypeName(row.dischargeType) }}
                  </el-tag>
                </template>
              </el-table-column>
            </el-table>
            <el-empty v-if="!cdrInpatientLoading && cdrInpatientRecords.length === 0" :description="$t('common.noData')" />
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
import { ArrowLeft, Edit, User, Calendar, FirstAidKit, Plus, TrendCharts } from '@element-plus/icons-vue'
import { patientApi, type Patient } from '@/api/patient'
import { chronicApi, type ChronicDisease } from '@/api/chronic'
import { followUpApi, type FollowUpRecord } from '@/api/followup'
import { cdrApi, type CdrDiagnosis, type CdrLabReport, type CdrPrescription, type CdrInpatientRecord, type CdrLabResult } from '@/api/cdr'
import { visitApi, type Visit } from '@/api/visit'
import PageActions from '@/components/common/PageActions.vue'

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

// CDR 数据状态
const cdrDiagnosisLoading = ref(false)
const cdrLabLoading = ref(false)
const cdrPrescriptionLoading = ref(false)
const cdrInpatientLoading = ref(false)
const cdrDiagnoses = ref<CdrDiagnosis[]>([])
const cdrLabReports = ref<CdrLabReport[]>([])
const cdrPrescriptions = ref<CdrPrescription[]>([])
const cdrInpatientRecords = ref<CdrInpatientRecord[]>([])

// 就诊相关状态
const currentVisit = ref<Visit | null>(null)
const visits = ref<Visit[]>([])
const visitLoading = ref(false)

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
    const data = await patientApi.getById(patientId)
    patient.value = data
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
    const data = await patientApi.getChronicDiseases(patientId)
    chronicDiseases.value = data || []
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
    const data = await patientApi.getFollowUps(patientId)
    followUps.value = data?.data || data || []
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
    const data = await patientApi.getHealthRecords(patientId)
    healthRecords.value = data?.data || data || []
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

// 加载 CDR 诊断数据
async function loadCdrDiagnoses() {
  if (!patient.value?.externalId) return
  cdrDiagnosisLoading.value = true
  try {
    const data = await cdrApi.getDiagnoses({ empi: patient.value.externalId })
    cdrDiagnoses.value = data?.list || []
  } catch (error) {
    console.error('Failed to load CDR diagnoses:', error)
  } finally {
    cdrDiagnosisLoading.value = false
  }
}

// 加载 CDR 检验报告
async function loadCdrLabReports() {
  if (!patient.value?.externalId) return
  cdrLabLoading.value = true
  try {
    const data = await cdrApi.getLabReports({ empi: patient.value.externalId })
    cdrLabReports.value = data?.list || []
  } catch (error) {
    console.error('Failed to load CDR lab reports:', error)
  } finally {
    cdrLabLoading.value = false
  }
}

// 加载 CDR 处方
async function loadCdrPrescriptions() {
  if (!patient.value?.externalId) return
  cdrPrescriptionLoading.value = true
  try {
    const response = await cdrApi.getPrescriptions({ empi: patient.value.externalId })
    cdrPrescriptions.value = response.data.list || []
  } catch (error) {
    console.error('Failed to load CDR prescriptions:', error)
  } finally {
    cdrPrescriptionLoading.value = false
  }
}

// 加载 CDR 住院记录
async function loadCdrInpatientRecords() {
  if (!patient.value?.externalId) return
  cdrInpatientLoading.value = true
  try {
    const response = await cdrApi.getInpatientRecords({ empi: patient.value.externalId })
    cdrInpatientRecords.value = response.data.list || []
  } catch (error) {
    console.error('Failed to load CDR inpatient records:', error)
  } finally {
    cdrInpatientLoading.value = false
  }
}

// CDR 辅助函数
function getAbnormalItems(results: CdrLabResult[]): CdrLabResult[] {
  if (!results) return []
  return results.filter(r => r.abnormalFlag !== 'N')
}

function getDischargeTypeName(type: string): string {
  const typeMap: Record<string, string> = {
    cured: t('cdr.dischargeCured'),
    improved: t('cdr.dischargeImproved'),
    unchanged: t('cdr.dischargeUnchanged'),
    deteriorated: t('cdr.dischargeDeteriorated'),
    death: t('cdr.dischargeDeath'),
    transfer: t('cdr.dischargeTransfer'),
    auto: t('cdr.dischargeAuto')
  }
  return typeMap[type] || type
}

function getDischargeTypeColor(type: string): string {
  const colorMap: Record<string, string> = {
    cured: 'success',
    improved: 'success',
    unchanged: 'info',
    deteriorated: 'warning',
    death: 'danger',
    transfer: 'primary',
    auto: 'warning'
  }
  return colorMap[type] || 'info'
}

function formatDate(date: string): string {
  if (!date) return '-'
  return new Date(date).toLocaleDateString()
}

function formatDateTime(time: string): string {
  if (!time) return '-'
  return new Date(time).toLocaleString()
}

function viewLabTrend() {
  if (patient.value?.externalId) {
    router.push({ path: '/cdr/lab-trend', query: { empi: patient.value.externalId } })
  }
}

function viewLabReportDetail(row: CdrLabReport) {
  router.push(`/cdr/lab-report/${row.id}`)
}

function viewPrescriptionDetail(row: CdrPrescription) {
  // TODO: 打开处方详情弹窗或跳转
  ElMessage.info(t('common.comingSoon'))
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

// 就诊相关方法
// 获取当前就诊
async function loadCurrentVisit() {
  try {
    const { data } = await visitApi.getCurrentVisit(patientId)
    currentVisit.value = data
  } catch (error) {
    console.error('获取当前就诊失败:', error)
  }
}

// 获取就诊历史
async function loadVisits() {
  visitLoading.value = true
  try {
    const { records } = await visitApi.getVisitsByPatientId(patientId)
    visits.value = records
  } catch (error) {
    console.error('获取就诊历史失败:', error)
  } finally {
    visitLoading.value = false
  }
}

// 新建就诊
function handleNewVisit() {
  // TODO: 打开新建就诊对话框
  ElMessage.info(t('common.comingSoon'))
}

// 查看就诊详情
function viewVisitDetail(visit: Visit) {
  // TODO: 打开就诊详情对话框
  ElMessage.info(t('common.comingSoon'))
}

// 为就诊添加随访
function addFollowUpForVisit(visit: Visit) {
  router.push({ path: '/followup', query: { visitId: visit.id, patientId, action: 'create' } })
}

// 更新就诊状态
function updateVisitStatus(visit: Visit) {
  // TODO: 打开更新状态对话框
  ElMessage.info(t('common.comingSoon'))
}

// 就诊状态类型映射
function getVisitStatusType(status: string) {
  const map: Record<string, string> = {
    active: 'success',
    hospitalized: 'warning',
    discharged: 'info',
    archived: 'info'
  }
  return map[status] || 'info'
}

onMounted(async () => {
  await loadPatient()
  await Promise.all([
    loadCurrentVisit(),
    loadVisits(),
    loadChronicDiseases(),
    loadFollowUps(),
    loadHealthRecords(),
    loadCdrDiagnoses(),
    loadCdrLabReports(),
    loadCdrPrescriptions(),
    loadCdrInpatientRecords()
  ])
  generateTimeline()
})
</script>

<style scoped lang="scss">
.patient-detail-page {
  padding: 0;
}

.info-card {
  margin-bottom: 16px;
  border-radius: 12px;
}

.current-visit-card {
  margin-bottom: 16px;
  border-radius: 12px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.visit-actions {
  margin-top: 16px;
  display: flex;
  gap: 12px;
}

.patient-header {
  display: flex;
  align-items: center;
  gap: 24px;
  margin-bottom: 24px;
  padding-bottom: 24px;
  border-bottom: 1px solid var(--color-border-light);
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
  color: var(--color-text-primary);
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

.drug-list {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.normal-text {
  color: #67C23A;
}

.page-actions-top {
  margin-bottom: 16px;
}
</style>
