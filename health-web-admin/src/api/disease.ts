/**
 * 专病管理 API 客户端
 */
import request from '@/utils/request'

export interface DiseaseDefinition {
  id: number
  diseaseCode: string
  diseaseName: string
  icd10Codes: string
  category: string
  description: string
  inclusionCriteria: string
  exclusionCriteria: string
  status: string
  createdBy: number
  createdAt: string
  updatedAt: string
}

export interface DiseasePatient {
  id: number
  diseaseId: number
  patientId: string
  empi: string
  enrollmentDate: string
  stage: string
  severity: string
  riskLevel: string
  comorbidities: string
  status: string
  lastVisitDate: string
  followUpStatus: string
  nextFollowUpDate: string
  enrollmentSource: string
  responsibleDoctorId: number
  responsibleDoctorName: string
  notes: string
  createdAt: string
  updatedAt: string
}

export interface IndicatorDefinition {
  id: number
  indicatorCode: string
  indicatorName: string
  indicatorType: string
  diseaseId: number
  dataSource: string
  calculationFormula: string
  unit: string
  referenceRange: string
  description: string
  category: string
  dataType: string
  collectionFrequency: string
  alertThreshold: string
  status: string
  sortOrder: number
  createdBy: number
  createdAt: string
  updatedAt: string
}

export interface DiseaseStatistics {
  totalPatients: number
  activePatients: number
  newPatientsThisMonth: number
  followUpPending: number
  highRiskPatients: number
}

export const diseaseApi = {
  // 获取所有专病定义
  getDiseases() {
    return request<DiseaseDefinition[]>({
      url: '/api/disease/definitions',
      method: 'GET'
    })
  },

  // 获取专病详情
  getDisease(id: number) {
    return request<DiseaseDefinition>({
      url: `/api/disease/definitions/${id}`,
      method: 'GET'
    })
  },

  // 创建专病定义
  createDisease(data: Partial<DiseaseDefinition>) {
    return request<DiseaseDefinition>({
      url: '/api/disease/definitions',
      method: 'POST',
      data
    })
  },

  // 更新专病定义
  updateDisease(id: number, data: Partial<DiseaseDefinition>) {
    return request<DiseaseDefinition>({
      url: `/api/disease/definitions/${id}`,
      method: 'PUT',
      data
    })
  },

  // 删除专病定义
  deleteDisease(id: number) {
    return request<void>({
      url: `/api/disease/definitions/${id}`,
      method: 'DELETE'
    })
  },

  // 获取专病患者列表
  getPatients(diseaseId: number, params?: {
    status?: string
    riskLevel?: string
    page?: number
    size?: number
  }) {
    return request<{
      content: DiseasePatient[]
      totalElements: number
      totalPages: number
      size: number
      number: number
    }>({
      url: `/api/disease/${diseaseId}/patients`,
      method: 'GET',
      params
    })
  },

  // 获取患者专病档案
  getPatientProfile(diseasePatientId: number) {
    return request<DiseasePatient>({
      url: `/api/disease/patients/${diseasePatientId}`,
      method: 'GET'
    })
  },

  // 患者入组
  enrollPatient(data: {
    diseaseId: number
    patientId: string
    empi: string
    enrollmentSource?: string
    stage?: string
    severity?: string
    riskLevel?: string
    responsibleDoctorId?: number
  }) {
    return request<DiseasePatient>({
      url: '/api/disease/patients/enroll',
      method: 'POST',
      data
    })
  },

  // 更新患者状态
  updatePatientStatus(id: number, status: string) {
    return request<DiseasePatient>({
      url: `/api/disease/patients/${id}/status`,
      method: 'PUT',
      params: { status }
    })
  },

  // 获取专病指标定义
  getIndicators(diseaseId: number) {
    return request<IndicatorDefinition[]>({
      url: `/api/disease/${diseaseId}/indicators`,
      method: 'GET'
    })
  },

  // 获取专病统计数据
  getStatistics(diseaseId: number) {
    return request<DiseaseStatistics>({
      url: `/api/disease/${diseaseId}/statistics`,
      method: 'GET'
    })
  },

  // 搜索患者
  searchPatients(keyword: string) {
    return request<DiseasePatient[]>({
      url: '/api/disease/patients/search',
      method: 'GET',
      params: { keyword }
    })
  },

  // 获取我的负责患者
  getMyPatients(doctorId: number) {
    return request<DiseasePatient[]>({
      url: '/api/disease/patients/my',
      method: 'GET',
      params: { doctorId }
    })
  }
}
