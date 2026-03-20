/**
 * 痛风(Gout) API接口
 * 基于中国高尿酸血症与痛风诊疗指南
 */
import apiClient from '../client'
import type {
  BaseEntity,
  Severity,
  RiskLevel,
  DiseaseStatus,
  MedicationRecord,
  FollowUpRecord,
  LabResult,
  DateRangeParams,
  PaginationParams,
  PaginatedResponse
} from './types'

// ==================== 类型定义 ====================

/** 痛风分期 */
export type GoutStage = 'asymptomatic' | 'acute' | 'intercritical' | 'chronic'

/** 痛风档案 */
export interface GoutRecord extends BaseEntity {
  patientId: number
  patientName?: string
  patientNo?: string
  
  // 诊断信息
  diagnosisDate: string
  diagnosisHospital?: string
  diagnosisDoctor?: string
  icdCode?: string
  
  // 病情评估
  stage: GoutStage
  severity: Severity
  riskLevel: RiskLevel
  status: DiseaseStatus
  
  // 临床特征
  firstAttackDate?: string
  attackFrequency?: number // 每年发作次数
  affectedJoints?: string[]
  tophiPresence?: boolean // 痛风石
  tophiLocations?: string[]
  jointDeformity?: boolean
  kidneyStones?: boolean
  
  // 危险因素
  riskFactors?: string[]
  familyHistory?: string[]
  dietaryHabits?: string[]
  alcoholConsumption?: 'none' | 'moderate' | 'heavy'
  
  // 合并症
  comorbidities?: {
    hypertension?: boolean
    diabetes?: boolean
    hyperlipidemia?: boolean
    obesity?: boolean
    kidneyDisease?: boolean
    cardiovascularDisease?: boolean
  }
  
  // 基线值
  baselineUricAcid?: number
  
  // 目标值
  targetValues?: {
    uricAcidTarget?: number // 血尿酸目标(μmol/L)
    uricAcidTightTarget?: number // 严格目标
  }
  
  // 管理
  managementPlan?: string
  followUpFrequency?: number
  nextFollowUp?: string
  
  notes?: string
}

/** 血尿酸检测记录 */
export interface UricAcidRecord extends BaseEntity {
  recordId: number
  patientId: number
  testDate: string
  uricAcid: number // 血尿酸(μmol/L)
  targetUricAcid?: number
  achieved?: boolean
  trend?: 'up' | 'down' | 'stable'
  laboratory?: string
  notes?: string
}

/** 急性发作记录 */
export interface GoutAttackRecord extends BaseEntity {
  recordId: number
  patientId: number
  attackDate: string
  affectedJoints: string[]
  severity: 'mild' | 'moderate' | 'severe'
  symptoms: string[]
  triggers?: string[]
  treatment?: string
  medications?: MedicationRecord[]
  duration?: number // 持续天数
  painScore?: number // 疼痛评分(0-10)
  functionalImpact?: string
  outcome?: 'resolved' | 'improved' | 'worsened'
  notes?: string
}

/** 降尿酸治疗记录 */
export interface UricAcidLoweringTherapy extends BaseEntity {
  recordId: number
  patientId: number
  startDate: string
  endDate?: string
  status: 'active' | 'completed' | 'discontinued' | 'interrupted'
  
  // 药物信息
  medicationType: 'xanthine_oxidase_inhibitor' | 'uricosuric' | 'recombinant_uricase' | 'combined'
  medicationName: string
  dosage: string
  frequency: string
  
  // 监测
  baselineUricAcid: number
  targetUricAcid: number
  currentUricAcid?: number
  achievementDate?: string
  
  // 不良反应
  adverseReactions?: string[]
  liverFunctionAbnormal?: boolean
  kidneyFunctionAbnormal?: boolean
  hypersensitivity?: boolean
  
  // 预防
  prophylaxisUsed?: boolean
  prophylaxisMedication?: string
  prophylaxisDuration?: number
  
  notes?: string
}

/** 饮食管理记录 */
export interface GoutDietManagement extends BaseEntity {
  recordId: number
  patientId: number
  startDate: string
  endDate?: string
  status: 'active' | 'completed' | 'discontinued'
  
