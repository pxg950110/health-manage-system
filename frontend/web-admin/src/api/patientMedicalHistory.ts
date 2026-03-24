import request from '@/utils/request'

/**
 * 患者病史相关类型定义
 */
export interface MedicalHistory {
  id: number
  patientId: number
  historyType: string
  diseaseName: string
  icdCode?: string
  diagnosisDate?: string
  treatmentHospital?: string
  treatmentSummary?: string
  recoveryStatus?: string
  complications?: string
  notes?: string
  createdBy?: number
  createdByName?: string
  createdAt?: string
  updatedAt?: string
}

export interface MedicalHistoryFormData {
  historyType: string
  diseaseName: string
  icdCode?: string
  diagnosisDate?: string
  treatmentHospital?: string
  treatmentSummary?: string
  recoveryStatus?: string
  complications?: string
  notes?: string
}

export interface MedicalHistoryQuery {
  patientId: number
  historyType?: string
}

/**
 * 患者病史管理 API
 */
export const patientMedicalHistoryApi = {
  /**
   * 获取患者病史列表
   */
  getList: async (patientId: number, historyType?: string): Promise<{ data: MedicalHistory[] }> => {
    const params = historyType ? { historyType } : {}
    return request.get(`/management/patients/${patientId}/medical-history`, { params })
  },

  /**
   * 获取病史详情
   */
  getById: async (patientId: number, id: number): Promise<{ data: MedicalHistory }> => {
    return request.get(`/management/patients/${patientId}/medical-history/${id}`)
  },

  /**
   * 创建病史记录
   */
  create: async (patientId: number, data: MedicalHistoryFormData): Promise<{ data: MedicalHistory }> => {
    return request.post(`/management/patients/${patientId}/medical-history`, data)
  },

  /**
   * 更新病史记录
   */
  update: async (patientId: number, id: number, data: Partial<MedicalHistoryFormData>): Promise<{ data: MedicalHistory }> => {
    return request.put(`/management/patients/${patientId}/medical-history/${id}`, data)
  },

  /**
   * 删除病史记录
   */
  delete: async (patientId: number, id: number): Promise<void> => {
    return request.delete(`/management/patients/${patientId}/medical-history/${id}`)
  },

  /**
   * 统计病史数量
   */
  count: async (patientId: number): Promise<{ data: number }> => {
    return request.get(`/management/patients/${patientId}/medical-history/count`)
  }
}

/**
 * 病史类型选项
 */
export const historyTypeOptions = [
  { label: '既往病史', value: 'past_disease' },
  { label: '手术史', value: 'surgery' },
  { label: '住院史', value: 'hospitalization' },
  { label: '外伤史', value: 'trauma' }
]

/**
 * 康复状态选项
 */
export const recoveryStatusOptions = [
  { label: '已康复', value: 'recovered' },
  { label: '治疗中', value: 'treating' },
  { label: '慢性', value: 'chronic' },
  { label: '稳定', value: 'stable' }
]

/**
 * 获取病史类型标签
 */
export function getHistoryTypeLabel(type: string): string {
  const option = historyTypeOptions.find(o => o.value === type)
  return option?.label || type
}

/**
 * 获取康复状态标签
 */
export function getRecoveryStatusLabel(status: string): string {
  const option = recoveryStatusOptions.find(o => o.value === status)
  return option?.label || status
}

/**
 * 获取康复状态类型（用于 Tag 组件）
 */
export function getRecoveryStatusType(status: string): 'success' | 'warning' | 'danger' | 'info' {
  const typeMap: Record<string, 'success' | 'warning' | 'danger' | 'info'> = {
    'recovered': 'success',
    'treating': 'warning',
    'chronic': 'danger',
    'stable': 'info'
  }
  return typeMap[status] || 'info'
}
