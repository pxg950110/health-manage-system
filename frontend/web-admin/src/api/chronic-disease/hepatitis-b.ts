/**
 * 慢性乙型肝炎(Chronic Hepatitis B) API接口
 * 基于中国慢性乙型肝炎防治指南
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

/** HBV DNA水平 */
export type HBVDNALevel = 'undetectable' | 'low' | 'moderate' | 'high'

/** HBeAg状态 */
export type HBeAgStatus = 'positive' | 'negative'

/** 肝炎分期 */
export type HepatitisBPhase = 
  | 'immune_tolerance' // 免疫耐受期
  | 'immune_clearance' // 免疫清除期
  | 'inactive_carrier' // 非活动携带期
  | 'reactivation' // 再活动期
  | 'resolved' // 临床治愈

/** 肝纤维化分期(METAVIR) */
export type FibrosisStage = 'F0' | 'F1' | 'F2' | 'F3' | 'F4'

/** 慢性乙型肝炎档案 */
export interface HepatitisBRecord extends BaseEntity {
  patientId: number
  patientName?: string
  patientNo?: string
  
  // 诊断信息
  diagnosisDate: string
  diagnosisHospital?: string
  diagnosisDoctor?: string
  icdCode?: string
  
  // 分期
  phase: HepatitisBPhase
  hbeAgStatus: HBeAgStatus
  severity: Severity
  riskLevel: RiskLevel
  status: DiseaseStatus
  
  // 感染史
  infectionSource?: string
  infectionAge?: number
  familyHistory?: boolean
  
  // 临床表现
  symptoms?: string[]
  signs?: {
    jaundice?: boolean
    hepatomegaly?: boolean
    splenomegaly?: boolean
    spiderAngioma?: boolean
    palmarErythema?: boolean
    ascites?: boolean
    edema?: boolean
    encephalopathy?: boolean
  }
  
  // 基线指标
  baseline?: {
    alt?: number
    ast?: number
    tbil?: number
    alb?: number
    pt?: number
    hbsag?: boolean
    hbeAg?: boolean
    hbeAb?: boolean
    hbvDna?: number
  }
  
  // 肝纤维化评估
  fibrosisAssessment?: {
    method: 'biopsy' | 'fibroscan' | 'apri' | 'fib4'
    stage?: FibrosisStage
    liverStiffness?: number // kPa
    apriScore?: number
    fib4Score?: number
  }
  
  // 肝硬化
  cirrhosis?: boolean
  cirrhosisCompensated?: boolean
  cirrhosisChildPugh?: 'A' | 'B' | 'C'
  
  // HCC风险
  hccRisk?: {
    score?: number
    riskLevel?: 'low' | 'moderate' | 'high'
    surveillanceInterval?: number
  }
  
  // 治疗
  treatmentIndicated?: boolean
  treatmentType?: 'na' | 'peg_ifn' | 'combined'
  
  // 管理
  managementPlan?: string
  followUpFrequency?: number
  nextFollowUp?: string
  
  notes?: string
}

/** HBV血清学检测 */
export interface HBVSerology extends BaseEntity {
  recordId: number
  patientId: number
  testDate: string
  
  // HBV标志物
  hbsag: boolean
  hbsab: boolean
  hbeAg: boolean
  hbeAb: boolean
  hbcAb: boolean
  hbcAbIgM?: boolean
  
  // 定量
  hbsagQuant?: number // IU/mL
  hbeAgQuant?: number // S/CO
  
  laboratory?: string
  notes?: string
}

/** HBV DNA检测 */
export interface HBVDNATest extends BaseEntity {
  recordId: number
  patientId: number
  testDate: string
  hbvDna: number // IU/mL
  detectionLimit: number // 检测下限
  isUndetectable: boolean
  logValue?: number
  laboratory?: string
  notes?: string
}

/** 肝功能检测 */
export interface LiverFunctionTest extends BaseEntity {
  recordId: number
  patientId: number
  testDate: string
  
  // 肝酶
  alt: number
  ast: number
  alp: number
  ggt: number
  
  // 胆红素
  tbil: number
  dbil: number
  ibil?: number
  
  // 蛋白
  tp: number
  alb: number
  globulin: number
  agr?: number // 白球比
  
  // 凝血
  pt: number
  ptSeconds?: number
  inr?: number
  
  // 肾功能
  creatinine?: number
  bun?: number
  egfr?: number
  
  // 评估
  altLevel: 'normal' | 'mild_elevated' | 'moderate_elevated' | 'severe_elevated'
  childPughScore?: number
  childPughClass?: 'A' | 'B' | 'C'
  
  laboratory?: string
  notes?: string
}

