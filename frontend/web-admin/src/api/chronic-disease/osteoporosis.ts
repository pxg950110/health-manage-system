/**
 * 骨质疏松症(Osteoporosis) API接口
 * 基于中国原发性骨质疏松症诊疗指南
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

/** 骨密度诊断分类 */
export type BmdCategory = 'normal' | 'osteopenia' | 'osteoporosis' | 'severe_osteoporosis'

/** 骨折风险等级 */
export type FractureRisk = 'low' | 'moderate' | 'high' | 'very_high'

/** 骨折部位 */
export type FractureSite = 'spine' | 'hip' | 'wrist' | 'humerus' | 'rib' | 'pelvis' | 'other'

/** 骨质疏松档案 */
export interface OsteoporosisRecord extends BaseEntity {
  patientId: number
  patientName?: string
  patientNo?: string
  
  // 诊断信息
  diagnosisDate: string
  diagnosisHospital?: string
  diagnosisDoctor?: string
  icdCode?: string
  
  // 分类评估
  bmdCategory: BmdCategory
  fractureRisk: FractureRisk
  severity: Severity
  riskLevel: RiskLevel
  status: DiseaseStatus
  
  // 骨密度基线
  baselineTSpine?: number // 腰椎T值
  baselineFemoralNeck?: number // 股骨颈T值
  baselineTotalHip?: number // 全髋T值
  
  // 临床特征
  menopauseAge?: number // 绝经年龄(女性)
  fractureHistory?: {
    hasHistory: boolean
    sites?: FractureSite[]
    dates?: string[]
    counts?: number
  }
  
  // 危险因素
  riskFactors?: string[]
  familyHistory?: boolean
  glucocorticoidUse?: boolean
  rheumatoidArthritis?: boolean
  secondaryOsteoporosis?: boolean
  secondaryCauses?: string[]
  
  // 生活方式
  smoking?: boolean
  alcoholUse?: boolean
  physicalActivity?: 'sedentary' | 'light' | 'moderate' | 'vigorous'
  calciumIntake?: number // mg/day
  vitaminDIntake?: number // IU/day
  sunExposure?: 'low' | 'moderate' | 'high'
  
  // 管理
  managementPlan?: string
  targetValues?: {
    tScoreTarget?: number
    calciumTarget?: number
    vitaminDTarget?: number
  }
  followUpFrequency?: number
  nextFollowUp?: string
  
  notes?: string
}

/** 骨密度检测记录 */
export interface BMDMeasurement extends BaseEntity {
  recordId: number
  patientId: number
  testDate: string
  testMethod: 'DXA' | 'QCT' | 'QUS' | 'other'
  
  // 腰椎测量
  lumbarSpine?: {
    l1Tscore?: number
    l2Tscore?: number
    l3Tscore?: number
    l4Tscore?: number
    l1L4Tscore?: number // L1-L4平均T值
    l1L4Bmd?: number // BMD值(g/cm²)
  }
  
  // 髋部测量
  hip?: {
    femoralNeckTscore?: number
    femoralNeckBmd?: number
    totalHipTscore?: number
    totalHipBmd?: number
    trochanterTscore?: number
    wardsTscore?: number
  }
  
  // 桡骨测量
  forearm?: {
    radiusTscore?: number
    radiusBmd?: number
    ulnaTscore?: number
  }
  
  // 诊断
  lowestTscore?: number
  bmdCategory: BmdCategory
  
  // 变化
  changeFromBaseline?: number
  changePercent?: number
  
  notes?: string
}

/** 骨折事件记录 */
export interface FractureEvent extends BaseEntity {
  recordId: number
  patientId: number
  fractureDate: string
  site: FractureSite
  
  // 骨折详情
  fractureType: 'traumatic' | 'fragility' | 'pathological'
  laterality?: 'left' | 'right' | 'bilateral'
  severity: 'mild' | 'moderate' | 'severe'
  
  // 治疗
  treatment: {
    conservative?: boolean
    surgery?: boolean
    surgeryType?: string
    immobilization?: boolean
    immobilizationDays?: number
  }
  
  // 康复
  rehabilitation?: boolean
  rehabilitationDuration?: number
  
