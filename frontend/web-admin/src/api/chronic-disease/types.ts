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

// ==================== CDR 集成相关 (V2) ====================

/** ICD 代码范围 */
export interface IcdRange {
  prefix: string
  codes: string[]
  description?: string
}

/** CDR 数据来源类型 */
export type CdrDataSource = 'diagnosis' | 'lab_report' | 'prescription' | 'exam_report' | 'inpatient'

/** CDR 数据绑定配置 */
export interface CdrDataBinding {
  source: CdrDataSource
  icdRanges?: IcdRange[]
  labItemCodes?: string[]
  drugCategories?: string[]
  examTypes?: string[]
  isPrimary?: boolean
}

/** 指标数据来源 */
export type IndicatorDataSource = 'lab' | 'exam' | 'calculated'

/** 阈值比较操作符 */
export type ThresholdOperator = '<' | '>' | '<=' | '>=' | '=='

/** 阈值告警级别 */
export type ThresholdLevel = 'warning' | 'critical'

/** 指标阈值配置 */
export interface IndicatorThreshold {
  level: ThresholdLevel
  operator: ThresholdOperator
  value: number
  message: string
}

/** 指标显示配置 */
export interface IndicatorDisplay {
  decimalPlaces: number
  showTrend: boolean
  chartType: 'line' | 'bar' | 'gauge' | 'none'
  unitPosition?: 'suffix' | 'prefix' | 'none'
}

/** 指标定义 (V2) */
export interface IndicatorDefinitionV2 {
  id: string
  name: string
  code: string
  description?: string
  dataSource: IndicatorDataSource
  labItemCode?: string
  unit?: string
  referenceRange: {
    min?: number
    max?: number
    type: 'normal' | 'critical' | 'target'
  }
  thresholds?: IndicatorThreshold[]
  display: IndicatorDisplay
}

/** 患者识别规则 */
export interface PatientIdentificationRules {
  primaryIcdRanges: string[]
  labCriteria?: Array<{
    itemCode: string
    operator: ThresholdOperator
    value: number
    description?: string
  }>
  minCriteriaCount: number
  matchLogic?: 'any' | 'all' | 'custom'
  exclusionIcdCodes?: string[]
  visitTypeRestriction?: ('outpatient' | 'inpatient')[]
}

/** 风险分层规则 */
export interface RiskStratificationRules {
  low: string[]
  medium: string[]
  high: string[]
}

/** 专病配置状态 (V2) */
export type DiseaseConfigStatus = 'DRAFT' | 'PUBLISHED' | 'ARCHIVED'

/** 专病配置 V2 (CDR驱动) */
export interface ChronicDiseaseConfigV2 {
  id: string
  name: string
  code: string
  description: string
  icon: string
  color: string

  // CDR 集成
  cdrBindings: CdrDataBinding[]
  indicators: IndicatorDefinitionV2[]
  patientIdentification: PatientIdentificationRules
  riskStratification?: RiskStratificationRules

  // 显示组件
  components: Array<{
    id: string
    componentId: string
    name: string
    props: Record<string, any>
    order: number
    visible: boolean
  }>

  // 关联指南
  linkedGuidelineIds?: string[]

  // 状态与版本
  status: DiseaseConfigStatus
  version: string
  createdAt: string
  updatedAt: string
  createdBy?: string
  updatedBy?: string
}

/** 指标值状态 */
export type IndicatorStatus = 'normal' | 'warning' | 'critical' | 'unknown'

/** 趋势方向 */
export type TrendDirection = 'up' | 'down' | 'stable' | 'unknown'

/** 单个指标值 */
export interface IndicatorValue {
  code: string
  name: string
  value: number | string
  date: string
  status: IndicatorStatus
  trend: TrendDirection
  unit?: string
  referenceRange?: {
    min?: number
    max?: number
  }
}

/** 患者专病记录 (从CDR派生) */
export interface PatientDiseaseRecordV2 {
  id: string
  empi: string
  diseaseId: string
  diseaseCode: string

  // 患者基本信息
  patientName: string
  gender: 'male' | 'female' | 'unknown'
  birthDate: string
  phone?: string
  idCard?: string

  // 专病相关数据
  diagnosisDate: string
  latestDiagnosis?: {
    diagnosisCode: string
    diagnosisName: string
    diagnosisDate: string
    department?: string
    doctor?: string
  }

  // 当前指标值
  currentIndicators: Record<string, IndicatorValue>

  // 风险等级
  riskLevel: 'low' | 'medium' | 'high'

  // 随访状态
  followUpStatus?: {
    lastFollowUpDate?: string
    nextFollowUpDate?: string
    complianceRate?: number
  }

  createdAt: string
  updatedAt: string
}

/** 科研汇总视图 */
export interface ResearchSummaryV2 {
  diseaseId: string
  period: {
    start: string
    end: string
  }

  // 人群统计
  population: {
    total: number
    newPatients: number
    byRiskLevel: Record<'low' | 'medium' | 'high', number>
    byAgeGroup: Record<string, number>
    byGender: {
      male: number
      female: number
      unknown: number
    }
  }

  // 指标统计
  indicatorStats: Record<string, {
    mean: number
    median: number
    stdDev: number
    min: number
    max: number
    abnormalRate: number
  }>

  // 趋势数据
  trends: {
    patientCount: Array<{ date: string; count: number }>
    indicatorAverages: Record<string, Array<{ date: string; value: number }>>
  }
}

/** 专病列表项 (V2) */
export interface DiseaseListItemV2 {
  id: string
  name: string
  code: string
  icon: string
  color: string
  description: string
  status: DiseaseConfigStatus
  patientCount: number
  riskDistribution: Record<'low' | 'medium' | 'high', number>
  keyIndicators: string[]
}

/** 仪表盘数据 */
export interface DiseaseDashboardDataV2 {
  config: ChronicDiseaseConfigV2
  statistics: {
    totalPatients: number
    newPatientsThisMonth: number
    highRiskCount: number
    pendingFollowUp: number
  }
  indicatorSummary: Record<string, {
    average: number
    abnormalRate: number
    trend: TrendDirection
  }>
  recentTrends: Array<{ date: string; value: number }>
}

/** 患者历史数据 */
export interface PatientHistory {
  diagnoses: Array<{
    date: string
    diagnosis: string
    hospital?: string
    doctor?: string
  }>
  medications: Array<{
    name: string
    dosage: string
    frequency: string
    startDate: string
    endDate?: string
  }>
  labResults: Array<{
    date: string
    testName: string
    value: string
    unit?: string
    isAbnormal: boolean
  }>
  visits: Array<{
    date: string
    type: "outpatient" | "inpatient" | "emergency"
    department?: string
    doctor?: string
  }>
  surgeries: Array<{
    date: string
    name: string
    type?: string
  }>
  vitalSigns: Array<{
    date: string
    bloodPressure?: { systolic: number; diastolic: number }
    heartRate?: number
    temperature?: number
    respiratoryRate?: number
    weight?: number
    bloodGlucose?: number
  }>
  allergies?: string[]
  familyHistory?: Array<{
    relation: string
    condition: string
  }>
}

/** 指标趋势数据 */
export interface IndicatorTrend {
  code: string
  name: string
  unit?: string
  data: Array<{
    date: string
    value: number
    status?: IndicatorStatus
  }>
  referenceRange?: {
    min?: number
    max?: number
  }
  trend: TrendDirection
  statistics?: {
    min: number
    max: number
    average: number
    count: number
  }
  latestValue?: number
  latestDate?: string
}


/** 指标趋势数据 (别名) */
export type IndicatorTrendData = IndicatorTrend

