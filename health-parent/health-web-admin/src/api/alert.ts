import request from '@/utils/request'

export interface AlertListParams {
  patientId?: string
  patientName?: string
  level?: string
  status?: string
  startDate?: string
  endDate?: string
  page?: number
  size?: number
}

export interface AlertDetail {
  alertId: string
  patientId: string
  patientName: string
  alertType: string
  level: string
  alertValue: string
  referenceRange: string
  description: string
  suggestion: string
  maxValue?: number
  minValue?: number
  status: string
  createdAt: string
}

// 获取预警列表
export function getAlertList(params: AlertListParams) {
  return request({
    url: '/alert/list',
    method: 'GET',
    params
  })
}

// 获取预警详情
export function getAlertDetail(alertId: string) {
  return request<AlertDetail>({
    url: `/alert/${alertId}`,
    method: 'GET'
  })
}

// 获取预警统计数据
export function getAlertStats() {
  return request({
    url: '/alert/stats',
    method: 'GET'
  })
}

// 获取预警趋势数据
export function getAlertTrend(alertId: string) {
  return request({
    url: `/alert/${alertId}/trend`,
    method: 'GET'
  })
}

// 处理预警
export function handleAlert(alertId: string, data: any) {
  return request({
    url: `/alert/${alertId}/handle`,
    method: 'POST',
    data
  })
}

// 获取处理记录
export function getHandleRecords(alertId: string) {
  return request({
    url: `/alert/${alertId}/records`,
    method: 'GET'
  })
}

// 批量处理预警
export function batchHandleAlert(alertIds: string[], data: any) {
  return request({
    url: '/alert/batch-handle',
    method: 'POST',
    data: { alertIds, ...data }
  })
}
