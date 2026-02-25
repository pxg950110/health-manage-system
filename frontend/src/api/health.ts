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
  getRecords: (params?: { data_type?: string }) =>
    apiClient.get<HealthRecord[]>('/health-records/', { params }),

  getRecord: (id: number) =>
    apiClient.get<HealthRecord>(`/health-records/${id}`),

  createRecord: (data: Partial<HealthRecord>) =>
    apiClient.post<HealthRecord>('/health-records/', data),

  deleteRecord: (id: number) =>
    apiClient.delete(`/health-records/${id}`)
}

export const aiApi = {
  generateQuestionnaire: (disease_type: string, focus_areas?: string[]) =>
    apiClient.post('/ai/generate-questionnaire', { disease_type, focus_areas }),

  analyzeQuestionnaire: (questionnaireId: number) =>
    apiClient.post<AIAnalysis>(`/ai/analyze-questionnaire/${questionnaireId}`, null),

  collectData: (conversation: string) =>
    apiClient.post('/ai/collect-data', null, { params: { conversation } }),

  analyzeRecord: (recordId: number) =>
    apiClient.post<AIAnalysis>(`/ai/analyze-record/${recordId}`, null),

  getMyAnalyses: () =>
    apiClient.get<AIAnalysis[]>('/ai/my-analyses'),

  getDiseaseDashboard: (diseaseType: string) =>
    apiClient.get(`/ai/disease-dashboard/${diseaseType}`)
}
