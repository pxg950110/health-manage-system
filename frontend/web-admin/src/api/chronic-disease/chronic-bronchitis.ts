/**
 * 慢性支气管炎(Chronic Bronchitis) API接口
 * 基于中国慢性支气管炎诊治指南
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

/** 慢性支气管炎分期 */
export type ChronicBronchitisStage = 'stable' | 'acute_exacerbation' | 'remission'

/** 慢性支气管炎档案 */
export interface ChronicBronchitisRecord extends BaseEntity {
  patientId: number
  patientName?: string
  patientNo?: string
  
  // 诊断信息
  diagnosisDate: string
  diagnosisHospital?: string
  diagnosisDoctor?: string
  icdCode?: string
  
  // 临床分期
  stage: ChronicBronchitisStage
  severity: Severity
  riskLevel: RiskLevel
  status: DiseaseStatus
  
  // 诊断标准(符合情况)
  diagnosticCriteria: {
    chronicCough: boolean // 慢性咳嗽
    expectoration: boolean // 咳痰
    duration: number // 持续年数
    monthsPerYear: number // 每年发作月数
    otherCausesExcluded: boolean // 排除其他原因
  }
  
  // 临床特征
  coughCharacter?: 'dry' | 'productive'
  sputumCharacter?: 'white' | 'yellow' | 'green' | 'bloody'
  sputumAmount?: 'small' | 'moderate' | 'large'
  dyspneaGrade?: 0 | 1 | 2 | 3 | 4 // 呼吸困难分级(MMRC)
  
  // 危险因素
  riskFactors?: string[]
  smokingHistory?: {
    isSmoker: boolean
    isFormerSmoker: boolean
    packYears?: number // 包年
    quitDate?: string
  }
  occupationalExposure?: string[]
  airPollutionExposure?: boolean
  
  // 合并症
  comorbidities?: string[]
  
  // 肺功能
  lungFunction?: {
    fev1?: number
    fev1Percent?: number
    fvc?: number
    fev1FvcRatio?: number
    hasObstruction?: boolean
  }
  
  // 管理
  managementPlan?: string
  followUpFrequency?: number
  nextFollowUp?: string
  
  notes?: string
}

/** 症状日记 */
export interface SymptomDiary extends BaseEntity {
  recordId: number
  patientId: number
  recordDate: string
  
  // 症状评估
  cough: {
    frequency: 0 | 1 | 2 | 3 | 4 // 0=无,1=偶尔,2=经常,3=频繁,4=持续
    severity: 'none' | 'mild' | 'moderate' | 'severe'
    impactSleep: boolean
  }
  
  sputum: {
    present: boolean
    amount?: 'none' | 'small' | 'moderate' | 'large'
    color?: string
    consistency?: string
  }
  
  dyspnea: {
    present: boolean
    grade?: number // MMRC 0-4
    atRest?: boolean
    onExertion?: boolean
    triggers?: string[]
  }
  
  // 其他
  wheezing?: boolean
  chestTightness?: boolean
  fever?: boolean
  activityLimitation?: boolean
  
  // 用药
  medicationsUsed?: string[]
  
  notes?: string
}

/** 急性加重记录 */
export interface AcuteExacerbation extends BaseEntity {
  recordId: number
  patientId: number
  onsetDate: string
  resolvedDate?: string
  
  // 加重类型(Anthonisen分型)
  exacerbationType: 'type_I' | 'type_II' | 'type_III' // I型(重度),II型(中度),III型(轻度)
  
  // 症状变化
  symptoms: {
    increasedCough: boolean
    increasedSputum: boolean
    increasedDyspnea: boolean
    sputumPurulence: boolean
    fever: boolean
    wheezing: boolean
  }
  
  // 诱因
  triggers?: string[]
  
  // 严重程度
  severity: 'mild' | 'moderate' | 'severe'
  
  // 治疗
  treatment: {
    bronchodilator: boolean
    antibiotic: boolean
    systemicCorticosteroid: boolean
    oxygen?: boolean
    hospitalization?: boolean
    mechanicalVentilation?: boolean
  }
  
  // 病原学
  pathogen?: {
    tested: boolean
    result?: string
    method?: string
  }
  
  medications?: MedicationRecord[]
  duration?: number
  outcome?: string
  
  notes?: string
}

/** 肺功能检测 */
export interface LungFunctionTest extends BaseEntity {
  recordId: number
  patientId: number
  testDate: string
  
  fev1: number
  fev1Predicted: number
  fev1Percent: number
  fvc: number
  fvcPercent: number
  fev1FvcRatio: number
  
