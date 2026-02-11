import apiClient from './client'

export interface Question {
  id: string
  type: 'multiple_choice' | 'text' | 'scale' | 'yes_no'
  question: string
  options?: string[]
  required: boolean
}

export interface QuestionnaireTemplate {
  id: number
  title: string
  description: string
  disease_type: string
  questions: Question[]
  is_active: boolean
  created_at: string
}

export interface UserQuestionnaire {
  id: number
  user_id: number
  template_id: number
  answers: Record<string, any>
  status: string
  ai_analysis?: any
  completed_at?: string
  created_at: string
}

export const questionnairesApi = {
  getTemplates: (params?: { disease_type?: string }) =>
    apiClient.get<QuestionnaireTemplate[]>('/questionnaires/templates', { params }),

  getTemplate: (id: number) =>
    apiClient.get<QuestionnaireTemplate>(`/questionnaires/templates/${id}`),

  createTemplate: (data: Partial<QuestionnaireTemplate>) =>
    apiClient.post<QuestionnaireTemplate>('/questionnaires/templates', data),

  updateTemplate: (id: number, data: Partial<QuestionnaireTemplate>) =>
    apiClient.put<QuestionnaireTemplate>(`/questionnaires/templates/${id}`, data),

  deleteTemplate: (id: number) =>
    apiClient.delete(`/questionnaires/templates/${id}`),

  submitQuestionnaire: (data: { template_id: number; answers: Record<string, any> }) =>
    apiClient.post<UserQuestionnaire>('/questionnaires/submit', data),

  getMyQuestionnaires: () =>
    apiClient.get<UserQuestionnaire[]>('/questionnaires/my-questionnaires'),

  getQuestionnaire: (id: number) =>
    apiClient.get<UserQuestionnaire>(`/questionnaires/${id}`)
}
