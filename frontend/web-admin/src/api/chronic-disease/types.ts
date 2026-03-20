/**
 * 慢性病管理通用类型定义
 */

// ==================== 基础类型 ====================

/** 严重程度 */
export type Severity = 'mild' | 'moderate' | 'severe' | 'critical'

/** 风险等级 */
export type RiskLevel = 'low' | 'medium' | 'high' | 'very_high'

/** 状态 */
export type DiseaseStatus = 'active' | 'stable' | 'controlled' | 'worsening' | 'resolved' | 'in_remission'

/** 性别 */
export type Gender = 'male' | 'female' | 'other'

/** 分页参数 */
export interface PaginationParams {
  page?: number
  size?: number
  sort?: string
  order?: 'asc' | 'desc'
}

/** 分页响应 */
export interface PaginatedResponse<T> {
  content: T[]
  totalElements: number
  totalPages: number
  size: number
  number: number
  first: boolean
  last: boolean
}

/** 日期范围参数 */
export interface DateRangeParams {
  startDate?: string
  endDate?: string
}

/** 基础实体 */
export interface BaseEntity {
  id?: number
  createdAt?: string
  updatedAt?: string
}

/** 患者基础信息 */
export interface PatientBasicInfo {
  patientId: number
  patientName: string
  patientNo?: string
  age?: number
  gender?: Gender
  phone?: string
}

// ==================== 专病档案基础 ====================

/** 专病档案基础接口 */
export interface ChronicDiseaseRecord extends BaseEntity {
  patientId: number
  patientName?: string
  patientNo?: string
  diseaseType: string
  diagnosisDate: string
  diagnosisHospital?: string
  diagnosisDoctor?: string
  icdCode?: string
  severity?: Severity
  riskLevel?: RiskLevel
  stage?: string
  status: DiseaseStatus
  complications?: string[]
  managementPlan?: string
  targetValues?: Record<string, any>
  followUpFrequency?: number
  nextFollowUp?: string
  lastAssessmentDate?: string
  notes?: string
}

// ==================== 评估相关 ====================

/** 评估记录基础 */
export interface AssessmentRecord extends BaseEntity {
  recordId: number
  patientId: number
  assessmentType: string
  assessmentDate: string
  assessorId?: number
  assessorName?: string
  totalScore?: number
  riskLevel?: RiskLevel
  recommendations?: string
  notes?: string
}

/** 评估项 */
export interface AssessmentItem {
  code: string
  name: string
  description?: string
  score?: number
  maxScore?: number
  weight?: number
  result?: string
  isAbnormal?: boolean
}

// ==================== 指标监测 ====================

/** 指标记录基础 */
export interface IndicatorRecord extends BaseEntity {
  recordId: number
  patientId: number
  indicatorCode: string
  indicatorName: string
  indicatorValue: number | string
  unit?: string
  measureDate: string
  measureMethod?: string
  isAbnormal?: boolean
  referenceRange?: string
  targetRange?: string
  trend?: 'up' | 'down' | 'stable'
  notes?: string
}

/** 指标定义 */
export interface IndicatorDefinition {
  code: string
  name: string
  unit: string
  referenceRange: string
  targetRange?: string
  abnormalLow?: number
  abnormalHigh?: number
  description?: string
  category?: string
}

// ==================== 用药相关 ====================

/** 用药记录 */
export interface MedicationRecord extends BaseEntity {
  patientId: number
  medicationName: string
  genericName?: string
  dosage: string
  frequency: string
  route?: string // 给药途径
  startDate: string
  endDate?: string
  duration?: number // 用药天数
  prescriber?: string
  indication?: string
  adverseReactions?: string[]
  compliance?: 'excellent' | 'good' | 'fair' | 'poor'
  notes?: string
}

// ==================== 随访相关 ====================

/** 随访记录 */
export interface FollowUpRecord extends BaseEntity {
  patientId: number
  diseaseType: string
  followUpDate: string
  followUpType: 'routine' | 'urgent' | 'phone' | 'home_visit' | 'outpatient'
  followUpMethod?: string
  status: 'scheduled' | 'completed' | 'missed' | 'cancelled'
  symptoms?: string[]
  vitalSigns?: VitalSigns
  assessmentResults?: any
  medicationChanges?: string
  lifestyleAdvice?: string
  nextFollowUpDate?: string
  followUpBy?: string
  notes?: string
}

/** 生命体征 */
export interface VitalSigns {
  bloodPressureSystolic?: number
  bloodPressureDiastolic?: number
  heartRate?: number
  respiratoryRate?: number
  temperature?: number
  weight?: number
  height?: number
  bmi?: number
  bloodGlucose?: number
  spo2?: number // 血氧饱和度
}

// ==================== 检查检验 ====================

/** 检验结果 */
export interface LabResult extends BaseEntity {
  patientId: number
  testDate: string
  testType: string
  testName: string
  testCode?: string
  result: string | number
  unit?: string
  referenceRange?: string
  isAbnormal?: boolean
  abnormalFlag?: 'low' | 'high' | 'critical'
  laboratory?: string
  reportNo?: string
  notes?: string
}

/** 影像检查 */
export interface ImagingResult extends BaseEntity {
  patientId: number
  examDate: string
  examType: string
  examPart: string
  findings: string
  impression?: string
  reportDoctor?: string
  reportDate?: string
  imageUrls?: string[]
  reportUrl?: string
  notes?: string
}

// ==================== 统计相关 ====================

/** 统计数据 */
export interface DiseaseStatistics {
  total: number
  active: number
  stable: number
  controlled: number
  worsening: number
  newCases: number // 新增病例
  pendingFollowUp: number
  highRisk: number
  bySeverity: Record<Severity, number>
  byRiskLevel: Record<RiskLevel, number>
  byAgeGroup: Record<string, number>
  byGender: Record<Gender, number>
  trend?: TrendData
}

/** 趋势数据 */
export interface TrendData {
  dates: string[]
  values: number[]
  trend: 'increasing' | 'decreasing' | 'stable'
  changeRate?: number
}

// ==================== 验证相关 ====================

/** 验证错误 */
export interface ValidationError {
  field: string
  message: string
  code?: string
}

/** 验证结果 */
export interface ValidationResult {
  isValid: boolean
  errors: ValidationError[]
}

// ==================== API响应 ====================

/** API响应包装 */
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
  timestamp: number
}

/** 操作结果 */
export interface OperationResult {
  success: boolean
  message?: string
  data?: any
  errors?: ValidationError[]
}
