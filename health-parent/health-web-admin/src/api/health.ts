import apiClient from './client'

export interface HealthRecord {
  id: number
  user_id: number
  data_type: string
  data: Record<string, any>
  source: string
  ai_analyzed: boolean
  recorded_at: string
  created_at: string
}

export interface AIAnalysis {
  id: number
  user_id: number
  analysis_type: string
  input_data: Record<string, any>
  result: Record<string, any>
  confidence_score: number
  model_used: string
  recommendations: Record<string, any>
  created_at: string
}

export const healthApi = {
  getRecords: (params?: { current?: number; size?: number; data_type?: string }) =>
    apiClient.get('/health/records', { params }),

  getRecord: (id: number) =>
    apiClient.get(`/health/records/${id}`),

  createRecord: (data: any) =>
    apiClient.post('/health/records', data),

  updateRecord: (id: number, data: any) =>
    apiClient.put(`/health/records/${id}`, data),

  deleteRecord: (id: number) =>
    apiClient.delete(`/health/records/${id}`)
}

export const aiApi = {
  analyzeRisk: (userId: number, data: Record<string, any>) =>
    apiClient.post('/ai/analyze/risk', { userId, data }),

  analyzeDiagnosis: (userId: number, symptoms: string[], healthData?: Record<string, any>) =>
    apiClient.post('/ai/analyze/diagnosis', { userId, symptoms, healthData }),

  analyzeQuestionnaire: (userId: number, templateTitle: string, diseaseType: string, answers: Record<string, any>, questions: any[]) =>
    apiClient.post('/ai/analyze/questionnaire', { userId, templateTitle, diseaseType, answers, questions }),

  generateHealthAdvice: (userId: number, condition: string, context?: Record<string, any>) =>
    apiClient.post('/ai/analyze/health-advice', { userId, condition, context }),

  healthCheck: () =>
    apiClient.get('/ai/health'),

  getMyAnalyses: () =>
    apiClient.get('/ai/analyses'),

  collectData: (conversation: string) =>
    apiClient.post('/ai/collect', { conversation })
}
