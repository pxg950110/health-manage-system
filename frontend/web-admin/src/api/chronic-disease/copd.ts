/**
 * 慢阻肺(COPD) API接口
 * 基于中国慢阻肺诊治指南(2024)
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

/** GOLD分级 */
export type GoldStage = 'GOLD_I' | 'GOLD_II' | 'GOLD_III' | 'GOLD_IV'

/** 急性加重风险 */
export type ExacerbationRisk = 'LOW' | 'HIGH'

/** COPD分组 */
export type COPDGroup = 'A' | 'B' | 'C' | 'D'

/** COPD档案 */
export interface COPDRecord extends BaseEntity {
  patientId: number
  patientName?: string
  patientNo?: string
  
  // 诊断信息
  diagnosisDate: string
  diagnosisHospital?: string
  diagnosisDoctor?: string
  icdCode?: string
  
  // 分级评估
  goldStage: GoldStage
  copdGroup: COPDGroup
  exacerbationRisk: ExacerbationRisk
  severity: Severity
  riskLevel: RiskLevel
  status: DiseaseStatus
  
  // 肺功能基线
  baselineFeV1?: number
  baselineFeV1Percent?: number
  baselineFvc?: number
  baselineFev1FvcRatio?: number
  
  // 症状评估
  mMrcScore?: number // mMRC评分(0-4)
  catScore?: number // CAT评分(0-40)
  
  // 病史
  smokingHistory?: {
    isSmoker: boolean
    isFormerSmoker: boolean
    packYears?: number // 包年
    quitDate?: string
  }
  occupationalExposure?: string[]
  familyHistory?: boolean
  comorbidities?: string[]
  
  // 管理
  managementPlan?: string
  targetValues?: {
    fev1Target?: number
    catScoreTarget?: number
    exacerbationFrequency?: number
  }
  followUpFrequency?: number
  nextFollowUp?: string
  
  notes?: string
}

/** 肺功能检查记录 */
export interface LungFunctionRecord extends BaseEntity {
  recordId: number
  patientId: number
  testDate: string
  
  // 肺功能指标
  fev1: number // FEV1实测值(L)
  fev1Predicted: number // FEV1预计值(L)
  fev1Percent: number // FEV1占预计值百分比(%)
  fvc: number // FVC实测值(L)
  fvcPredicted: number // FVC预计值(L)
  fvcPercent: number // FVC占预计值百分比(%)
  fev1FvcRatio: number // FEV1/FVC比值(%)
  
  // 分级
  goldStage: GoldStage
  
  // 症状评估
  mMrcScore?: number
  catScore?: number
  
  // 急性加重风险
  exacerbationRisk?: ExacerbationRisk
  
  notes?: string
}

/** 急性加重事件记录 */
export interface ExacerbationRecord extends BaseEntity {
  recordId: number
  patientId: number
  eventDate: string
  resolvedDate?: string
  severity: 'MILD' | 'MODERATE' | 'SEVERE'
  
  // 症状
  symptoms: string[]
  
  // 诱因
  triggers?: string[]
  
  // 肺功能
  pefAtOnset?: number
  spo2AtOnset?: number
  
  // 治疗
  treatment: {
    bronchodilator: boolean
    systemicCorticosteroid: boolean
    antibiotics?: boolean
    oxygen?: boolean
    hospitalization?: boolean
    icu?: boolean
    mechanicalVentilation?: boolean
  }
  
  medications?: MedicationRecord[]
  duration?: number
  outcome?: 'resolved' | 'improved' | 'worsened'
  preventionMeasures?: string[]
  
  notes?: string
}

/** 呼吸康复方案 */
export interface RespiratoryRehabPlan extends BaseEntity {
  recordId: number
  patientId: number
  startDate: string
  endDate?: string
  status: 'ACTIVE' | 'COMPLETED' | 'DISCONTINUED'
  
  // 运动训练
  exerciseTraining: {
    frequency: number
    duration: number
    types: string[]
    intensity: 'LOW' | 'MODERATE' | 'HIGH'
    details?: string
  }
  
  // 呼吸训练
  breathingTraining: {
    pursedLip: boolean
    diaphragmatic: boolean
    frequency: number
    duration: number
    details?: string
  }
  
  // 营养支持
  nutritionSupport?: {
    targetWeight?: number
    calorieIntake?: number
    proteinIntake?: number
    supplements?: string[]
    dietaryAdvice?: string
  }
  
  // 戒烟干预
  smokingCessation?: {
    isSmoker: boolean
    cigarettesPerDay?: number
    smokingYears?: number
    quitDate?: string
    cessationMethod?: string
    nicotineReplacement?: boolean
    counselingFrequency?: string
  }
  
  // 康复评估
  assessments: RehabAssessment[]
  
  notes?: string
}

