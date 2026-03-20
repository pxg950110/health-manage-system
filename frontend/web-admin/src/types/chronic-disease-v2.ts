/**
 * 专病管理系统 V2 - TypeScript 类型定义
 * 基于 CDR 数据驱动的专病配置
 */

import type { CdrDiagnosis } from '@/api/cdr'

// ==================== CDR 数据绑定配置 ====================

/** CDR 数据来源类型 */
export type CdrDataSource = 'diagnosis' | 'lab_report' | 'prescription' | 'exam_report' | 'inpatient'

/** ICD 代码范围 */
export interface IcdRange {
  /** ICD前缀（如 J40, J41） */
  prefix: string
  /** 完整ICD代码列表 */
  codes: string[]
  /** 描述 */
  description?: string
}

/** CDR 数据绑定配置 */
export interface CdrDataBinding {
  /** 数据来源类型 */
  source: CdrDataSource

  /** 诊断：ICD代码范围 */
  icdRanges?: IcdRange[]

  /** 检验：监测的项目代码 */
  labItemCodes?: string[]

  /** 处方：药物类别 */
  drugCategories?: string[]

  /** 检查：检查类型 */
  examTypes?: string[]

  /** 是否为主要数据源 */
  isPrimary?: boolean
}

// ==================== 指标定义 ====================

/** 指标数据来源 */
export type IndicatorDataSource = 'lab' | 'exam' | 'calculated'

/** 阈值比较操作符 */
export type ThresholdOperator = '<' | '>' | '<=' | '>=' | '=='

/** 阈值告警级别 */
export type ThresholdLevel = 'warning' | 'critical'

/** 参考范围类型 */
export type ReferenceRangeType = 'normal' | 'critical' | 'target'

/** 指标阈值配置 */
export interface IndicatorThreshold {
  /** 告警级别 */
  level: ThresholdLevel
  /** 比较操作符 */
  operator: ThresholdOperator
  /** 阈值 */
  value: number
  /** 提示消息 */
  message: string
}

/** 参考范围配置 */
export interface ReferenceRange {
  /** 最小值 */
  min?: number
  /** 最大值 */
  max?: number
  /** 范围类型 */
  type: ReferenceRangeType
}

/** 指标显示配置 */
export interface IndicatorDisplay {
  /** 小数位数 */
  decimalPlaces: number
  /** 显示趋势 */
  showTrend: boolean
  /** 图表类型 */
  chartType: 'line' | 'bar' | 'gauge' | 'none'
  /** 单位显示位置 */
  unitPosition?: 'suffix' | 'prefix' | 'none'
}

/** 指标定义 */
export interface IndicatorDefinition {
  /** 指标ID */
  id: string
  /** 指标名称 */
  name: string
  /** 指标代码 */
  code: string
  /** 描述 */
  description?: string

  /** 数据来源 */
  dataSource: IndicatorDataSource

  /** 检验项目代码（当 dataSource 为 lab 时） */
  labItemCode?: string

  /** 计算公式（当 dataSource 为 calculated 时） */
  calculationFormula?: string

  /** 单位 */
  unit?: string

  /** 参考范围 */
  referenceRange: ReferenceRange

  /** 告警阈值 */
  thresholds?: IndicatorThreshold[]

  /** 显示配置 */
  display: IndicatorDisplay

  /** 是否为关键指标 */
  isKeyIndicator?: boolean

  /** 排序 */
  order?: number
}

// ==================== 患者识别规则 ====================

/** 检验标准条件 */
export interface LabCriteria {
  /** 检验项目代码 */
  itemCode: string
  /** 比较操作符 */
  operator: '>' | '<' | '>=' | '<='
  /** 比较值 */
  value: number
  /** 描述 */
  description?: string
}

/** 患者识别规则 */
export interface PatientIdentificationRules {
  /** 主要：基于ICD诊断范围 */
  primaryIcdRanges: string[]