  // 并发症
  complications?: string[]
  
  // 预后
  healingStatus?: 'healing' | 'healed' | 'delayed_union' | 'non_union'
  functionalOutcome?: string
  
  notes?: string
}

/** FRAX评估 */
export interface FRAXAssessment extends BaseEntity {
  recordId: number
  patientId: number
  assessmentDate: string
  
  // 输入参数
  inputs: {
    age: number
    gender: 'male' | 'female'
    weight: number // kg
    height: number // cm
    previousFracture: boolean
    parentHipFracture: boolean
    currentSmoking: boolean
    glucocorticoids: boolean
    rheumatoidArthritis: boolean
    secondaryOsteoporosis: boolean
    alcohol3OrMore: boolean
    femoralNeckBmd?: number // T-score
  }
  
  // 结果
  tenYearMajorOsteoporoticRisk: number // 10年主要骨质疏松性骨折风险(%)
  tenYearHipFractureRisk: number // 10年髋部骨折风险(%)
  
  // 风险等级
  fractureRisk: FractureRisk
  treatmentRecommendation: string
  
  notes?: string
}

/** 钙/维生素D补充记录 */
export interface CalciumVitaminDSupplement extends BaseEntity {
  recordId: number
  patientId: number
  startDate: string
  endDate?: string
  status: 'active' | 'discontinued' | 'completed'
  
  // 钙补充
  calcium: {
    elementalCalciumMg: number // 元素钙剂量(mg)
    calciumType: 'carbonate' | 'citrate' | 'lactate' | 'gluconate' | 'other'
    frequency: string
    withFood?: boolean
  }
  
  // 维生素D补充
  vitaminD: {
    vitaminD3IU: number // 维生素D3剂量(IU)
    frequency: string
    form: 'oral' | 'injectable'
  }
  
  // 依从性
  adherence: 'excellent' | 'good' | 'fair' | 'poor'
  sideEffects?: string[]
  
  notes?: string
}

/** 抗骨质疏松药物记录 */
export interface OsteoporosisMedication extends BaseEntity {
  recordId: number
  patientId: number
  medicationType: 'bisphosphonate' | 'denosumab' | 'teriparatide' | 'romosozumab' | 'serm' | 'hrt' | 'other'
  medicationName: string
  dosage: string
  frequency: string
  route: 'oral' | 'intravenous' | 'subcutaneous' | 'other'
  startDate: string
  endDate?: string
  
  // 治疗周期
  treatmentDuration?: number
  drugHoliday?: boolean
  drugHolidayStart?: string
  
  // 疗效评估
  bmdResponse?: 'good' | 'moderate' | 'poor'
  fractureOccurrence?: boolean
  
  // 不良反应
  adverseEvents?: string[]
  
  // 依从性
  adherence?: number // 百分比
  
  notes?: string
}

/** 跌倒风险评估 */
export interface FallRiskAssessment extends BaseEntity {
  recordId: number
  patientId: number
  assessmentDate: string
  
  // 跌倒史
  fallHistory: {
    hasFallen: boolean
    fallsInPastYear?: number
    injuries?: string[]
  }
  
  // 评估项目
  balance: 'normal' | 'mild_impairment' | 'moderate_impairment' | 'severe_impairment'
  gait: 'normal' | 'mild_impairment' | 'moderate_impairment' | 'severe_impairment'
  muscleStrength: 'normal' | 'mild_weakness' | 'moderate_weakness' | 'severe_weakness'
  vision: 'normal' | 'mild_impairment' | 'moderate_impairment' | 'severe_impairment'
  
  // 用药风险
  highRiskMedications?: string[]
  
  // 环境风险
  environmentalRisks?: string[]
  
  // 总体风险
  overallRisk: 'low' | 'moderate' | 'high' | 'very_high'
  
  // 干预建议
  recommendations: string[]
  
  notes?: string
}

/** 搜索参数 */
export interface OsteoporosisSearchParams extends PaginationParams, DateRangeParams {
  patientId?: number
  patientName?: string
  bmdCategory?: BmdCategory
  fractureRisk?: FractureRisk
  severity?: Severity
  riskLevel?: RiskLevel
  status?: DiseaseStatus
  hasFracture?: boolean
  hasFollowUpDue?: boolean
}

