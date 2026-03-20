/**
 * 专病科研汇总 API
 * 用于科研数据分析和导出
 */
import apiClient from '../client'
import type {
  ResearchSummaryV2,
  RiskLevel,
  TrendDirection,
  PaginationParams,
  ApiResponse
} from './types'

// ==================== 类型定义 ====================

/** 科研汇总查询参数 */
export interface ResearchSummaryParams {
  diseaseId: string
  startDate: string
  endDate: string
  indicatorCodes?: string[]
  groupBy?: 'month' | 'quarter' | 'year'
}

/** 指标分布查询参数 */
export interface IndicatorDistributionParams {
  diseaseId: string
  indicatorCode: string
  bins?: number
  dateRange?: {
    start: string
    end: string
  }
}

/** 指标分布数据 */
export interface IndicatorDistribution {
  code: string
  name: string
  unit?: string
  bins: Array<{
    range: { min: number; max: number }
    count: number
    percentage: number
  }>
  statistics: {
    mean: number
    median: number
    mode?: number
    stdDev: number
    variance: number
    min: number
    max: number
    q1: number
    q3: number
    iqr: number
  }
  normalRange?: {
    min: number
    max: number
    withinRangePercentage: number
  }
}

/** 队列分析参数 */
export interface CohortAnalysisParams {
  diseaseId: string
  startDate: string
  endDate: string
  cohortBy: 'diagnosis_date' | 'first_visit' | 'enrollment_date'
  interval: 'month' | 'quarter' | 'year'
  indicators?: string[]
  outcomes?: string[]
}

/** 队列分析结果 */
export interface CohortAnalysisResult {
  diseaseId: string
  period: { start: string; end: string }
  cohorts: Array<{
    period: string
    patientCount: number
    retention: Array<{
      interval: number
      count: number
      percentage: number
    }>
    indicatorAverages: Record<string, number>
    outcomes: Record<string, number>
  }>
}

/** 相关性分析参数 */
export interface CorrelationAnalysisParams {
  diseaseId: string
  indicatorCodes: string[]
  dateRange?: {
    start: string
    end: string
  }
  method?: 'pearson' | 'spearman'
}

/** 相关性分析结果 */
export interface CorrelationAnalysisResult {
  diseaseId: string
  method: 'pearson' | 'spearman'
  matrix: Array<{
    indicator1: string
    indicator2: string
    coefficient: number
    pValue: number
    significance: boolean
  }>
}

/** 趋势分析参数 */
export interface TrendAnalysisParams {
  diseaseId: string
  indicatorCode: string
  startDate: string
  endDate: string
  granularity: 'day' | 'week' | 'month'
  smoothing?: 'none' | 'moving_average' | 'exponential'
}

/** 趋势分析结果 */
export interface TrendAnalysisResult {
  diseaseId: string
  indicatorCode: string
  granularity: 'day' | 'week' | 'month'
  data: Array<{
    date: string
    value: number
    smoothedValue?: number
    count: number
  }>
  trend: {
    direction: TrendDirection
    slope: number
    r2: number
    confidence: number
  }
  seasonality?: {
    detected: boolean
    period?: number
    peaks?: string[]
  }
}

/** 导出参数 */
export interface ExportParams {
  diseaseId: string
  format: 'csv' | 'excel' | 'json'
  includeIndicators: string[]
  includeDemographics?: boolean
  includeHistory?: boolean
  dateRange?: {
    start: string
    end: string
  }
  filters?: {
    riskLevels?: RiskLevel[]
    ageGroups?: string[]
    gender?: ('male' | 'female')[]
  }
  anonymize?: boolean
}

/** 导出任务状态 */
export interface ExportTask {
  taskId: string
  diseaseId: string
  status: 'pending' | 'processing' | 'completed' | 'failed'
  progress: number
  totalRecords?: number
  processedRecords?: number
  downloadUrl?: string
  expiresAt?: string
  error?: string
  createdAt: string
}

// ==================== API 接口 ====================

