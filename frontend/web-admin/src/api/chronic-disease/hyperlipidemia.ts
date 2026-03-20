/**
 * 高脂血症(Hyperlipidemia) API接口
 * 基于中国成人血脂异常防治指南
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

/** 血脂异常类型 */
export type LipidType = 'hypercholesterolemia' | 'hypertriglyceridemia' | 'mixed' | 'low_hdl'

/** 心血管风险分层 */
export type CVRiskCategory = 'low' | 'moderate' | 'high' | 'very_high' | 'extreme_high'

/** 高脂血症档案 */
export interface HyperlipidemiaRecord extends BaseEntity {
  patientId: number
  patientName?: string
  patientNo?: string
  
  // 诊断信息
  lipidType: LipidType
  diagnosisDate: string
  diagnosisHospital?: string
  diagnosisDoctor?: string
  icdCode?: string
  
  // 风险评估
  cvRiskCategory: CVRiskCategory
  severity: Severity
  riskLevel: RiskLevel
  status: DiseaseStatus
  
  // 危险因素
  riskFactors?: string[]
  hasCHD?: boolean // 冠心病
  hasDiabetes?: boolean // 糖尿病
  hasHypertension?: boolean // 高血压
  hasStroke?: boolean // 脑卒中
  familyHistory?: string[]
  smokingStatus?: 'never' | 'former' | 'current'
  
  // 基线血脂值
  baselineLipids?: {
    tc?: number // 总胆固醇
    ldlC?: number // 低密度脂蛋白胆固醇
    hdlC?: number // 高密度脂蛋白胆固醇
    tg?: number // 甘油三酯
    nonHdlC?: number // 非高密度脂蛋白胆固醇
    apoA1?: number // 载脂蛋白A1
    apoB?: number // 载脂蛋白B
    lpa?: number // 脂蛋白(a)
  }
  
  // 目标值
  targetValues?: LipidTargetValues
  
  // 治疗
  treatmentType?: ('lifestyle' | 'medication' | 'combined')[]
  statinIntensity?: 'low' | 'moderate' | 'high'
  
  // 管理
  managementPlan?: string
  followUpFrequency?: number
  nextFollowUp?: string
  
  notes?: string
}

/** 血脂目标值 */
export interface LipidTargetValues {
  ldlCTarget?: number
  nonHdlCTarget?: number
  tcTarget?: number
  tgTarget?: number
  ldlCReduction?: number // LDL-C降低百分比
}

/** 血脂检测记录 */
export interface LipidProfileRecord extends BaseEntity {
  recordId: number
  patientId: number
  testDate: string
  
  // 血脂指标
  tc: number // 总胆固醇 (mmol/L)
  ldlC: number // 低密度脂蛋白胆固醇 (mmol/L)
  hdlC: number // 高密度脂蛋白胆固醇 (mmol/L)
  tg: number // 甘油三酯 (mmol/L)
  nonHdlC?: number // 非高密度脂蛋白胆固醇
  apoA1?: number // 载脂蛋白A1
  apoB?: number // 载脂蛋白B
  lpa?: number // 脂蛋白(a)
  
  // 其他相关指标
  alt?: number
  ast?: number
  ck?: number // 肌酸激酶
  creatinine?: number
  
  // 评估
  ldlCAchieved?: boolean // 是否达标
  tcLevel?: 'normal' | 'borderline' | 'high' | 'very_high'
  tgLevel?: 'normal' | 'borderline' | 'high' | 'very_high'
  
  laboratory?: string
  notes?: string
}

/** 生活方式干预记录 */
export interface LifestyleIntervention extends BaseEntity {
  recordId: number
  patientId: number
  startDate: string
  endDate?: string
  status: 'active' | 'completed' | 'discontinued'
  
  // 饮食管理
  diet?: {
    type: 'mediterranean' | 'dash' | 'low_fat' | 'low_carb' | 'custom'
    dailyCalories?: number
    fatIntake?: number // 脂肪摄入占比(%)
    saturatedFatIntake?: number // 饱和脂肪占比(%)
    cholesterolIntake?: number // 胆固醇摄入(mg/day)
    fiberIntake?: number // 膳食纤维(g/day)
    details?: string
  }
  