  // 饮食控制
  dietRestrictions: {
    highPurineFoods: string[] // 高嘌呤食物限制
    alcoholRestriction: boolean
    fructoseRestriction: boolean
    waterIntake?: number // 每日饮水量(ml)
  }
  
  // 体重管理
  weightControl?: {
    currentWeight: number
    targetWeight: number
    bmi: number
  }
  
  assessments: DietAssessment[]
  notes?: string
}

/** 饮食评估 */
export interface DietAssessment extends BaseEntity {
  assessmentDate: string
  purineIntake?: string // 嘌呤摄入评估
  waterIntake?: number
  dietScore?: number
  improvements?: string[]
  notes?: string
}

/** 关节影像 */
export interface JointImaging extends BaseEntity {
  recordId: number
  patientId: number
  examDate: string
  jointName: string
  examType: 'xray' | 'ultrasound' | 'ct' | 'mri' | 'dual_energy_ct'
  findings: string
  tophiDetected?: boolean
  erosionDetected?: boolean
  doubleContourSign?: boolean
  reportUrl?: string
  imageUrls?: string[]
  notes?: string
}

/** 搜索参数 */
export interface GoutSearchParams extends PaginationParams, DateRangeParams {
  patientId?: number
  patientName?: string
  stage?: GoutStage
  severity?: Severity
  riskLevel?: RiskLevel
  status?: DiseaseStatus
  tophiPresence?: boolean
  uricAcidAchieved?: boolean
  hasFollowUpDue?: boolean
}

// ==================== API接口 ====================

