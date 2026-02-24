import apiClient from './client'

// 问卷相关类型定义
export interface Questionnaire {
  id: number
  title: string
  description?: string
  diseaseType?: string
  category: string
  version: string
  questions: Question[]
  scoringRule?: ScoringRule
  isActive: boolean
  isTemplate: boolean
  createdBy?: number
  createdByName?: string
  createdAt: string
  updatedAt: string
  fillCount?: number
}

export interface Question {
  id: number
  order: number
  content: string
  type: 'single' | 'multiple' | 'text' | 'number' | 'date' | 'scale'
  options?: QuestionOption[]
  required: boolean
  score?: number
  conditionalLogic?: ConditionalLogic
  validation?: QuestionValidation
  helpText?: string
}

export interface QuestionOption {
  id: number
  content: string
  score: number
  order: number
  isOther?: boolean
}

export interface ConditionalLogic {
  questionId: number
  operator: 'eq' | 'neq' | 'in' | 'gt' | 'lt'
  value: any
}

export interface QuestionValidation {
  minLength?: number
  maxLength?: number
  min?: number
  max?: number
  pattern?: string
}

export interface ScoringRule {
  type: 'sum' | 'weighted' | 'custom'
  thresholds?: ScoreThreshold[]
  formula?: string
}

export interface ScoreThreshold {
  min: number
  max: number
  level: string
  label: string
  color: string
}

export interface QuestionnaireFill {
  id: number
  questionnaireId: number
  questionnaireTitle?: string
  patientId?: number
  patientName?: string
  answers: Answer[]
  status: 'draft' | 'submitted' | 'analyzed'
  score?: number
  riskLevel?: 'low' | 'medium' | 'high' | 'critical'
  aiAnalysis?: AIAnalysis
  recommendations?: string[]
  filledAt?: string
  submittedAt?: string
  analyzedAt?: string
  createdBy?: number
  createdAt: string
  updatedAt: string
}

export interface Answer {
  questionId: number
  questionContent?: string
  questionType?: string
  value: any
  score?: number
}

export interface AIAnalysis {
  summary: string
  riskFactors: string[]
  possibleConditions: string[]
  recommendedTests: string[]
  urgency: 'low' | 'medium' | 'high' | 'urgent'
  suggestedDepartment?: string
  shouldSeeDoctor: boolean
  confidence: number
}

export interface QuestionnaireSearchParams {
  title?: string
  diseaseType?: string
  category?: string
  isActive?: boolean
  page?: number
  size?: number
}

export interface QuestionnaireFillSearchParams {
  questionnaireId?: number
  patientId?: number
  patientName?: string
  status?: string
  riskLevel?: string
  startDate?: string
  endDate?: string
  page?: number
  size?: number
}

export interface QuestionnaireStatistics {
  total: number
  active: number
  totalFills: number
  pendingAnalysis: number
  byCategory: Record<string, number>
  byRiskLevel: Record<string, number>
}

// 问卷 API
export const questionnaireApi = {
  // ========== 问卷模板管理 ==========
  
  // 获取问卷列表
  getQuestionnaires: (params?: QuestionnaireSearchParams) => 
    apiClient.get('/questionnaires', { params }),

  // 获取问卷详情
  getQuestionnaire: (id: number) => 
    apiClient.get<Questionnaire>(`/questionnaires/${id}`),

  // 创建问卷
  createQuestionnaire: (data: Partial<Questionnaire>) => 
    apiClient.post('/questionnaires', data),

  // 更新问卷
  updateQuestionnaire: (id: number, data: Partial<Questionnaire>) => 
    apiClient.put(`/questionnaires/${id}`, data),

  // 删除问卷
  deleteQuestionnaire: (id: number) => 
    apiClient.delete(`/questionnaires/${id}`),

  // 复制问卷
  copyQuestionnaire: (id: number) => 
    apiClient.post(`/questionnaires/${id}/copy`),

  // 启用/禁用问卷
  toggleQuestionnaire: (id: number, isActive: boolean) => 
    apiClient.patch(`/questionnaires/${id}/toggle`, null, { params: { isActive } }),

  // 获取问卷统计
  getStatistics: () => 
    apiClient.get<QuestionnaireStatistics>('/questionnaires/statistics'),

  // 获取疾病类型列表
  getDiseaseTypes: () => 
    apiClient.get<string[]>('/questionnaires/disease-types'),

  // 获取分类列表
  getCategories: () => 
    apiClient.get<string[]>('/questionnaires/categories'),

  // ========== 问卷填写 ==========
  
  // 获取填写记录列表
  getFills: (params?: QuestionnaireFillSearchParams) => 
    apiClient.get('/questionnaires/fills', { params }),

  // 获取填写记录详情
  getFill: (id: number) => 
    apiClient.get<QuestionnaireFill>(`/questionnaires/fills/${id}`),

  // 开始填写问卷
  startFill: (questionnaireId: number, patientId?: number) => 
    apiClient.post<QuestionnaireFill>(`/questionnaires/${questionnaireId}/start`, { patientId }),

  // 保存草稿
  saveDraft: (fillId: number, answers: Answer[]) => 
    apiClient.post(`/questionnaires/fills/${fillId}/draft`, { answers }),

  // 提交问卷
  submitFill: (fillId: number, answers: Answer[]) => 
    apiClient.post(`/questionnaires/fills/${fillId}/submit`, { answers }),

  // AI 分析问卷
  analyzeFill: (fillId: number) => 
    apiClient.post<AIAnalysis>(`/questionnaires/fills/${fillId}/analyze`),

  // 获取患者的填写记录
  getPatientFills: (patientId: number, params?: { page?: number; size?: number }) => 
    apiClient.get(`/questionnaires/fills/patient/${patientId}`, { params }),

  // 删除填写记录
  deleteFill: (id: number) => 
    apiClient.delete(`/questionnaires/fills/${id}`),

  // 导出填写记录
  exportFill: (id: number) => 
    apiClient.get(`/questionnaires/fills/${id}/export`, { responseType: 'blob' }),

  // ========== 预览 ==========
  
  // 预览问卷
  previewQuestionnaire: (id: number) => 
    apiClient.get<Questionnaire>(`/questionnaires/${id}/preview`),

  // 计算得分预览
  calculateScore: (questionnaireId: number, answers: Answer[]) => 
    apiClient.post(`/questionnaires/${questionnaireId}/calculate-score`, { answers }),
}

export default questionnaireApi
