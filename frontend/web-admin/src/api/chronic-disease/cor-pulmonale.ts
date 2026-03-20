/**
 * 肺源性心脏病(Cor Pulmonale) API接口
 * 基于中国肺源性心脏病诊治指南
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

/** 心功能分级(NYHA) */
export type NYHAClass = 'I' | 'II' | 'III' | 'IV'

/** 肺源性心脏病分期 */
export type CorPulmonaleStage = 'compensated' | 'decompensated'

/** 基础疾病类型 */
export type UnderlyingDisease = 'copd' | 'pulmonary_fibrosis' | 'scoliosis' | 'thromboembolic' | 'other'

/** 肺源性心脏病档案 */
export interface CorPulmonaleRecord extends BaseEntity {
  patientId: number
  patientName?: string
  patientNo?: string
  
  // 诊断信息
  diagnosisDate: string
  diagnosisHospital?: string
  diagnosisDoctor?: string
  icdCode?: string
  
  // 分期与分级
  stage: CorPulmonaleStage
  nyhaClass: NYHAClass
  severity: Severity
  riskLevel: RiskLevel
  status: DiseaseStatus
  
  // 基础疾病
  underlyingDisease: UnderlyingDisease
  underlyingDiseaseDetails?: string
  copdRelated?: boolean
  
  // 临床特征
  symptoms?: string[]
  signs?: {
    edema?: boolean
    jugularVenousDistension?: boolean
    hepatomegaly?: boolean
    ascites?: boolean
    cyanosis?: boolean
    clubbing?: boolean
  }
  
  // 肺动脉高压
  pulmonaryHypertension?: {
    present: boolean
    severity?: 'mild' | 'moderate' | 'severe'
    systolicPAP?: number // 肺动脉收缩压
    meanPAP?: number // 平均肺动脉压
  }
  
  // 右心功能
  rightHeartFunction?: {
    rvDilation?: boolean
    rvHypertrophy?: boolean
    rv dysfunction?: boolean
    tapse?: number // 三尖瓣环收缩期位移
  }
  
  // 血气分析
  bloodGas?: {
    ph?: number
    pao2?: number
    paco2?: number
    spo2?: number
    bicarbonate?: number
  }
  
  // 管理
  managementPlan?: string
  targetValues?: {
    targetSpo2?: number
    targetWeight?: number
  }
  followUpFrequency?: number
  nextFollowUp?: string
  
  notes?: string
}

/** 心功能评估 */
export interface CardiacFunctionAssessment extends BaseEntity {
  recordId: number
  patientId: number
  assessmentDate: string
  
  // NYHA分级
  nyhaClass: NYHAClass
  
  // 症状评估
  symptoms: {
    dyspnea: boolean
    dyspneaOnExertion?: boolean
    dyspneaAtRest?: boolean
    orthopnea?: boolean
    paroxysmalNocturnalDyspnea?: boolean
    fatigue: boolean
    edema: boolean
    edemaLocation?: string[]
    abdominalDistension?: boolean
  }
  
  // 体征
  signs: {
    heartRate: number
    bloodPressure: string
    respiratoryRate: number
    jugularVenousPressure?: 'normal' | 'elevated'
    hepatomegaly?: boolean
    liverTender?: boolean
    edema?: 'none' | 'mild' | 'moderate' | 'severe'
    ascites?: boolean
    cyanosis?: boolean
  }
  
  // 6分钟步行试验
  sixMinuteWalkTest?: {
    performed: boolean
    distance?: number
    spo2Before?: number
    spo2After?: number
    borgScale?: number
  }
  
  // 评估结果
  severity: Severity
  recommendations?: string
  
  assessorId?: number
  assessorName?: string
  notes?: string
}

/** 超声心动图 */
export interface Echocardiogram extends BaseEntity {
  recordId: number
  patientId: number
  examDate: string
  
  // 右心参数
  rvDiameter?: number
  rvWallThickness?: number
  tapse?: number
  rvFac?: number // 右室面积变化分数
  rvSPrime?: number
  
  // 左心参数
  lvDiameter?: number
  lvef?: number
  lvMass?: number
  
