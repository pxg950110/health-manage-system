/**
 * 慢阻肺(COPD) API 接口
 * 基于中国慢阻肺诊治指南(2024)
 */
import apiClient from './client'

// ==================== 类型定义 ====================

/** 肺功能检查记录 */
export interface LungFunctionRecord {
  id?: number
  patientId: number
  testDate: string
  fev1: number // FEV1实测值(L)
  fev1Predicted: number // FEV1预计值(L)
  fev1Percent: number // FEV1占预计值百分比(%)
  fvc: number // FVC实测值(L)
  fvcPredicted: number // FVC预计值(L)
  fvcPercent: number // FVC占预计值百分比(%)
  fev1FvcRatio: number // FEV1/FVC比值(%)
  goldStage: 'GOLD_I' | 'GOLD_II' | 'GOLD_III' | 'GOLD_IV' // GOLD分级
  mmrcScore?: number // mMRC评分(0-4)
  catScore?: number // CAT评分(0-40)
  exacerbationRisk?: 'LOW' | 'HIGH' // 急性加重风险
  notes?: string
  createdAt?: string
  updatedAt?: string
}

/** 急性加重事件记录 */
export interface ExacerbationRecord {
  id?: number
  patientId: number
  eventDate: string
  severity: 'MILD' | 'MODERATE' | 'SEVERE' // 轻度/中度/重度
  symptoms: string[] // 症状列表
  triggers: string[] // 诱因列表
  treatment: string // 治疗方案
  medications?: MedicationRecord[] // 用药记录
  hospitalization?: boolean // 是否住院
  hospitalDays?: number // 住院天数
  outcome?: string // 转归
  preventionMeasures?: string[] // 预防措施
  notes?: string
  createdAt?: string
  updatedAt?: string
}

/** 用药记录 */
export interface MedicationRecord {
  name: string
  dosage: string
  frequency: string
  duration?: number // 用药天数
}

/** 呼吸康复方案 */
export interface RespiratoryRehabPlan {
  id?: number
  patientId: number
  startDate: string
  endDate?: string
  status: 'ACTIVE' | 'COMPLETED' | 'DISCONTINUED'
  
  // 运动训练
  exerciseTraining: {
    frequency: number // 每周次数
    duration: number // 每次时长(分钟)
    types: string[] // 运动类型
    intensity: 'LOW' | 'MODERATE' | 'HIGH'
    details?: string
  }
  
  // 呼吸训练
  breathingTraining: {
    pursedLip: boolean // 缩唇呼吸
    diaphragmatic: boolean // 腹式呼吸
    frequency: number // 每日次数
    duration: number // 每次时长(分钟)
    details?: string
  }
  
  // 营养支持
  nutritionSupport: {
    targetWeight?: number
    calorieIntake?: number // 每日热量(kcal)
    proteinIntake?: number // 每日蛋白质(g)
    supplements?: string[]
    dietaryAdvice?: string
  }
  
  // 戒烟干预
  smokingCessation: {
    isSmoker: boolean
    cigarettesPerDay?: number
    smokingYears?: number
    quitDate?: string
    cessationMethod?: string
    nicotineReplacement?: boolean
    counselingFrequency?: string
  }
  
  // 康复效果评估
  assessments: RehabAssessment[]
  
  notes?: string
  createdAt?: string
  updatedAt?: string
}

/** 康复效果评估 */
export interface RehabAssessment {
  id?: number
  assessmentDate: string
  sixMinuteWalkDistance?: number // 6分钟步行距离(m)
  dyspneaScore?: number // 呼吸困难评分
  qualityOfLifeScore?: number // 生活质量评分
  exerciseCapacity?: string // 运动能力评估
  improvement?: string // 改善情况
  nextGoals?: string // 下一步目标
  notes?: string
}

/** COPD患者综合数据 */
export interface COPDPatientData {
  patientId: number
  patientName: string
  age: number
  gender: string
  diagnosisDate: string
  goldStage: string
  currentStatus: 'STABLE' | 'EXACERBATION' | 'RECOVERY'
  lungFunctionRecords: LungFunctionRecord[]
  exacerbationRecords: ExacerbationRecord[]
  rehabPlan?: RespiratoryRehabPlan
  riskFactors: string[]
  medications: MedicationRecord[]
}

// ==================== API 接口 ====================