  // 运动管理
  exercise?: {
    type: string[]
    frequency: number // 每周次数
    duration: number // 每次时长(分钟)
    intensity: 'low' | 'moderate' | 'high'
    details?: string
  }
  
  // 体重管理
  weightManagement?: {
    currentWeight: number
    targetWeight: number
    bmi: number
    waistCircumference?: number
    weightLossGoal?: number // 减重目标(kg)
    progress?: string
  }
  
  // 戒烟
  smokingCessation?: {
    isSmoker: boolean
    cigarettesPerDay?: number
    quitDate?: string
    method?: string
    progress?: string
  }
  
  // 饮酒
  alcoholControl?: {
    currentIntake?: number // 当前饮酒量(g/week)
    targetIntake?: number
    progress?: string
  }
  
  assessments: LifestyleAssessment[]
  notes?: string
}

/** 生活方式评估 */
export interface LifestyleAssessment extends BaseEntity {
  assessmentDate: string
  dietScore?: number
  exerciseScore?: number
  overallScore?: number
  improvements?: string[]
  nextGoals?: string
  notes?: string
}

/** 血脂趋势数据 */
export interface LipidTrendData {
  dates: string[]
  tc: number[]
  ldlC: number[]
  hdlC: number[]
  tg: number[]
  ldlCAchievementRate?: number[]
}

/** 搜索参数 */
export interface HyperlipidemiaSearchParams extends PaginationParams, DateRangeParams {
  patientId?: number
  patientName?: string
  lipidType?: LipidType
  cvRiskCategory?: CVRiskCategory
  severity?: Severity
  riskLevel?: RiskLevel
  status?: DiseaseStatus
  ldlCAchieved?: boolean
  hasFollowUpDue?: boolean
}

// ==================== API接口 ====================

