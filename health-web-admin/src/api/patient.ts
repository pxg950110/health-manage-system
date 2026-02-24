import apiClient from './client'

// 患者相关类型定义
export interface Patient {
  id: number
  patientNo: string
  name: string
  idCard?: string
  gender?: string
  birthDate?: string
  age?: number
  phone?: string
  emergencyContact?: string
  emergencyPhone?: string
  province?: string
  city?: string
  district?: string
  address?: string
  bloodType?: string
  allergies?: string[]
  medicalHistory?: string[]
  familyHistory?: string[]
  primaryDoctorId?: number
  primaryDoctorName?: string
  primaryNurseId?: number
  primaryNurseName?: string
  departmentId?: number
  departmentName?: string
  status: string
  riskLevel: string
  tags?: PatientTag[]
  chronicDiseases?: ChronicDiseaseSummary[]
  createdAt: string
  updatedAt: string
}

export interface PatientTag {
  id: number
  code: string
  name: string
  color?: string
  icon?: string
  categoryName?: string
}

export interface ChronicDiseaseSummary {
  id: number
  diseaseName: string
  status: string
  severity?: string
}

export interface PatientSearchParams {
  name?: string
  patientNo?: string
  phone?: string
  status?: string
  riskLevel?: string
  departmentId?: number
  tagIds?: number[]
  page?: number
  size?: number
}

export interface PatientFormData {
  name: string
  patientNo?: string
  gender?: string
  birthDate?: string
  phone?: string
  idCard?: string
  bloodType?: string
  emergencyContact?: string
  emergencyPhone?: string
  province?: string
  city?: string
  district?: string
  address?: string
  allergies?: string[]
  medicalHistory?: string[]
  familyHistory?: string[]
  departmentId?: number
  primaryDoctorId?: number
  primaryNurseId?: number
  riskLevel?: string
  tagIds?: number[]
}

export interface PatientStatistics {
  total: number
  active: number
  hospitalized: number
  discharged: number
  highRisk: number
  criticalRisk: number
}

// 患者 API
export const patientApi = {
  // 获取患者列表
  getPatients: (params?: PatientSearchParams) => 
    apiClient.get('/management/patients/search', { params }),

  // 获取患者详情
  getPatient: (id: number) => 
    apiClient.get(`/management/patients/${id}`),

  // 创建患者
  createPatient: (data: PatientFormData) => 
    apiClient.post('/management/patients', data),

  // 更新患者
  updatePatient: (id: number, data: Partial<PatientFormData>) => 
    apiClient.put(`/management/patients/${id}`, data),

  // 删除患者
  deletePatient: (id: number) => 
    apiClient.delete(`/management/patients/${id}`),

  // 更新患者状态
  updateStatus: (id: number, status: string) => 
    apiClient.patch(`/management/patients/${id}/status`, null, { params: { status } }),

  // 更新风险等级
  updateRiskLevel: (id: number, riskLevel: string) => 
    apiClient.patch(`/management/patients/${id}/risk-level`, null, { params: { riskLevel } }),

  // 获取患者统计
  getStatistics: () => 
    apiClient.get<PatientStatistics>('/management/patients/statistics'),

  // 生成病历号
  generatePatientNo: () => 
    apiClient.get<{ patientNo: string }>('/management/patients/generate-no'),

  // 分配医生
  assignDoctor: (patientId: number, doctorId: number) => 
    apiClient.patch(`/management/patients/${patientId}/doctor/${doctorId}`),

  // 分配护士
  assignNurse: (patientId: number, nurseId: number) => 
    apiClient.patch(`/management/patients/${patientId}/nurse/${nurseId}`),

  // 获取患者标签
  getTags: (patientId: number) => 
    apiClient.get(`/management/patients/${patientId}/tags`),

  // 添加患者标签
  addTags: (patientId: number, tagIds: number[]) => 
    apiClient.post(`/management/patients/${patientId}/tags`, tagIds),

  // 移除患者标签
  removeTags: (patientId: number, tagIds: number[]) => 
    apiClient.delete(`/management/patients/${patientId}/tags`, { data: tagIds }),

  // 获取患者慢病记录
  getChronicDiseases: (patientId: number) => 
    apiClient.get(`/management/chronic/patient/${patientId}`),

  // 获取患者随访记录
  getFollowUps: (patientId: number, params?: { page?: number; size?: number }) => 
    apiClient.get(`/management/follow-ups/patient/${patientId}`, { params }),

  // 获取患者健康档案
  getHealthRecords: (patientId: number, params?: { page?: number; size?: number }) => 
    apiClient.get(`/management/health-records/patient/${patientId}`, { params }),

  // 导出患者数据
  exportPatient: (id: number) => 
    apiClient.get(`/management/patients/${id}/export`, { responseType: 'blob' }),

  // 批量导入患者
  importPatients: (file: File) => {
    const formData = new FormData()
    formData.append('file', file)
    return apiClient.post('/management/patients/import', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },
}

export default patientApi
