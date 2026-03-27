/**
 * 配置中心 API
 */
import request from './client'

// ==================== 仪表盘相关 ====================

export interface DashboardStats {
  totalDictionaries: number
  totalGuidelines: number
  totalChronicDiseases: number
  pendingReview: number
}

export interface RecentChange {
  id: string
  module: string
  moduleTitle: string
  action: 'create' | 'update' | 'delete' | 'publish'
  actionTitle: string
  entityName: string
  operator: string
  operatedAt: string
}

export async function getDashboardStats(): Promise<DashboardStats> {
  const response = await request.get('/api/config-center/stats')
  return response.data
}

export async function getRecentChanges(limit: number = 10): Promise<RecentChange[]> {
  const response = await request.get('/api/config-center/recent-changes', { params: { limit } })
  return response.data
}

// ==================== 数据字典相关 ====================

export interface Dictionary {
  code: string
  name: string
  type: 'STANDARD' | 'BUSINESS' | 'DISEASE' | 'CUSTOM'
  description?: string
  entryCount: number
  currentVersion: string
  status: 'DRAFT' | 'PUBLISHED' | 'DEPRECATED'
  createdAt: string
  updatedAt: string
}

export interface DictionaryEntry {
  id: string
  dictionaryCode: string
  code: string
  name: string
  parentCode?: string
  sortOrder: number
  isEnabled: boolean
  isStandard: boolean
  attributes?: Record<string, unknown>
  version: string
  createdAt: string
  updatedAt: string
}

export interface DictionaryVersion {
  id: string
  dictionaryCode: string
  version: string
  status: 'DRAFT' | 'PUBLISHED' | 'DEPRECATED'
  changeLog?: string
  snapshotUrl?: string
  entryCount: number
  publishedAt?: string
  publishedBy?: string
  createdAt: string
}

export interface DictionaryQueryParams {
  keyword?: string
  type?: string
  status?: string
  page?: number
  size?: number
}

export interface DictionaryEntryQueryParams {
  keyword?: string
  parentCode?: string
  isEnabled?: boolean
  version?: string
  page?: number
  size?: number
}

