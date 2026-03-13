import request from '@/utils/request'

// 随访模板生成参数
export interface FollowUpTemplateInput {
  disease_name: string
  disease_category: string
  patient_group: string
  follow_up_purpose: string[]
  follow_up_frequency: string
  follow_up_method: string
  special_requirements?: string
}

// 随访模板输出
export interface FollowUpTemplateOutput {
  id?: number
  template_name: string
  template_description: string
  disease_category: string
  estimated_duration: number
  questions: FollowUpQuestion[]
  scoring_rule?: ScoringRule
  follow_up_advices?: FollowUpAdvice[]
  createdAt?: string
}

export interface FollowUpQuestion {
  id: string
  category: string
  question_text: string
  question_type: 'single' | 'multiple' | 'text' | 'scale' | 'number'
  options?: QuestionOption[]
  required: boolean
  score?: number
  unit?: string
}

export interface QuestionOption {
  value: string
  label: string
  score: number
}

export interface ScoringRule {
  total_score: number
  levels: ScoreLevel[]
}

export interface ScoreLevel {
  name: string
  min_score: number
  max_score: number
  description: string
  recommendation: string
}

export interface FollowUpAdvice {
  condition: string
  advice: string
  urgency: 'low' | 'medium' | 'high'
}

// AI生成随访模板
export function generateFollowUpTemplate(data: FollowUpTemplateInput) {
  return request.post<FollowUpTemplateOutput>('/api/ai/follow-up/template/generate', data)
}

// 预览随访模板
export function previewFollowUpTemplate(data: FollowUpTemplateInput) {
  return request.post<FollowUpTemplateOutput>('/api/ai/follow-up/template/preview', data)
}

// 获取选项
export function getOptions(type: 'categories' | 'purposes' | 'frequencies' | 'methods') {
  return request.get(`/api/ai/follow-up/options/${type}`)
}

// 保存模板
export function saveFollowUpTemplate(data: FollowUpTemplateOutput) {
  return request.post('/api/management/follow-up/templates', data)
}

// 获取模板列表
export function getFollowUpTemplates(params?: { 
  page?: number
  size?: number
  diseaseCategory?: string 
}) {
  return request.get('/api/management/follow-up/templates', { params })
}

// 获取模板详情
export function getFollowUpTemplate(id: number) {
  return request.get<FollowUpTemplateOutput>(`/api/management/follow-up/templates/${id}`)
}

// 删除模板
export function deleteFollowUpTemplate(id: number) {
  return request.delete(`/api/management/follow-up/templates/${id}`)
}
