import client from './client'

export interface HealthAlert {
  id: number
  user_id: number
  data_type: string
  metric_name: string
  detected_value: string
  normal_min: string | null
  normal_max: string | null
  alert_type: string
  severity: string
  message: string
  is_read: boolean
  is_resolved: boolean
  health_record_id: number | null
  created_at: string
  updated_at: string | null
}

export interface AlertRule {
  id: number
  user_id: number | null
  data_type: string
  metric_name: string
  rule_type: string
  min_value: string | null
  max_value: string | null
  change_rate_threshold: string | null
  is_enabled: boolean
  severity: string
  description: string | null
  created_at: string
  updated_at: string | null
}

export interface AlertPreference {
  id: number
  user_id: number
  email_enabled: boolean
  sms_enabled: boolean
  push_enabled: boolean
  frequency: string
  quiet_hours_start: string
  quiet_hours_end: string
  created_at: string
  updated_at: string | null
}

export interface AlertSummary {
  total_alerts: number
  unread_alerts: number
  critical_alerts: number
  warning_alerts: number
  info_alerts: number
}

export const healthAlertApi = {
  async getAlerts(params?: { skip?: number; limit?: number; is_read?: boolean; severity?: string }): Promise<HealthAlert[]> {
    const response = await client.get('/health-alerts/', { params })
    return response.data
  },

  async getAlertSummary(): Promise<AlertSummary> {
    const response = await client.get('/health-alerts/summary')
    return response.data
  },

  async getAlert(id: number): Promise<HealthAlert> {
    const response = await client.get(`/health-alerts/${id}`)
    return response.data
  },

  async markAsRead(id: number): Promise<void> {
    await client.put(`/health-alerts/${id}/read`)
  },

  async resolveAlert(id: number): Promise<void> {
    await client.put(`/health-alerts/${id}/resolve`)
  },

  async markAllRead(): Promise<void> {
    await client.put('/health-alerts/read-all')
  },

  async checkHealthData(data: { user_id: number; data_type: string; data: Record<string, any> }): Promise<HealthAlert[]> {
    const response = await client.post('/health-alerts/check', data)
    return response.data
  },

  async getRules(): Promise<AlertRule[]> {
    const response = await client.get('/health-alerts/rules/')
    return response.data
  },

  async createRule(data: Partial<AlertRule>): Promise<AlertRule> {
    const response = await client.post('/health-alerts/rules/', data)
    return response.data
  },

  async updateRule(id: number, data: Partial<AlertRule>): Promise<AlertRule> {
    const response = await client.put(`/health-alerts/rules/${id}`, data)
    return response.data
  },

  async deleteRule(id: number): Promise<void> {
    await client.delete(`/health-alerts/rules/${id}`)
  },

  async getPreferences(): Promise<AlertPreference> {
    const response = await client.get('/health-alerts/preferences/')
    return response.data
  },

  async updatePreferences(data: Partial<AlertPreference>): Promise<AlertPreference> {
    const response = await client.put('/health-alerts/preferences/', data)
    return response.data
  }
}
