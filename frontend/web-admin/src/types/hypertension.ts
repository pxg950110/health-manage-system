/**
 * 高血压专病相关类型定义
 * @description 血压监测组件的数据类型定义
 */

/**
 * 血压记录接口
 */
export interface BloodPressureRecord {
  /** 记录ID */
  id: string
  /** 患者ID */
  patientId?: number
  /** 收缩压（mmHg） */
  systolicPressure: number
  /** 舒张压（mmHg） */
  diastolicPressure: number
  /** 心率（次/分） */
  heartRate?: number
  /** 测量时间 */
  measurementTime: string
  /** 测量位置 */
  measurementPosition?: MeasurementPosition
  /** 测量手臂 */
  measurementArm?: 'left' | 'right'
  /** 测量状态 */
  measurementState?: MeasurementState
  /** 备注 */
  notes?: string
  /** 是否异常 */
  isAbnormal?: boolean
  /** 血压等级 */
  bpLevel?: BloodPressureLevel
  /** 创建时间 */
  createdAt: string
  /** 更新时间 */
  updatedAt: string
}

/**
 * 血压表单数据接口
 */
export interface BloodPressureFormData {
  /** 收缩压（mmHg） */
  systolicPressure: number | null
  /** 舒张压（mmHg） */
  diastolicPressure: number | null
  /** 心率（次/分） */
  heartRate?: number | null
  /** 测量时间 */
  measurementTime: string
  /** 测量位置 */
  measurementPosition?: MeasurementPosition
  /** 测量手臂 */
  measurementArm?: 'left' | 'right'
  /** 测量状态 */
  measurementState?: MeasurementState
  /** 备注 */
  notes?: string
}

/**
 * 血压统计数据接口
 */
export interface BloodPressureStats {
  /** 平均收缩压 */
  avgSystolic: number
  /** 平均舒张压 */
  avgDiastolic: number
  /** 平均心率 */
  avgHeartRate?: number
  /** 最高收缩压 */
  maxSystolic: number
  /** 最低收缩压 */
  minSystolic: number
  /** 最高舒张压 */
  maxDiastolic: number
  /** 最低舒张压 */
  minDiastolic: number
  /** 记录总数 */
  totalRecords: number
  /** 异常记录数 */
  abnormalCount: number
  /** 正常记录数 */
  normalCount: number
  /** 异常率（百分比） */
  abnormalRate: number
  /** 最近7天平均 */
  weeklyAvg?: {
    systolic: number
    diastolic: number
    heartRate?: number
  }
  /** 最近30天平均 */
  monthlyAvg?: {
    systolic: number
    diastolic: number
    heartRate?: number
  }
  /** 血压趋势 */
  trend?: 'increasing' | 'decreasing' | 'stable'
  /** 控制率（百分比） */
  controlRate?: number
}

/**
 * 测量位置枚举
 */
export enum MeasurementPosition {
  /** 家中 */
  HOME = 'home',
  /** 医院 */
  HOSPITAL = 'hospital',
  /** 社区卫生站 */
  COMMUNITY = 'community',
  /** 其他 */
  OTHER = 'other'
}

/**
 * 测量状态枚举
 */
export enum MeasurementState {
  /** 静息状态 */
  RESTING = 'resting',
  /** 运动后 */
  AFTER_EXERCISE = 'after_exercise',
  /** 餐后 */
  AFTER_MEAL = 'after_meal',
  /** 服药后 */
  AFTER_MEDICATION = 'after_medication',
  /** 晨起 */
  MORNING = 'morning',
  /** 睡前 */
  BEFORE_SLEEP = 'before_sleep'
}

/**
 * 血压等级枚举
 */
export enum BloodPressureLevel {
  /** 正常 */
  NORMAL = 'normal',
  /** 正常高值 */
  HIGH_NORMAL = 'high_normal',
  /** 1级高血压（轻度） */
  GRADE_1 = 'grade_1',
  /** 2级高血压（中度） */
  GRADE_2 = 'grade_2',
  /** 3级高血压（重度） */
  GRADE_3 = 'grade_3'
}

/**
 * 血压验证规则接口
 */
