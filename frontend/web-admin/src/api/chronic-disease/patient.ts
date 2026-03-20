/**
 * 专病患者记录 API
 * 用于管理从CDR派生的患者专病记录
 */
import apiClient from '../client'
import type {
  PatientDiseaseRecordV2,
  IndicatorValue,
  RiskLevel,
  TrendDirection,
  PaginationParams,
  PaginatedResponse,
  ApiResponse
} from './types'

// ==================== 类型定义 ====================

/** 患者列表搜索参数 */
export interface PatientSearchParams extends PaginationParams {
  diseaseId: string
  keyword?: string
  riskLevel?: RiskLevel
  indicatorCode?: string
  indicatorStatus?: 'normal' | 'warning' | 'critical' | 'unknown'
  hasFollowUpDue?: boolean
  diagnosisDateStart?: string
  diagnosisDateEnd?: string
  ageGroup?: string
  gender?: 'male' | 'female'
}

/** 指标查询参数 */
export interface IndicatorQueryParams {
  diseaseId: string
  indicatorCodes?: string[]
  startDate?: string
  endDate?: string
  limit?: number
}

/** 趋势查询参数 */
export interface TrendQueryParams {
  diseaseId: string
  indicatorCode: string
  period?: '3m' | '6m' | '1y' | 'all'
}

/** 历史记录查询参数 */
export interface HistoryQueryParams {
  diseaseId: string
  types?: ('diagnosis' | 'lab' | 'prescription' | 'exam')[]
  startDate?: string
  endDate?: string
  limit?: number
}

/** 患者历史记录 */
export interface PatientHistory {
  diagnoses: Array<{
    diagnosisCode: string
    diagnosisName: string
    diagnosisDate: string
    department?: string
    doctor?: string
    visitType?: string
  }>
  labReports: Array<{
    reportId: string
    examType: string
    reportDate: string
    abnormalCount: number
    totalCount: number
    results: Array<{
      itemCode: string
      itemName: string
      resultValue: string
      unit?: string
      abnormalFlag?: string
    }>
  }>
  prescriptions: Array<{
    prescriptionId: string
    prescriptionDate: string
    department?: string
    doctor?: string
    items: Array<{
      drugName: string
      dosage: string
      frequency: string
    }>
  }>
  examReports: Array<{
    reportId: string
    examType: string
    examDate: string
    conclusion?: string
    reportDoctor?: string
  }>
}

/** 指标趋势数据 */
export interface IndicatorTrend {
  code: string
  name: string
  unit?: string
  data: Array<{
    date: string
    value: number
    status: 'normal' | 'warning' | 'critical' | 'unknown'
  }>
  trend: TrendDirection
  changeRate?: number
  referenceRange?: {
    min?: number
    max?: number
  }
}

/** 患者摘要数据 */
export interface PatientSummary {
  empi: string
  patientName: string
  gender: 'male' | 'female' | 'unknown'
  birthDate: string
  phone?: string

  // 专病相关
  diseaseId: string
  diseaseCode: string
  diagnosisDate: string
  riskLevel: RiskLevel

  // 当前指标
  currentIndicators: Record<string, {
    value: number | string
    date: string
    status: 'normal' | 'warning' | 'critical'
    trend: TrendDirection
  }>

  // 随访状态
  followUpStatus: {
    lastFollowUpDate?: string
    nextFollowUpDate?: string
    complianceRate?: number
  }
}

/** 随访记录 */
export interface FollowUpRecord {
  id: string
  empi: string
  diseaseCode: string
  followUpDate: string
  followUpType: 'routine' | 'phone' | 'home_visit' | 'outpatient'
  status: 'completed' | 'pending'
  followUpBy: string
  summary: string
  chiefComplaint?: string
  medicationStatus?: 'regular' | 'irregular' | 'stopped' | 'not_prescribed'
  lifestyleAssessment?: string[]
  adverseReactions?: string
  healthGuidance?: string
  indicatorValues?: Record<string, {
    value: number
    status: 'normal' | 'warning' | 'critical' | 'unknown'
  }>
  nextFollowUpDate?: string
  reminderEnabled?: boolean
  createdAt: string
  updatedAt: string
}

/** 创建/更新随访记录参数 */
export interface FollowUpFormData {
  empi: string
  diseaseCode: string
  followUpDate: string
  followUpType: 'routine' | 'phone' | 'home_visit' | 'outpatient'
  status: 'completed' | 'pending'
  followUpBy: string
  summary: string
  chiefComplaint?: string
  medicationStatus?: 'regular' | 'irregular' | 'stopped' | 'not_prescribed'
  lifestyleAssessment?: string[]
  adverseReactions?: string
  healthGuidance?: string
  indicatorValues?: Record<string, {
    value: number | null
    status: string
  }>
  nextFollowUpDate?: string
  reminderEnabled?: boolean
}