/** 抗病毒治疗记录 */
export interface AntiviralTherapy extends BaseEntity {
  recordId: number
  patientId: number
  startDate: string
  endDate?: string
  status: 'active' | 'completed' | 'discontinued' | 'interrupted'
  
  // 药物信息
  drugType: 'entecavir' | 'tenofovir' | 'lamivudine' | 'adefovir' | 'telbivudine' | 'peg_ifn' | 'ifn'
  drugName: string
  dosage: string
  frequency: string
  
  // 治疗目标
  treatmentGoal: 'suppression' | 'hbeAg_seroconversion' | 'hbsag_clearance' | 'functional_cure'
  
  // 监测
  baselineHBVDNA?: number
  currentHBVDNA?: number
  dnaUndetectableDate?: string
  
  // HBeAg血清学转换
  hbeAgSeroconversion?: boolean
  hbeAgSeroconversionDate?: string
  
  // HBsAg清除
  hbsagClearance?: boolean
  hbsagClearanceDate?: string
  hbsabSeroconversion?: boolean
  
  // 耐药
  drugResistance?: {
    detected: boolean
    mutations?: string[]
    testDate?: string
  }
  
  // 不良反应
  adverseEvents?: string[]
  
  // 肾功能监测
  renalMonitoring?: {
    baselineCrCl?: number
    currentCrCl?: number
    doseAdjusted?: boolean
  }
  
  notes?: string
}

/** 肝纤维化评估 */
export interface FibrosisAssessment extends BaseEntity {
  recordId: number
  patientId: number
  assessmentDate: string
  method: 'biopsy' | 'fibroscan' | 'apri' | 'fib4' | 'forns' | 'shear_wave'
  
  // FibroScan
  liverStiffness?: number // kPa
  cap?: number // dB/m (受控衰减参数)
  
  // 血清学评分
  apriScore?: number
  fib4Score?: number
  fornsScore?: number
  
  // 病理(活检)
  biopsyFindings?: {
    fibrosisStage?: FibrosisStage
    inflammationGrade?: 'G0' | 'G1' | 'G2' | 'G3' | 'G4'
    steatosis?: 'S0' | 'S1' | 'S2' | 'S3'
  }
  
  // 综合评估
  fibrosisStage: FibrosisStage
  cirrhosisLikelihood: 'low' | 'moderate' | 'high'
  
  notes?: string
}

/** HCC监测 */
export interface HCCSurveillance extends BaseEntity {
  recordId: number
  patientId: number
  surveillanceDate: string
  
  // 超声
  ultrasoundFindings?: string
  focalLesion?: boolean
  lesionDescription?: string
  
  // AFP
  afp: number
  afpElevated: boolean
  afpTrend?: 'increasing' | 'stable' | 'decreasing'
  
  // 进一步检查
  ctOrMRIIndicated?: boolean
  ctOrMRIDate?: string
  ctOrMRIFindings?: string
  
  // 结果
  result: 'negative' | 'indeterminate' | 'suspicious' | 'confirmed'
  
  // 下次监测
  nextSurveillanceDate?: string
  
  notes?: string
}

/** 肝炎发作记录 */
export interface HepatitisFlare extends BaseEntity {
  recordId: number
  patientId: number
  onsetDate: string
  resolvedDate?: string
  
  // 实验室
  peakALT: number
  peakTBil?: number
  peakINR?: number
  
  // 临床
  symptoms?: string[]
  hepaticDecompensation?: boolean
  
  // 诱因
  triggers?: string[]
  
  // 治疗
  treatment?: string
  hospitalization?: boolean
  
  outcome?: string
  notes?: string
}

/** 搜索参数 */
export interface HepatitisBSearchParams extends PaginationParams, DateRangeParams {
  patientId?: number
  patientName?: string
  phase?: HepatitisBPhase
  hbeAgStatus?: HBeAgStatus
  severity?: Severity
  riskLevel?: RiskLevel
  status?: DiseaseStatus
  cirrhosis?: boolean
  onTreatment?: boolean
  hasFollowUpDue?: boolean
}

// ==================== API接口 ====================