/** COPD康复效果评估 */
export interface COPDRehabAssessment extends BaseEntity {
  assessmentDate: string
  sixMinuteWalkDistance?: number
  dyspneaScore?: number
  qualityOfLifeScore?: number
  exerciseCapacity?: string
  improvement?: string
  nextGoals?: string
  notes?: string
}

/** CAT评估问卷 */
export interface CATAssessment extends BaseEntity {
  recordId: number
  patientId: number
  assessmentDate: string
  
  // CAT问卷(8项，每项0-5分)
  q1Cough: number // 咳嗽
  q2Phlegm: number // 咳痰
  q3ChestTightness: number // 胸闷
  q4Breathlessness: number // 气促
  q5ActivityLimitation: number // 活动受限
  q6Confidence: number // 外出信心
  q7Sleep: number // 睡眠
  q8Energy: number // 精力
  
  totalScore: number
  impactLevel: 'low' | 'medium' | 'high' | 'very_high'
  
  notes?: string
}

/** mMRC评估 */
export interface MMRCAssessment extends BaseEntity {
  recordId: number
  patientId: number
  assessmentDate: string
  score: number // 0-4
  description: string
  notes?: string
}

/** 搜索参数 */
export interface COPDSearchParams extends PaginationParams, DateRangeParams {
  patientId?: number
  patientName?: string
  goldStage?: GoldStage
  copdGroup?: COPDGroup
  exacerbationRisk?: ExacerbationRisk
  severity?: Severity
  riskLevel?: RiskLevel
  status?: DiseaseStatus
  hasExacerbation?: boolean
  hasFollowUpDue?: boolean
}

// ==================== API接口 ====================