export const hyperlipidemiaApi = {
  // ========== 档案管理 ==========

  getRecords: (params?: HyperlipidemiaSearchParams) =>
    apiClient.get<PaginatedResponse<HyperlipidemiaRecord>>('/management/hyperlipidemia', { params }),

  getRecord: (id: number) =>
    apiClient.get<HyperlipidemiaRecord>(`/management/hyperlipidemia/${id}`),

  createRecord: (data: Omit<HyperlipidemiaRecord, 'id' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<HyperlipidemiaRecord>('/management/hyperlipidemia', data),

  updateRecord: (id: number, data: Partial<HyperlipidemiaRecord>) =>
    apiClient.put<HyperlipidemiaRecord>(`/management/hyperlipidemia/${id}`, data),

  deleteRecord: (id: number) =>
    apiClient.delete(`/management/hyperlipidemia/${id}`),

  getPatientRecord: (patientId: number) =>
    apiClient.get<HyperlipidemiaRecord>(`/management/hyperlipidemia/patient/${patientId}`),

  updateStatus: (id: number, status: DiseaseStatus) =>
    apiClient.patch(`/management/hyperlipidemia/${id}/status`, { status }),

  // ========== 血脂检测 ==========

  getLipidProfiles: (recordId: number, params?: PaginationParams & DateRangeParams) =>
    apiClient.get<PaginatedResponse<LipidProfileRecord>>(`/management/hyperlipidemia/${recordId}/lipid-profiles`, { params }),

  addLipidProfile: (recordId: number, data: Omit<LipidProfileRecord, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<LipidProfileRecord>(`/management/hyperlipidemia/${recordId}/lipid-profiles`, data),

  getLatestLipidProfile: (recordId: number) =>
    apiClient.get<LipidProfileRecord>(`/management/hyperlipidemia/${recordId}/lipid-profiles/latest`),

  getLipidTrend: (recordId: number, params?: { months?: number }) =>
    apiClient.get<LipidTrendData>(`/management/hyperlipidemia/${recordId}/lipid-profiles/trend`, { params }),

  /** 评估LDL-C达标情况 */
  assessLDLCAchievement: (ldlC: number, target: number): boolean => {
    return ldlC <= target
  },

  /** 评估血脂水平 */
  assessLipidLevel: (tc: number, ldlC: number, tg: number) => ({
    tcLevel: tc < 5.2 ? 'normal' : tc < 6.2 ? 'borderline' : tc < 7.2 ? 'high' : 'very_high',
    ldlCLevel: ldlC < 3.4 ? 'normal' : ldlC < 4.1 ? 'borderline' : ldlC < 4.9 ? 'high' : 'very_high',
    tgLevel: tg < 1.7 ? 'normal' : tg < 2.3 ? 'borderline' : tg < 5.6 ? 'high' : 'very_high'
  }),

  // ========== 生活方式干预 ==========

  getLifestyleIntervention: (recordId: number) =>
    apiClient.get<LifestyleIntervention>(`/management/hyperlipidemia/${recordId}/lifestyle`),

  saveLifestyleIntervention: (recordId: number, data: Omit<LifestyleIntervention, 'id' | 'recordId' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<LifestyleIntervention>(`/management/hyperlipidemia/${recordId}/lifestyle`, data),

  addLifestyleAssessment: (recordId: number, data: Omit<LifestyleAssessment, 'id' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post(`/management/hyperlipidemia/${recordId}/lifestyle/assessment`, data),

  getLifestyleProgress: (recordId: number, params?: { months?: number }) =>
    apiClient.get(`/management/hyperlipidemia/${recordId}/lifestyle/progress`, { params }),

  // ========== 用药管理 ==========

  getMedications: (recordId: number) =>
    apiClient.get<MedicationRecord[]>(`/management/hyperlipidemia/${recordId}/medications`),

  addMedication: (recordId: number, data: Omit<MedicationRecord, 'id' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<MedicationRecord>(`/management/hyperlipidemia/${recordId}/medications`, data),

  updateMedication: (recordId: number, medicationId: number, data: Partial<MedicationRecord>) =>
    apiClient.put<MedicationRecord>(`/management/hyperlipidemia/${recordId}/medications/${medicationId}`, data),

  deleteMedication: (recordId: number, medicationId: number) =>
    apiClient.delete(`/management/hyperlipidemia/${recordId}/medications/${medicationId}`),

  // ========== 随访管理 ==========

  getFollowUps: (recordId: number, params?: PaginationParams & DateRangeParams) =>
    apiClient.get<PaginatedResponse<FollowUpRecord>>(`/management/hyperlipidemia/${recordId}/follow-ups`, { params }),

  addFollowUp: (recordId: number, data: Omit<FollowUpRecord, 'id' | 'patientId' | 'diseaseType' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<FollowUpRecord>(`/management/hyperlipidemia/${recordId}/follow-ups`, data),

  getPendingFollowUps: (params?: PaginationParams) =>
    apiClient.get<PaginatedResponse<{ record: HyperlipidemiaRecord; followUp: FollowUpRecord }>>('/management/hyperlipidemia/follow-ups/pending', { params }),

  // ========== 检验结果 ==========

  getLabResults: (recordId: number, params?: DateRangeParams) =>
    apiClient.get<LabResult[]>(`/management/hyperlipidemia/${recordId}/lab-results`, { params }),

  addLabResult: (recordId: number, data: Omit<LabResult, 'id' | 'patientId' | 'createdAt' | 'updatedAt'>) =>
    apiClient.post<LabResult>(`/management/hyperlipidemia/${recordId}/lab-results`, data),

  // ========== 风险评估 ==========

  getRiskAssessment: (recordId: number) =>
    apiClient.get(`/management/hyperlipidemia/${recordId}/risk-assessment`),

  calculateCVRisk: (recordId: number) =>
    apiClient.post(`/management/hyperlipidemia/${recordId}/risk-assessment/calculate`),

  /** 根据风险分层确定LDL-C目标 */
  getLDLCTarget: (cvRiskCategory: CVRiskCategory): number => {
    const targets: Record<CVRiskCategory, number> = {
      'low': 4.9,
      'moderate': 3.4,
      'high': 2.6,
      'very_high': 1.8,
      'extreme_high': 1.4
    }
    return targets[cvRiskCategory]
  },

  // ========== 综合数据 ==========

  getPatientData: (patientId: number) =>
    apiClient.get(`/management/hyperlipidemia/patient/${patientId}/overview`),

  // ========== 统计 ==========

  getStatistics: (params?: DateRangeParams) =>
    apiClient.get('/management/hyperlipidemia/statistics', { params }),

  getAchievementRate: (params?: DateRangeParams) =>
    apiClient.get('/management/hyperlipidemia/achievement-rate', { params }),
}

export default hyperlipidemiaApi