  // 肺动脉压力
  trVelocity?: number // 三尖瓣反流速度
  estimatedSystolicPAP?: number
  pulmonaryArteryDiameter?: number
  
  // 瓣膜
  trSeverity?: 'none' | 'mild' | 'moderate' | 'severe' // 三尖瓣反流
  prSeverity?: 'none' | 'mild' | 'moderate' | 'severe' // 肺动脉瓣反流
  
  // 下腔静脉
  ivcDiameter?: number
  ivcCollapsibility?: number
  
  // 心包
  pericardialEffusion?: boolean
  pericardialEffusionAmount?: string
  
  findings?: string
  impression?: string
  reportUrl?: string
  
  notes?: string
}

/** 血气分析 */
export interface BloodGasAnalysis extends BaseEntity {
  recordId: number
  patientId: number
  testDate: string
  sampleType: 'arterial' | 'venous' | 'capillary'
  
  // 主要指标
  ph: number
  pao2: number
  paco2: number
  spo2?: number
  bicarbonate: number
  baseExcess?: number
  lactate?: number
  
  // 判断
  oxygenationStatus: 'normal' | 'mild_hypoxemia' | 'moderate_hypoxemia' | 'severe_hypoxemia'
  ventilationStatus: 'normal' | 'hypocapnia' | 'hypercapnia'
  acidBaseStatus: 'normal' | 'respiratory_acidosis' | 'respiratory_alkalosis' | 'metabolic_acidosis' | 'metabolic_alkalosis' | 'mixed'
  
  // 氧疗
  onOxygen?: boolean
  oxygenFlow?: number
  oxygenDevice?: string
  
  interpretation?: string
  notes?: string
}

/** 氧疗记录 */
export interface OxygenTherapy extends BaseEntity {
  recordId: number
  patientId: number
  startDate: string
  endDate?: string
  status: 'active' | 'discontinued'
  
  // 氧疗方式
  type: 'long_term' | 'intermittent' | 'acute'
  device: 'nasal_cannula' | 'simple_mask' | 'venturi_mask' | 'non_rebreather' | 'high_flow'
  
  // 处方
  flowRate: number // L/min
  duration: number // 每日使用小时数
  targetSpo2: number
  
  // 监测
  baselineSpo2?: number
  currentSpo2?: number
  
  // 评估
  improvement?: string
  adverseEffects?: string[]
  
  notes?: string
}

/** 利尿剂使用记录 */
export interface DiureticTherapy extends BaseEntity {
  recordId: number
  patientId: number
  medicationName: string
  dosage: string
  frequency: string
  startDate: string
  endDate?: string
  status: 'active' | 'discontinued' | 'adjusted'
  
  // 监测
  dailyWeight?: number[]
  urineOutput?: number
  electrolytes?: {
    sodium?: number
    potassium?: number
    chloride?: number
  }
  
  // 疗效评估
  edemaImprovement?: boolean
  dyspneaImprovement?: boolean
  adverseEffects?: string[]
  
  notes?: string
}

/** 急性加重记录 */
export interface AcuteDecompensation extends BaseEntity {
  recordId: number
  patientId: number
  onsetDate: string
  resolvedDate?: string
  
  // 诱因
  triggers: string[]
  
  // 症状
  symptoms: string[]
  
  // 严重程度
  severity: 'mild' | 'moderate' | 'severe'
  
  // 治疗
  treatment: {
    oxygen: boolean
    diuretics: boolean
    bronchodilators: boolean
    antibiotics?: boolean
    niv?: boolean // 无创通气
    mechanicalVentilation?: boolean
    icu?: boolean
  }
  
  medications?: MedicationRecord[]
  duration?: number
  outcome?: string
  
  notes?: string
}

/** 搜索参数 */
export interface CorPulmonaleSearchParams extends PaginationParams, DateRangeParams {
  patientId?: number
  patientName?: string
  stage?: CorPulmonaleStage
  nyhaClass?: NYHAClass
  severity?: Severity
  riskLevel?: RiskLevel
  status?: DiseaseStatus
  underlyingDisease?: UnderlyingDisease
  hasFollowUpDue?: boolean
}

// ==================== API接口 ====================