export interface BloodPressureValidationRules {
  /** 收缩压范围 */
  systolicRange: {
    min: number
    max: number
    message: string
  }
  /** 舒张压范围 */
  diastolicRange: {
    min: number
    max: number
    message: string
  }
  /** 心率范围 */
  heartRateRange?: {
    min: number
    max: number
    message: string
  }
}

/**
 * 血压图表数据接口
 */
export interface BloodPressureChartData {
  /** 日期标签 */
  dates: string[]
  /** 收缩压数据 */
  systolicData: number[]
  /** 舒张压数据 */
  diastolicData: number[]
  /** 心率数据 */
  heartRateData?: number[]
}

/**
 * 血压查询参数接口
 */
export interface BloodPressureQueryParams {
  /** 患者ID */
  patientId?: number
  /** 开始日期 */
  startDate?: string
  /** 结束日期 */
  endDate?: string
  /** 血压等级 */
  bpLevel?: BloodPressureLevel
  /** 是否异常 */
  isAbnormal?: boolean
  /** 测量位置 */
  measurementPosition?: MeasurementPosition
  /** 页码 */
  page?: number
  /** 每页数量 */
  pageSize?: number
}

/**
 * 血压报警阈值接口
 */
export interface BloodPressureThreshold {
  /** 收缩压高限 */
  systolicHigh: number
  /** 收缩压低限 */
  systolicLow: number
  /** 舒张压高限 */
  diastolicHigh: number
  /** 舒张压低限 */
  diastolicLow: number
  /** 心率高限 */
  heartRateHigh?: number
  /** 心率低限 */
  heartRateLow?: number
}

/**
 * 默认血压验证规则
 */
export const DEFAULT_BP_VALIDATION_RULES: BloodPressureValidationRules = {
  systolicRange: {
    min: 90,
    max: 200,
    message: '收缩压应在90-200 mmHg之间'
  },
  diastolicRange: {
    min: 60,
    max: 130,
    message: '舒张压应在60-130 mmHg之间'
  },
  heartRateRange: {
    min: 40,
    max: 150,
    message: '心率应在40-150次/分之间'
  }
}

/**
 * 默认血压阈值
 */
export const DEFAULT_BP_THRESHOLD: BloodPressureThreshold = {
  systolicHigh: 140,
  systolicLow: 90,
  diastolicHigh: 90,
  diastolicLow: 60,
  heartRateHigh: 100,
  heartRateLow: 60
}

/**
 * 测量位置选项
 */
export const MEASUREMENT_POSITION_OPTIONS = [
  { label: '家中', value: MeasurementPosition.HOME },
  { label: '医院', value: MeasurementPosition.HOSPITAL },
  { label: '社区卫生站', value: MeasurementPosition.COMMUNITY },
  { label: '其他', value: MeasurementPosition.OTHER }
]

/**
 * 测量状态选项
 */
export const MEASUREMENT_STATE_OPTIONS = [
  { label: '静息状态', value: MeasurementState.RESTING },
  { label: '运动后', value: MeasurementState.AFTER_EXERCISE },
  { label: '餐后', value: MeasurementState.AFTER_MEAL },
  { label: '服药后', value: MeasurementState.AFTER_MEDICATION },
  { label: '晨起', value: MeasurementState.MORNING },
  { label: '睡前', value: MeasurementState.BEFORE_SLEEP }
]

/**
 * 血压等级配置
 */
export const BP_LEVEL_CONFIG = {
  [BloodPressureLevel.NORMAL]: {
    label: '正常',
    color: '#67C23A',
    description: '收缩压<120且舒张压<80'
  },
  [BloodPressureLevel.HIGH_NORMAL]: {
    label: '正常高值',
    color: '#E6A23C',
    description: '收缩压120-139或舒张压80-89'
  },
  [BloodPressureLevel.GRADE_1]: {
    label: '1级高血压（轻度）',
    color: '#F56C6C',
    description: '收缩压140-159或舒张压90-99'
  },
  [BloodPressureLevel.GRADE_2]: {
    label: '2级高血压（中度）',
    color: '#F56C6C',
    description: '收缩压160-179或舒张压100-109'
  },
  [BloodPressureLevel.GRADE_3]: {
    label: '3级高血压（重度）',
    color: '#F56C6C',
    description: '收缩压≥180或舒张压≥110'
  }
}
