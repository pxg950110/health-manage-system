import request from '@/utils/request'

// 预警类型枚举
export enum AlertType {
  BLOOD_PRESSURE = 'BLOOD_PRESSURE',
  BLOOD_GLUCOSE = 'BLOOD_GLUCOSE',
  HEART_RATE = 'HEART_RATE',
  MEDICATION = 'MEDICATION',
  WEIGHT = 'WEIGHT',
  SYMPTOM = 'SYMPTOM',
  CUSTOM = 'CUSTOM'
}

// 预警严重程度枚举
export enum AlertSeverity {
  LOW = 'LOW',
  MEDIUM = 'MEDIUM',
  HIGH = 'HIGH',
  CRITICAL = 'CRITICAL'
}

// 预警状态枚举
export enum AlertStatus {
  PENDING = 'PENDING',
  PROCESSING = 'PROCESSING',
  RESOLVED = 'RESOLVED',
  IGNORED = 'IGNORED',
  REFERRED = 'REFERRED'
}

// 预警实体
export interface Alert {
  id: number
  patientId: number
  alertType: AlertType
  severity: AlertSeverity
  status: AlertStatus
  title: string
  description: string
  value?: string
  unit?: string
  threshold?: string
  healthRecordId?: number
  assignedTo?: number
  resolvedAt?: string
  resolvedBy?: number
  createdAt: string
  updatedAt: string
}

// 预警规则
export interface AlertRule {
  id: number
  name: string
  alertType: AlertType
  severity: AlertSeverity
  condition: string
  minValue?: number
  maxValue?: number
  changeRate?: number
  enabled: boolean
  priority: number
  description?: string
  createdAt: string
  updatedAt: string
}

// 预警处理记录
export interface AlertHandling {
  id: number
  alertId: number
  handlerId: number
  handlerName: string
  status: AlertStatus
  handlingType: 'PHONE' | 'SMS' | 'PUSH' | 'VISIT' | 'REFERRAL' | 'OTHER'
  result: 'STABLE' | 'OBSERVE' | 'MEDICAL' | 'EMERGENCY' | 'FALSE_ALARM'
  notes: string
  followUpDate?: string
  attachments?: string[]
  createdAt: string
}

// 预警统计
export interface AlertStatistics {
  total: number
  byStatus: Record<AlertStatus, number>
  bySeverity: Record<AlertSeverity, number>
  byType: Record<AlertType, number>
  todayCount: number
  weekCount: number
  monthCount: number
  avgResponseTime?: number
}

// 预警查询参数
export interface AlertQueryParams {
  page?: number
  size?: number
  patientId?: number
  alertType?: AlertType
  severity?: AlertSeverity
  status?: AlertStatus
  assignedTo?: number
  startDate?: string
  endDate?: string
  keyword?: string
}

// 预警创建请求
export interface AlertCreateRequest {
  patientId: number
  alertType: AlertType
  severity: AlertSeverity
  title: string
  description: string
  value?: string
  unit?: string
  threshold?: string
  healthRecordId?: number
  assignedTo?: number
}

// 预警更新请求
export interface AlertUpdateRequest {
  status?: AlertStatus
  severity?: AlertSeverity
  assignedTo?: number
  title?: string
  description?: string
}

// 预警处理请求
export interface AlertHandlingRequest {
  alertId: number
  status: AlertStatus
  handlingType: string
  result: string
  notes: string
  followUpDate?: string
  attachments?: string[]
}

// 分页响应
export interface PageResponse<T> {
  records: T[]
  total: number
  size: number
  current: number
  pages: number
}

export const alertServiceApi = {
  // 预警CRUD
  async getAlerts(params: AlertQueryParams): Promise<PageResponse<Alert>> {
    return request({
      url: '/alerts',
      method: 'GET',
      params
    })
  },

  async getAlert(id: number): Promise<Alert> {
    return request({
      url: `/alerts/${id}`,
      method: 'GET'
    })
  },

  async createAlert(data: AlertCreateRequest): Promise<Alert> {
    return request({
      url: '/alerts',
      method: 'POST',
      data
    })
  },

  async updateAlert(id: number, data: AlertUpdateRequest): Promise<Alert> {
    return request({
      url: `/alerts/${id}`,
      method: 'PUT',
      data
    })
  },

  async deleteAlert(id: number): Promise<void> {
    return request({
      url: `/alerts/${id}`,
      method: 'DELETE'
    })
  },

  // 批量操作
  async batchUpdateStatus(alertIds: number[], status: AlertStatus): Promise<void> {
    return request({
      url: '/alerts/batch/status',
      method: 'PUT',
      data: { alertIds, status }
    })
  },

  async batchAssign(alertIds: number[], assignedTo: number): Promise<void> {
    return request({
      url: '/alerts/batch/assign',
      method: 'PUT',
      data: { alertIds, assignedTo }
    })
  },

  async markAsRead(id: number): Promise<void> {
    return request({
      url: `/alerts/${id}/read`,
      method: 'PUT'
    })
  },

  async markAllAsRead(): Promise<void> {
    return request({
      url: '/alerts/read-all',
      method: 'PUT'
    })
  },

  // 预警处理
  async getHandlings(alertId: number): Promise<AlertHandling[]> {
    return request({
      url: `/alerts/${alertId}/handlings`,
      method: 'GET'
    })
  },

  async addHandling(data: AlertHandlingRequest): Promise<AlertHandling> {
    return request({
      url: '/alerts/handlings',
      method: 'POST',
      data
    })
  },

  // 预警规则
  async getRules(params?: { enabled?: boolean; alertType?: AlertType }): Promise<AlertRule[]> {
    return request({
      url: '/alerts/rules',
      method: 'GET',
      params
    })
  },

  async getRule(id: number): Promise<AlertRule> {
    return request({
      url: `/alerts/rules/${id}`,
      method: 'GET'
    })
  },

  async createRule(data: Partial<AlertRule>): Promise<AlertRule> {
    return request({
      url: '/alerts/rules',
      method: 'POST',
      data
    })
  },

  async updateRule(id: number, data: Partial<AlertRule>): Promise<AlertRule> {
    return request({
      url: `/alerts/rules/${id}`,
      method: 'PUT',
      data
    })
  },

  async deleteRule(id: number): Promise<void> {
    return request({
      url: `/alerts/rules/${id}`,
      method: 'DELETE'
    })
  },

  async toggleRule(id: number, enabled: boolean): Promise<void> {
    return request({
      url: `/alerts/rules/${id}/toggle`,
      method: 'PUT',
      data: { enabled }
    })
  },

  // 统计分析
  async getStatistics(params?: { startDate?: string; endDate?: string }): Promise<AlertStatistics> {
    return request({
      url: '/alerts/statistics',
      method: 'GET',
      params
    })
  },

  async getTrend(params?: { days?: number }): Promise<{
    dates: string[]
    counts: number[]
    bySeverity: Record<AlertSeverity, number[]>
  }> {
    return request({
      url: '/alerts/trend',
      method: 'GET',
      params
    })
  },

  async getPatientAlerts(patientId: number, params?: {
    limit?: number
    status?: AlertStatus
  }): Promise<Alert[]> {
    return request({
      url: `/alerts/patient/${patientId}`,
      method: 'GET',
      params
    })
  }
}
