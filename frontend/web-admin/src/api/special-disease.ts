import apiClient from './client'

// 专病类型定义
export interface SpecialDiseaseType {
  id: number
  diseaseCode: string
  diseaseName: string
  icd10Codes?: string
  category?: string
  description?: string
  inclusionCriteria?: string
  exclusionCriteria?: string
  assessmentTemplate?: any
  coreIndicators?: CoreIndicator[]
  followUpTemplateId?: number
  riskAssessmentRules?: any
  managementGuidelines?: string
  icon?: string
  color?: string
  sortOrder?: number
  status: 'active' | 'inactive'
  createdAt: string
  updatedAt: string
}

export interface CoreIndicator {
  code: string
  name: string
  unit: string
  normalRange: string
  targetRange: string
}

// 专病档案定义
export interface SpecialDiseaseRecord {
  id: number
  patientId: number
  patientName?: string
  patientNo?: string
  diseaseTypeId: number
  diseaseCode?: string
  diseaseName?: string
  diagnosisDate?: string
  diagnosisHospital?: string
  diagnosisDoctor?: string
  icdCode?: string
  severity?: 'mild' | 'moderate' | 'severe'
  riskLevel?: 'low' | 'medium' | 'high' | 'very_high'
  stage?: string
  complications?: string[]
  managementPlan?: string
  targetValues?: Record<string, any>
  followUpFrequency?: number
  nextFollowUp?: string
  lastAssessmentDate?: string
  assessmentScore?: number
  status: 'active' | 'stable' | 'controlled' | 'worsening' | 'resolved'
  createdAt: string
  updatedAt: string
}

// 评估记录定义
export interface SpecialDiseaseAssessment {
  id: number
  recordId: number
  patientId: number
  diseaseTypeId: number
  assessmentType?: string
  assessmentDate: string
  assessorId?: number
  assessorName?: string
  items?: any
  totalScore?: number
  riskLevel?: string
  recommendations?: string
  notes?: string
  createdAt: string
}

// 指标监测定义
export interface SpecialDiseaseIndicator {
  id: number
  recordId: number
  patientId: number
  diseaseTypeId: number
  indicatorCode: string
  indicatorName?: string
  indicatorValue?: number
  unit?: string
  measureDate?: string
  measureMethod?: string
  isAbnormal?: boolean
  referenceRange?: string
  notes?: string
  createdAt: string
}

// 随访模板定义
export interface SpecialDiseaseFollowTemplate {
  id: number
  diseaseTypeId?: number
  templateName: string
  templateCode?: string
  description?: string
  followUpItems?: any
  frequencyDays?: number
  applicableStages?: string
  applicableRiskLevels?: string
  status: 'active' | 'inactive'
  createdAt: string
  updatedAt: string
}

// 搜索参数类型
export interface SpecialDiseaseSearchParams {
  patientId?: number
  patientName?: string
  diseaseTypeId?: number
  diseaseCode?: string
  riskLevel?: string
  status?: string
  severity?: string
  hasFollowUpDue?: boolean
  page?: number
  size?: number
}

// 创建请求类型
export interface CreateSpecialDiseaseRequest {
  patientId: number
  diseaseTypeId: number
  diagnosisDate?: string
  diagnosisHospital?: string
  diagnosisDoctor?: string
  icdCode?: string
  severity?: string
  riskLevel?: string
  stage?: string
  complications?: string[]
  managementPlan?: string
  targetValues?: Record<string, any>
  followUpFrequency?: number
  nextFollowUp?: string
  status?: string
}

export interface CreateAssessmentRequest {
  assessmentType?: string
  assessmentDate: string
  assessorId?: number
  assessorName?: string
  items?: any
  totalScore?: number
  riskLevel?: string
  recommendations?: string
  notes?: string
}

export interface CreateIndicatorRequest {
  indicatorCode: string
  indicatorName?: string
  indicatorValue?: number
  unit?: string
  measureDate?: string
  measureMethod?: string
  isAbnormal?: boolean
  referenceRange?: string
  notes?: string
}

// 统计数据类型
export interface SpecialDiseaseStatistics {
  total: number
  active: number
  stable: number
  controlled: number
  worsening: number
  pendingFollowUp: number
  highRisk: number
  byDiseaseType: Record<string, number>
  byRiskLevel: Record<string, number>
}

