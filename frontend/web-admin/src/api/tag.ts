import apiClient from './client'

export interface DictTagCategory {
  id: number
  categoryCode: string
  categoryName: string
  parentId?: number
  categoryType?: string
  icon?: string
  color?: string
  sortOrder?: number
  isActive?: boolean
  createdAt?: string
  children?: DictTagCategory[]
}

export interface DictTag {
  id: number
  tagCode: string
  tagName: string
  tagNameEn?: string
  categoryId: number
  categoryName?: string
  tagType?: string
  valueType?: string
  dataSource?: string
  updateFrequency?: string
  isDynamic?: boolean
  isSystem?: boolean
  isVisible?: boolean
  sortOrder?: number
  description?: string
  isActive?: boolean
  createdAt?: string
  updatedAt?: string
}

export interface DictTagValue {
  id: number
  tagId: number
  valueCode: string
  valueName: string
  valueNameEn?: string
  sortOrder?: number
  isDefault?: boolean
  isActive?: boolean
  createdAt?: string
}

export interface TagRule {
  id: number
  ruleCode: string
  ruleName: string
  tagId: number
  tagName?: string
  tagValueId?: number
  tagValueName?: string
  ruleType?: string
  rulePriority?: number
  triggerType?: string
  triggerConfig?: string
  effectiveStart?: string
  effectiveEnd?: string
  isAutoExecute?: boolean
  executeSchedule?: string
  description?: string
  isActive?: boolean
  createdAt?: string
  updatedAt?: string
  conditions?: TagRuleCondition[]
}

export interface TagRuleCondition {
  id: number
  ruleId: number
  conditionGroup: number
  fieldName: string
  operator: string
  fieldValue: string
  logicOperator?: string
  sortOrder?: number
}

export interface PatientTag {
  id: number
  empiId: number
  tagId: number
  tagName?: string
  tagValueId?: number
  tagValue?: string
  tagSource?: string
  ruleId?: number
  aiTaskId?: number
  confidence?: number
  evidence?: string
  effectiveStart?: string
  effectiveEnd?: string
  isCurrent?: boolean
  isManual?: boolean
  verifiedBy?: number
  verifiedAt?: string
  createdAt?: string
}

export interface CreateTagRequest {
  tagCode: string
  tagName: string
  tagNameEn?: string
  categoryId: number
  tagType?: string
  valueType?: string
  dataSource?: string
  updateFrequency?: string
  isDynamic?: boolean
  isVisible?: boolean
  sortOrder?: number
  description?: string
  isActive?: boolean
}

export interface CreateCategoryRequest {
  categoryCode: string
  categoryName: string
  parentId?: number
  categoryType?: string
  icon?: string
  color?: string
  sortOrder?: number
  isActive?: boolean
}

export interface CreateRuleRequest {
  ruleCode: string
  ruleName: string
  tagId: number
  tagValueId?: number
  ruleType?: string
  rulePriority?: number
  triggerType?: string
  triggerConfig?: string
  effectiveStart?: string
  effectiveEnd?: string
  isAutoExecute?: boolean
  executeSchedule?: string
  description?: string
  isActive?: boolean
  conditions?: TagRuleCondition[]
}

export const tagApi = {
  getCategories: async (): Promise<DictTagCategory[]> => {
    const response = await apiClient.get('/tags/categories')
    return response.data
  },

  getCategoryTree: async (): Promise<DictTagCategory[]> => {
    const response = await apiClient.get('/tags/categories/tree')
    return response.data
  },

  createCategory: async (data: CreateCategoryRequest): Promise<DictTagCategory> => {
    const response = await apiClient.post('/tags/categories', data)
    return response.data
  },

  getTags: async (): Promise<DictTag[]> => {
    const response = await apiClient.get('/tags')
    return response.data
  },

  getTagsByCategory: async (categoryId: number): Promise<DictTag[]> => {
    const response = await apiClient.get(`/tags/category/${categoryId}`)
    return response.data
  },

  createTag: async (data: CreateTagRequest): Promise<DictTag> => {
    const response = await apiClient.post('/tags', data)
    return response.data
  },

  getTagValues: async (tagId: number): Promise<DictTagValue[]> => {
    const response = await apiClient.get(`/tags/${tagId}/values`)
    return response.data
  },

  createTagValue: async (tagId: number, data: Partial<DictTagValue>): Promise<DictTagValue> => {
    const response = await apiClient.post(`/tags/${tagId}/values`, data)
    return response.data
  },

  getRules: async (): Promise<TagRule[]> => {
    const response = await apiClient.get('/tags/rules')
    return response.data
  },

  getAutoRules: async (): Promise<TagRule[]> => {
    const response = await apiClient.get('/tags/rules/auto')
    return response.data
  },

  createRule: async (data: CreateRuleRequest): Promise<TagRule> => {
    const response = await apiClient.post('/tags/rules', data)
    return response.data
  },

  executeRule: async (ruleId: number): Promise<void> => {
    await apiClient.post(`/tags/rules/${ruleId}/execute`)
  },

  executeAllRules: async (): Promise<void> => {
    await apiClient.post('/tags/rules/execute-all')
  },

  addPatientTag: async (empiId: number, tagId: number, tagValueId?: number, source?: string): Promise<void> => {
    await apiClient.post(`/tags/patient/${empiId}/tags`, null, {
      params: { tagId, tagValueId, source }
    })
  },

  removePatientTag: async (empiId: number, tagId: number): Promise<void> => {
    await apiClient.delete(`/tags/patient/${empiId}/tags/${tagId}`)
  },

  getPatientTags: async (empiId: number): Promise<PatientTag[]> => {
    const response = await apiClient.get(`/tags/patient/${empiId}/tags`)
    return response.data
  },

  getPatientProfile: async (empiId: number): Promise<Record<string, unknown>> => {
    const response = await apiClient.get(`/tags/patient/${empiId}/profile`)
    return response.data
  },

  getTagPatientCount: async (tagId: number): Promise<number> => {
    const response = await apiClient.get(`/tags/${tagId}/count`)
    return response.data
  }
}