export const chronicDiseaseResearchApi = {
  // ========== 汇总数据 ==========

  /**
   * 获取科研汇总
   */
  getSummary: (params: ResearchSummaryParams) =>
    apiClient.get<ApiResponse<ResearchSummaryV2>>(
      '/api/chronic-disease-research/summary',
      { params }
    ),

  /**
   * 获取人群统计
   */
  getPopulationStats: (diseaseId: string, params: {
    startDate: string
    endDate: string
  }) =>
    apiClient.get<ApiResponse<ResearchSummaryV2['population']>>(
      `/api/chronic-disease-research/${diseaseId}/population`,
      { params }
    ),

  /**
   * 获取指标统计
   */
  getIndicatorStats: (diseaseId: string, params: {
    indicatorCodes: string[]
    startDate?: string
    endDate?: string
  }) =>
    apiClient.get<ApiResponse<ResearchSummaryV2['indicatorStats']>>(
      `/api/chronic-disease-research/${diseaseId}/indicators`,
      { params }
    ),

  // ========== 分布分析 ==========

  /**
   * 获取指标分布
   */
  getIndicatorDistribution: (params: IndicatorDistributionParams) =>
    apiClient.get<ApiResponse<IndicatorDistribution>>(
      '/api/chronic-disease-research/distribution',
      { params }
    ),

  /**
   * 批量获取指标分布
   */
  getIndicatorDistributions: (diseaseId: string, params: {
    indicatorCodes: string[]
    dateRange?: { start: string; end: string }
  }) =>
    apiClient.post<ApiResponse<Record<string, IndicatorDistribution>>>(
      `/api/chronic-disease-research/${diseaseId}/distributions`,
      params
    ),

  // ========== 队列分析 ==========

  /**
   * 执行队列分析
   */
  analyzeCohort: (params: CohortAnalysisParams) =>
    apiClient.post<ApiResponse<CohortAnalysisResult>>(
      '/api/chronic-disease-research/cohort',
      params
    ),

  // ========== 相关性分析 ==========

  /**
   * 执行相关性分析
   */
  analyzeCorrelation: (params: CorrelationAnalysisParams) =>
    apiClient.post<ApiResponse<CorrelationAnalysisResult>>(
      '/api/chronic-disease-research/correlation',
      params
    ),

  // ========== 趋势分析 ==========

  /**
   * 执行趋势分析
   */
  analyzeTrend: (params: TrendAnalysisParams) =>
    apiClient.post<ApiResponse<TrendAnalysisResult>>(
      '/api/chronic-disease-research/trend',
      params
    ),

  /**
   * 批量趋势分析
   */
  analyzeTrends: (diseaseId: string, params: {
    indicatorCodes: string[]
    startDate: string
    endDate: string
    granularity?: 'day' | 'week' | 'month'
  }) =>
    apiClient.post<ApiResponse<Record<string, TrendAnalysisResult>>>(
      `/api/chronic-disease-research/${diseaseId}/trends`,
      params
    ),

  // ========== 数据导出 ==========

  /**
   * 创建导出任务
   */
  createExportTask: (params: ExportParams) =>
    apiClient.post<ApiResponse<ExportTask>>(
      '/api/chronic-disease-research/export',
      params
    ),

  /**
   * 获取导出任务状态
   */
  getExportTaskStatus: (taskId: string) =>
    apiClient.get<ApiResponse<ExportTask>>(
      `/api/chronic-disease-research/export/${taskId}`
    ),

  /**
   * 获取导出历史
   */
  getExportHistory: (diseaseId?: string, params?: PaginationParams) =>
    apiClient.get<ApiResponse<{ tasks: ExportTask[]; total: number }>>(
      '/api/chronic-disease-research/export/history',
      { params: { diseaseId, ...params } }
    ),

  /**
   * 取消导出任务
   */
  cancelExportTask: (taskId: string) =>
    apiClient.delete<ApiResponse<void>>(
      `/api/chronic-disease-research/export/${taskId}`
    ),

  /**
   * 下载导出文件
   */
  downloadExportFile: (taskId: string) =>
    apiClient.get<Blob>(
      `/api/chronic-disease-research/export/${taskId}/download`,
      { responseType: 'blob' }
    ),

  // ========== 报告生成 ==========

  /**
   * 生成研究报告
   */
  generateReport: (diseaseId: string, params: {
    title: string
    period: { start: string; end: string }
    sections: Array<'summary' | 'population' | 'indicators' | 'trends' | 'distribution'>
    format: 'pdf' | 'word' | 'html'
  }) =>
    apiClient.post<ApiResponse<{ reportId: string; downloadUrl: string }>>(
      `/api/chronic-disease-research/${diseaseId}/report`,
      params
    ),

  /**
   * 获取报告模板
   */
  getReportTemplates: (diseaseId: string) =>
    apiClient.get<ApiResponse<Array<{
      id: string
      name: string
      description: string
      sections: string[]
    }>>>(
      `/api/chronic-disease-research/${diseaseId}/report-templates`
    ),

  // ========== 数据质量 ==========

  /**
   * 获取数据质量报告
   */
  getDataQualityReport: (diseaseId: string, params?: {
    startDate?: string
    endDate?: string
  }) =>
    apiClient.get<ApiResponse<{
      totalRecords: number
      completeness: Record<string, number>
      accuracy: Record<string, number>
      timeliness: {
        averageDelay: number
        delayedRecords: number
      }
      consistency: {
        duplicateRecords: number
        conflictingValues: number
      }
    }>>(
      `/api/chronic-disease-research/${diseaseId}/data-quality`,
      { params }
    ),
}

export default chronicDiseaseResearchApi
