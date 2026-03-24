import request from '@/utils/request'

/**
 * 生命体征记录类型定义
 */
export interface VitalSignRecord {
  id: number
  patientId: number
  patientName?: string
  recordDate: string
  recordSource: string

  // 血压
  bloodPressureSystolic?: number
  bloodPressureDiastolic?: number
  bloodPressurePosition?: string
  bloodPressureArm?: string
  bloodPressureLevel?: string

  // 血糖
  bloodGlucose?: number
  bloodGlucoseType?: string
  bloodGlucoseLevel?: string

  // 心率
  heartRate?: number
  heartRhythm?: string
  heartRateVariability?: number
  heartRateLevel?: string

  // 血氧
  spo2?: number
  spo2Status?: string
  spo2Level?: string

  // 体温
  temperature?: number
  temperatureType?: string

  // 呼吸
  respiratoryRate?: number

  // 体重
  weight?: number
  height?: number
  bmi?: number
  waistCircumference?: number
  hipCircumference?: number
  waistHipRatio?: number

  // 其他
  painScore?: number
  consciousnessLevel?: string
  notes?: string

  // 记录信息
  recordedBy?: number
  recordedByName?: string
  deviceId?: string
  location?: string
  isVerified?: boolean
  verifiedBy?: number
  verifiedByName?: string
  verifiedAt?: string

  // 告警
  hasAlert?: boolean
  alertLevel?: string

  createdAt?: string
  updatedAt?: string
}

export interface VitalSignFormData {
  recordDate?: string
  recordSource?: string

  bloodPressureSystolic?: number
  bloodPressureDiastolic?: number
  bloodPressurePosition?: string
  bloodPressureArm?: string

  bloodGlucose?: number
  bloodGlucoseType?: string

  heartRate?: number
  heartRhythm?: string

  spo2?: number

  temperature?: number
  temperatureType?: string

  respiratoryRate?: number

  weight?: number
  height?: number
  waistCircumference?: number
  hipCircumference?: number

  painScore?: number
  consciousnessLevel?: string
  notes?: string
}

export interface VitalSignTrendPoint {
  date: string
  value?: number
  systolic?: number
  diastolic?: number
  min?: number
  max?: number
  avg?: number
}

export interface VitalSignStatistics {
  totalRecords: number
  systolicAvg?: number
  systolicMax?: number
  systolicMin?: number
  diastolicAvg?: number
  diastolicMax?: number
  diastolicMin?: number
  glucoseAvg?: number
  glucoseMax?: number
  glucoseMin?: number
  heartRateAvg?: number
  heartRateMax?: number
  heartRateMin?: number
}

export interface PageResult<T> {
  records: T[]
  total: number
  page: number
  size: number
}

/**
 * 生命体征管理API
 */
