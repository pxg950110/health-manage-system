/**
 * 肺栓塞(Pulmonary Embolism) API接口
 * 基于中国肺栓塞诊治指南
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

/** 肺栓塞危险分层 */
export type PERiskStratification = 'low' | 'intermediate_low' | 'intermediate_high' | 'high'

/** DVT位置 */
export type DVTSite = 'proximal' | 'distal' | 'iliac' | 'caval'

/** 肺栓塞档案 */
export interface PulmonaryEmbolismRecord extends BaseEntity {
  patientId: number
  patientName?: string
  patientNo?: string
  
  // 诊断信息
  diagnosisDate: string
  diagnosisHospital?: string
  diagnosisDoctor?: string
  icdCode?: string
  
  // 危险分层
  riskStratification: PERiskStratification
  severity: Severity
  riskLevel: RiskLevel
  status: DiseaseStatus
  
  // 临床表现
  clinicalPresentation: {
    symptoms: string[]
    onsetDate?: string
    duration?: number
  }
  
  // 血流动力学
  hemodynamicStability: boolean
  vitalSigns?: {
    systolicBP: number
    diastolicBP: number
    heartRate: number
    respiratoryRate: number
    spo2: number
  }
  
  // DVT
  dvtPresent: boolean
  dvtSite?: DVTSite
  dvtLaterality?: 'left' | 'right' | 'bilateral'
  
  // 危险因素
  riskFactors?: string[]
  provokingFactors?: string[]
  
  // 影像学
  ctFindings?: string
  vqScanFindings?: string
  thrombusLocation?: string[]
  thrombusExtent?: 'segmental' | 'lobar' | 'main' | 'saddle'
  
  // 右心功能
  rvDysfunction?: boolean
  rvDilation?: boolean
  
  // 实验室
  peakDimer?: number
  tropinin?: number
  bnp?: number
  
  // 治疗
  treatmentType?: ('anticoagulation' | 'thrombolysis' | 'thrombectomy')[]
  
  // 管理
  managementPlan?: string
  anticoagulationDuration?: number // 抗凝时长(月)
  followUpFrequency?: number
  nextFollowUp?: string
  
  notes?: string
}

/** Wells评分 */
export interface WellsScore extends BaseEntity {
  recordId: number
  patientId: number
  assessmentDate: string
  
  // Wells评分项
  clinicalSignsDVT: boolean // 深静脉血栓的临床症状和体征(3分)
  alternativeDiagnosis: boolean // 其他诊断的可能性小于肺栓塞(3分)
  heartRate: number // 心率>100次/分(1.5分)
  immobilizationOrSurgery: boolean // 卧床或手术(1.5分)
  previousDVTOrPE: boolean // 既往DVT或PE史(1.5分)
  hemoptysis: boolean // 咯血(1分)
  malignancy: boolean // 恶性肿瘤(1分)
  
  totalScore: number
  probability: 'low' | 'moderate' | 'high'
  
  assessorId?: number
  assessorName?: string
  notes?: string
}

/** PESI评分 */
export interface PESIScore extends BaseEntity {
  recordId: number
  patientId: number
  assessmentDate: string
  
  // PESI评分项
  age: number
  maleSex: boolean
  cancer: boolean
  heartFailure: boolean
  chronicLungDisease: boolean
  pulseRate: number
  systolicBP: number
  respiratoryRate: number
  temperature: number
  alteredMentalStatus: boolean
  arterialOxyhemoglobinSaturation: number
  
  totalScore: number
  riskClass: 'I' | 'II' | 'III' | 'IV' | 'V'
  thirtyDayMortality: string
  
  assessorId?: number
  assessorName?: string
  notes?: string
}

/** 抗凝治疗记录 */
export interface AnticoagulationTherapy extends BaseEntity {
  recordId: number
  patientId: number
  startDate: string
  endDate?: string
  status: 'active' | 'completed' | 'discontinued' | 'interrupted'
  