export const corPulmonaleApi = {
  // ========== 档案管理 ==========

  getRecords: (params?: CorPulmonaleSearchParams) =>
    apiClient.get<PaginatedResponse<CorPulmonaleRecord>>('/management/cor-pulmonale', { params }),

  getRecord: (id: number) =>
    apiClient.get<CorPulmonaleRecord>(`/management/cor-pulmonale/${id}`),

  createRecord: (data: Omit<CorPulmonaleRecord, 'id' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<CorPulmonaleRecord>('/management/cor-pulmonale', data),

  updateRecord: (id: number, data: Partial<CorPulmonaleRecord>) =>
    apiClient.put<CorPulmonaleRecord>(`/management/cor-pulmonale/${id}`, data),

  deleteRecord: (id: number) =>
    apiClient.delete(`/management/cor-pulmonale/${id}`),

  getPatientRecord: (patientId: number) =>
    apiClient.get<CorPulmonaleRecord>(`/management/cor-pulmonale/patient/${patientId}`),

  updateStatus: (id: number, status: DiseaseStatus) =>
    apiClient.patch(`/management/cor-pulmonale/${id}/status`, { status }),

  // ========== 心功能评估 ==========

  getCardiacAssessments: (recordId: number, params?: PaginationParams & DateRangeParams) =>
    apiClient.get<PaginatedResponse<CardiacFunctionAssessment>>(`/management/cor-pulmonale/${recordId}/cardiac-assessments`, { params }),

  addCardiacAssessment: (recordId: number, data: Omit<CardiacFunctionAssessment, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<CardiacFunctionAssessment>(`/management/cor-pulmonale/${recordId}/cardiac-assessments`, data),

  getLatestCardiacAssessment: (recordId: number) =>
    apiClient.get<CardiacFunctionAssessment>(`/management/cor-pulmonale/${recordId}/cardiac-assessments/latest`),

  // ========== 超声心动图 ==========

  getEchocardiograms: (recordId: number, params?: DateRangeParams) =>
    apiClient.get<Echocardiogram[]>(`/management/cor-pulmonale/${recordId}/echocardiograms`, { params }),

  addEchocardiogram: (recordId: number, data: Omit<Echocardiogram, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<Echocardiogram>(`/management/cor-pulmonale/${recordId}/echocardiograms`, data),

  getLatestEchocardiogram: (recordId: number) =>
    apiClient.get<Echocardiogram>(`/management/cor-pulmonale/${recordId}/echocardiograms/latest`),

  // ========== 血气分析 ==========

  getBloodGasAnalyses: (recordId: number, params?: PaginationParams & DateRangeParams) =>
    apiClient.get<PaginatedResponse<BloodGasAnalysis>>(`/management/cor-pulmonale/${recordId}/blood-gas`, { params }),

  addBloodGasAnalysis: (recordId: number, data: Omit<BloodGasAnalysis, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<BloodGasAnalysis>(`/management/cor-pulmonale/${recordId}/blood-gas`, data),

  getLatestBloodGas: (recordId: number) =>
    apiClient.get<BloodGasAnalysis>(`/management/cor-pulmonale/${recordId}/blood-gas/latest`),

  /** 评估氧合状态 */
  assessOxygenation: (pao2: number): 'normal' | 'mild_hypoxemia' | 'moderate_hypoxemia' | 'severe_hypoxemia' => {
    if (pao2 >= 80) return 'normal'
    if (pao2 >= 60) return 'mild_hypoxemia'
    if (pao2 >= 40) return 'moderate_hypoxemia'
    return 'severe_hypoxemia'
  },

  // ========== 氧疗 ==========

  getOxygenTherapies: (recordId: number) =>
    apiClient.get<OxygenTherapy[]>(`/management/cor-pulmonale/${recordId}/oxygen-therapy`),

  startOxygenTherapy: (recordId: number, data: Omit<OxygenTherapy, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<OxygenTherapy>(`/management/cor-pulmonale/${recordId}/oxygen-therapy`, data),

  updateOxygenTherapy: (recordId: number, therapyId: number, data: Partial<OxygenTherapy>) =>
    apiClient.put<OxygenTherapy>(`/management/cor-pulmonale/${recordId}/oxygen-therapy/${therapyId}`, data),

  discontinueOxygenTherapy: (recordId: number, therapyId: number, reason: string) =>
    apiClient.post(`/management/cor-pulmonale/${recordId}/oxygen-therapy/${therapyId}/discontinue`, { reason }),

  // ========== 利尿剂 ==========

  getDiureticTherapies: (recordId: number) =>
    apiClient.get<DiureticTherapy[]>(`/management/cor-pulmonale/${recordId}/diuretics`),

  startDiureticTherapy: (recordId: number, data: Omit<DiureticTherapy, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<DiureticTherapy>(`/management/cor-pulmonale/${recordId}/diuretics`, data),

  adjustDiureticTherapy: (recordId: number, therapyId: number, data: Partial<DiureticTherapy>) =>
    apiClient.put<DiureticTherapy>(`/management/cor-pulmonale/${recordId}/diuretics/${therapyId}`, data),

  // ========== 急性失代偿 ==========

  getDecompensations: (recordId: number, params?: PaginationParams & DateRangeParams) =>
    apiClient.get<PaginatedResponse<AcuteDecompensation>>(`/management/cor-pulmonale/${recordId}/decompensations`, { params }),

  addDecompensation: (recordId: number, data: Omit<AcuteDecompensation, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<AcuteDecompensation>(`/management/cor-pulmonale/${recordId}/decompensations`, data),

  updateDecompensation: (recordId: number, decompensationId: number, data: Partial<AcuteDecompensation>) =>
    apiClient.put<AcuteDecompensation>(`/management/cor-pulmonale/${recordId}/decompensations/${decompensationId}`, data),

  // ========== 用药管理 ==========

  getMedications: (recordId: number) =>
    apiClient.get<MedicationRecord[]>(`/management/cor-pulmonale/${recordId}/medications`),

  addMedication: (recordId: number, data: Omit<MedicationRecord, 'id' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<MedicationRecord>(`/management/cor-pulmonale/${recordId}/medications`, data),

  updateMedication: (recordId: number, medicationId: number, data: Partial<MedicationRecord>) =>
    apiClient.put<MedicationRecord>(`/management/cor-pulmonale/${recordId}/medications/${medicationId}`, data),

  deleteMedication: (recordId: number, medicationId: number) =>
    apiClient.delete(`/management/cor-pulmonale/${recordId}/medications/${medicationId}`),

  // ========== 随访管理 ==========

  getFollowUps: (recordId: number, params?: PaginationParams & DateRangeParams) =>
    apiClient.get<PaginatedResponse<FollowUpRecord>>(`/management/cor-pulmonale/${recordId}/follow-ups`, { params }),

  addFollowUp: (recordId: number, data: Omit<FollowUpRecord, 'id' | 'patientId' | 'diseaseType' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<FollowUpRecord>(`/management/cor-pulmonale/${recordId}/follow-ups`, data),

  getPendingFollowUps: (params?: PaginationParams) =>
    apiClient.get<PaginatedResponse<{ record: CorPulmonaleRecord; followUp: FollowUpRecord }>>('/management/cor-pulmonale/follow-ups/pending', { params }),

  // ========== 检验结果 ==========

  getLabResults: (recordId: number, params?: DateRangeParams) =>
    apiClient.get<LabResult[]>(`/management/cor-pulmonale/${recordId}/lab-results`, { params }),

  addLabResult: (recordId: number, data: Omit<LabResult, 'id' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<LabResult>(`/management/cor-pulmonale/${recordId}/lab-results`, data),

  // ========== 风险评估 ==========

  getRiskAssessment: (recordId: number) =>
    apiClient.get(`/management/cor-pulmonale/${recordId}/risk-assessment`),

  calculatePrognosis: (recordId: number) =>
    apiClient.post(`/management/cor-pulmonale/${recordId}/risk-assessment/prognosis`),

  // ========== 综合数据 ==========

  getPatientData: (patientId: number) =>
    apiClient.get(`/management/cor-pulmonale/patient/${patientId}/overview`),

  // ========== 统计 ==========

  getStatistics: (params?: DateRangeParams) =>
    apiClient.get('/management/cor-pulmonale/statistics', { params }),
}

export default corPulmonaleApi
