/**
 * 脑卒中(Stroke) API接口
 * 基于中国急性缺血性脑卒中诊治指南
 */
import apiClient from '../client'
import type {
  BaseEntity,
  Severity,
  RiskLevel,
  DiseaseStatus,
  PatientBasicInfo,
  MedicationRecord,
  FollowUpRecord,
  LabResult,
  ImagingResult,
  DateRangeParams,
  PaginationParams,
  PaginatedResponse,
  VitalSigns
} from './types'

// ==================== 类型定义 ====================

/** 脑卒中类型 */
export type StrokeType = 'ischemic' | 'hemorrhagic' | 'tia' | 'unknown'

/** 脑卒中亚型 */
export type StrokeSubtype = 
  | 'thrombotic' // 血栓性
  | 'embolic' // 栓塞性
  | 'lacunar' // 腔隙性
  | 'intracerebral_hemorrhage' // 脑出血
  | 'subarachnoid_hemorrhage' // 蛛网膜下腔出血
  | 'other'

/** 脑卒中档案 */
export interface StrokeRecord extends BaseEntity {
  patientId: number
  patientName?: string
  patientNo?: string
  
  // 诊断信息
  strokeType: StrokeType
  strokeSubtype?: StrokeSubtype
  diagnosisDate: string
  onsetDate?: string
  diagnosisHospital?: string
  diagnosisDoctor?: string
  icdCode?: string
  
  // 病情评估
  severity: Severity
  riskLevel: RiskLevel
  status: DiseaseStatus
  
  // 临床特征
  affectedSide?: 'left' | 'right' | 'bilateral' | 'brainstem' | 'cerebellum'
  symptoms?: string[]
  nihssScore?: number // NIHSS评分
  mrsScore?: number // 改良Rankin量表
  
  // 病史
  riskFactors?: string[]
  previousStroke?: boolean
  previousStrokeDate?: string
  familyHistory?: string[]
  
  // 影像学
  ctFindings?: string
  mriFindings?: string
  vesselInvolved?: string[]
  
  // 治疗
  thrombolysis?: boolean
  thrombolysisType?: string
  thrombolysisTime?: string
  thrombectomy?: boolean
  anticoagulation?: boolean
  
  // 管理
  managementPlan?: string
  targetValues?: StrokeTargetValues
  followUpFrequency?: number
  nextFollowUp?: string
  
  // 并发症
  complications?: string[]
  
  notes?: string
}

/** 目标值 */
export interface StrokeTargetValues {
  systolicBP?: number
  diastolicBP?: number
  ldlCholesterol?: number
  hba1c?: number
  weight?: number
}

/** NIHSS评估 */
export interface NIHSSAssessment extends BaseEntity {
  recordId: number
  patientId: number
  assessmentDate: string
  assessorId?: number
  assessorName?: string
  
  // NIHSS各项评分
  consciousness: number // 意识水平 (0-3)
  consciousnessQuestions: number // 意识水平提问 (0-2)
  consciousnessCommands: number // 意识水平指令 (0-2)
  gaze: number // 凝视 (0-2)
  visual: number // 视野 (0-3)
  facialPalsy: number // 面瘫 (0-3)
  motorArmLeft: number // 左上肢运动 (0-4)
  motorArmRight: number // 右上肢运动 (0-4)
  motorLegLeft: number // 左下肢运动 (0-4)
  motorLegRight: number // 右下肢运动 (0-4)
  limbAtaxia: number // 肢体共济 (0-2)
  sensory: number // 感觉 (0-2)
  bestLanguage: number // 语言 (0-3)
  dysarthria: number // 构音障碍 (0-2)
  extinctionInattention: number // 忽视 (0-2)
  
  totalScore: number
  severity: 'normal' | 'minor' | 'moderate' | 'moderate_severe' | 'severe'
  notes?: string
}

/** Barthel指数评估 */
export interface BarthelAssessment extends BaseEntity {
  recordId: number
  patientId: number
  assessmentDate: string
  assessorId?: number
  assessorName?: string
  
  // Barthel各项评分
  feeding: number // 进食 (0-10)
  bathing: number // 洗澡 (0-5)
  grooming: number // 修饰 (0-5)
  dressing: number // 穿衣 (0-10)
  bowels: number // 大便控制 (0-10)
  bladder: number // 小便控制 (0-10)
  toilet: number // 如厕 (0-10)
  transfers: number // 床椅转移 (0-15)
  mobility: number // 平地行走 (0-15)
  stairs: number // 上下楼梯 (0-10)
  
  totalScore: number
  dependencyLevel: 'independent' | 'mild' | 'moderate' | 'severe' | 'total'
  notes?: string
}

/** 康复训练记录 */
export interface StrokeRehabilitation extends BaseEntity {
  recordId: number
  patientId: number
  startDate: string
  endDate?: string
  status: 'active' | 'completed' | 'discontinued'
  
