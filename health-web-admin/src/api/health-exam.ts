import request from '@/utils/request'

export interface HealthExamListParams {
  patientId?: number
  empi?: string
  examType?: string
  startDate?: string
  endDate?: string
  page?: number
  size?: number
}

export interface HealthExamListResult {
  total: number
  list: HealthExamListItem[]
}

export interface HealthExamListItem {
  id: number
  examNo: string
  patientId: number
  patientName: string
  empi: string
  examType: string
  examDate: string
  examOrg: string
  status: string
  totalScore: number
  abnormalCount: number
}

export interface HealthExamDetailDTO {
  id: number
  examNo: string
  patientId: number
  patientName: string
  empi: string
  examType: string
  examDate: string
  examOrg: string
  examiner: string
  status: string
  totalScore: number
  healthAssessment: string
  suggestions: string
  abnormalCount: number
  labResults: LabResultDTO[]
  examResults: ExamResultDTO[]
}

export interface LabResultDTO {
  id: number
  labCategory: string
  labItemName: string
  labItemCode: string
  resultValue: number
  resultUnit: string
  referenceMin: number
  referenceMax: number
  referenceRange: string
  isAbnormal: boolean
  abnormalFlag: string
}

export interface ExamResultDTO {
  id: number
  examCategory: string
  examItemName: string
  examItemCode: string
  resultValue: string
  isAbnormal: boolean
  examinerComment: string
}

export interface ExamStatistics {
  totalExams: number
  latestExamDate: string
  avgScore: number
  totalAbnormalItems: number
}

// 获取体检列表
export function getHealthExamList(params: HealthExamListParams) {
  return request.get<HealthExamListResult>('/api/management/health-exams', { params })
}

// 获取体检详情
export function getHealthExamDetail(id: number) {
  return request.get<HealthExamDetailDTO>(`/api/management/health-exams/${id}`)
}

// 获取最新体检
export function getLatestHealthExam(patientId: number) {
  return request.get<HealthExamDetailDTO>('/api/management/health-exams/latest', { 
    params: { patientId } 
  })
}

// 获取体检统计
export function getHealthExamStatistics(patientId: number) {
  return request.get<ExamStatistics>('/api/management/health-exams/statistics', {
    params: { patientId }
  })
}
