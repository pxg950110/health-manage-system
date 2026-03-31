/**
 * CDR (临床数据仓库) API 接口
 */
import client from './client'

// ============ 类型定义 ============

export interface CdrPatient {
  empi: string
  patientName: string
  idCard: string
  gender: string
  birthDate: string
  phone?: string
}

export interface CdrDiagnosis {
  id: number
  empi: string
  visitId: string
  visitType: 'outpatient' | 'inpatient'
  visitDate: string
  deptCode: string
  deptName: string
  doctorName: string
  diagnosisType: 'main' | 'secondary'
  diagnosisCode: string
  diagnosisName: string
  diagnosisDate: string
  createdAt: string
}

export interface CdrLabResult {
  itemCode: string
  itemName: string
  resultValue: string
  resultUnit: string
  referenceRange: string
  abnormalFlag: 'N' | 'H' | 'L' | 'HH' | 'LL'
  resultIndicator: string
}

export interface CdrLabReport {
  id: number
  empi: string
  orderId: string
  orderNo: string
  orderDate: string
  examType: string
  specimenType: string
  reportId: string
  reportNo: string
  reportDate: string
  reportStatus: string
  reporterName: string
  reviewerName: string
  reviewTime: string
  results: CdrLabResult[]
  createdAt: string
}

export interface CdrPrescription {
  id: number
  empi: string
  prescriptionId: string
  prescriptionNo: string
  prescriptionDate: string
  deptName: string
  doctorName: string
  items: CdrPrescriptionItem[]
  createdAt: string
}

export interface CdrPrescriptionItem {
  drugCode: string
  drugName: string
  specification: string
  dosage: string
  unit: string
  frequency: string
  usageMethod: string
  days: number
  quantity: number
}

export interface CdrExamReport {
  id: number
  empi: string
  orderId: string
  orderNo: string
  examDate: string
  examType: string
  examPart: string
  reportId: string
  reportNo: string
  reportDate: string
  reportStatus: string
  reportText: string
  conclusion: string
  reporterName: string
  reviewerName: string
  imageUrls: string[]
  createdAt: string
}

export interface CdrInpatientRecord {
  id: number
  empi: string
  visitId: string
  admissionDate: string
  dischargeDate: string
  deptName: string
  wardName: string
  bedNo: string
  admissionDiagnosis: string
  dischargeDiagnosis: string
  dischargeType: string
  totalCost: number
  createdAt: string
}

export interface CdrSyncStatus {
  dataType: string
  lastSyncTime: string
  syncCount: number
  status: 'success' | 'failed' | 'syncing'
}

export interface CdrDashboard {
  syncStatus: CdrSyncStatus[]
  todaySyncCount: number
  totalPatients: number
  totalLabReports: number
  totalDiagnoses: number
  totalPrescriptions: number
  totalExamReports: number
  pendingAlerts: number
  recentSyncs: {
    time: string
    type: string
    count: number
    status: string
  }[]
}

export interface LabTrendPoint {
  date: string
  value: number
  abnormalFlag: string
}

export interface LabTrend {
  itemCode: string
  itemName: string
  unit: string
  referenceMin: number
  referenceMax: number
  data: LabTrendPoint[]
}

// ============ API 接口 ============

export const cdrApi = {
  // CDR 总览数据
  getDashboard: () =>
    client.get<CdrDashboard>('/cdr/dashboard'),

  // 同步状态
  getSyncStatus: () =>
    client.get<CdrSyncStatus[]>('/cdr/sync-status'),

  // 诊断历史
  getDiagnoses: (params: { empi?: string; patientId?: number; page?: number; pageSize?: number }) =>
    client.get<{ list: CdrDiagnosis[]; total: number }>('/cdr/diagnoses', { params }),

  // 检验报告列表
  getLabReports: (params: { empi?: string; patientId?: number; page?: number; pageSize?: number }) =>
    client.get<{ list: CdrLabReport[]; total: number }>('/cdr/lab-reports', { params }),

  // 检验报告详情
  getLabReport: (id: number) =>
    client.get<CdrLabReport>(`/api/cdr/lab-reports/${id}`),

  // 检验趋势
  getLabTrend: (params: { empi: string; itemCodes?: string[]; startDate?: string; endDate?: string }) =>
    client.get<LabTrend[]>('/cdr/lab-trend', { params }),

  // 处方列表
  getPrescriptions: (params: { empi?: string; patientId?: number; page?: number; pageSize?: number }) =>
    client.get<{ list: CdrPrescription[]; total: number }>('/cdr/prescriptions', { params }),

  // 检查报告列表
  getExamReports: (params: { empi?: string; patientId?: number; page?: number; pageSize?: number }) =>
    client.get<{ list: CdrExamReport[]; total: number }>('/cdr/exam-reports', { params }),

  // 检查报告详情
  getExamReport: (id: number) =>
    client.get<CdrExamReport>(`/api/cdr/exam-reports/${id}`),

  // 住院记录
  getInpatientRecords: (params: { empi?: string; patientId?: number; page?: number; pageSize?: number }) =>
    client.get<{ list: CdrInpatientRecord[]; total: number }>('/cdr/inpatient', { params }),
}

export default cdrApi