export const hepatitisBApi = {
  // ========== 档案管理 ==========

  getRecords: (params?: HepatitisBSearchParams) =>
    apiClient.get<PaginatedResponse<HepatitisBRecord>>('/management/hepatitis-b', { params }),

  getRecord: (id: number) =>
    apiClient.get<HepatitisBRecord>(`/management/hepatitis-b/${id}`),

  createRecord: (data: Omit<HepatitisBRecord, 'id' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<HepatitisBRecord>('/management/hepatitis-b', data),

  updateRecord: (id: number, data: Partial<HepatitisBRecord>) =>
    apiClient.put<HepatitisBRecord>(`/management/hepatitis-b/${id}`, data),

  deleteRecord: (id: number) =>
    apiClient.delete(`/management/hepatitis-b/${id}`),

  getPatientRecord: (patientId: number) =>
    apiClient.get<HepatitisBRecord>(`/management/hepatitis-b/patient/${patientId}`),

  updateStatus: (id: number, status: DiseaseStatus) =>
    apiClient.patch(`/management/hepatitis-b/${id}/status`, { status }),

  // ========== HBV血清学 ==========

  getSerologies: (recordId: number, params?: PaginationParams) =>
    apiClient.get<PaginatedResponse<HBVSerology>>(`/management/hepatitis-b/${recordId}/serology`, { params }),

  addSerology: (recordId: number, data: Omit<HBVSerology, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<HBVSerology>(`/management/hepatitis-b/${recordId}/serology`, data),

  getLatestSerology: (recordId: number) =>
    apiClient.get<HBVSerology>(`/management/hepatitis-b/${recordId}/serology/latest`),

  // ========== HBV DNA ==========

  getHBVDNATests: (recordId: number, params?: PaginationParams & DateRangeParams) =>
    apiClient.get<PaginatedResponse<HBVDNATest>>(`/management/hepatitis-b/${recordId}/hbv-dna`, { params }),

  addHBVDNATest: (recordId: number, data: Omit<HBVDNATest, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<HBVDNATest>(`/management/hepatitis-b/${recordId}/hbv-dna`, data),

  getLatestHBVDNA: (recordId: number) =>
    apiClient.get<HBVDNATest>(`/management/hepatitis-b/${recordId}/hbv-dna/latest`),

  getHBVDNATrend: (recordId: number, params?: { months?: number }) =>
    apiClient.get(`/management/hepatitis-b/${recordId}/hbv-dna/trend`, { params }),

  // ========== 肝功能 ==========

  getLiverFunctionTests: (recordId: number, params?: PaginationParams & DateRangeParams) =>
    apiClient.get<PaginatedResponse<LiverFunctionTest>>(`/management/hepatitis-b/${recordId}/liver-function`, { params }),

  addLiverFunctionTest: (recordId: number, data: Omit<LiverFunctionTest, 'id' | 'recordId' | 'patientId' | 'altLevel' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<LiverFunctionTest>(`/management/hepatitis-b/${recordId}/liver-function`, data),

  getLatestLiverFunction: (recordId: number) =>
    apiClient.get<LiverFunctionTest>(`/management/hepatitis-b/${recordId}/liver-function/latest`),

  getLiverFunctionTrend: (recordId: number, params?: { months?: number }) =>
    apiClient.get(`/management/hepatitis-b/${recordId}/liver-function/trend`, { params }),

  /** 评估ALT水平 */
  assessALTLevel: (alt: number, gender: 'male' | 'female'): 'normal' | 'mild_elevated' | 'moderate_elevated' | 'severe_elevated' => {
    const uln = gender === 'male' ? 40 : 35
    if (alt <= uln) return 'normal'
    if (alt <= uln * 2) return 'mild_elevated'
    if (alt <= uln * 5) return 'moderate_elevated'
    return 'severe_elevated'
  },

  // ========== 抗病毒治疗 ==========

  getAntiviralTherapies: (recordId: number) =>
    apiClient.get<AntiviralTherapy[]>(`/management/hepatitis-b/${recordId}/antiviral`),

  startAntiviralTherapy: (recordId: number, data: Omit<AntiviralTherapy, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<AntiviralTherapy>(`/management/hepatitis-b/${recordId}/antiviral`, data),

  updateAntiviralTherapy: (recordId: number, therapyId: number, data: Partial<AntiviralTherapy>) =>
    apiClient.put<AntiviralTherapy>(`/management/hepatitis-b/${recordId}/antiviral/${therapyId}`, data),

  recordResistance: (recordId: number, therapyId: number, data: { mutations: string[]; testDate: string }) =>
    apiClient.post(`/management/hepatitis-b/${recordId}/antiviral/${therapyId}/resistance`, data),

  discontinueAntiviral: (recordId: number, therapyId: number, reason: string) =>
    apiClient.post(`/management/hepatitis-b/${recordId}/antiviral/${therapyId}/discontinue`, { reason }),

  // ========== 肝纤维化评估 ==========

  getFibrosisAssessments: (recordId: number, params?: DateRangeParams) =>
    apiClient.get<FibrosisAssessment[]>(`/management/hepatitis-b/${recordId}/fibrosis`, { params }),

  addFibrosisAssessment: (recordId: number, data: Omit<FibrosisAssessment, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<FibrosisAssessment>(`/management/hepatitis-b/${recordId}/fibrosis`, data),

  getLatestFibrosis: (recordId: number) =>
    apiClient.get<FibrosisAssessment>(`/management/hepatitis-b/${recordId}/fibrosis/latest`),

  /** 计算APRI评分 */
  calculateAPRI: (ast: number, ulnAST: number, platelet: number): number => {
    return ((ast / ulnAST) / platelet) * 100
  },

  /** 计算FIB-4评分 */
  calculateFIB4: (age: number, ast: number, alt: number, platelet: number): number => {
    return (age * ast) / (platelet * Math.sqrt(alt))
  },

  // ========== HCC监测 ==========

  getHCCSurveillances: (recordId: number, params?: DateRangeParams) =>
    apiClient.get<HCCSurveillance[]>(`/management/hepatitis-b/${recordId}/hcc-surveillance`, { params }),

  addHCCSurveillance: (recordId: number, data: Omit<HCCSurveillance, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<HCCSurveillance>(`/management/hepatitis-b/${recordId}/hcc-surveillance`, data),

  getLatestHCCSurveillance: (recordId: number) =>
    apiClient.get<HCCSurveillance>(`/management/hepatitis-b/${recordId}/hcc-surveillance/latest`),

  // ========== 肝炎发作 ==========

  getFlares: (recordId: number, params?: PaginationParams & DateRangeParams) =>
    apiClient.get<PaginatedResponse<HepatitisFlare>>(`/management/hepatitis-b/${recordId}/flares`, { params }),

  addFlare: (recordId: number, data: Omit<HepatitisFlare, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<HepatitisFlare>(`/management/hepatitis-b/${recordId}/flares`, data),

  updateFlare: (recordId: number, flareId: number, data: Partial<HepatitisFlare>) =>
    apiClient.put<HepatitisFlare>(`/management/hepatitis-b/${recordId}/flares/${flareId}`, data),

  // ========== 用药管理 ==========

  getMedications: (recordId: number) =>
    apiClient.get<MedicationRecord[]>(`/management/hepatitis-b/${recordId}/medications`),

  addMedication: (recordId: number, data: Omit<MedicationRecord, 'id' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<MedicationRecord>(`/management/hepatitis-b/${recordId}/medications`, data),

  updateMedication: (recordId: number, medicationId: number, data: Partial<MedicationRecord>) =>
    apiClient.put<MedicationRecord>(`/management/hepatitis-b/${recordId}/medications/${medicationId}`, data),

  deleteMedication: (recordId: number, medicationId: number) =>
    apiClient.delete(`/management/hepatitis-b/${recordId}/medications/${medicationId}`),

  // ========== 随访管理 ==========

  getFollowUps: (recordId: number, params?: PaginationParams & DateRangeParams) =>
    apiClient.get<PaginatedResponse<FollowUpRecord>>(`/management/hepatitis-b/${recordId}/follow-ups`, { params }),

  addFollowUp: (recordId: number, data: Omit<FollowUpRecord, 'id' | 'patientId' | 'diseaseType' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<FollowUpRecord>(`/management/hepatitis-b/${recordId}/follow-ups`, data),

  getPendingFollowUps: (params?: PaginationParams) =>
    apiClient.get<PaginatedResponse<{ record: HepatitisBRecord; followUp: FollowUpRecord }>>('/management/hepatitis-b/follow-ups/pending', { params }),

  // ========== 检验结果 ==========

  getLabResults: (recordId: number, params?: DateRangeParams) =>
    apiClient.get<LabResult[]>(`/management/hepatitis-b/${recordId}/lab-results`, { params }),

  addLabResult: (recordId: number, data: Omit<LabResult, 'id' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<LabResult>(`/management/hepatitis-b/${recordId}/lab-results`, data),

  // ========== 风险评估 ==========

  getRiskAssessment: (recordId: number) =>
    apiClient.get(`/management/hepatitis-b/${recordId}/risk-assessment`),

  calculateHCCRisk: (recordId: number) =>
    apiClient.post(`/management/hepatitis-b/${recordId}/risk-assessment/hcc`),

  calculateProgressionRisk: (recordId: number) =>
    apiClient.post(`/management/hepatitis-b/${recordId}/risk-assessment/progression`),

  // ========== 综合数据 ==========

  getPatientData: (patientId: number) =>
    apiClient.get(`/management/hepatitis-b/patient/${patientId}/overview`),

  // ========== 统计 ==========

  getStatistics: (params?: DateRangeParams) =>
    apiClient.get('/management/hepatitis-b/statistics', { params }),

  getTreatmentResponseRate: (params?: DateRangeParams) =>
    apiClient.get('/management/hepatitis-b/treatment-response', { params }),
}

export default hepatitisBApi