export const copdApi = {
  // ========== 档案管理 ==========

  getRecords: (params?: COPDSearchParams) =>
    apiClient.get<PaginatedResponse<COPDRecord>>('/management/copd', { params }),

  getRecord: (id: number) =>
    apiClient.get<COPDRecord>(`/management/copd/${id}`),

  createRecord: (data: Omit<COPDRecord, 'id' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<COPDRecord>('/management/copd', data),

  updateRecord: (id: number, data: Partial<COPDRecord>) =>
    apiClient.put<COPDRecord>(`/management/copd/${id}`, data),

  deleteRecord: (id: number) =>
    apiClient.delete(`/management/copd/${id}`),

  getPatientRecord: (patientId: number) =>
    apiClient.get<COPDRecord>(`/management/copd/patient/${patientId}`),

  updateStatus: (id: number, status: DiseaseStatus) =>
    apiClient.patch(`/management/copd/${id}/status`, { status }),

  // ========== 肺功能检测 ==========

  getLungFunctionTests: (recordId: number, params?: PaginationParams & DateRangeParams) =>
    apiClient.get<PaginatedResponse<LungFunctionRecord>>(`/management/copd/${recordId}/lung-function`, { params }),

  addLungFunctionTest: (recordId: number, data: Omit<LungFunctionRecord, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<LungFunctionRecord>(`/management/copd/${recordId}/lung-function`, data),

  getLatestLungFunction: (recordId: number) =>
    apiClient.get<LungFunctionRecord>(`/management/copd/${recordId}/lung-function/latest`),

  getLungFunctionTrend: (recordId: number, params?: { months?: number }) =>
    apiClient.get(`/management/copd/${recordId}/lung-function/trend`, { params }),

  /** 计算GOLD分级 */
  calculateGoldStage: (fev1Percent: number): GoldStage => {
    if (fev1Percent >= 80) return 'GOLD_I'
    if (fev1Percent >= 50) return 'GOLD_II'
    if (fev1Percent >= 30) return 'GOLD_III'
    return 'GOLD_IV'
  },

  /** 计算COPD分组 */
  calculateCOPDGroup: (symptomScore: number, exacerbationRisk: ExacerbationRisk): COPDGroup => {
    const highSymptoms = symptomScore >= 10 // CAT >= 10 或 mMRC >= 2
    if (!highSymptoms && exacerbationRisk === 'LOW') return 'A'
    if (highSymptoms && exacerbationRisk === 'LOW') return 'B'
    if (!highSymptoms && exacerbationRisk === 'HIGH') return 'C'
    return 'D'
  },

  // ========== 急性加重 ==========

  getExacerbations: (recordId: number, params?: PaginationParams & DateRangeParams) =>
    apiClient.get<PaginatedResponse<ExacerbationRecord>>(`/management/copd/${recordId}/exacerbations`, { params }),

  addExacerbation: (recordId: number, data: Omit<ExacerbationRecord, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<ExacerbationRecord>(`/management/copd/${recordId}/exacerbations`, data),

  updateExacerbation: (recordId: number, exacerbationId: number, data: Partial<ExacerbationRecord>) =>
    apiClient.put<ExacerbationRecord>(`/management/copd/${recordId}/exacerbations/${exacerbationId}`, data),

  getExacerbationStats: (recordId: number, params?: { year?: number }) =>
    apiClient.get(`/management/copd/${recordId}/exacerbations/statistics`, { params }),

  // ========== CAT评估 ==========

  getCATAssessments: (recordId: number, params?: PaginationParams) =>
    apiClient.get<PaginatedResponse<CATAssessment>>(`/management/copd/${recordId}/cat`, { params }),

  addCATAssessment: (recordId: number, data: Omit<CATAssessment, 'id' | 'recordId' | 'patientId' | 'totalScore' | 'impactLevel' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<CATAssessment>(`/management/copd/${recordId}/cat`, data),

  getLatestCAT: (recordId: number) =>
    apiClient.get<CATAssessment>(`/management/copd/${recordId}/cat/latest`),

  /** 计算CAT影响程度 */
  assessCATImpact: (totalScore: number): 'low' | 'medium' | 'high' | 'very_high' => {
    if (totalScore < 10) return 'low'
    if (totalScore < 20) return 'medium'
    if (totalScore < 30) return 'high'
    return 'very_high'
  },

  // ========== mMRC评估 ==========

  getMMRCAssessments: (recordId: number, params?: PaginationParams) =>
    apiClient.get<PaginatedResponse<MMRCAssessment>>(`/management/copd/${recordId}/mmrc`, { params }),

  addMMRCAssessment: (recordId: number, data: Omit<MMRCAssessment, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<MMRCAssessment>(`/management/copd/${recordId}/mmrc`, data),

  // ========== 呼吸康复 ==========

  getRehabPlan: (recordId: number) =>
    apiClient.get<RespiratoryRehabPlan>(`/management/copd/${recordId}/rehabilitation`),

  saveRehabPlan: (recordId: number, data: Omit<RespiratoryRehabPlan, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<RespiratoryRehabPlan>(`/management/copd/${recordId}/rehabilitation`, data),

  addRehabAssessment: (recordId: number, data: Omit<COPDRehabAssessment, 'id' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post(`/management/copd/${recordId}/rehabilitation/assessment`, data),

  getRehabProgress: (recordId: number, params?: { months?: number }) =>
    apiClient.get(`/management/copd/${recordId}/rehabilitation/progress`, { params }),

  // ========== 用药管理 ==========

  getMedications: (recordId: number) =>
    apiClient.get<MedicationRecord[]>(`/management/copd/${recordId}/medications`),

  addMedication: (recordId: number, data: Omit<MedicationRecord, 'id' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<MedicationRecord>(`/management/copd/${recordId}/medications`, data),

  updateMedication: (recordId: number, medicationId: number, data: Partial<MedicationRecord>) =>
    apiClient.put<MedicationRecord>(`/management/copd/${recordId}/medications/${medicationId}`, data),

  deleteMedication: (recordId: number, medicationId: number) =>
    apiClient.delete(`/management/copd/${recordId}/medications/${medicationId}`),

  // ========== 随访管理 ==========

  getFollowUps: (recordId: number, params?: PaginationParams & DateRangeParams) =>
    apiClient.get<PaginatedResponse<FollowUpRecord>>(`/management/copd/${recordId}/follow-ups`, { params }),

  addFollowUp: (recordId: number, data: Omit<FollowUpRecord, 'id' | 'patientId' | 'diseaseType' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<FollowUpRecord>(`/management/copd/${recordId}/follow-ups`, data),

  getPendingFollowUps: (params?: PaginationParams) =>
    apiClient.get<PaginatedResponse<{ record: COPDRecord; followUp: FollowUpRecord }>>('/management/copd/follow-ups/pending', { params }),

  // ========== 检验结果 ==========

  getLabResults: (recordId: number, params?: DateRangeParams) =>
    apiClient.get<LabResult[]>(`/management/copd/${recordId}/lab-results`, { params }),

  addLabResult: (recordId: number, data: Omit<LabResult, 'id' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<LabResult>(`/management/copd/${recordId}/lab-results`, data),

  // ========== 风险评估 ==========

  getRiskAssessment: (recordId: number) =>
    apiClient.get(`/management/copd/${recordId}/risk-assessment`),

  calculateExacerbationRisk: (recordId: number) =>
    apiClient.post(`/management/copd/${recordId}/risk-assessment/exacerbation`),

  // ========== 综合数据 ==========

  getPatientData: (patientId: number) =>
    apiClient.get(`/management/copd/patient/${patientId}/overview`),

  // ========== 统计 ==========

  getStatistics: (params?: DateRangeParams) =>
    apiClient.get('/management/copd/statistics', { params }),

  getTrend: (params?: { months?: number }) =>
    apiClient.get('/management/copd/trend', { params }),
}

export default copdApi