  // 可逆性试验
  reversibilityTest?: {
    performed: boolean
    fev1Before?: number
    fev1After?: number
    improvementPercent?: number
    reversible?: boolean
  }
  
  interpretation?: string
  notes?: string
}

/** 戒烟干预 */
export interface SmokingCessation extends BaseEntity {
  recordId: number
  patientId: number
  startDate: string
  endDate?: string
  status: 'active' | 'successful' | 'failed' | 'relapsed'
  
  // 吸烟史
  smokingHistory: {
    startAge: number
    cigarettesPerDay: number
    packYears: number
  }
  
  // 戒烟方法
  methods: string[]
  nicotineReplacement?: boolean
  medication?: string
  
  // 评估
  fagerstromScore?: number // Fagerström尼古丁依赖测试
  motivationLevel?: 'low' | 'moderate' | 'high'
  confidenceLevel?: number // 1-10
  
  // 随访
  followUpDates?: string[]
  relapseDates?: string[]
  currentStatus?: string
  
  notes?: string
}

/** 疫苗接种记录 */
export interface VaccinationRecord extends BaseEntity {
  recordId: number
  patientId: number
  vaccineType: 'influenza' | 'pneumococcal' | 'covid19' | 'other'
  vaccineName: string
  vaccinationDate: string
  dose: number
  totalDoses?: number
  nextDoseDate?: string
  adverseReaction?: string
  notes?: string
}

/** 搜索参数 */
export interface ChronicBronchitisSearchParams extends PaginationParams, DateRangeParams {
  patientId?: number
  patientName?: string
  stage?: ChronicBronchitisStage
  severity?: Severity
  riskLevel?: RiskLevel
  status?: DiseaseStatus
  smokingStatus?: 'current' | 'former' | 'never'
  hasFollowUpDue?: boolean
}

// ==================== API接口 ====================

