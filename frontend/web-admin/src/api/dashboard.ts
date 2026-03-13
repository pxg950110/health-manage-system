import apiClient from './client'

// 仪表盘相关类型定义
export interface OverviewStats {
  total_patients: number
  today_new: number
  pending_follow_up: number
  high_risk: number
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
  disease_name: string
  patient_count: number
  controlled_count: number
  uncontrolled_count: number
  control_rate: number
  color: string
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
    const response = await apiClient.get('/dashboard')
    return response.data
  },

  /**
   * 获取概览统计
   */
  getOverviewStats: async (): Promise<OverviewStats> => {
    const response = await apiClient.get('/dashboard/overview')
    return response.data
  },

  /**
   * 获取患者分布
   */
  getPatientDistribution: async (): Promise<PatientDistribution> => {
    const response = await apiClient.get('/dashboard/patient-distribution')
    return response.data
  },

  /**
   * 获取慢病统计
   */
  getChronicDiseaseStats: async (): Promise<ChronicDiseaseStat[]> => {
    const response = await apiClient.get('/dashboard/chronic-stats')
    return response.data
  },

  /**
   * 获取待办事项
   */
  getTodoList: async (): Promise<TodoItem[]> => {
    const response = await apiClient.get('/dashboard/todos')
    return response.data
  },

  /**
   * 获取健康预警
   */
  getHealthAlerts: async (): Promise<HealthAlert[]> => {
    const response = await apiClient.get('/dashboard/alerts')
    return response.data
  },

  /**
   * 获取最近活动
   */
  getRecentActivities: async (limit = 10): Promise<RecentActivity[]> => {
    const response = await apiClient.get('/dashboard/activities', {
      params: { limit }
    })
    return response.data
  }
}
