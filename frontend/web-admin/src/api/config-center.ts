/**
 * 配置中心 API
 */
// import request from './client' // TODO: 连接后端时取消注释

// 统计数据类型
export interface DashboardStats {
  totalDictionaries: number
  totalGuidelines: number
  totalChronicDiseases: number
  pendingReview: number
}

// 最近变更记录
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

// 获取仪表盘统计数据
export async function getDashboardStats(): Promise<DashboardStats> {
  // TODO: 连接后端 API
  // return request.get('/api/config-center/stats')

  // 模拟数据
  return {
    totalDictionaries: 12,
    totalGuidelines: 8,
    totalChronicDiseases: 5,
    pendingReview: 3
  }
}

// 获取最近变更记录
export async function getRecentChanges(_limit: number = 10): Promise<RecentChange[]> {
  // TODO: 连接后端 API
  // return request.get('/api/config-center/recent-changes', { params: { limit } })

  // 模拟数据
  return [
    {
      id: '1',
      module: 'dictionary',
      moduleTitle: 'configCenter.dictionary',
      action: 'update',
      actionTitle: '更新',
      entityName: 'ICD-10 疾病诊断字典',
      operator: '管理员',
      operatedAt: new Date(Date.now() - 1000 * 60 * 30).toISOString()
    },
    {
      id: '2',
      module: 'guideline',
      moduleTitle: 'configCenter.guideline',
      action: 'publish',
      actionTitle: '发布',
      entityName: '高血压诊疗指南 v2.0',
      operator: '张医生',
      operatedAt: new Date(Date.now() - 1000 * 60 * 60 * 2).toISOString()
    },
    {
      id: '3',
      module: 'chronic-disease',
      moduleTitle: 'configCenter.chronicDisease',
      action: 'create',
      actionTitle: '创建',
      entityName: '糖尿病专病配置',
      operator: '李医生',
      operatedAt: new Date(Date.now() - 1000 * 60 * 60 * 5).toISOString()
    },
    {
      id: '4',
      module: 'dictionary',
      moduleTitle: 'configCenter.dictionary',
      action: 'create',
      actionTitle: '创建',
      entityName: '检验项目字典',
      operator: '管理员',
      operatedAt: new Date(Date.now() - 1000 * 60 * 60 * 24).toISOString()
    },
    {
      id: '5',
      module: 'guideline',
      moduleTitle: 'configCenter.guideline',
      action: 'update',
      actionTitle: '更新',
      entityName: 'COPD管理指南',
      operator: '王医生',
      operatedAt: new Date(Date.now() - 1000 * 60 * 60 * 24 * 2).toISOString()
    }
  ]
}

// 数据字典相关 API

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

export interface DictionaryQueryParams {
  keyword?: string
  type?: string
  status?: string
  page?: number
  size?: number
}

export async function getDictionaryList(_params: DictionaryQueryParams): Promise<{
  data: Dictionary[]
  total: number
  page: number
  size: number
}> {
  // TODO: 连接后端 API
  return {
    data: [],
    total: 0,
    page: 1,
    size: 10
  }
}

// 指南文件相关 API

export interface Guideline {
  id: string
  title: string
  type: 'CLINICAL_GUIDELINE' | 'OPERATION_MANUAL' | 'POLICY'
  category: string
  subCategory?: string
  currentVersion: string
  status: 'DRAFT' | 'REVIEWING' | 'PUBLISHED' | 'ARCHIVED'
  author: string
  reviewer?: string
  relatedDiseases: string[]
  createdAt: string
  updatedAt: string
  publishedAt?: string
}

export interface GuidelineQueryParams {
  keyword?: string
  type?: string
  category?: string
  status?: string
  page?: number
  size?: number
}

export async function getGuidelineList(_params: GuidelineQueryParams): Promise<{
  data: Guideline[]
  total: number
  page: number
  size: number
}> {
  // TODO: 连接后端 API
  return {
    data: [],
    total: 0,
    page: 1,
    size: 10
  }
}

export default {
  getDashboardStats,
  getRecentChanges,
  getDictionaryList,
  getGuidelineList
}
