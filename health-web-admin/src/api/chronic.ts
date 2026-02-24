import apiClient from './client'

// 慢病相关类型定义
export interface ChronicDisease {
  id: number
  patientId: number
  patientName?: string
  patientNo?: string
  diseaseTypeId?: number
  diseaseName?: string
  diseaseCategory?: string
  diagnosisDate?: string
  diagnosisHospital?: string
  diagnosisDoctor?: string
  icdCode?: string
  severity?: 'mild' | 'moderate' | 'severe'
  stage?: string
  complications?: string[]
  managementPlan?: string
  targetValues?: Record<string, any>
  followUpFrequency?: number
  nextFollowUp?: string
  medications?: Medication[]
  status: 'active' | 'stable' | 'controlled' | 'worsening' | 'resolved'
  lastFollowUpDate?: string
  followUpCount?: number
  riskScore?: number
  notes?: string
  createdAt: string
  updatedAt: string
}

export interface Medication {
  name: string
  dosage?: string
  frequency?: string
  startDate?: string
  endDate?: string
  notes?: string
}

export interface ChronicDiseaseSearchParams {
  patientId?: number
  patientName?: string
  diseaseName?: string
  diseaseCategory?: string
  status?: string
  severity?: string
  riskLevel?: string
  hasFollowUpDue?: boolean
  page?: number
  size?: number
}

export interface ChronicDiseaseFormData {
  patientId: number
  diseaseTypeId?: number
  diseaseName: string
  diseaseCategory?: string
  diagnosisDate?: string
  diagnosisHospital?: string
  diagnosisDoctor?: string
  icdCode?: string
  severity?: string
  stage?: string
  complications?: string[]
  managementPlan?: string
  targetValues?: Record<string, any>
  followUpFrequency?: number
  nextFollowUp?: string
  medications?: Medication[]
  status?: string
  notes?: string
}

export interface ChronicDiseaseStatistics {
  total: number
  active: number
  stable: number
  controlled: number
  worsening: number
  pendingFollowUp: number
  highRisk: number
  byCategory: Record<string, number>
}

export interface DiseaseType {
  id: number
  name: string
  category: string
  icdCode?: string
  description?: string
  followUpTemplate?: string
}

// 慢病 API
export const chronicApi = {
  // 获取慢病列表
  getChronicDiseases: (params?: ChronicDiseaseSearchParams) => 
    apiClient.get('/management/chronic/search', { params }),

  // 获取慢病详情
  getChronicDisease: (id: number) => 
    apiClient.get<ChronicDisease>(`/management/chronic/${id}`),

  // 创建慢病记录
  createChronicDisease: (data: ChronicDiseaseFormData) => 
    apiClient.post('/management/chronic', data),

  // 更新慢病记录
  updateChronicDisease: (id: number, data: Partial<ChronicDiseaseFormData>) => 
    apiClient.put(`/management/chronic/${id}`, data),

  // 删除慢病记录
  deleteChronicDisease: (id: number) => 
    apiClient.delete(`/management/chronic/${id}`),

  // 获取患者的慢病记录
  getPatientChronicDiseases: (patientId: number) => 
    apiClient.get<ChronicDisease[]>(`/management/chronic/patient/${patientId}`),

  // 获取慢病统计
  getStatistics: () => 
    apiClient.get<ChronicDiseaseStatistics>('/management/chronic/statistics'),

  // 获取待随访列表
  getPendingFollowUps: (days?: number) => 
    apiClient.get('/management/chronic/follow-up/pending', { params: { days } }),

  // 获取疾病类型列表
  getDiseaseTypes: (category?: string) => 
    apiClient.get<DiseaseType[]>('/management/chronic/disease-types', { params: { category } }),

  // 获取慢病分类列表
  getCategories: () => 
    apiClient.get<string[]>('/management/chronic/categories'),

  // 更新慢病状态
  updateStatus: (id: number, status: string) => 
    apiClient.patch(`/management/chronic/${id}/status`, null, { params: { status } }),

  // 更新随访计划
  updateFollowUpPlan: (id: number, data: { nextFollowUp?: string; followUpFrequency?: number }) => 
    apiClient.patch(`/management/chronic/${id}/follow-up-plan`, data),

  // 添加用药记录
  addMedication: (id: number, medication: Medication) => 
    apiClient.post(`/management/chronic/${id}/medications`, medication),

  // 更新用药记录
  updateMedication: (id: number, medicationIndex: number, medication: Medication) => 
    apiClient.put(`/management/chronic/${id}/medications/${medicationIndex}`, medication),

  // 删除用药记录
  removeMedication: (id: number, medicationIndex: number) => 
    apiClient.delete(`/management/chronic/${id}/medications/${medicationIndex}`),

  // 获取慢病随访记录
  getFollowUpRecords: (id: number, params?: { page?: number; size?: number }) => 
    apiClient.get(`/management/chronic/${id}/follow-ups`, { params }),

  // 导出慢病数据
  exportChronicDisease: (id: number) => 
    apiClient.get(`/management/chronic/${id}/export`, { responseType: 'blob' }),
}

export default chronicApi