  // 抗凝药物
  drugType: 'lmwh' | 'ufh' | 'warfarin' | 'doac' | 'fondaparinux'
  drugName: string
  dosage: string
  frequency: string
  
  // INR监测(华法林)
  inrRecords?: {
    date: string
    inr: number
    doseAdjustment?: string
  }[]
  targetINR?: {
    min: number
    max: number
  }
  
  // DOAC监测
  renalFunction?: {
    date: string
    creatinine: number
    crcl: number
  }[]
  
  // 出血事件
  bleedingEvents?: {
    date: string
    type: string
    severity: 'minor' | 'moderate' | 'major'
    management?: string
  }[]
  
  // 复查
  scheduledImaging?: string
  actualImaging?: string
  
  notes?: string
}

/** 溶栓治疗记录 */
export interface ThrombolysisTherapy extends BaseEntity {
  recordId: number
  patientId: number
  treatmentDate: string
  drugName: string
  dosage: string
  administrationRoute: 'systemic' | 'catheter_directed'
  
  // 适应症
  indication: string
  
  // 禁忌症筛查
  contraindicationsScreened: boolean
  contraindicationsPresent: string[]
  
  // 结果
  outcome: 'success' | 'partial' | 'failed'
  complications?: string[]
  
  // 后续抗凝
  anticoagulationStarted: boolean
  
  notes?: string
}

/** 影像学随访 */
export interface ImagingFollowUp extends BaseEntity {
  recordId: number
  patientId: number
  examDate: string
  examType: 'cta' | 'vq_scan' | 'doppler_ultrasound' | 'mri'
  
  findings: string
  thrombusResolution?: 'complete' | 'partial' | 'none' | 'progression'
  residualThrombus?: string
  chronicThromboembolicPH?: boolean
  
  reportUrl?: string
  imageUrls?: string[]
  
  notes?: string
}

/** 出血风险评估 */
export interface BleedingRiskAssessment extends BaseEntity {
  recordId: number
  patientId: number
  assessmentDate: string
  
  // HAS-BLED评分(房颤)
  hasBled?: {
    hypertension: boolean
    abnormalRenalFunction: boolean
    abnormalLiverFunction: boolean
    stroke: boolean
    bleeding: boolean
    labileINR: boolean
    elderly: boolean
    drugs: boolean
    alcohol: boolean
    totalScore: number
  }
  
  // VTE-BLE评分(VTE)
  vteBleScore?: {
    cancer: boolean
    renalDysfunction: boolean
    age: number
    previousBleeding: boolean
    totalScore: number
  }
  
  riskLevel: 'low' | 'moderate' | 'high'
  recommendations?: string
  
  notes?: string
}

/** 搜索参数 */
export interface PulmonaryEmbolismSearchParams extends PaginationParams, DateRangeParams {
  patientId?: number
  patientName?: string
  riskStratification?: PERiskStratification
  severity?: Severity
  riskLevel?: RiskLevel
  status?: DiseaseStatus
  hemodynamicStability?: boolean
  hasDVT?: boolean
  hasFollowUpDue?: boolean
}

// ==================== API接口 ====================