export const vitalSignApi = {
  /**
   * 获取患者生命体征记录列表
   */
  getByPatientId: async (patientId: number, page = 0, size = 10): Promise<PageResult<VitalSignRecord>> => {
    return request.get(`/management/vital-signs/patients/${patientId}`, { params: { page, size } })
  },

  /**
   * 获取最新记录
   */
  getLatest: async (patientId: number): Promise<{ data: VitalSignRecord }> => {
    return request.get(`/management/vital-signs/patients/${patientId}/latest`)
  },

  /**
   * 获取记录详情
   */
  getById: async (id: number): Promise<{ data: VitalSignRecord }> => {
    return request.get(`/management/vital-signs/${id}`)
  },

  /**
   * 创建记录
   */
  create: async (patientId: number, data: VitalSignFormData): Promise<{ data: VitalSignRecord }> => {
    return request.post(`/management/vital-signs/patients/${patientId}`, data)
  },

  /**
   * 更新记录
   */
  update: async (id: number, data: VitalSignFormData): Promise<{ data: VitalSignRecord }> => {
    return request.put(`/management/vital-signs/${id}`, data)
  },

  /**
   * 删除记录
   */
  delete: async (id: number): Promise<void> => {
    return request.delete(`/management/vital-signs/${id}`)
  },

  /**
   * 获取时间范围内的记录
   */
  getByDateRange: async (
    patientId: number,
    start: string,
    end: string
  ): Promise<{ data: VitalSignRecord[] }> => {
    return request.get(`/management/vital-signs/patients/${patientId}/range`, {
      params: { start, end }
    })
  },

  /**
   * 获取最近N条记录
   */
  getRecent: async (patientId: number, limit = 10): Promise<{ data: VitalSignRecord[] }> => {
    return request.get(`/management/vital-signs/patients/${patientId}/recent`, { params: { limit } })
  },

  /**
   * 获取血压趋势
   */
  getBloodPressureTrend: async (
    patientId: number,
    days = 30
  ): Promise<{ data: VitalSignTrendPoint[] }> => {
    return request.get(`/management/vital-signs/patients/${patientId}/trend/blood-pressure`, {
      params: { days }
    })
  },

  /**
   * 获取血糖趋势
   */
  getBloodGlucoseTrend: async (
    patientId: number,
    days = 30
  ): Promise<{ data: VitalSignTrendPoint[] }> => {
    return request.get(`/management/vital-signs/patients/${patientId}/trend/blood-glucose`, {
      params: { days }
    })
  },

  /**
   * 获取心率趋势
   */
  getHeartRateTrend: async (
    patientId: number,
    days = 30
  ): Promise<{ data: VitalSignTrendPoint[] }> => {
    return request.get(`/management/vital-signs/patients/${patientId}/trend/heart-rate`, {
      params: { days }
    })
  },

  /**
   * 获取体重趋势
   */
  getWeightTrend: async (
    patientId: number,
    days = 30
  ): Promise<{ data: VitalSignTrendPoint[] }> => {
    return request.get(`/management/vital-signs/patients/${patientId}/trend/weight`, {
      params: { days }
    })
  },

  /**
   * 获取统计数据
   */
  getStatistics: async (
    patientId: number,
    days = 30
  ): Promise<{ data: VitalSignStatistics }> => {
    return request.get(`/management/vital-signs/patients/${patientId}/statistics`, {
      params: { days }
    })
  },

  /**
   * 批量导入
   */
  batchImport: async (
    patientId: number,
    records: VitalSignFormData[]
  ): Promise<{ data: VitalSignRecord[] }> => {
    return request.post(`/management/vital-signs/patients/${patientId}/batch`, records)
  },

  /**
   * 验证记录
   */
  verify: async (id: number, verifiedBy: number): Promise<{ data: VitalSignRecord }> => {
    return request.post(`/management/vital-signs/${id}/verify`, null, {
      params: { verifiedBy }
    })
  }
}

/**
 * 血糖类型选项
 */
export const glucoseTypeOptions = [
  { value: 'fasting', label: '空腹血糖' },
  { value: 'postprandial_2h', label: '餐后2小时' },
  { value: 'random', label: '随机血糖' },
  { value: 'before_meal', label: '餐前血糖' },
  { value: 'bedtime', label: '睡前血糖' }
]

/**
 * 测量体位选项
 */
export const positionOptions = [
  { value: 'sitting', label: '坐位' },
  { value: 'standing', label: '站位' },
  { value: 'lying', label: '卧位' }
]

/**
 * 手臂选项
 */
export const armOptions = [
  { value: 'left', label: '左臂' },
  { value: 'right', label: '右臂' }
]

/**
 * 心律选项
 */
export const heartRhythmOptions = [
  { value: 'regular', label: '规律' },
  { value: 'irregular', label: '不规律' }
]

/**
 * 体温测量方式选项
 */
export const temperatureTypeOptions = [
  { value: 'oral', label: '口温' },
  { value: 'axillary', label: '腋温' },
  { value: 'ear', label: '耳温' },
  { value: 'forehead', label: '额温' }
]

/**
 * 意识水平选项
 */
export const consciousnessLevelOptions = [
  { value: 'alert', label: '清醒' },
  { value: 'drowsy', label: '嗜睡' },
  { value: 'stupor', label: '昏睡' },
  { value: 'coma', label: '昏迷' }
]

/**
 * 获取等级颜色类型
 */
export function getLevelType(level: string): 'success' | 'warning' | 'danger' | 'info' {
  const typeMap: Record<string, 'success' | 'warning' | 'danger' | 'info'> = {
    normal: 'success',
    warning: 'warning',
    critical: 'danger'
  }
  return typeMap[level] || 'info'
}

/**
 * 获取等级标签
 */
export function getLevelLabel(level: string): string {
  const labelMap: Record<string, string> = {
    normal: '正常',
    warning: '偏高',
    critical: '危急'
  }
  return labelMap[level] || level
}
