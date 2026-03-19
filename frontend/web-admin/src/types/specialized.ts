/**
 * 专病管理相关类型定义
 */

/**
 * 组件类型枚举
 */
export enum ComponentType {
  /** 通用组件 - 适用于所有疾病 */
  COMMON = 'common',
  /** 专病组件 - 仅适用于特定疾病 */
  SPECIALIZED = 'specialized',
  /** 组合组件 - 综合展示多个维度的信息 */
  COMPOSITE = 'composite'
}

/**
 * 组件配置接口
 */
export interface ComponentConfig {
  /** 组件唯一标识 */
  component_code: string
  /** 组件显示名称 */
  component_name: string
  /** Vue组件对象 */
  component: any
  /** 组件属性 */
  props?: Record<string, any>
  /** 适用疾病列表，为空表示适用于所有疾病 */
  diseases?: string[]
  /** 组件类型 */
  type: ComponentType
  /** 组件图标（可选） */
  icon?: string
  /** 组件描述（可选） */
  description?: string
  /** 排序权重，越小越靠前 */
  order?: number
  /** 是否启用 */
  enabled?: boolean
}

/**
 * 疾病信息接口
 */
export interface DiseaseInfo {
  /** 疾病代码 */
  code: string
  /** 疾病名称 */
  name: string
  /** ICD代码 */
  icdCode?: string
  /** 疾病描述 */
  description?: string
  /** 疾病分类 */
  category?: string
  /** 是否启用 */
  enabled?: boolean
}

/**
 * 专病档案记录接口
 */
export interface SpecialDiseaseRecord {
  /** 记录ID */
  id: number
  /** 患者ID */
  patientId: number
  /** 疾病代码 */
  diseaseCode: string
  /** 疾病名称 */
  diseaseName: string
  /** ICD代码 */
  icdCode?: string
  /** 严重程度 */
  severity: 'mild' | 'moderate' | 'severe'
  /** 分期 */
  stage?: string
  /** 风险等级 */
  riskLevel: 'low' | 'medium' | 'high' | 'very_high'
  /** 诊断日期 */
  diagnosisDate?: string
  /** 诊断医院 */
  diagnosisHospital?: string
  /** 诊断医生 */
  diagnosisDoctor?: string
  /** 最后评估日期 */
  lastAssessmentDate?: string
  /** 评估分数 */
  assessmentScore?: number
  /** 下次随访日期 */
  nextFollowUp?: string
  /** 随访频率（天） */
  followUpFrequency?: number
  /** 并发症列表 */
  complications?: string[]
  /** 创建时间 */
  createdAt: string
  /** 更新时间 */
  updatedAt: string
}

/**
 * 疾病类型定义接口
 */
export interface SpecialDiseaseType {
  /** 疾病ID */
  id: number
  /** 疾病代码 */
  code: string
  /** 疾病名称 */
  name: string
  /** ICD代码 */
  icdCode?: string
  /** 疾病描述 */
  description?: string
  /** 核心指标 */
  coreIndicators?: IndicatorDefinition[]
  /** 标准治疗方案 */
  standardTreatments?: string[]
  /** 随访计划 */
  followUpPlan?: FollowUpPlan
  /** 创建时间 */
  createdAt: string
  /** 更新时间 */
  updatedAt: string
}

/**
 * 指标定义接口
 */
export interface IndicatorDefinition {
  /** 指标代码 */
  code: string
  /** 指标名称 */
  name: string
  /** 单位 */
  unit?: string
  /** 正常范围 */
  normalRange?: {
    min: number
    max: number
  }
  /** 测量方法 */
  measureMethod?: string[]
  /** 指标说明 */
  description?: string
  /** 是否必填 */
  required?: boolean
}

/**
 * 随访计划接口
 */
export interface FollowUpPlan {
  /** 随访频率（天） */
  frequency: number
  /** 随访项目 */
  items: FollowUpItem[]
  /** 提醒规则 */
  reminderRules?: ReminderRule[]
}

/**
 * 随访项目接口
 */
export interface FollowUpItem {
  /** 项目代码 */
  code: string
  /** 项目名称 */
  name: string
  /** 项目类型 */
  type: 'checkup' | 'questionnaire' | 'consultation'
  /** 项目描述 */
  description?: string
  /** 是否必做 */
  required?: boolean
}

/**
 * 提醒规则接口
 */
export interface ReminderRule {
  /** 提前天数 */
  daysBefore: number
  /** 提醒方式 */
  method: 'sms' | 'email' | 'app' | 'phone'
  /** 提醒内容 */
  content: string
}

/**
 * 专病评估记录接口
 */
export interface SpecialDiseaseAssessment {
  /** 评估ID */
  id: number
  /** 档案ID */
  recordId: number
  /** 评估类型 */
  assessmentType: string
  /** 评估分数 */
  score: number
  /** 评估等级 */
  grade: string
  /** 评估详情 */
  details?: Record<string, any>
  /** 评估日期 */
  assessmentDate: string
  /** 评估医生 */
  doctorName?: string
  /** 备注 */
  notes?: string
  /** 创建时间 */
  createdAt: string
}

/**
 * 专病指标记录接口
 */
export interface SpecialDiseaseIndicator {
  /** 指标ID */
  id: number
  /** 档案ID */
  recordId: number
  /** 指标代码 */
  indicatorCode: string
  /** 指标名称 */
  indicatorName: string
  /** 指标值 */
  indicatorValue: number
  /** 单位 */
  unit?: string
  /** 测量日期 */
  measureDate: string
  /** 测量方法 */
  measureMethod?: string
  /** 是否异常 */
  isAbnormal?: boolean
  /** 备注 */
  notes?: string
  /** 创建时间 */
  createdAt: string
}

/**
 * 组件注册统计信息接口
 */
export interface RegistryStats {
  /** 总组件数 */
  total: number
  /** 通用组件数 */
  common: number
  /** 专病组件数 */
  specialized: number
  /** 组合组件数 */
  composite: number
  /** 已启用数 */
  enabled: number
  /** 已禁用数 */
  disabled: number
}

/**
 * 查询参数接口
 */
export interface ComponentQueryParams {
  /** 疾病代码 */
  diseaseCode?: string
  /** 组件类型 */
  type?: ComponentType
  /** 是否包含禁用的组件 */
  includeDisabled?: boolean
}
