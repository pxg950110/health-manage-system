import request from '@/utils/request'
import type { PageResult } from './patient'

// 就诊记录类型定义
export interface Visit {
  id: number
  patientId: number
  patientNo?: string
  patientName?: string
  visitNo: string
  visitType: string  // outpatient, inpatient
  visitDate: string
  dischargeDate?: string
  
  departmentId?: number
  departmentName?: string
  doctorId?: number
  doctorName?: string
  nurseId?: number
  nurseName?: string
  
  status: string     // active, hospitalized, discharged, archived
  riskLevel: string  // low, medium, high, critical
  
  diagnosis?: string
  chiefComplaint?: string
  notes?: string
  
  // 标签字段
  visitTypeLabel?: string
  statusLabel?: string
  riskLevelLabel?: string
  
  createdAt?: string
  updatedAt?: string
}

export interface VisitQuery {
  patientId?: number
  status?: string
  visitType?: string
  page?: number
  size?: number
}

export interface VisitFormData {
  patientId: number
  visitType: string
  visitDate: string
  departmentId?: number
  doctorId?: number
  nurseId?: number
  diagnosis?: string
  chiefComplaint?: string
  notes?: string
  riskLevel?: string
}

/**
 * 就诊记录管理 API
 */
export const visitApi = {
  /**
   * 获取患者就诊列表
   */
  getVisitsByPatientId: async (patientId: number, params?: VisitQuery): Promise<PageResult<Visit>> => {
    return request.get(`/management/visits/patient/${patientId}`, { params })
  },
  
  /**
   * 获取当前就诊
   */
  getCurrentVisit: async (patientId: number): Promise<{ data: Visit | null }> => {
    return request.get(`/management/visits/patient/${patientId}/current`)
  },
  
  /**
   * 获取就诊详情
   */
  getVisitById: async (id: number): Promise<{ data: Visit }> => {
    return request.get(`/management/visits/${id}`)
  },
  
  /**
   * 创建就诊记录
   */
  createVisit: async (data: Partial<VisitFormData>): Promise<{ data: Visit }> => {
    return request.post('/management/visits', data)
  },
  
  /**
   * 更新就诊记录
   */
  updateVisit: async (id: number, data: Partial<VisitFormData>): Promise<{ data: Visit }> => {
    return request.put(`/management/visits/${id}`, data)
  },
  
  /**
   * 删除就诊记录
   */
  deleteVisit: async (id: number): Promise<{ data: void }> => {
    return request.delete(`/management/visits/${id}`)
  },
  
  /**
   * 更新就诊状态
   */
  updateVisitStatus: async (id: number, status: string): Promise<{ data: void }> => {
    return request.patch(`/management/visits/${id}/status`, null, { params: { status } })
  }
}