// 字典 API
export const dictionaryApi = {
  getList: async (params: DictionaryQueryParams) => {
    const response = await request.get('/api/config-center/dictionaries', { params })
    return response.data
  },

  getDetail: async (code: string): Promise<Dictionary> => {
    const response = await request.get(`/api/config-center/dictionaries/${code}`)
    return response.data
  },

  create: async (data: Partial<Dictionary>): Promise<Dictionary> => {
    const response = await request.post('/api/config-center/dictionaries', data)
    return response.data
  },

  update: async (code: string, data: Partial<Dictionary>): Promise<Dictionary> => {
    const response = await request.put(`/api/config-center/dictionaries/${code}`, data)
    return response.data
  },

  delete: async (code: string): Promise<void> => {
    await request.delete(`/api/config-center/dictionaries/${code}`)
  },

  publish: async (code: string, changeLog?: string): Promise<DictionaryVersion> => {
    const response = await request.post(`/api/config-center/dictionaries/${code}/publish`, { changeLog })
    return response.data
  },

  getVersions: async (code: string): Promise<DictionaryVersion[]> => {
    const response = await request.get(`/api/config-center/dictionaries/${code}/versions`)
    return response.data
  },

  importEntries: async (code: string, file: File, mode: 'REPLACE' | 'MERGE' | 'INCREMENT' = 'MERGE') => {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('mode', mode)
    const response = await request.post(`/api/config-center/dictionaries/${code}/import`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    return response.data
  },

  exportEntries: async (code: string, format: 'JSON' | 'EXCEL' = 'JSON') => {
    const response = await request.get(`/api/config-center/dictionaries/${code}/export`, {
      params: { format },
      responseType: 'blob'
    })
    return response.data
  }
}

// 字典条目 API
export const entryApi = {
  getList: async (dictionaryCode: string, params: DictionaryEntryQueryParams) => {
    const response = await request.get(`/api/config-center/dictionaries/${dictionaryCode}/entries`, { params })
    return response.data
  },

  create: async (dictionaryCode: string, data: Partial<DictionaryEntry>): Promise<DictionaryEntry> => {
    const response = await request.post(`/api/config-center/dictionaries/${dictionaryCode}/entries`, data)
    return response.data
  },

  update: async (dictionaryCode: string, id: string, data: Partial<DictionaryEntry>): Promise<DictionaryEntry> => {
    const response = await request.put(`/api/config-center/dictionaries/${dictionaryCode}/entries/${id}`, data)
    return response.data
  },

  delete: async (dictionaryCode: string, id: string): Promise<void> => {
    await request.delete(`/api/config-center/dictionaries/${dictionaryCode}/entries/${id}`)
  },

  batchOperation: async (dictionaryCode: string, operation: 'ENABLE' | 'DISABLE' | 'DELETE', ids: string[]) => {
    const response = await request.post(`/api/config-center/dictionaries/${dictionaryCode}/entries/batch`, {
      operation,
      ids
    })
    return response.data
  }
}

// ==================== 指南文件相关 ====================

export interface Guideline {
  id: string
  title: string
  type: 'CLINICAL_GUIDELINE' | 'OPERATION_MANUAL' | 'POLICY'
  category: string
  subCategory?: string
  content?: string
  relatedDiseases?: string[]
  currentVersion: string
  status: 'DRAFT' | 'REVIEWING' | 'PUBLISHED' | 'ARCHIVED'
  author: string
  reviewer?: string
  reviewedAt?: string
  publishedAt?: string
  createdAt: string
  updatedAt: string
}

export interface GuidelineVersion {
  id: string
  documentId: string
  version: string
  content?: string
  changeLog?: string
  status: 'DRAFT' | 'PUBLISHED' | 'ARCHIVED'
  createdBy: string
  createdAt: string
}

export interface GuidelineQueryParams {
  keyword?: string
  type?: string
  category?: string
  status?: string
  author?: string
  page?: number
  size?: number
}

// 指南 API
export const guidelineApi = {
  getList: async (params: GuidelineQueryParams) => {
    const response = await request.get('/api/config-center/guidelines', { params })
    return response.data
  },

  getDetail: async (id: string): Promise<Guideline> => {
    const response = await request.get(`/api/config-center/guidelines/${id}`)
    return response.data
  },

  create: async (data: Partial<Guideline>): Promise<Guideline> => {
    const response = await request.post('/api/config-center/guidelines', data)
    return response.data
  },

  update: async (id: string, data: Partial<Guideline>): Promise<Guideline> => {
    const response = await request.put(`/api/config-center/guidelines/${id}`, data)
    return response.data
  },

  delete: async (id: string): Promise<void> => {
    await request.delete(`/api/config-center/guidelines/${id}`)
  },

  submitReview: async (id: string): Promise<Guideline> => {
    const response = await request.post(`/api/config-center/guidelines/${id}/submit-review`)
    return response.data
  },

  publish: async (id: string): Promise<Guideline> => {
    const response = await request.post(`/api/config-center/guidelines/${id}/publish`)
    return response.data
  },

  archive: async (id: string): Promise<Guideline> => {
    const response = await request.post(`/api/config-center/guidelines/${id}/archive`)
    return response.data
  },

  getVersions: async (id: string): Promise<GuidelineVersion[]> => {
    const response = await request.get(`/api/config-center/guidelines/${id}/versions`)
    return response.data
  },

  getVersionContent: async (id: string, version: string): Promise<GuidelineVersion> => {
    const response = await request.get(`/api/config-center/guidelines/${id}/versions/${version}`)
    return response.data
  },

  getStatistics: async () => {
    const response = await request.get('/api/config-center/guidelines/statistics')
    return response.data
  }
}

// Re-export from config-center directory
export { configCenterDashboardApi } from './config-center/index'

export default {
  getDashboardStats,
  getRecentChanges,
  dictionaryApi,
  entryApi,
  guidelineApi
}