export const goutApi = {
  // ========== 档案管理 ==========

  getRecords: (params?: GoutSearchParams) =>
    apiClient.get<PaginatedResponse<GoutRecord>>('/management/gout', { params }),

  getRecord: (id: number) =>
    apiClient.get<GoutRecord>(`/management/gout/${id}`),

  createRecord: (data: Omit<GoutRecord, 'id' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<GoutRecord>('/management/gout', data),

  updateRecord: (id: number, data: Partial<GoutRecord>) =>
    apiClient.put<GoutRecord>(`/management/gout/${id}`, data),

  deleteRecord: (id: number) =>
    apiClient.delete(`/management/gout/${id}`),

  getPatientRecord: (patientId: number) =>
    apiClient.get<GoutRecord>(`/management/gout/patient/${patientId}`),

  updateStatus: (id: number, status: DiseaseStatus) =>
    apiClient.patch(`/management/gout/${id}/status`, { status }),

  // ========== 血尿酸监测 ==========

  getUricAcidRecords: (recordId: number, params?: PaginationParams & DateRangeParams) =>
    apiClient.get<PaginatedResponse<UricAcidRecord>>(`/management/gout/${recordId}/uric-acid`, { params }),

  addUricAcidRecord: (recordId: number, data: Omit<UricAcidRecord, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<UricAcidRecord>(`/management/gout/${recordId}/uric-acid`, data),

  getLatestUricAcid: (recordId: number) =>
    apiClient.get<UricAcidRecord>(`/management/gout/${recordId}/uric-acid/latest`),

  getUricAcidTrend: (recordId: number, params?: { months?: number }) =>
    apiClient.get(`/management/gout/${recordId}/uric-acid/trend`, { params }),

  /** 评估血尿酸水平 */
  assessUricAcidLevel: (uricAcid: number, gender: 'male' | 'female'): 'normal' | 'high' | 'very_high' => {
    const threshold = gender === 'male' ? 420 : 360
    if (uricAcid <= threshold) return 'normal'
    if (uricAcid <= threshold + 120) return 'high'
    return 'very_high'
  },

  // ========== 急性发作 ==========

  getAttackRecords: (recordId: number, params?: PaginationParams & DateRangeParams) =>
    apiClient.get<PaginatedResponse<GoutAttackRecord>>(`/management/gout/${recordId}/attacks`, { params }),

  addAttackRecord: (recordId: number, data: Omit<GoutAttackRecord, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<GoutAttackRecord>(`/management/gout/${recordId}/attacks`, data),

  updateAttackRecord: (recordId: number, attackId: number, data: Partial<GoutAttackRecord>) =>
    apiClient.put<GoutAttackRecord>(`/management/gout/${recordId}/attacks/${attackId}`, data),

  getAttackStatistics: (recordId: number, params?: { year?: number }) =>
    apiClient.get(`/management/gout/${recordId}/attacks/statistics`, { params }),

  // ========== 降尿酸治疗 ==========

  getUricAcidLoweringTherapy: (recordId: number) =>
    apiClient.get<UricAcidLoweringTherapy[]>(`/management/gout/${recordId}/therapy`),

  startTherapy: (recordId: number, data: Omit<UricAcidLoweringTherapy, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<UricAcidLoweringTherapy>(`/management/gout/${recordId}/therapy`, data),

  updateTherapy: (recordId: number, therapyId: number, data: Partial<UricAcidLoweringTherapy>) =>
    apiClient.put<UricAcidLoweringTherapy>(`/management/gout/${recordId}/therapy/${therapyId}`, data),

  discontinueTherapy: (recordId: number, therapyId: number, reason: string) =>
    apiClient.post(`/management/gout/${recordId}/therapy/${therapyId}/discontinue`, { reason }),

  // ========== 饮食管理 ==========

  getDietManagement: (recordId: number) =>
    apiClient.get<GoutDietManagement>(`/management/gout/${recordId}/diet`),

  saveDietManagement: (recordId: number, data: Omit<GoutDietManagement, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<GoutDietManagement>(`/management/gout/${recordId}/diet`, data),

  addDietAssessment: (recordId: number, data: Omit<DietAssessment, 'id' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post(`/management/gout/${recordId}/diet/assessment`, data),

  // ========== 关节影像 ==========

  getJointImaging: (recordId: number, params?: DateRangeParams) =>
    apiClient.get<JointImaging[]>(`/management/gout/${recordId}/imaging`, { params }),

  addJointImaging: (recordId: number, data: Omit<JointImaging, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<JointImaging>(`/management/gout/${recordId}/imaging`, data),

  // ========== 用药管理 ==========

  getMedications: (recordId: number) =>
    apiClient.get<MedicationRecord[]>(`/management/gout/${recordId}/medications`),

  addMedication: (recordId: number, data: Omit<MedicationRecord, 'id' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<MedicationRecord>(`/management/gout/${recordId}/medications`, data),

  updateMedication: (recordId: number, medicationId: number, data: Partial<MedicationRecord>) =>
    apiClient.put<MedicationRecord>(`/management/gout/${recordId}/medications/${medicationId}`, data),

  deleteMedication: (recordId: number, medicationId: number) =>
    apiClient.delete(`/management/gout/${recordId}/medications/${medicationId}`),

  // ========== 随访管理 ==========

  getFollowUps: (recordId: number, params?: PaginationParams & DateRangeParams) =>
    apiClient.get<PaginatedResponse<FollowUpRecord>>(`/management/gout/${recordId}/follow-ups`, { params }),

  addFollowUp: (recordId: number, data: Omit<FollowUpRecord, 'id' | 'patientId' | 'diseaseType' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<FollowUpRecord>(`/management/gout/${recordId}/follow-ups`, data),

  getPendingFollowUps: (params?: PaginationParams) =>
    apiClient.get<PaginatedResponse<{ record: GoutRecord; followUp: FollowUpRecord }>>('/management/gout/follow-ups/pending', { params }),

  // ========== 检验结果 ==========

  getLabResults: (recordId: number, params?: DateRangeParams) =>
    apiClient.get<LabResult[]>(`/management/gout/${recordId}/lab-results`, { params }),

  addLabResult: (recordId: number, data: Omit<LabResult, 'id' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<LabResult>(`/management/gout/${recordId}/lab-results`, data),

  // ========== 风险评估 ==========

  getRiskAssessment: (recordId: number) =>
    apiClient.get(`/management/gout/${recordId}/risk-assessment`),

  calculateRisk: (recordId: number) =>
    apiClient.post(`/management/gout/${recordId}/risk-assessment/calculate`),

  // ========== 综合数据 ==========

  getPatientData: (patientId: number) =>
    apiClient.get(`/management/gout/patient/${patientId}/overview`),

  // ========== 统计 ==========

  getStatistics: (params?: DateRangeParams) =>
    apiClient.get('/management/gout/statistics', { params }),

  getUricAcidAchievementRate: (params?: DateRangeParams) =>
    apiClient.get('/management/gout/achievement-rate', { params }),
}

export default goutApi