  /** 次要：基于检验值标准 */
  labCriteria?: LabCriteria[]

  /** 最少满足条件数 */
  minCriteriaCount: number

  /** 排除条件（ICD代码） */
  exclusionIcdCodes?: string[]

  /** 诊断类型限制（门诊/住院） */
  visitTypeRestriction?: ('outpatient' | 'inpatient')[]
}

// ==================== 风险分层规则 ====================

/** 风险等级 */
export type RiskLevel = 'low' | 'medium' | 'high'

/** 风险分层规则 */
export interface RiskStratificationRules {
  /** 低风险条件（表达式） */
  low: string[]
  /** 中风险条件（表达式） */
  medium: string[]
  /** 高风险条件（表达式） */
  high: string[]
  /** 默认风险等级 */
  defaultLevel?: RiskLevel
}

// ==================== 专病配置 V2 ====================

/** 专病配置状态 */
export type DiseaseConfigStatus = 'draft' | 'published' | 'archived'

/** 专病配置 V2 */
export interface ChronicDiseaseConfigV2 {
  /** 配置ID */
  id: string
  /** 专病名称 */
  name: string
  /** 专病代码（唯一标识） */
  code: string
  /** 描述 */
  description: string
  /** 图标 */
  icon: string
  /** 主题色 */
  color: string

  /** CDR 数据绑定 */
  cdrBindings: CdrDataBinding[]

  /** 指标定义 */
  indicators: IndicatorDefinition[]

  /** 患者识别规则 */
  patientIdentification: PatientIdentificationRules

  /** 风险分层规则 */
  riskStratification?: RiskStratificationRules

  /** 显示组件 */
  components: ComponentInstance[]

  /** 状态 */
  status: DiseaseConfigStatus
  /** 版本号 */
  version: string

  /** 创建时间 */
  createdAt: Date | string
  /** 更新时间 */
  updatedAt: Date | string
  /** 创建人 */
  createdBy?: string
  /** 更新人 */
  updatedBy?: string
}

/** 专病配置创建/更新请求 */
export interface ChronicDiseaseConfigV2Request {
  name: string
  code: string
  description: string
  icon: string
  color: string
  cdrBindings: CdrDataBinding[]
  indicators: IndicatorDefinition[]
  patientIdentification: PatientIdentificationRules
  riskStratification?: RiskStratificationRules
  components: ComponentInstance[]
  status: DiseaseConfigStatus
}

// ==================== 患者专病记录 ====================

/** 指标值状态 */
export type IndicatorStatus = 'normal' | 'warning' | 'critical' | 'unknown'

/** 趋势方向 */
export type TrendDirection = 'up' | 'down' | 'stable' | 'unknown'

/** 单个指标值 */
export interface IndicatorValue {
  /** 指标代码 */
  code: string
  /** 指标名称 */
  name: string
  /** 当前值 */
  value: number | string
  /** 单位 */
  unit?: string
  /** 测量日期 */
  date: string
  /** 状态 */
  status: IndicatorStatus
  /** 趋势方向 */
  trend: TrendDirection
  /** 参考范围 */
  referenceRange?: {
    min?: number
    max?: number
  }
  /** 是否异常 */
  isAbnormal?: boolean
}

/** 患者专病记录（从CDR派生） */
export interface PatientDiseaseRecord {
  /** 记录ID */
  id: string
  /** EMPI（企业级患者主索引） */
  empi: string
  /** 专病配置ID */
  diseaseId: string
  /** 专病代码 */
  diseaseCode: string

  /** 患者姓名 */
  patientName: string
  /** 性别 */
  gender: 'male' | 'female' | 'unknown'
  /** 出生日期 */
  birthDate: string
  /** 手机号 */
  phone?: string
  /** 身份证号 */
  idCard?: string

  /** 首次诊断日期 */
  diagnosisDate: string
  /** 最近诊断记录 */
  latestDiagnosis?: CdrDiagnosis