// ==================== API接口 ====================

export const osteoporosisApi = {
  // ========== 档案管理 ==========

  getRecords: (params?: OsteoporosisSearchParams) =>
    apiClient.get<PaginatedResponse<OsteoporosisRecord>>('/management/osteoporosis', { params }),

  getRecord: (id: number) =>
    apiClient.get<OsteoporosisRecord>(`/management/osteoporosis/${id}`),

  createRecord: (data: Omit<OsteoporosisRecord, 'id' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<OsteoporosisRecord>('/management/osteoporosis', data),

  updateRecord: (id: number, data: Partial<OsteoporosisRecord>) =>
    apiClient.put<OsteoporosisRecord>(`/management/osteoporosis/${id}`, data),

  deleteRecord: (id: number) =>
    apiClient.delete(`/management/osteoporosis/${id}`),

  getPatientRecord: (patientId: number) =>
    apiClient.get<OsteoporosisRecord>(`/management/osteoporosis/patient/${patientId}`),

  updateStatus: (id: number, status: DiseaseStatus) =>
    apiClient.patch(`/management/osteoporosis/${id}/status`, { status }),

  // ========== 骨密度检测 ==========

  getBMDMeasurements: (recordId: number, params?: PaginationParams & DateRangeParams) =>
    apiClient.get<PaginatedResponse<BMDMeasurement>>(`/management/osteoporosis/${recordId}/bmd`, { params }),

  addBMDMeasurement: (recordId: number, data: Omit<BMDMeasurement, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<BMDMeasurement>(`/management/osteoporosis/${recordId}/bmd`, data),

  getLatestBMD: (recordId: number) =>
    apiClient.get<BMDMeasurement>(`/management/osteoporosis/${recordId}/bmd/latest`),

  getBMDTrend: (recordId: number, params?: { years?: number }) =>
    apiClient.get(`/management/osteoporosis/${recordId}/bmd/trend`, { params }),

  /** 根据T值判断骨密度分类 */
  assessBMDCategory: (tScore: number): BmdCategory => {
    if (tScore >= -1.0) return 'normal'
    if (tScore > -2.5) return 'osteopenia'
    if (tScore > -3.0) return 'osteoporosis'
    return 'severe_osteoporosis'
  },

  // ========== 骨折事件 ==========

  getFractureEvents: (recordId: number, params?: PaginationParams & DateRangeParams) =>
    apiClient.get<PaginatedResponse<FractureEvent>>(`/management/osteoporosis/${recordId}/fractures`, { params }),

  addFractureEvent: (recordId: number, data: Omit<FractureEvent, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<FractureEvent>(`/management/osteoporosis/${recordId}/fractures`, data),

  updateFractureEvent: (recordId: number, fractureId: number, data: Partial<FractureEvent>) =>
    apiClient.put<FractureEvent>(`/management/osteoporosis/${recordId}/fractures/${fractureId}`, data),

  getFractureStats: (recordId: number) =>
    apiClient.get(`/management/osteoporosis/${recordId}/fractures/statistics`),

  // ========== FRAX评估 ==========

  getFRAXAssessments: (recordId: number, params?: PaginationParams) =>
    apiClient.get<PaginatedResponse<FRAXAssessment>>(`/management/osteoporosis/${recordId}/frax`, { params }),

  addFRAXAssessment: (recordId: number, data: Omit<FRAXAssessment, 'id' | 'recordId' | 'patientId' | 'fractureRisk' | 'treatmentRecommendation' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<FRAXAssessment>(`/management/osteoporosis/${recordId}/frax`, data),

  getLatestFRAX: (recordId: number) =>
    apiClient.get<FRAXAssessment>(`/management/osteoporosis/${recordId}/frax/latest`),

  /** 根据FRAX结果判断骨折风险 */
  assessFractureRisk: (majorRisk: number, hipRisk: number): FractureRisk => {
    if (majorRisk < 10 && hipRisk < 3) return 'low'
    if (majorRisk < 20 && hipRisk < 3) return 'moderate'
    if (majorRisk >= 20 || hipRisk >= 3) return 'high'
    return 'very_high'
  },

  // ========== 营养补充 ==========

  getSupplements: (recordId: number) =>
    apiClient.get<CalciumVitaminDSupplement[]>(`/management/osteoporosis/${recordId}/supplements`),

  addSupplement: (recordId: number, data: Omit<CalciumVitaminDSupplement, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<CalciumVitaminDSupplement>(`/management/osteoporosis/${recordId}/supplements`, data),

  updateSupplement: (recordId: number, supplementId: number, data: Partial<CalciumVitaminDSupplement>) =>
    apiClient.put<CalciumVitaminDSupplement>(`/management/osteoporosis/${recordId}/supplements/${supplementId}`, data),

  // ========== 药物管理 ==========

  getMedications: (recordId: number) =>
    apiClient.get<OsteoporosisMedication[]>(`/management/osteoporosis/${recordId}/medications`),

  addMedication: (recordId: number, data: Omit<OsteoporosisMedication, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<OsteoporosisMedication>(`/management/osteoporosis/${recordId}/medications`, data),

  updateMedication: (recordId: number, medicationId: number, data: Partial<OsteoporosisMedication>) =>
    apiClient.put<OsteoporosisMedication>(`/management/osteoporosis/${recordId}/medications/${medicationId}`, data),

  deleteMedication: (recordId: number, medicationId: number) =>
    apiClient.delete(`/management/osteoporosis/${recordId}/medications/${medicationId}`),

  // ========== 跌倒风险评估 ==========

  getFallRiskAssessments: (recordId: number, params?: PaginationParams) =>
    apiClient.get<PaginatedResponse<FallRiskAssessment>>(`/management/osteoporosis/${recordId}/fall-risk`, { params }),

  addFallRiskAssessment: (recordId: number, data: Omit<FallRiskAssessment, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<FallRiskAssessment>(`/management/osteoporosis/${recordId}/fall-risk`, data),

  getLatestFallRisk: (recordId: number) =>
    apiClient.get<FallRiskAssessment>(`/management/osteoporosis/${recordId}/fall-risk/latest`),

  // ========== 随访管理 ==========

  getFollowUps: (recordId: number, params?: PaginationParams & DateRangeParams) =>
    apiClient.get<PaginatedResponse<FollowUpRecord>>(`/management/osteoporosis/${recordId}/follow-ups`, { params }),

  addFollowUp: (recordId: number, data: Omit<FollowUpRecord, 'id' | 'patientId' | 'diseaseType' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<FollowUpRecord>(`/management/osteoporosis/${recordId}/follow-ups`, data),

  getPendingFollowUps: (params?: PaginationParams) =>
    apiClient.get<PaginatedResponse<{ record: OsteoporosisRecord; followUp: FollowUpRecord }>>('/management/osteoporosis/follow-ups/pending', { params }),

  // ========== 检验结果 ==========

  getLabResults: (recordId: number, params?: DateRangeParams) =>
    apiClient.get<LabResult[]>(`/management/osteoporosis/${recordId}/lab-results`, { params }),

  addLabResult: (recordId: number, data: Omit<LabResult, 'id' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<LabResult>(`/management/osteoporosis/${recordId}/lab-results`, data),

  // ========== 风险评估 ==========

  getRiskAssessment: (recordId: number) =>
    apiClient.get(`/management/osteoporosis/${recordId}/risk-assessment`),

  calculateFractureRisk: (recordId: number) =>
    apiClient.post(`/management/osteoporosis/${recordId}/risk-assessment/fracture`),

  // ========== 综合数据 ==========

  getPatientData: (patientId: number) =>
    apiClient.get(`/management/osteoporosis/patient/${patientId}/overview`),

  // ========== 统计 ==========

  getStatistics: (params?: DateRangeParams) =>
    apiClient.get('/management/osteoporosis/statistics', { params }),

  getTrend: (params?: { years?: number }) =>
    apiClient.get('/management/osteoporosis/trend', { params }),
}

export default osteoporosisApi