export const pulmonaryEmbolismApi = {
  // ========== 档案管理 ==========

  getRecords: (params?: PulmonaryEmbolismSearchParams) =>
    apiClient.get<PaginatedResponse<PulmonaryEmbolismRecord>>('/management/pulmonary-embolism', { params }),

  getRecord: (id: number) =>
    apiClient.get<PulmonaryEmbolismRecord>(`/management/pulmonary-embolism/${id}`),

  createRecord: (data: Omit<PulmonaryEmbolismRecord, 'id' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<PulmonaryEmbolismRecord>('/management/pulmonary-embolism', data),

  updateRecord: (id: number, data: Partial<PulmonaryEmbolismRecord>) =>
    apiClient.put<PulmonaryEmbolismRecord>(`/management/pulmonary-embolism/${id}`, data),

  deleteRecord: (id: number) =>
    apiClient.delete(`/management/pulmonary-embolism/${id}`),

  getPatientRecord: (patientId: number) =>
    apiClient.get<PulmonaryEmbolismRecord>(`/management/pulmonary-embolism/patient/${patientId}`),

  updateStatus: (id: number, status: DiseaseStatus) =>
    apiClient.patch(`/management/pulmonary-embolism/${id}/status`, { status }),

  // ========== Wells评分 ==========

  calculateWellsScore: (recordId: number, data: Omit<WellsScore, 'id' | 'recordId' | 'patientId' | 'totalScore' | 'probability' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<WellsScore>(`/management/pulmonary-embolism/${recordId}/wells-score`, data),

  getWellsScoreHistory: (recordId: number) =>
    apiClient.get<WellsScore[]>(`/management/pulmonary-embolism/${recordId}/wells-score`),

  /** 计算Wells概率 */
  calculateWellsProbability: (totalScore: number): 'low' | 'moderate' | 'high' => {
    if (totalScore < 2) return 'low'
    if (totalScore <= 6) return 'moderate'
    return 'high'
  },

  // ========== PESI评分 ==========

  calculatePESIScore: (recordId: number, data: Omit<PESIScore, 'id' | 'recordId' | 'patientId' | 'totalScore' | 'riskClass' | 'thirtyDayMortality' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<PESIScore>(`/management/pulmonary-embolism/${recordId}/pesi-score`, data),

  getPESIScoreHistory: (recordId: number) =>
    apiClient.get<PESIScore[]>(`/management/pulmonary-embolism/${recordId}/pesi-score`),

  /** 获取PESI风险分级 */
  getPESISRiskClass: (totalScore: number): { riskClass: 'I' | 'II' | 'III' | 'IV' | 'V'; thirtyDayMortality: string } => {
    if (totalScore <= 65) return { riskClass: 'I', thirtyDayMortality: '0-1.6%' }
    if (totalScore <= 85) return { riskClass: 'II', thirtyDayMortality: '1.7-3.5%' }
    if (totalScore <= 105) return { riskClass: 'III', thirtyDayMortality: '3.2-7.1%' }
    if (totalScore <= 125) return { riskClass: 'IV', thirtyDayMortality: '4.0-11.4%' }
    return { riskClass: 'V', thirtyDayMortality: '10.0-24.5%' }
  },

  // ========== 抗凝治疗 ==========

  getAnticoagulationTherapies: (recordId: number) =>
    apiClient.get<AnticoagulationTherapy[]>(`/management/pulmonary-embolism/${recordId}/anticoagulation`),

  startAnticoagulation: (recordId: number, data: Omit<AnticoagulationTherapy, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<AnticoagulationTherapy>(`/management/pulmonary-embolism/${recordId}/anticoagulation`, data),

  updateAnticoagulation: (recordId: number, therapyId: number, data: Partial<AnticoagulationTherapy>) =>
    apiClient.put<AnticoagulationTherapy>(`/management/pulmonary-embolism/${recordId}/anticoagulation/${therapyId}`, data),

  addINRRecord: (recordId: number, therapyId: number, data: { date: string; inr: number; doseAdjustment?: string }) =>
    apiClient.post(`/management/pulmonary-embolism/${recordId}/anticoagulation/${therapyId}/inr`, data),

  recordBleedingEvent: (recordId: number, therapyId: number, data: { date: string; type: string; severity: 'minor' | 'moderate' | 'major'; management?: string }) =>
    apiClient.post(`/management/pulmonary-embolism/${recordId}/anticoagulation/${therapyId}/bleeding`, data),

  discontinueAnticoagulation: (recordId: number, therapyId: number, reason: string) =>
    apiClient.post(`/management/pulmonary-embolism/${recordId}/anticoagulation/${therapyId}/discontinue`, { reason }),

  // ========== 溶栓治疗 ==========

  getThrombolysisTherapies: (recordId: number) =>
    apiClient.get<ThrombolysisTherapy[]>(`/management/pulmonary-embolism/${recordId}/thrombolysis`),

  recordThrombolysis: (recordId: number, data: Omit<ThrombolysisTherapy, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<ThrombolysisTherapy>(`/management/pulmonary-embolism/${recordId}/thrombolysis`, data),

  // ========== 影像随访 ==========

  getImagingFollowUps: (recordId: number, params?: DateRangeParams) =>
    apiClient.get<ImagingFollowUp[]>(`/management/pulmonary-embolism/${recordId}/imaging`, { params }),

  addImagingFollowUp: (recordId: number, data: Omit<ImagingFollowUp, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<ImagingFollowUp>(`/management/pulmonary-embolism/${recordId}/imaging`, data),

  // ========== 出血风险评估 ==========

  getBleedingRiskAssessments: (recordId: number) =>
    apiClient.get<BleedingRiskAssessment[]>(`/management/pulmonary-embolism/${recordId}/bleeding-risk`),

  assessBleedingRisk: (recordId: number, data: Omit<BleedingRiskAssessment, 'id' | 'recordId' | 'patientId' | 'riskLevel' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<BleedingRiskAssessment>(`/management/pulmonary-embolism/${recordId}/bleeding-risk`, data),

  // ========== 用药管理 ==========

  getMedications: (recordId: number) =>
    apiClient.get<MedicationRecord[]>(`/management/pulmonary-embolism/${recordId}/medications`),

  addMedication: (recordId: number, data: Omit<MedicationRecord, 'id' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<MedicationRecord>(`/management/pulmonary-embolism/${recordId}/medications`, data),

  updateMedication: (recordId: number, medicationId: number, data: Partial<MedicationRecord>) =>
    apiClient.put<MedicationRecord>(`/management/pulmonary-embolism/${recordId}/medications/${medicationId}`, data),

  deleteMedication: (recordId: number, medicationId: number) =>
    apiClient.delete(`/management/pulmonary-embolism/${recordId}/medications/${medicationId}`),

  // ========== 随访管理 ==========

  getFollowUps: (recordId: number, params?: PaginationParams & DateRangeParams) =>
    apiClient.get<PaginatedResponse<FollowUpRecord>>(`/management/pulmonary-embolism/${recordId}/follow-ups`, { params }),

  addFollowUp: (recordId: number, data: Omit<FollowUpRecord, 'id' | 'patientId' | 'diseaseType' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<FollowUpRecord>(`/management/pulmonary-embolism/${recordId}/follow-ups`, data),

  getPendingFollowUps: (params?: PaginationParams) =>
    apiClient.get<PaginatedResponse<{ record: PulmonaryEmbolismRecord; followUp: FollowUpRecord }>>('/management/pulmonary-embolism/follow-ups/pending', { params }),

  // ========== 检验结果 ==========

  getLabResults: (recordId: number, params?: DateRangeParams) =>
    apiClient.get<LabResult[]>(`/management/pulmonary-embolism/${recordId}/lab-results`, { params }),

  addLabResult: (recordId: number, data: Omit<LabResult, 'id' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<LabResult>(`/management/pulmonary-embolism/${recordId}/lab-results`, data),

  // ========== 风险评估 ==========

  getRiskAssessment: (recordId: number) =>
    apiClient.get(`/management/pulmonary-embolism/${recordId}/risk-assessment`),

  calculateRecurrenceRisk: (recordId: number) =>
    apiClient.post(`/management/pulmonary-embolism/${recordId}/risk-assessment/recurrence`),

  // ========== 综合数据 ==========

  getPatientData: (patientId: number) =>
    apiClient.get(`/management/pulmonary-embolism/patient/${patientId}/overview`),

  // ========== 统计 ==========

  getStatistics: (params?: DateRangeParams) =>
    apiClient.get('/management/pulmonary-embolism/statistics', { params }),
}

export default pulmonaryEmbolismApi