  /** 当前指标值（从CDR计算） */
  currentIndicators: Record<string, IndicatorValue>

  /** 风险等级 */
  riskLevel: RiskLevel

  /** 随访状态 */
  followUpStatus?: {
    /** 最近随访日期 */
    lastFollowUpDate?: string
    /** 下次随访日期 */
    nextFollowUpDate?: string
    /** 随访依从率 */
    complianceRate?: number
  }

  /** 创建时间 */
  createdAt: string
  /** 更新时间 */
  updatedAt: string
}

// ==================== 科研汇总 ====================

/** 指标统计 */
export interface IndicatorStatistics {
  /** 均值 */
  mean: number
  /** 中位数 */
  median: number
  /** 标准差 */
  stdDev: number
  /** 最小值 */
  min: number
  /** 最大值 */
  max: number
  /** 异常率 */
  abnormalRate: number
  /** 样本数 */
  sampleCount: number
}

/** 时间序列数据点 */
export interface TimeSeriesDataPoint {
  /** 日期 */
  date: string
  /** 值 */
  value: number
}

/** 科研汇总视图 */
export interface ResearchSummary {
  /** 专病ID */
  diseaseId: string
  /** 统计周期 */
  period: {
    start: string
    end: string
  }

  /** 人群统计 */
  population: {
    /** 总患者数 */
    total: number
    /** 新增患者数 */
    newPatients: number
    /** 按风险等级分布 */
    byRiskLevel: Record<RiskLevel, number>
    /** 按年龄组分布 */
    byAgeGroup: Record<string, number>
    /** 按性别分布 */
    byGender: {
      male: number
      female: number
      unknown: number
    }
  }

  /** 指标统计 */
  indicatorStats: Record<string, IndicatorStatistics>

  /** 趋势数据 */
  trends: {
    /** 患者数量趋势 */
    patientCount: TimeSeriesDataPoint[]
    /** 指标均值趋势 */
    indicatorAverages: Record<string, TimeSeriesDataPoint[]>
  }
}

// ==================== API 请求/响应类型 ====================

/** 分页参数 */
export interface PaginationParams {
  page: number
  pageSize: number
  keyword?: string
  status?: DiseaseConfigStatus | 'all'
}

/** 分页响应 */
export interface PaginationResponse<T> {
  list: T[]
  total: number
  page: number
  pageSize: number
}

/** 患者列表参数 */
export interface PatientListParams {
  diseaseId: string
  page?: number
  pageSize?: number
  riskLevel?: RiskLevel
  keyword?: string
  indicatorCode?: string
  indicatorStatus?: IndicatorStatus
}

/** 科研汇总参数 */
export interface ResearchSummaryParams {
  diseaseId: string
  startDate: string
  endDate: string
  indicatorCodes?: string[]
}

// ==================== 工具类型 ====================

/** 从现有类型导入 */
export interface ComponentInstance {
  id: string
  componentId: string
  name: string
  props: Record<string, any>
  order: number
  visible: boolean
}

/** 专病列表项（用于列表展示） */
export interface DiseaseListItem {
  id: string
  name: string
  code: string
  icon: string
  color: string
  description: string
  status: DiseaseConfigStatus
  /** 患者数量（从CDR统计） */
  patientCount: number
  /** 风险分布 */
  riskDistribution: Record<RiskLevel, number>
  /** 关键指标 */
  keyIndicators: string[]
}

/** 专病仪表盘数据 */
export interface DiseaseDashboardData {
  /** 专病配置 */
  config: ChronicDiseaseConfigV2
  /** 统计概览 */
  statistics: {
    totalPatients: number
    newPatientsThisMonth: number
    highRiskCount: number
    pendingFollowUp: number
  }
  /** 指标汇总 */
  indicatorSummary: Record<string, {
    average: number
    abnormalRate: number
    trend: TrendDirection
  }>
  /** 近期趋势 */
  recentTrends: TimeSeriesDataPoint[]
}
