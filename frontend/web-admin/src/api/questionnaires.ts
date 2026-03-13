import apiClient from './client'

export interface Question {
  id: number
  templateId: number
  questionText: string
  questionType: 'SINGLE_CHOICE' | 'MULTIPLE_CHOICE' | 'TEXT_INPUT' | 'NUMBER_INPUT' | 'DATE_INPUT' | 'SCALE' | 'YES_NO'
  options?: string
  required: boolean
  orderNum: number
}

export interface QuestionnaireTemplate {
  id: number
  title: string
  description: string
  diseaseType: string
  category: string
  version: string
  questions: string
  questionList: Question[]
  isActive: number
  createdBy: number
  createdAt: string
  updatedAt: string
  submissionCount: number
  completedCount: number
}

export interface UserQuestionnaire {
  id: number
  userId: number
  templateId: number
  templateTitle: string
  answers: string
  status: string
  aiAnalysis: string
  completedAt: string
  createdAt: string
  updatedAt: string
}

export interface QuestionnaireStatistics {
  templateId: number
  templateTitle: string
  totalSubmissions: number
  completedSubmissions: number
  pendingSubmissions: number
  completionRate: number
  lastSubmissionTime: string
  questionStatistics: QuestionStatistics[]
}

export interface QuestionStatistics {
  questionId: number
  questionText: string
  questionType: string
  totalResponses: number
  optionDistribution: Record<string, number>
  averageScore: number
  mostCommonAnswer: string
}

export interface CreateTemplateRequest {
  title: string
  description?: string
  diseaseType?: string
  category?: string
  version?: string
  questions?: string
  questionList?: CreateQuestionRequest[]
}

export interface CreateQuestionRequest {
  templateId: number
  questionText: string
  questionType: string
  options?: string
  required?: boolean
  orderNum?: number
}

export const questionnairesApi = {
  getTemplates: (params?: { disease_type?: string }) =>
    apiClient.get<QuestionnaireTemplate[]>('/questionnaire/templates', { params }),

  getTemplate: (id: number) =>
    apiClient.get<QuestionnaireTemplate>(`/questionnaire/templates/${id}`),

  createTemplate: (data: CreateTemplateRequest) =>
    apiClient.post<QuestionnaireTemplate>('/questionnaire/templates', data),

  updateTemplate: (id: number, data: CreateTemplateRequest) =>
    apiClient.put<QuestionnaireTemplate>(`/questionnaire/templates/${id}`, data),

  deleteTemplate: (id: number) =>
    apiClient.delete(`/questionnaire/templates/${id}`),

  createNewVersion: (templateId: number) =>
    apiClient.post<QuestionnaireTemplate>(`/questionnaire/templates/${templateId}/versions`),

  getTemplateVersions: (templateId: number) =>
    apiClient.get<QuestionnaireTemplate[]>(`/questionnaire/templates/${templateId}/versions`),

  getTemplateQuestions: (templateId: number) =>
    apiClient.get<Question[]>(`/questionnaire/templates/${templateId}/questions`),

  addQuestion: (data: CreateQuestionRequest) =>
    apiClient.post<Question>('/questionnaire/questions', data),

  updateQuestion: (questionId: number, data: CreateQuestionRequest) =>
    apiClient.put<Question>(`/questionnaire/questions/${questionId}`, data),

  deleteQuestion: (questionId: number) =>
    apiClient.delete(`/questionnaire/questions/${questionId}`),

  reorderQuestions: (templateId: number, questionIds: number[]) =>
    apiClient.put(`/questionnaire/templates/${templateId}/questions/reorder`, questionIds),

  submitQuestionnaire: (data: { template_id: number; answers: string; status?: string }) =>
    apiClient.post<UserQuestionnaire>('/questionnaire/submit', data),

  getMyQuestionnaires: (params?: { current?: number; size?: number; status?: string }) =>
    apiClient.get<UserQuestionnaire[]>('/questionnaire/user', { params }),

  getQuestionnaire: (id: number) =>
    apiClient.get<UserQuestionnaire>(`/questionnaire/user/${id}`),

  analyzeQuestionnaire: (id: number) =>
    apiClient.post<UserQuestionnaire>(`/questionnaire/analyze/${id}`),

  getTemplateStatistics: (templateId: number) =>
    apiClient.get<QuestionnaireStatistics>(`/questionnaire/templates/${templateId}/statistics`),

  getAllStatistics: () =>
    apiClient.get<QuestionnaireStatistics[]>('/questionnaire/statistics')
}