export const copdApi = {
  // ========== 肺功能监测 ==========
  
  /** 获取患者肺功能记录列表 */
  getLungFunctionRecords: (patientId: number, params?: {
    startDate?: string
    endDate?: string
    page?: number
    size?: number
  }) => apiClient.get(`/api/management/copd/${patientId}/lung-function`, { params }),
  
  /** 添加肺功能检查记录 */
  addLungFunctionRecord: (patientId: number, data: Omit<LungFunctionRecord, 'id' | 'patientId'>) => 
    apiClient.post(`/api/management/copd/${patientId}/lung-function`, data),
  
  /** 更新肺功能检查记录 */
  updateLungFunctionRecord: (patientId: number, recordId: number, data: Partial<LungFunctionRecord>) => 
    apiClient.put(`/api/management/copd/${patientId}/lung-function/${recordId}`, data),
  
  /** 删除肺功能检查记录 */
  deleteLungFunctionRecord: (patientId: number, recordId: number) => 
    apiClient.delete(`/api/management/copd/${patientId}/lung-function/${recordId}`),
  
  /** 获取肺功能趋势数据 */
  getLungFunctionTrend: (patientId: number, params?: {
    months?: number // 最近几个月
  }) => apiClient.get(`/api/management/copd/${patientId}/lung-function/trend`, { params }),
  
  /** 计算GOLD分级 */
  calculateGoldStage: (fev1Percent: number): 'GOLD_I' | 'GOLD_II' | 'GOLD_III' | 'GOLD_IV' => {
    if (fev1Percent >= 80) return 'GOLD_I'
    if (fev1Percent >= 50) return 'GOLD_II'
    if (fev1Percent >= 30) return 'GOLD_III'
    return 'GOLD_IV'
  },
  
  // ========== 急性加重评估 ==========
  
  /** 获取患者急性加重记录列表 */
  getExacerbationRecords: (patientId: number, params?: {
    startDate?: string
    endDate?: string
    severity?: string
    page?: number
    size?: number
  }) => apiClient.get(`/api/management/copd/${patientId}/exacerbation`, { params }),
  
  /** 添加急性加重记录 */
  addExacerbationRecord: (patientId: number, data: Omit<ExacerbationRecord, 'id' | 'patientId'>) => 
    apiClient.post(`/api/management/copd/${patientId}/exacerbation`, data),
  
  /** 更新急性加重记录 */
  updateExacerbationRecord: (patientId: number, recordId: number, data: Partial<ExacerbationRecord>) => 
    apiClient.put(`/api/management/copd/${patientId}/exacerbation/${recordId}`, data),
  
  /** 删除急性加重记录 */
  deleteExacerbationRecord: (patientId: number, recordId: number) => 
    apiClient.delete(`/api/management/copd/${patientId}/exacerbation/${recordId}`),
  
  /** 获取急性加重统计数据 */
  getExacerbationStats: (patientId: number, params?: {
    year?: number
  }) => apiClient.get(`/api/management/copd/${patientId}/exacerbation/stats`, { params }),
  
  // ========== 呼吸康复方案 ==========
  
  /** 获取患者康复方案 */
  getRehabPlan: (patientId: number) => 
    apiClient.get(`/api/management/copd/${patientId}/rehab`),
  
  /** 创建/更新康复方案 */
  saveRehabPlan: (patientId: number, data: Omit<RespiratoryRehabPlan, 'id' | 'patientId'>) => 
    apiClient.post(`/api/management/copd/${patientId}/rehab`, data),
  
  /** 添加康复评估记录 */
  addRehabAssessment: (patientId: number, data: Omit<RehabAssessment, 'id'>) => 
    apiClient.post(`/api/management/copd/${patientId}/rehab/assessment`, data),
  
  /** 更新康复评估记录 */
  updateRehabAssessment: (patientId: number, assessmentId: number, data: Partial<RehabAssessment>) => 
    apiClient.put(`/api/management/copd/${patientId}/rehab/assessment/${assessmentId}`, data),
  
  /** 获取康复效果趋势 */
  getRehabProgress: (patientId: number, params?: {
    months?: number
  }) => apiClient.get(`/api/management/copd/${patientId}/rehab/progress`, { params }),
  
  // ========== 综合数据 ==========
  
  /** 获取患者COPD综合数据 */
  getPatientCOPDData: (patientId: number) => 
    apiClient.get(`/api/management/copd/${patientId}/overview`),
  
  /** 获取COPD风险评估 */
  getRiskAssessment: (patientId: number) => 
    apiClient.get(`/api/management/copd/${patientId}/risk-assessment`),
}

export default copdApi
