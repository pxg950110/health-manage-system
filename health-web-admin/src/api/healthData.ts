import apiClient from './client'

export interface HealthExam {
  id: number
  empiId: number
  examNo: string
  examDate: string
  examType: string
  examOrg: string
  totalPrice: number
  status: string
  conclusion: string
  suggestion: string
  examiner: string
}

export interface ExamResult {
  id: number
  examId: number
  examItemCode: string
  examItemName: string
  examCategory: string
  examPart: string
  result: string
  resultUnit: string
  isAbnormal: boolean
  abnormalFlag: string
  refRange: string
  description: string
}

export interface LabResult {
  id: number
  examId: number
  labItemCode: string
  labItemName: string
  labCategory: string
  result: string
  resultUnit: string
  isAbnormal: boolean
  abnormalFlag: string
  refRangeLow: number
  refRangeHigh: number
  description: string
}

export interface OutpatientVisit {
  id: number
  empiId: number
  visitNo: string
  visitDate: string
  visitType: string
  deptName: string
  doctorName: string
  chiefComplaint: string
  diagnosisText: string
  treatmentPlan: string
  status: string
}

export interface InpatientAdmission {
  id: number
  empiId: number
  admissionNo: string
  admissionDate: string
  dischargeDate: string
  deptName: string
  ward: string
  bedNo: string
  attendingDoctorName: string
  admissionDiagnosis: string
  dischargeDiagnosis: string
  status: string
  totalDays: number
}

export const healthDataApi = {
  getExamsByEmpi: (empiId: number) => 
    apiClient.get<HealthExam[]>(`/health/patient-records/exams/empi/${empiId}`),
  
  getExamById: (id: number) => 
    apiClient.get<HealthExam>(`/health/patient-records/exams/${id}`),
  
  getExamResults: (examId: number) => 
    apiClient.get<ExamResult[]>(`/health/patient-records/exams/${examId}/exam-results`),
  
  getLabResults: (examId: number) => 
    apiClient.get<LabResult[]>(`/health/patient-records/exams/${examId}/lab-results`),
  
  getVisitsByEmpi: (empiId: number) => 
    apiClient.get<OutpatientVisit[]>(`/health/patient-records/visits/empi/${empiId}`),
  
  getVisitById: (id: number) => 
    apiClient.get<OutpatientVisit>(`/health/patient-records/visits/${id}`),
  
  getAdmissionsByEmpi: (empiId: number) => 
    apiClient.get<InpatientAdmission[]>(`/health/patient-records/admissions/empi/${empiId}`),
  
  getCurrentAdmission: (empiId: number) => 
    apiClient.get<InpatientAdmission>(`/health/patient-records/admissions/current/${empiId}`),
}
