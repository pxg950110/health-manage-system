import apiClient from './client'

export interface StatisticsRequest {
  start_date?: string
  end_date?: string
  data_type?: string
  time_granularity?: string
  include_trends?: boolean
  compare_with_previous?: boolean
  limit?: number
}

export interface MetricStatistics {
  metric_name: string
  average: number
  minimum: number
  maximum: number
  latest: number
  count: number
  standard_deviation?: number
  change_percentage?: number
  trend?: string
}

export interface TrendDataPoint {
  date: string
  value: number
  data_type?: string
  metric_name?: string
}

export interface HealthStatistics {
  user_id?: number
  start_date?: string
  end_date?: string
  total_records?: number
  statistics_by_type?: Record<string, MetricStatistics>
  trend_data?: TrendDataPoint[]
  health_score?: number
  summary?: string
  abnormal_metrics_count?: number
  normal_metrics_count?: number
}

export interface DashboardSummary {
  total_patients: number
  total_health_records: number
  total_chronic_patients: number
  total_follow_ups: number
  today_alerts: number
  pending_tasks: number
}

export interface PatientStatistics {
  total: number
  by_gender: Record<string, number>
  by_age_group: Record<string, number>
  by_status: Record<string, number>
  by_risk_level: Record<string, number>
}

export interface ChronicDiseaseStatistics {
  disease_name: string
  patient_count: number
  controlled_count: number
  uncontrolled_count: number
  control_rate: number
}

export interface FollowUpStatistics {
  total: number
  completed: number
  pending: number
  overdue: number
  completion_rate: number
}

export const statisticsApi = {
  getHealthStatistics: async (data: StatisticsRequest): Promise<HealthStatistics> => {
    const response = await apiClient.post('/health-statistics', data)
    return response.data
  },

  getMetricStatistics: async (dataType: string, metricName?: string): Promise<MetricStatistics> => {
    const response = await apiClient.get(`/health-statistics/metrics/${dataType}`, {
      params: { metric_name: metricName }
    })
    return response.data
  },

  getTrends: async (dataType: string, metricName?: string, granularity?: string): Promise<Record<string, unknown>> => {
    const response = await apiClient.get(`/health-statistics/trends/${dataType}`, {
      params: { metric_name: metricName, granularity }
    })
    return response.data
  },

  getSummary: async (days?: number): Promise<Record<string, unknown>> => {
    const response = await apiClient.get('/health-statistics/summary', {
      params: { days }
    })
    return response.data
  },

  getDashboardSummary: async (): Promise<DashboardSummary> => {
    const response = await apiClient.get('/dashboard/summary')
    return response.data
  },

  getPatientStatistics: async (): Promise<PatientStatistics> => {
    const response = await apiClient.get('/patients/statistics')
    return response.data
  },

  getChronicDiseaseStatistics: async (): Promise<ChronicDiseaseStatistics[]> => {
    const response = await apiClient.get('/chronic-diseases/statistics')
    return response.data
  },

  getFollowUpStatistics: async (): Promise<FollowUpStatistics> => {
    const response = await apiClient.get('/follow-ups/statistics')
    return response.data
  },

  exportReport: async (data: { report_type: string; start_date: string; end_date: string; format?: string }): Promise<{ download_url: string }> => {
    const response = await apiClient.post('/reports/export', data)
    return response.data
  }
}
