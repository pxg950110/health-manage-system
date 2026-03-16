import apiClient from './client'

// 仪表盘相关类型定义
export interface OverviewStats {
  totalPatients: number
  todayNew: number
  pendingFollowUp: number
  highRisk: number
  totalGrowth?: number
  todayGrowth?: number
  followUpGrowth?: number
  riskGrowth?: number
  // 兼容snake_case
  total_patients?: number
  today_new?: number
  pending_follow_up?: number
  high_risk?: number
  total_growth?: number
  today_growth?: number
  follow_up_growth?: number
  risk_growth?: number
}

export interface PatientDistribution {
  status_distribution: Record<string, number>
  risk_distribution: Record<string, number>
  gender_distribution: Record<string, number>
  age_distribution: Record<string, number>
}

export interface ChronicDiseaseStat {
  diseaseName?: string
  patientCount?: number
  controlledCount?: number
  uncontrolledCount?: number
  controlRate?: number
  color?: string
  // 兼容snake_case
  disease_name?: string
  patient_count?: number
  controlled_count?: number
  uncontrolled_count?: number
  control_rate?: number
}

export interface TodoItem {
  id: number
  type: string
  title: string
  description: string
  count: number
  urgent: boolean
  path: string
  icon?: string  // 前端使用的图标名称
  time?: string
  priority?: string
  completed?: boolean
}

export interface HealthAlert {
  id: number
  patient_id: number
  patient_name: string
  message: string
  level: 'high' | 'medium' | 'low'
  time: string
}

export interface RecentActivity {
  id: number
  user: string
  action: string
  target: string
  time: string
  type: 'primary' | 'success' | 'info' | 'warning'
}

export interface DashboardData {
  overview_stats: OverviewStats
  patient_distribution: PatientDistribution
  chronic_disease_stats: ChronicDiseaseStat[]
  todo_list: TodoItem[]
  health_alerts: HealthAlert[]
  recent_activities: RecentActivity[]
}

/**
 * 仪表盘API
 */
export const dashboardApi = {
  /**
   * 获取仪表盘完整数据
   */
  getDashboardData: async (): Promise<DashboardData> => {
    return await apiClient.get('/dashboard')
  },

  /**
   * 获取概览统计
   */
  getOverviewStats: async (): Promise<OverviewStats> => {
    return await apiClient.get('/dashboard/overview')
  },

  /**
   * 获取患者分布
   */
  getPatientDistribution: async (): Promise<PatientDistribution> => {
    return await apiClient.get('/dashboard/patient-distribution')
  },

  /**
   * 获取慢病统计
   */
  getChronicDiseaseStats: async (): Promise<ChronicDiseaseStat[]> => {
    return await apiClient.get('/dashboard/chronic-stats')
  },

  /**
   * 获取待办事项
   */
  getTodoList: async (): Promise<TodoItem[]> => {
    return await apiClient.get('/dashboard/todos')
  },

  /**
   * 获取健康预警
   */
  getHealthAlerts: async (): Promise<HealthAlert[]> => {
    return await apiClient.get('/dashboard/alerts')
  },

  /**
   * 获取最近活动
   */
  getRecentActivities: async (limit = 10): Promise<RecentActivity[]> => {
    return await apiClient.get('/dashboard/activities', {
      params: { limit }
    })
  }
}
