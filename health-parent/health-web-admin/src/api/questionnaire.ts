import apiClient from './client'

// 问卷模板创建请求
export interface CreateTemplateRequest {
  title: string
  description?: string
  diseaseType?: string
  category?: string
  version?: string
  questions?: string
  questionList?: CreateQuestionRequest[]
}

// 问题创建请求
export interface CreateQuestionRequest {
  templateId?: number
  questionText: string
  questionType: string
  options?: string
  required?: boolean
  orderNum?: number
}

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
  // ========== 问卷模板管理（后端接口） ==========
  
  // 获取激活的问卷模板列表
  getActiveTemplates: () => 
    apiClient.get('/questionnaire/templates'),

  // 按疾病类型获取模板
  getTemplatesByDiseaseType: (diseaseType: string) => 
    apiClient.get(`/questionnaire/templates/disease/${diseaseType}`),

  // 获取模板详情
  getTemplate: (id: number) => 
    apiClient.get(`/questionnaire/templates/${id}`),

  // 创建问卷模板
  createTemplate: (data: CreateTemplateRequest) => 
    apiClient.post('/questionnaire/templates', data),

  // 更新问卷模板
  updateTemplate: (id: number, data: CreateTemplateRequest) => 
    apiClient.put(`/questionnaire/templates/${id}`, data),

  // 删除问卷模板
  deleteTemplate: (id: number) => 
    apiClient.delete(`/questionnaire/templates/${id}`),

  // 创建新版本
  createNewVersion: (id: number) => 
    apiClient.post(`/questionnaire/templates/${id}/versions`),

  // 获取版本列表
  getTemplateVersions: (id: number) => 
    apiClient.get(`/questionnaire/templates/${id}/versions`),

  // 获取模板问题列表
  getTemplateQuestions: (templateId: number) => 
    apiClient.get(`/questionnaire/templates/${templateId}/questions`),

  // 添加问题
  addQuestion: (data: CreateQuestionRequest) => 
    apiClient.post('/questionnaire/questions', data),

  // 更新问题
  updateQuestion: (id: number, data: CreateQuestionRequest) => 
    apiClient.put(`/questionnaire/questions/${id}`, data),

  // 删除问题
  deleteQuestion: (id: number) => 
    apiClient.delete(`/questionnaire/questions/${id}`),

  // 重排问题顺序
  reorderQuestions: (templateId: number, questionIds: number[]) => 
    apiClient.put(`/questionnaire/templates/${templateId}/questions/reorder`, questionIds),

  // 获取问卷统计
  getTemplateStatistics: (templateId: number) => 
    apiClient.get(`/questionnaire/templates/${templateId}/statistics`),

  // 获取所有问卷统计
  getAllStatistics: () => 
    apiClient.get('/questionnaire/statistics'),

  // ========== 用户问卷 ==========
  
  // 提交问卷
  submitQuestionnaire: (data: { templateId: number; answers: string; status: string }) => 
    apiClient.post('/questionnaire/submit', data),

  // 获取用户问卷列表
  getUserQuestionnaires: (params?: { current?: number; size?: number; status?: string }) => 
    apiClient.get('/questionnaire/user', { params }),

  // 获取用户问卷详情
  getUserQuestionnaire: (id: number) => 
    apiClient.get(`/questionnaire/user/${id}`),

  // AI分析问卷
  analyzeQuestionnaire: (id: number) => 
    apiClient.post(`/questionnaire/analyze/${id}`),

  // ========== 旧接口兼容（待迁移）==========
  
  // 获取问卷列表
  getQuestionnaires: (params?: QuestionnaireSearchParams) => 
    apiClient.get('/questionnaire/templates', { params }),

  // 获取问卷详情
  getQuestionnaire: (id: number) => 
    apiClient.get(`/questionnaire/templates/${id}`),

  // 创建问卷
  createQuestionnaire: (data: CreateTemplateRequest) => 
    apiClient.post('/questionnaire/templates', data),

  // 更新问卷
  updateQuestionnaire: (id: number, data: CreateTemplateRequest) => 
    apiClient.put(`/questionnaire/templates/${id}`, data),

  // 删除问卷
  deleteQuestionnaire: (id: number) => 
    apiClient.delete(`/questionnaire/templates/${id}`),

  // 复制问卷
  copyQuestionnaire: (id: number) => 
    apiClient.post(`/questionnaire/templates/${id}/versions`),

  // 启用/禁用问卷
  toggleQuestionnaire: (id: number, isActive: boolean) => 
    apiClient.delete(`/questionnaire/templates/${id}`),

  // 获取问卷统计
  getStatistics: () => 
    apiClient.get('/questionnaire/statistics'),

  // 获取疾病类型列表
  getDiseaseTypes: () => 
    apiClient.get<string[]>('/questionnaire/templates').then((res: any) => {
      const types = new Set<string>()
      res.data?.data?.forEach((t: any) => t.diseaseType && types.add(t.diseaseType))
      return { data: Array.from(types) }
    }),

  // 获取分类列表
  getCategories: () => 
    apiClient.get('/questionnaire/templates').then((res: any) => {
      const cats = new Set<string>()
      res.data?.data?.forEach((t: any) => t.category && cats.add(t.category))
      return { data: Array.from(cats) }
    }),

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
