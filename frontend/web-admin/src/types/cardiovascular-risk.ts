/**
 * 心血管风险评估类型定义
 * 基于《中国心血管病预防指南》
 */

/**
 * 风险因素数据接口
 */
export interface RiskFactors {
  /** 年龄（岁） */
  age: number
  /** 性别 */
  gender: 'male' | 'female'
  /** 是否吸烟 */
  smoking: boolean
  /** 是否患有糖尿病 */
  diabetes: boolean
  /** 总胆固醇（mmol/L） */
  totalCholesterol: number
  /** HDL胆固醇（mmol/L） */
  hdlCholesterol: number
  /** 收缩压（mmHg） */
  systolicPressure: number
  /** 是否已患心血管疾病 */
  hasCVD?: boolean
}

/**
 * 风险评估结果接口
 */
export interface RiskAssessment {
  /** 风险评分 */
  riskScore: number
  /** 风险等级 */
  riskLevel: RiskLevel
  /** 10年心血管风险（%） */
  tenYearRisk: number
  /** 风险因素分析 */
  riskFactors: RiskFactorAnalysis[]
  /** 干预建议 */
  recommendations: Recommendation[]
}

/**
 * 风险等级枚举
 */
export enum RiskLevel {
  /** 低危 */
  LOW = 'low',
  /** 中危 */
  MODERATE = 'moderate',
  /** 高危 */
  HIGH = 'high',
  /** 很高危 */
  VERY_HIGH = 'very_high'
}

/**
 * 风险等级中文映射
 */
export const RiskLevelLabels: Record<RiskLevel, string> = {
  [RiskLevel.LOW]: '低危',
  [RiskLevel.MODERATE]: '中危',
  [RiskLevel.HIGH]: '高危',
  [RiskLevel.VERY_HIGH]: '很高危'
}

/**
 * 风险等级颜色映射
 */
export const RiskLevelColors: Record<RiskLevel, string> = {
  [RiskLevel.LOW]: '#52c41a',      // 绿色
  [RiskLevel.MODERATE]: '#faad14', // 黄色
  [RiskLevel.HIGH]: '#ff7a45',     // 橙色
  [RiskLevel.VERY_HIGH]: '#f5222d' // 红色
}

/**
 * 风险因素分析接口
 */
export interface RiskFactorAnalysis {
  /** 风险因素名称 */
  factor: string
  /** 实际值 */
  value: string | number | boolean
  /** 正常范围 */
  normalRange: string
  /** 是否异常 */
  isAbnormal: boolean
  /** 严重程度 */
  severity: 'normal' | 'mild' | 'moderate' | 'severe'
  /** 该因素的评分 */
  score: number
}

/**
 * 干预建议接口
 */
export interface Recommendation {
  /** 建议类别 */
  category: 'lifestyle' | 'medication' | 'monitoring' | 'specialist'
  /** 优先级 */
  priority: 'high' | 'medium' | 'low'
  /** 建议标题 */
  title: string
  /** 建议内容 */
  content: string
  /** 是否可执行 */
  actionable: boolean
}

/**
 * 风险评估历史记录接口
 */
export interface RiskAssessmentHistory {
  /** 记录ID */
  id: string
  /** 评估时间 */
  assessmentTime: Date
  /** 风险因素 */
  factors: RiskFactors
  /** 评估结果 */
  result: RiskAssessment
  /** 备注 */
  notes?: string
}

/**
 * 风险因素阈值配置
 */
export interface RiskFactorThreshold {
  /** 因素名称 */
  name: string
  /** 正常值上限/下限 */
  normal: {
    min?: number
    max?: number
  }
  /** 轻度异常 */
  mild: {
    min?: number
    max?: number
  }
  /** 中度异常 */
  moderate: {
    min?: number
    max?: number
  }
  /** 重度异常 */
  severe: {
    min?: number
    max?: number
  }
}

/**
 * 风险分层标准
 */
export interface RiskStratification {
  /** 风险等级 */
  level: RiskLevel
  /** 10年风险下限（%） */
  minRisk: number
  /** 10年风险上限（%） */
  maxRisk: number
  /** 描述 */
  description: string
  /** 建议随访频率 */
  followUpFrequency: string
}

/**
 * 风险分层标准配置
 */
export const RISK_STRATIFICATIONS: RiskStratification[] = [
  {
    level: RiskLevel.LOW,
    minRisk: 0,
    maxRisk: 5,
    description: '您的心血管风险较低，继续保持健康的生活方式，定期体检即可。',
    followUpFrequency: '每1-2年'
  },
  {
    level: RiskLevel.MODERATE,
    minRisk: 5,
    maxRisk: 10,
    description: '您的心血管风险为中等，需要加强生活方式干预，定期监测相关指标。',
    followUpFrequency: '每6-12个月'
  },
  {
    level: RiskLevel.HIGH,
    minRisk: 10,
    maxRisk: 20,
    description: '您的心血管风险较高，建议在医生指导下进行药物干预，并密切监测相关指标。',
    followUpFrequency: '每3-6个月'
  },
  {
    level: RiskLevel.VERY_HIGH,
    minRisk: 20,
    maxRisk: 100,
    description: '您的心血管风险很高，需要立即就医，在专科医生指导下进行综合治疗。',
    followUpFrequency: '每1-3个月'
  }
]

/**
 * 风险因素阈值配置
 */
export const RISK_FACTOR_THRESHOLDS: Record<string, RiskFactorThreshold> = {
  age: {
    name: '年龄',
    normal: { max: 54 },
    mild: { min: 55, max: 64 },
    moderate: { min: 65, max: 74 },
    severe: { min: 75 }
  },
  totalCholesterol: {
    name: '总胆固醇',
    normal: { max: 5.1 },
    mild: { min: 5.2, max: 6.1 },
    moderate: { min: 6.2, max: 7.1 },
    severe: { min: 7.2 }
  },
  hdlCholesterol: {
    name: 'HDL胆固醇',
    normal: { min: 1.0 },
    mild: { min: 0.9, max: 1.0 },
    moderate: { min: 0.8, max: 0.9 },
    severe: { max: 0.8 }
  },
  systolicPressure: {
    name: '收缩压',
    normal: { max: 119 },
    mild: { min: 120, max: 139 },
    moderate: { min: 140, max: 159 },
    severe: { min: 160 }
  }
}

/**
 * 性别选项
 */
export const GENDER_OPTIONS = [
  { label: '男', value: 'male' },
  { label: '女', value: 'female' }
]

/**
 * 是/否选项
 */
export const BOOLEAN_OPTIONS = [
  { label: '是', value: true },
  { label: '否', value: false }
]

/**
 * 建议类别映射
 */
export const RECOMMENDATION_CATEGORIES = {
  lifestyle: {
    label: '生活方式',
    icon: 'TrendCharts',
    color: '#67c23a'
  },
  medication: {
    label: '药物治疗',
    icon: 'DocumentChecked',
    color: '#1890ff'
  },
  monitoring: {
    label: '监测随访',
    icon: 'Timer',
    color: '#fa8c16'
  },
  specialist: {
    label: '专科就诊',
    icon: 'User',
    color: '#722ed1'
  }
} as const

/**
 * 优先级映射
 */
export const PRIORITY_LEVELS = {
  high: {
    label: '高优先级',
    color: '#f5222d'
  },
  medium: {
    label: '中优先级',
    color: '#fa8c16'
  },
  low: {
    label: '低优先级',
    color: '#52c41a'
  }
} as const