  // 康复内容
  motorTraining?: {
    types: string[] // 运动训练类型
    frequency: number // 每周次数
    duration: number // 每次时长(分钟)
    intensity: 'low' | 'moderate' | 'high'
  }
  
  speechTherapy?: {
    needed: boolean
    frequency?: number
    duration?: number
    progress?: string
  }
  
  occupationalTherapy?: {
    needed: boolean
    frequency?: number
    goals?: string[]
    progress?: string
  }
  
  cognitiveTraining?: {
    needed: boolean
    types?: string[]
    frequency?: number
    progress?: string
  }
  
  swallowingTraining?: {
    needed: boolean
    method?: string
    progress?: string
  }
  
  assessments: StrokeRehabAssessment[]
  notes?: string
}

/** 脑卒中康复评估 */
export interface StrokeRehabAssessment extends BaseEntity {
  assessmentDate: string
  assessmentType: string
  scores: Record<string, number>
  improvement?: string
  nextGoals?: string
  notes?: string
}

/** 脑卒中患者综合数据 */
export interface StrokePatientData extends PatientBasicInfo {
  record: StrokeRecord
  nihssAssessments: NIHSSAssessment[]
  barthelAssessments: BarthelAssessment[]
  rehabilitation?: StrokeRehabilitation
  medications: MedicationRecord[]
  followUps: FollowUpRecord[]
  labResults: LabResult[]
  imagingResults: ImagingResult[]
  riskFactors: string[]
}

/** 搜索参数 */
export interface StrokeSearchParams extends PaginationParams, DateRangeParams {
  patientId?: number
  patientName?: string
  strokeType?: StrokeType
  severity?: Severity
  riskLevel?: RiskLevel
  status?: DiseaseStatus
  hasFollowUpDue?: boolean
}

// ==================== API接口 ====================