export const chronicBronchitisApi = {
  // ========== 档案管理 ==========

  getRecords: (params?: ChronicBronchitisSearchParams) =>
    apiClient.get<PaginatedResponse<ChronicBronchitisRecord>>('/management/chronic-bronchitis', { params }),

  getRecord: (id: number) =>
    apiClient.get<ChronicBronchitisRecord>(`/management/chronic-bronchitis/${id}`),

  createRecord: (data: Omit<ChronicBronchitisRecord, 'id' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<ChronicBronchitisRecord>('/management/chronic-bronchitis', data),

  updateRecord: (id: number, data: Partial<ChronicBronchitisRecord>) =>
    apiClient.put<ChronicBronchitisRecord>(`/management/chronic-bronchitis/${id}`, data),

  deleteRecord: (id: number) =>
    apiClient.delete(`/management/chronic-bronchitis/${id}`),

  getPatientRecord: (patientId: number) =>
    apiClient.get<ChronicBronchitisRecord>(`/management/chronic-bronchitis/patient/${patientId}`),

  updateStatus: (id: number, status: DiseaseStatus) =>
    apiClient.patch(`/management/chronic-bronchitis/${id}/status`, { status }),

  // ========== 症状日记 ==========

  getSymptomDiaries: (recordId: number, params?: PaginationParams & DateRangeParams) =>
    apiClient.get<PaginatedResponse<SymptomDiary>>(`/management/chronic-bronchitis/${recordId}/symptom-diary`, { params }),

  addSymptomDiary: (recordId: number, data: Omit<SymptomDiary, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<SymptomDiary>(`/management/chronic-bronchitis/${recordId}/symptom-diary`, data),

  getSymptomTrend: (recordId: number, params?: { days?: number }) =>
    apiClient.get(`/management/chronic-bronchitis/${recordId}/symptom-diary/trend`, { params }),

  // ========== 急性加重 ==========

  getExacerbations: (recordId: number, params?: PaginationParams & DateRangeParams) =>
    apiClient.get<PaginatedResponse<AcuteExacerbation>>(`/management/chronic-bronchitis/${recordId}/exacerbations`, { params }),

  addExacerbation: (recordId: number, data: Omit<AcuteExacerbation, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<AcuteExacerbation>(`/management/chronic-bronchitis/${recordId}/exacerbations`, data),

  updateExacerbation: (recordId: number, exacerbationId: number, data: Partial<AcuteExacerbation>) =>
    apiClient.put<AcuteExacerbation>(`/management/chronic-bronchitis/${recordId}/exacerbations/${exacerbationId}`, data),

  getExacerbationStats: (recordId: number, params?: { year?: number }) =>
    apiClient.get(`/management/chronic-bronchitis/${recordId}/exacerbations/statistics`, { params }),

  // ========== 肺功能 ==========

  getLungFunctionTests: (recordId: number, params?: PaginationParams & DateRangeParams) =>
    apiClient.get<PaginatedResponse<LungFunctionTest>>(`/management/chronic-bronchitis/${recordId}/lung-function`, { params }),

  addLungFunctionTest: (recordId: number, data: Omit<LungFunctionTest, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<LungFunctionTest>(`/management/chronic-bronchitis/${recordId}/lung-function`, data),

  getLatestLungFunction: (recordId: number) =>
    apiClient.get<LungFunctionTest>(`/management/chronic-bronchitis/${recordId}/lung-function/latest`),

  getLungFunctionTrend: (recordId: number, params?: { months?: number }) =>
    apiClient.get(`/management/chronic-bronchitis/${recordId}/lung-function/trend`, { params }),

  // ========== 戒烟干预 ==========

  getSmokingCessation: (recordId: number) =>
    apiClient.get<SmokingCessation>(`/management/chronic-bronchitis/${recordId}/smoking-cessation`),

  startSmokingCessation: (recordId: number, data: Omit<SmokingCessation, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<SmokingCessation>(`/management/chronic-bronchitis/${recordId}/smoking-cessation`, data),

  updateSmokingCessation: (recordId: number, data: Partial<SmokingCessation>) =>
    apiClient.put<SmokingCessation>(`/management/chronic-bronchitis/${recordId}/smoking-cessation`, data),

  recordRelapse: (recordId: number, date: string, reason?: string) =>
    apiClient.post(`/management/chronic-bronchitis/${recordId}/smoking-cessation/relapse`, { date, reason }),

  // ========== 疫苗接种 ==========

  getVaccinations: (recordId: number) =>
    apiClient.get<VaccinationRecord[]>(`/management/chronic-bronchitis/${recordId}/vaccinations`),

  addVaccination: (recordId: number, data: Omit<VaccinationRecord, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<VaccinationRecord>(`/management/chronic-bronchitis/${recordId}/vaccinations`, data),

  checkVaccinationStatus: (recordId: number) =>
    apiClient.get(`/management/chronic-bronchitis/${recordId}/vaccinations/status`),

  // ========== 用药管理 ==========

  getMedications: (recordId: number) =>
    apiClient.get<MedicationRecord[]>(`/management/chronic-bronchitis/${recordId}/medications`),

  addMedication: (recordId: number, data: Omit<MedicationRecord, 'id' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<MedicationRecord>(`/management/chronic-bronchitis/${recordId}/medications`, data),

  updateMedication: (recordId: number, medicationId: number, data: Partial<MedicationRecord>) =>
    apiClient.put<MedicationRecord>(`/management/chronic-bronchitis/${recordId}/medications/${medicationId}`, data),

  deleteMedication: (recordId: number, medicationId: number) =>
    apiClient.delete(`/management/chronic-bronchitis/${recordId}/medications/${medicationId}`),

  // ========== 随访管理 ==========

  getFollowUps: (recordId: number, params?: PaginationParams & DateRangeParams) =>
    apiClient.get<PaginatedResponse<FollowUpRecord>>(`/management/chronic-bronchitis/${recordId}/follow-ups`, { params }),

  addFollowUp: (recordId: number, data: Omit<FollowUpRecord, 'id' | 'patientId' | 'diseaseType' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<FollowUpRecord>(`/management/chronic-bronchitis/${recordId}/follow-ups`, data),

  getPendingFollowUps: (params?: PaginationParams) =>
    apiClient.get<PaginatedResponse<{ record: ChronicBronchitisRecord; followUp: FollowUpRecord }>>('/management/chronic-bronchitis/follow-ups/pending', { params }),

  // ========== 检验结果 ==========

  getLabResults: (recordId: number, params?: DateRangeParams) =>
    apiClient.get<LabResult[]>(`/management/chronic-bronchitis/${recordId}/lab-results`, { params }),

  addLabResult: (recordId: number, data: Omit<LabResult, 'id' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<LabResult>(`/management/chronic-bronchitis/${recordId}/lab-results`, data),

  // ========== 风险评估 ==========

  getRiskAssessment: (recordId: number) =>
    apiClient.get(`/management/chronic-bronchitis/${recordId}/risk-assessment`),

  calculateProgressionRisk: (recordId: number) =>
    apiClient.post(`/management/chronic-bronchitis/${recordId}/risk-assessment/progression`),

  // ========== 综合数据 ==========

  getPatientData: (patientId: number) =>
    apiClient.get(`/management/chronic-bronchitis/patient/${patientId}/overview`),

  // ========== 统计 ==========

  getStatistics: (params?: DateRangeParams) =>
    apiClient.get('/management/chronic-bronchitis/statistics', { params }),
}

export default chronicBronchitisApi
