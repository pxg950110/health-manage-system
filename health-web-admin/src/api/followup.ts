import apiClient from './client'

// 随访相关类型定义
export interface FollowUpRecord {
  id: number
  chronicRecordId: number
  patientId: number
  patientName?: string
  patientNo?: string
  diseaseName?: string
  followUpType: 'outpatient' | 'phone' | 'home' | 'wechat' | 'video' | 'other'
  followUpDate: string
  followerId?: number
  followerName?: string
  symptoms?: string
  vitalSigns?: VitalSigns
  medicationCompliance?: 'good' | 'fair' | 'poor' | 'none'
  lifestyle?: LifestyleInfo
  labResults?: Record<string, any>
  conditionAssessment?: 'improved' | 'stable' | 'worsened'
  intervention?: string
  nextPlan?: string
  nextFollowUpDate?: string
  attachments?: Attachment[]
  notes?: string
  status: 'scheduled' | 'completed' | 'missed' | 'cancelled'
  createdAt: string
  updatedAt: string
}

export interface VitalSigns {
  bloodPressureSystolic?: number
  bloodPressureDiastolic?: number
  heartRate?: number
  bloodSugar?: number
  bloodSugarType?: 'fasting' | 'postprandial' | 'random'
  temperature?: number
  weight?: number
  height?: number
  bmi?: number
  spo2?: number
  respiratoryRate?: number
}

export interface LifestyleInfo {
  diet?: string
  exercise?: string
  smoking?: boolean
  drinking?: boolean
  sleep?: string
  stress?: 'low' | 'medium' | 'high'
}

export interface Attachment {
  id: number
  name: string
  url: string
  type: string
  size: number
}

export interface FollowUpPlan {
  id: number
  chronicRecordId: number
  patientId: number
  patientName?: string
  diseaseName?: string
  plannedDate: string
  followUpType: string
  status: 'pending' | 'notified' | 'completed' | 'overdue'
  reminderSent?: boolean
  notes?: string
  createdAt: string
}

export interface FollowUpSearchParams {
  patientId?: number
  chronicRecordId?: number
  patientName?: string
  diseaseName?: string
  followUpType?: string
  status?: string
  startDate?: string
  endDate?: string
  conditionAssessment?: string
  page?: number
  size?: number
}

export interface FollowUpFormData {
  chronicRecordId: number
  patientId: number
  followUpType: string
  followUpDate: string
  symptoms?: string
  vitalSigns?: VitalSigns
  medicationCompliance?: string
  lifestyle?: LifestyleInfo
  labResults?: Record<string, any>
  conditionAssessment?: string
  intervention?: string
  nextPlan?: string
  nextFollowUpDate?: string
  notes?: string
  attachments?: File[]
}

export interface FollowUpStatistics {
  total: number
  completed: number
  scheduled: number
  missed: number
  overdue: number
  completionRate: number
  byType: Record<string, number>
  byAssessment: Record<string, number>
}

// 随访 API
export const followUpApi = {
  // 获取随访列表
  getFollowUps: (params?: FollowUpSearchParams) => 
    apiClient.get('/management/follow-ups/search', { params }),

  // 获取随访详情
  getFollowUp: (id: number) => 
    apiClient.get<FollowUpRecord>(`/management/follow-ups/${id}`),

  // 创建随访记录
  createFollowUp: (data: FollowUpFormData) => 
    apiClient.post('/management/follow-ups', data),

  // 更新随访记录
  updateFollowUp: (id: number, data: Partial<FollowUpFormData>) => 
    apiClient.put(`/management/follow-ups/${id}`, data),

  // 删除随访记录
  deleteFollowUp: (id: number) => 
    apiClient.delete(`/management/follow-ups/${id}`),

  // 获取患者的随访记录
  getPatientFollowUps: (patientId: number, params?: { page?: number; size?: number }) => 
    apiClient.get(`/management/follow-ups/patient/${patientId}`, { params }),

  // 获取慢病的随访记录
  getChronicFollowUps: (chronicId: number, params?: { page?: number; size?: number }) => 
    apiClient.get(`/management/chronic/${chronicId}/follow-ups`, { params }),

  // 获取随访统计
  getStatistics: () => 
    apiClient.get<FollowUpStatistics>('/management/follow-ups/statistics'),

  // 获取随访计划列表
  getFollowUpPlans: (params?: { status?: string; days?: number }) => 
    apiClient.get<FollowUpPlan[]>('/management/follow-ups/plans', { params }),

  // 获取待随访列表
  getPendingFollowUps: (days?: number) => 
    apiClient.get('/management/follow-ups/pending', { params: { days } }),

  // 获取逾期随访
  getOverdueFollowUps: () => 
    apiClient.get('/management/follow-ups/overdue'),

  // 完成随访
  completeFollowUp: (id: number, data: Partial<FollowUpFormData>) => 
    apiClient.post(`/management/follow-ups/${id}/complete`, data),

  // 取消随访
  cancelFollowUp: (id: number, reason?: string) => 
    apiClient.post(`/management/follow-ups/${id}/cancel`, { reason }),

  // 重新安排随访
  rescheduleFollowUp: (id: number, newDate: string) => 
    apiClient.post(`/management/follow-ups/${id}/reschedule`, { newDate }),

  // 发送随访提醒
  sendReminder: (id: number) => 
    apiClient.post(`/management/follow-ups/${id}/remind`),

  // 上传附件
  uploadAttachment: (followUpId: number, file: File) => {
    const formData = new FormData()
    formData.append('file', file)
    return apiClient.post(`/management/follow-ups/${followUpId}/attachments`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },

  // 删除附件
  deleteAttachment: (followUpId: number, attachmentId: number) => 
    apiClient.delete(`/management/follow-ups/${followUpId}/attachments/${attachmentId}`),

  // 导出随访记录
  exportFollowUp: (id: number) => 
    apiClient.get(`/management/follow-ups/${id}/export`, { responseType: 'blob' }),

  // 批量导出随访记录
  exportFollowUps: (params?: FollowUpSearchParams) => 
    apiClient.get('/management/follow-ups/export', { params, responseType: 'blob' }),
}

export default followUpApi
