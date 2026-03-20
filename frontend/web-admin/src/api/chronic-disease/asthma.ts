/**
 * 哮喘(Asthma) API接口
 * 基于中国支气管哮喘防治指南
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

/** 哮喘严重程度 */
export type AsthmaSeverity = 'intermittent' | 'mild_persistent' | 'moderate_persistent' | 'severe_persistent'

/** 哮喘控制水平 */
export type AsthmaControl = 'well_controlled' | 'partly_controlled' | 'uncontrolled'

/** 哮喘分级 */
export type AsthmaStep = 1 | 2 | 3 | 4 | 5

/** 哮喘档案 */
export interface AsthmaRecord extends BaseEntity {
  patientId: number
  patientName?: string
  patientNo?: string
  
  // 诊断信息
  diagnosisDate: string
  diagnosisHospital?: string
  diagnosisDoctor?: string
  icdCode?: string
  
  // 分级
  severity: AsthmaSeverity
  currentStep: AsthmaStep
  controlLevel: AsthmaControl
  riskLevel: RiskLevel
  status: DiseaseStatus
  
  // 临床特征
  asthmaType?: 'allergic' | 'non_allergic' | 'exercise_induced' | 'occupational' | 'mixed'
  onsetAge?: number
  atopicHistory?: boolean
  allergicRhinitis?: boolean
  triggers?: string[]
  
  // 过敏原
  allergens?: {
    type: string
    result: 'positive' | 'negative' | 'unknown'
    severity?: 'mild' | 'moderate' | 'severe'
  }[]
  
  // 肺功能
  baselineFeV1?: number
  baselineFeV1Predicted?: number
  baselinePeF?: number
  peFVariability?: number
  
  // 管理
  actionPlan?: boolean // 是否有哮喘行动计划
  inhalerTechnique?: 'good' | 'fair' | 'poor'
  managementPlan?: string
  targetValues?: {
    feV1Target?: number
    peFTarget?: number
    symptomFreeDays?: number
  }
  followUpFrequency?: number
  nextFollowUp?: string
  
  notes?: string
}

/** 肺功能检测 */
export interface AsthmaLungFunction extends BaseEntity {
  recordId: number
  patientId: number
  testDate: string
  feV1: number
  feV1Predicted: number
  feV1Percent: number
  fvc: number
  fvcPercent: number
  fev1FvcRatio: number
  pef?: number
  pefPredicted?: number
  pefPercent?: number
  reversibilityTest?: {
    performed: boolean
    fev1Before?: number
    fev1After?: number
    improvementPercent?: number
    positive?: boolean
  }
  bronchialProvocation?: {
    performed: boolean
    agent?: string
    pc20?: number
    positive?: boolean
  }
  notes?: string
}

/** PEF监测记录 */
export interface PEFMonitoring extends BaseEntity {
  recordId: number
  patientId: number
  measureDate: string
  morningPEF: number
  eveningPEF: number
  morningPEFPercent?: number
  eveningPEFPercent?: number
  variability?: number
  symptoms?: string[]
  medicationUse?: string
  activityLimitation?: boolean
  nightWaking?: boolean
  notes?: string
}

/** 哮喘控制测试(ACT) */
export interface AsthmaControlTest extends BaseEntity {
  recordId: number
  patientId: number
  assessmentDate: string
  
  // ACT问卷(5项，每项1-5分)
  q1ActivityLimitation: number // 活动受限
  q2DaytimeSymptoms: number // 日间症状
  q3NighttimeSymptoms: number // 夜间症状
  q4RescueMedication: number // 缓解药物使用
  q5SelfRating: number // 自我评估
  
  totalScore: number // 总分(5-25)
  controlLevel: 'well_controlled' | 'partly_controlled' | 'uncontrolled'
  
  assessorId?: number
  assessorName?: string
  notes?: string
}

/** 急性发作记录 */
export interface AsthmaExacerbation extends BaseEntity {
  recordId: number
  patientId: number
  onsetDate: string
  resolvedDate?: string
  severity: 'mild' | 'moderate' | 'severe' | 'life_threatening'
  
  symptoms: string[]
  triggers?: string[]
  pefAtOnset?: number
  pefPercentAtOnset?: number
  
  treatment: {
    bronchodilator: boolean
    systemicCorticosteroid: boolean
    oxygen?: boolean
    hospitalization?: boolean
    icu?: boolean
    mechanicalVentilation?: boolean
  }
  
  medications?: MedicationRecord[]
  duration?: number
  outcome?: 'resolved' | 'improved' | 'worsened'
  
  notes?: string
}

/** 吸入器使用记录 */
export interface InhalerUsage extends BaseEntity {
  recordId: number
  patientId: number
  inhalerType: 'mdi' | 'dpi' | 'nebulizer' | 'smi'
  medicationName: string
  dosage: string
  frequency: string
  startDate: string
  endDate?: string
  technique: 'good' | 'fair' | 'poor'
  adherence: number // 依从性百分比
  lastTechniqueCheck?: string
  notes?: string
}