export const strokeApi = {
  // ========== 档案管理 ==========

  /** 获取档案列表 */
  getRecords: (params?: StrokeSearchParams) =>
    apiClient.get<PaginatedResponse<StrokeRecord>>('/management/stroke', { params }),

  /** 获取档案详情 */
  getRecord: (id: number) =>
    apiClient.get<StrokeRecord>(`/management/stroke/${id}`),

  /** 创建档案 */
  createRecord: (data: Omit<StrokeRecord, 'id' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<StrokeRecord>('/management/stroke', data),

  /** 更新档案 */
  updateRecord: (id: number, data: Partial<StrokeRecord>) =>
    apiClient.put<StrokeRecord>(`/management/stroke/${id}`, data),

  /** 删除档案 */
  deleteRecord: (id: number) =>
    apiClient.delete(`/management/stroke/${id}`),

  /** 获取患者档案 */
  getPatientRecord: (patientId: number) =>
    apiClient.get<StrokeRecord>(`/management/stroke/patient/${patientId}`),

  /** 更新状态 */
  updateStatus: (id: number, status: DiseaseStatus) =>
    apiClient.patch(`/management/stroke/${id}/status`, { status }),

  // ========== NIHSS评估 ==========

  /** 获取NIHSS评估列表 */
  getNIHSSAssessments: (recordId: number, params?: PaginationParams) =>
    apiClient.get<PaginatedResponse<NIHSSAssessment>>(`/management/stroke/${recordId}/nihss`, { params }),

  /** 添加NIHSS评估 */
  addNIHSSAssessment: (recordId: number, data: Omit<NIHSSAssessment, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<NIHSSAssessment>(`/management/stroke/${recordId}/nihss`, data),

  /** 获取最新NIHSS评估 */
  getLatestNIHSS: (recordId: number) =>
    apiClient.get<NIHSSAssessment>(`/management/stroke/${recordId}/nihss/latest`),

  /** 获取NIHSS趋势 */
  getNIHSSTrend: (recordId: number, params?: { months?: number }) =>
    apiClient.get(`/management/stroke/${recordId}/nihss/trend`, { params }),

  /** 计算NIHSS严重程度 */
  calculateNIHSSSeverity: (totalScore: number): 'normal' | 'minor' | 'moderate' | 'moderate_severe' | 'severe' => {
    if (totalScore === 0) return 'normal'
    if (totalScore <= 4) return 'minor'
    if (totalScore <= 15) return 'moderate'
    if (totalScore <= 20) return 'moderate_severe'
    return 'severe'
  },

  // ========== Barthel评估 ==========

  /** 获取Barthel评估列表 */
  getBarthelAssessments: (recordId: number, params?: PaginationParams) =>
    apiClient.get<PaginatedResponse<BarthelAssessment>>(`/management/stroke/${recordId}/barthel`, { params }),

  /** 添加Barthel评估 */
  addBarthelAssessment: (recordId: number, data: Omit<BarthelAssessment, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<BarthelAssessment>(`/management/stroke/${recordId}/barthel`, data),

  /** 获取最新Barthel评估 */
  getLatestBarthel: (recordId: number) =>
    apiClient.get<BarthelAssessment>(`/management/stroke/${recordId}/barthel/latest`),

  /** 计算Barthel依赖程度 */
  calculateBarthelDependency: (totalScore: number): 'independent' | 'mild' | 'moderate' | 'severe' | 'total' => {
    if (totalScore === 100) return 'independent'
    if (totalScore >= 61) return 'mild'
    if (totalScore >= 41) return 'moderate'
    if (totalScore >= 21) return 'severe'
    return 'total'
  },

  // ========== 康复管理 ==========

  /** 获取康复方案 */
  getRehabilitation: (recordId: number) =>
    apiClient.get<StrokeRehabilitation>(`/management/stroke/${recordId}/rehabilitation`),

  /** 创建/更新康复方案 */
  saveRehabilitation: (recordId: number, data: Omit<StrokeRehabilitation, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<StrokeRehabilitation>(`/management/stroke/${recordId}/rehabilitation`, data),

  /** 添加康复评估 */
  addRehabAssessment: (recordId: number, data: Omit<StrokeRehabAssessment, 'id' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post(`/management/stroke/${recordId}/rehabilitation/assessment`, data),

  /** 获取康复进度 */
  getRehabProgress: (recordId: number, params?: { months?: number }) =>
    apiClient.get(`/management/stroke/${recordId}/rehabilitation/progress`, { params }),

  // ========== 随访管理 ==========

  /** 获取随访记录 */
  getFollowUps: (recordId: number, params?: PaginationParams & DateRangeParams) =>
    apiClient.get<PaginatedResponse<FollowUpRecord>>(`/management/stroke/${recordId}/follow-ups`, { params }),

  /** 添加随访记录 */
  addFollowUp: (recordId: number, data: Omit<FollowUpRecord, 'id' | 'patientId' | 'diseaseType' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<FollowUpRecord>(`/management/stroke/${recordId}/follow-ups`, data),

  /** 获取待随访列表 */
  getPendingFollowUps: (params?: PaginationParams) =>
    apiClient.get<PaginatedResponse<{ record: StrokeRecord; followUp: FollowUpRecord }>>('/management/stroke/follow-ups/pending', { params }),

  // ========== 用药管理 ==========

  /** 获取用药记录 */
  getMedications: (recordId: number) =>
    apiClient.get<MedicationRecord[]>(`/management/stroke/${recordId}/medications`),

  /** 添加用药记录 */
  addMedication: (recordId: number, data: Omit<MedicationRecord, 'id' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<MedicationRecord>(`/management/stroke/${recordId}/medications`, data),

  /** 更新用药记录 */
  updateMedication: (recordId: number, medicationId: number, data: Partial<MedicationRecord>) =>
    apiClient.put<MedicationRecord>(`/management/stroke/${recordId}/medications/${medicationId}`, data),

  /** 删除用药记录 */
  deleteMedication: (recordId: number, medicationId: number) =>
    apiClient.delete(`/management/stroke/${recordId}/medications/${medicationId}`),

  // ========== 检查检验 ==========

  /** 获取检验结果 */
  getLabResults: (recordId: number, params?: DateRangeParams) =>
    apiClient.get<LabResult[]>(`/management/stroke/${recordId}/lab-results`, { params }),

  /** 添加检验结果 */
  addLabResult: (recordId: number, data: Omit<LabResult, 'id' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<LabResult>(`/management/stroke/${recordId}/lab-results`, data),

  /** 获取影像结果 */
  getImagingResults: (recordId: number, params?: DateRangeParams) =>
    apiClient.get<ImagingResult[]>(`/management/stroke/${recordId}/imaging`, { params }),

  /** 添加影像结果 */
  addImagingResult: (recordId: number, data: Omit<ImagingResult, 'id' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<ImagingResult>(`/management/stroke/${recordId}/imaging`, data),

  // ========== 风险评估 ==========

  /** 获取风险评估 */
  getRiskAssessment: (recordId: number) =>
    apiClient.get(`/management/stroke/${recordId}/risk-assessment`),

  /** 计算复发风险 */
  calculateRecurrenceRisk: (recordId: number) =>
    apiClient.post(`/management/stroke/${recordId}/risk-assessment/recurrence`),

  // ========== 综合数据 ==========

  /** 获取患者综合数据 */
  getPatientData: (patientId: number) =>
    apiClient.get<StrokePatientData>(`/management/stroke/patient/${patientId}/overview`),

  // ========== 统计 ==========

  /** 获取统计数据 */
  getStatistics: (params?: DateRangeParams) =>
    apiClient.get('/management/stroke/statistics', { params }),

  /** 获取趋势数据 */
  getTrend: (params?: { months?: number }) =>
    apiClient.get('/management/stroke/trend', { params }),
}

export default strokeApi