// 专病类型 API
export const specialDiseaseTypeApi = {
  // 获取专病类型列表
  getTypes: (params?: { category?: string; status?: string }) =>
    apiClient.get<SpecialDiseaseType[]>('/management/special-disease/types', { params }),

  // 获取专病类型详情
  getType: (id: number) =>
    apiClient.get<SpecialDiseaseType>(`/management/special-disease/types/${id}`),

  // 创建专病类型
  createType: (data: Partial<SpecialDiseaseType>) =>
    apiClient.post('/management/special-disease/types', data),

  // 更新专病类型
  updateType: (id: number, data: Partial<SpecialDiseaseType>) =>
    apiClient.put(`/management/special-disease/types/${id}`, data),

  // 删除专病类型
  deleteType: (id: number) =>
    apiClient.delete(`/management/special-disease/types/${id}`),

  // 分页查询
  searchTypes: (params: { page: number; size: number; keyword?: string }) =>
    apiClient.get('/management/special-disease/types/search', { params }),

  // 获取所有分类
  getCategories: () =>
    apiClient.get<string[]>('/management/special-disease/types/categories'),

  // 获取评估模板
  getAssessmentTemplate: (typeId: number) =>
    apiClient.get(`/management/special-disease/types/${typeId}/assessment-template`),
}

// 专病档案 API
export const specialDiseaseApi = {
  // 获取专病档案列表
  getRecords: (params?: SpecialDiseaseSearchParams) =>
    apiClient.get('/management/special-disease/search', { params }),

  // 获取专病档案详情
  getRecord: (id: number) =>
    apiClient.get<SpecialDiseaseRecord>(`/management/special-disease/${id}`),

  // 创建专病档案
  createRecord: (data: CreateSpecialDiseaseRequest) =>
    apiClient.post('/management/special-disease', data),

  // 更新专病档案
  updateRecord: (id: number, data: Partial<CreateSpecialDiseaseRequest>) =>
    apiClient.put(`/management/special-disease/${id}`, data),

  // 删除专病档案
  deleteRecord: (id: number) =>
    apiClient.delete(`/management/special-disease/${id}`),

  // 获取患者的专病档案
  getPatientRecords: (patientId: number) =>
    apiClient.get<SpecialDiseaseRecord[]>(`/management/special-disease/patient/${patientId}`),

  // 更新状态
  updateStatus: (id: number, status: string) =>
    apiClient.patch(`/management/special-disease/${id}/status`, null, { params: { status } }),

  // 获取统计数据
  getStatistics: () =>
    apiClient.get<SpecialDiseaseStatistics>('/management/special-disease/statistics'),
}

// 专病评估 API
export const specialDiseaseAssessmentApi = {
  // 获取评估记录列表
  getAssessments: (recordId: number, params?: { page?: number; size?: number }) =>
    apiClient.get(`/management/special-disease/${recordId}/assessments`, { params }),

  // 获取评估详情
  getAssessment: (recordId: number, assessmentId: number) =>
    apiClient.get<SpecialDiseaseAssessment>(
      `/management/special-disease/${recordId}/assessments/${assessmentId}`
    ),

  // 创建评估记录
  createAssessment: (recordId: number, data: CreateAssessmentRequest) =>
    apiClient.post(`/management/special-disease/${recordId}/assessments`, data),

  // 获取最新评估
  getLatestAssessment: (recordId: number) =>
    apiClient.get<SpecialDiseaseAssessment>(
      `/management/special-disease/${recordId}/assessments/latest`
    ),
}

// 专病指标 API
export const specialDiseaseIndicatorApi = {
  // 获取指标记录
  getIndicators: (recordId: number, params?: { code?: string; startDate?: string; endDate?: string }) =>
    apiClient.get(`/management/special-disease/${recordId}/indicators`, { params }),

  // 添加指标记录
  addIndicator: (recordId: number, data: CreateIndicatorRequest) =>
    apiClient.post(`/management/special-disease/${recordId}/indicators`, data),

  // 批量添加指标
  addIndicatorsBatch: (recordId: number, data: CreateIndicatorRequest[]) =>
    apiClient.post(`/management/special-disease/${recordId}/indicators/batch`, data),

  // 获取指标趋势
  getIndicatorTrend: (recordId: number, indicatorCode: string, params?: { days?: number }) =>
    apiClient.get(`/management/special-disease/${recordId}/indicators/trend`, {
      params: { indicatorCode, ...params }
    }),

  // 获取异常指标
  getAbnormalIndicators: (recordId: number) =>
    apiClient.get(`/management/special-disease/${recordId}/indicators/abnormal`),
}

// 专病随访模板 API
export const specialDiseaseFollowTemplateApi = {
  // 获取随访模板列表
  getTemplates: (diseaseTypeId?: number) =>
    apiClient.get('/management/special-disease/follow-templates', {
      params: { diseaseTypeId }
    }),

  // 获取随访模板详情
  getTemplate: (id: number) =>
    apiClient.get<SpecialDiseaseFollowTemplate>(
      `/management/special-disease/follow-templates/${id}`
    ),

  // 获取专病类型的随访模板
  getTypeTemplate: (typeId: number) =>
    apiClient.get<SpecialDiseaseFollowTemplate>(
      `/management/special-disease/types/${typeId}/follow-template`
    ),
}

export default {
  type: specialDiseaseTypeApi,
  record: specialDiseaseApi,
  assessment: specialDiseaseAssessmentApi,
  indicator: specialDiseaseIndicatorApi,
  followTemplate: specialDiseaseFollowTemplateApi,
}