// ==================== API 接口 ====================

export const chronicDiseasePatientApi = {
  // ========== 患者列表 ==========

  /**
   * 获取专病患者列表
   */
  list: (params: PatientSearchParams) =>
    apiClient.get<ApiResponse<PaginatedResponse<PatientDiseaseRecordV2>>>(
      '/api/chronic-disease-patients',
      { params }
    ),

  /**
   * 获取患者详情
   */
  get: (empi: string, diseaseId: string) =>
    apiClient.get<ApiResponse<PatientDiseaseRecordV2>>(
      `/api/chronic-disease-patients/${empi}`,
      { params: { diseaseId } }
    ),

  /**
   * 获取患者摘要（轻量级）
   */
  getSummary: (empi: string, diseaseId: string) =>
    apiClient.get<ApiResponse<PatientSummary>>(
      `/api/chronic-disease-patients/${empi}/summary`,
      { params: { diseaseId } }
    ),

  /**
   * 批量获取患者摘要
   */
  getSummaries: (empis: string[], diseaseId: string) =>
    apiClient.post<ApiResponse<Record<string, PatientSummary>>>(
      '/api/chronic-disease-patients/summaries',
      { empis, diseaseId }
    ),

  // ========== 指标数据 ==========

  /**
   * 获取患者指标值
   */
  getIndicators: (empi: string, params: IndicatorQueryParams) =>
    apiClient.get<ApiResponse<Record<string, IndicatorValue>>>(
      `/api/chronic-disease-patients/${empi}/indicators`,
      { params }
    ),

  /**
   * 获取单个指标历史
   */
  getIndicatorHistory: (empi: string, params: {
    diseaseId: string
    indicatorCode: string
    startDate?: string
    endDate?: string
    limit?: number
  }) =>
    apiClient.get<ApiResponse<Array<{
      date: string
      value: number
      status: 'normal' | 'warning' | 'critical'
    }>>>(
      `/api/chronic-disease-patients/${empi}/indicators/${params.indicatorCode}/history`,
      { params }
    ),

  /**
   * 获取指标趋势
   */
  getIndicatorTrend: (empi: string, params: TrendQueryParams) =>
    apiClient.get<ApiResponse<IndicatorTrend>>(
      `/api/chronic-disease-patients/${empi}/trends`,
      { params }
    ),

  /**
   * 获取多个指标趋势
   */
  getIndicatorTrends: (empi: string, params: {
    diseaseId: string
    indicatorCodes: string[]
    period?: '3m' | '6m' | '1y' | 'all'
  }) =>
    apiClient.post<ApiResponse<Record<string, IndicatorTrend>>>(
      `/api/chronic-disease-patients/${empi}/trends/batch`,
      params
    ),

  // ========== 历史数据 ==========

  /**
   * 获取患者CDR历史
   */
  getHistory: (empi: string, params: HistoryQueryParams) =>
    apiClient.get<ApiResponse<PatientHistory>>(
      `/api/chronic-disease-patients/${empi}/history`,
      { params }
    ),

  /**
   * 获取诊断历史
   */
  getDiagnosisHistory: (empi: string, params: {
    diseaseId: string
    limit?: number
  }) =>
    apiClient.get<ApiResponse<PatientHistory['diagnoses']>>(
      `/api/chronic-disease-patients/${empi}/diagnoses`,
      { params }
    ),

  /**
   * 获取检验历史
   */
  getLabHistory: (empi: string, params: {
    diseaseId: string
    startDate?: string
    endDate?: string
    limit?: number
  }) =>
    apiClient.get<ApiResponse<PatientHistory['labReports']>>(
      `/api/chronic-disease-patients/${empi}/labs`,
      { params }
    ),

  // ========== 风险评估 ==========

  /**
   * 更新风险等级
   */
  updateRiskLevel: (empi: string, diseaseId: string, riskLevel: RiskLevel, reason?: string) =>
    apiClient.patch<ApiResponse<void>>(
      `/api/chronic-disease-patients/${empi}/risk-level`,
      { diseaseId, riskLevel, reason }
    ),

  /**
   * 批量计算风险等级
   */
  calculateRiskLevels: (diseaseId: string) =>
    apiClient.post<ApiResponse<{ updated: number; distribution: Record<RiskLevel, number> }>>(
      `/api/chronic-disease-patients/calculate-risk`,
      { diseaseId }
    ),

  // ========== 患者识别 ==========

  /**
   * 扫描识别新患者
   */
  scanNewPatients: (diseaseId: string) =>
    apiClient.post<ApiResponse<{
      newCount: number
      totalCount: number
      scannedAt: string
    }>>(
      '/api/chronic-disease-patients/scan',
      { diseaseId }
    ),

  /**
   * 刷新患者数据
   */
  refreshPatientData: (empi: string, diseaseId: string) =>
    apiClient.post<ApiResponse<PatientDiseaseRecordV2>>(
      `/api/chronic-disease-patients/${empi}/refresh`,
      { diseaseId }
    ),

  /**
   * 批量刷新患者数据
   */
  batchRefreshPatientData: (diseaseId: string) =>
    apiClient.post<ApiResponse<{ refreshed: number; failed: number }>>(
      '/api/chronic-disease-patients/batch-refresh',
      { diseaseId }
    ),

  // ========== 统计 ==========

  /**
   * 获取专病统计数据
   */
  getStatistics: (diseaseId: string, params?: {
    period?: 'today' | 'week' | 'month' | 'quarter' | 'year'
  }) =>
    apiClient.get<ApiResponse<{
      totalPatients: number
      newPatients: number
      byRiskLevel: Record<RiskLevel, number>
      byAgeGroup: Record<string, number>
      byGender: Record<string, number>
      indicatorStats: Record<string, {
        abnormalRate: number
        averageValue: number
        trend: TrendDirection
      }>
    }>>(
      `/api/chronic-disease/${diseaseId}/statistics`,
      { params }
    ),

  /**
   * 获取待随访患者
   */
  getPendingFollowUps: (diseaseId: string, params?: PaginationParams) =>
    apiClient.get<ApiResponse<PaginatedResponse<{
      empi: string
      patientName: string
      riskLevel: RiskLevel
      nextFollowUpDate: string
      overdue: boolean
    }>>>(
      `/api/chronic-disease/${diseaseId}/pending-follow-ups`,
      { params }
    ),

  // ========== 导出 ==========

  /**
   * 导出患者列表
   */
  exportPatients: (diseaseId: string, params?: {
    riskLevel?: RiskLevel
    format?: 'csv' | 'excel'
  }) =>
    apiClient.get<Blob>(
      `/api/chronic-disease/${diseaseId}/patients/export`,
      { params, responseType: 'blob' }
    ),

  // ========== 随访管理 ==========

  /**
   * 获取患者随访记录列表
   */
  getFollowUps: (empi: string, diseaseId: string, params?: PaginationParams) =>
    apiClient.get<ApiResponse<PaginatedResponse<FollowUpRecord>>>(
      `/api/chronic-disease-patients/${empi}/follow-ups`,
      { params: { diseaseId, ...params } }
    ),

  /**
   * 获取随访详情
   */
  getFollowUpDetail: (empi: string, diseaseId: string, followUpId: string) =>
    apiClient.get<ApiResponse<FollowUpRecord>>(
      `/api/chronic-disease-patients/${empi}/follow-ups/${followUpId}`,
      { params: { diseaseId } }
    ),

  /**
   * 创建随访记录
   */
  createFollowUp: (empi: string, diseaseId: string, data: FollowUpFormData) =>
    apiClient.post<ApiResponse<FollowUpRecord>>(
      `/api/chronic-disease-patients/${empi}/follow-ups`,
      { ...data, diseaseId }
    ),

  /**
   * 更新随访记录
   */
  updateFollowUp: (empi: string, diseaseId: string, followUpId: string, data: Partial<FollowUpFormData>) =>
    apiClient.put<ApiResponse<FollowUpRecord>>(
      `/api/chronic-disease-patients/${empi}/follow-ups/${followUpId}`,
      { ...data, diseaseId }
    ),

  /**
   * 删除随访记录
   */
  deleteFollowUp: (empi: string, diseaseId: string, followUpId: string) =>
    apiClient.delete<ApiResponse<void>>(
      `/api/chronic-disease-patients/${empi}/follow-ups/${followUpId}`,
      { params: { diseaseId } }
    ),

  /**
   * 获取当前指标值
   */
  getCurrentIndicators: (empi: string, diseaseId: string) =>
    apiClient.get<ApiResponse<Record<string, {
      value: number | string
      date: string
      status: 'normal' | 'warning' | 'critical' | 'unknown'
      trend: TrendDirection
      changeRate?: number
    }>>>(
      `/api/chronic-disease-patients/${empi}/indicators/current`,
      { params: { diseaseId } }
    ),
}

export default chronicDiseasePatientApi