/** 环境控制建议 */
export interface EnvironmentalControl extends BaseEntity {
  recordId: number
  patientId: number
  assessmentDate: string
  
  homeEnvironment: {
    smokingExposure: boolean
    petExposure: boolean
    dustMiteControl: boolean
    moldControl: boolean
    ventilation: 'good' | 'fair' | 'poor'
    airPurifier: boolean
  }
  
  recommendations: string[]
  implemented: string[]
  
  notes?: string
}

/** 搜索参数 */
export interface AsthmaSearchParams extends PaginationParams, DateRangeParams {
  patientId?: number
  patientName?: string
  severity?: AsthmaSeverity
  controlLevel?: AsthmaControl
  riskLevel?: RiskLevel
  status?: DiseaseStatus
  hasExacerbation?: boolean
  hasFollowUpDue?: boolean
}

// ==================== API接口 ====================

export const asthmaApi = {
  // ========== 档案管理 ==========

  getRecords: (params?: AsthmaSearchParams) =>
    apiClient.get<PaginatedResponse<AsthmaRecord>>('/management/asthma', { params }),

  getRecord: (id: number) =>
    apiClient.get<AsthmaRecord>(`/management/asthma/${id}`),

  createRecord: (data: Omit<AsthmaRecord, 'id' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<AsthmaRecord>('/management/asthma', data),

  updateRecord: (id: number, data: Partial<AsthmaRecord>) =>
    apiClient.put<AsthmaRecord>(`/management/asthma/${id}`, data),

  deleteRecord: (id: number) =>
    apiClient.delete(`/management/asthma/${id}`),

  getPatientRecord: (patientId: number) =>
    apiClient.get<AsthmaRecord>(`/management/asthma/patient/${patientId}`),

  updateStatus: (id: number, status: DiseaseStatus) =>
    apiClient.patch(`/management/asthma/${id}/status`, { status }),

  // ========== 肺功能检测 ==========

  getLungFunctionTests: (recordId: number, params?: PaginationParams & DateRangeParams) =>
    apiClient.get<PaginatedResponse<AsthmaLungFunction>>(`/management/asthma/${recordId}/lung-function`, { params }),

  addLungFunctionTest: (recordId: number, data: Omit<AsthmaLungFunction, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<AsthmaLungFunction>(`/management/asthma/${recordId}/lung-function`, data),

  getLatestLungFunction: (recordId: number) =>
    apiClient.get<AsthmaLungFunction>(`/management/asthma/${recordId}/lung-function/latest`),

  getLungFunctionTrend: (recordId: number, params?: { months?: number }) =>
    apiClient.get(`/management/asthma/${recordId}/lung-function/trend`, { params }),

  // ========== PEF监测 ==========

  getPEFRecords: (recordId: number, params?: PaginationParams & DateRangeParams) =>
    apiClient.get<PaginatedResponse<PEFMonitoring>>(`/management/asthma/${recordId}/pef`, { params }),

  addPEFRecord: (recordId: number, data: Omit<PEFMonitoring, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<PEFMonitoring>(`/management/asthma/${recordId}/pef`, data),

  getPEFTrend: (recordId: number, params?: { days?: number }) =>
    apiClient.get(`/management/asthma/${recordId}/pef/trend`, { params }),

  /** 计算PEF变异率 */
  calculatePEFVariability: (morningPEF: number, eveningPEF: number): number => {
    return ((Math.max(morningPEF, eveningPEF) - Math.min(morningPEF, eveningPEF)) / 
            ((morningPEF + eveningPEF) / 2)) * 100
  },

  // ========== ACT评估 ==========

  getACTAssessments: (recordId: number, params?: PaginationParams) =>
    apiClient.get<PaginatedResponse<AsthmaControlTest>>(`/management/asthma/${recordId}/act`, { params }),

  addACTAssessment: (recordId: number, data: Omit<AsthmaControlTest, 'id' | 'recordId' | 'patientId' | 'controlLevel' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<AsthmaControlTest>(`/management/asthma/${recordId}/act`, data),

  getLatestACT: (recordId: number) =>
    apiClient.get<AsthmaControlTest>(`/management/asthma/${recordId}/act/latest`),

  /** 根据ACT评分确定控制水平 */
  assessControlLevel: (totalScore: number): 'well_controlled' | 'partly_controlled' | 'uncontrolled' => {
    if (totalScore >= 20) return 'well_controlled'
    if (totalScore >= 16) return 'partly_controlled'
    return 'uncontrolled'
  },

  // ========== 急性发作 ==========

  getExacerbations: (recordId: number, params?: PaginationParams & DateRangeParams) =>
    apiClient.get<PaginatedResponse<AsthmaExacerbation>>(`/management/asthma/${recordId}/exacerbations`, { params }),

  addExacerbation: (recordId: number, data: Omit<AsthmaExacerbation, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<AsthmaExacerbation>(`/management/asthma/${recordId}/exacerbations`, data),

  updateExacerbation: (recordId: number, exacerbationId: number, data: Partial<AsthmaExacerbation>) =>
    apiClient.put<AsthmaExacerbation>(`/management/asthma/${recordId}/exacerbations/${exacerbationId}`, data),

  getExacerbationStats: (recordId: number, params?: { year?: number }) =>
    apiClient.get(`/management/asthma/${recordId}/exacerbations/statistics`, { params }),

  // ========== 吸入器管理 ==========

  getInhalerUsage: (recordId: number) =>
    apiClient.get<InhalerUsage[]>(`/management/asthma/${recordId}/inhalers`),

  addInhalerUsage: (recordId: number, data: Omit<InhalerUsage, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<InhalerUsage>(`/management/asthma/${recordId}/inhalers`, data),

  updateInhalerUsage: (recordId: number, inhalerId: number, data: Partial<InhalerUsage>) =>
    apiClient.put<InhalerUsage>(`/management/asthma/${recordId}/inhalers/${inhalerId}`, data),

  checkTechnique: (recordId: number, inhalerId: number, technique: 'good' | 'fair' | 'poor') =>
    apiClient.patch(`/management/asthma/${recordId}/inhalers/${inhalerId}/technique`, { technique }),

  // ========== 环境控制 ==========

  getEnvironmentalControl: (recordId: number) =>
    apiClient.get<EnvironmentalControl>(`/management/asthma/${recordId}/environment`),

  saveEnvironmentalControl: (recordId: number, data: Omit<EnvironmentalControl, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<EnvironmentalControl>(`/management/asthma/${recordId}/environment`, data),

  // ========== 用药管理 ==========

  getMedications: (recordId: number) =>
    apiClient.get<MedicationRecord[]>(`/management/asthma/${recordId}/medications`),

  addMedication: (recordId: number, data: Omit<MedicationRecord, 'id' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<MedicationRecord>(`/management/asthma/${recordId}/medications`, data),

  updateMedication: (recordId: number, medicationId: number, data: Partial<MedicationRecord>) =>
    apiClient.put<MedicationRecord>(`/management/asthma/${recordId}/medications/${medicationId}`, data),

  deleteMedication: (recordId: number, medicationId: number) =>
    apiClient.delete(`/management/asthma/${recordId}/medications/${medicationId}`),

  // ========== 随访管理 ==========

  getFollowUps: (recordId: number, params?: PaginationParams & DateRangeParams) =>
    apiClient.get<PaginatedResponse<FollowUpRecord>>(`/management/asthma/${recordId}/follow-ups`, { params }),

  addFollowUp: (recordId: number, data: Omit<FollowUpRecord, 'id' | 'patientId' | 'diseaseType' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<FollowUpRecord>(`/management/asthma/${recordId}/follow-ups`, data),

  getPendingFollowUps: (params?: PaginationParams) =>
    apiClient.get<PaginatedResponse<{ record: AsthmaRecord; followUp: FollowUpRecord }>>('/management/asthma/follow-ups/pending', { params }),

  // ========== 检验结果 ==========

  getLabResults: (recordId: number, params?: DateRangeParams) =>
    apiClient.get<LabResult[]>(`/management/asthma/${recordId}/lab-results`, { params }),

  addLabResult: (recordId: number, data: Omit<LabResult, 'id' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<LabResult>(`/management/asthma/${recordId}/lab-results`, data),

  // ========== 过敏原检测 ==========

  getAllergenTests: (recordId: number) =>
    apiClient.get(`/management/asthma/${recordId}/allergens`),

  addAllergenTest: (recordId: number, data: any) =>
    apiClient.post(`/management/asthma/${recordId}/allergens`, data),

  // ========== 风险评估 ==========

  getRiskAssessment: (recordId: number) =>
    apiClient.get(`/management/asthma/${recordId}/risk-assessment`),

  calculateExacerbationRisk: (recordId: number) =>
    apiClient.post(`/management/asthma/${recordId}/risk-assessment/exacerbation`),

  // ========== 综合数据 ==========

  getPatientData: (patientId: number) =>
    apiClient.get(`/management/asthma/patient/${patientId}/overview`),

  // ========== 统计 ==========

  getStatistics: (params?: DateRangeParams) =>
    apiClient.get('/management/asthma/statistics', { params }),

  getControlRate: (params?: DateRangeParams) =>
    apiClient.get('/management/asthma/control-rate', { params }),
}

export default asthmaApi
