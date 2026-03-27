import apiClient from '../client'
import type { DashboardStats, RecentChange, DashboardResponse } from './types'

/**
 * Configuration Center Dashboard API
 */
export const configCenterDashboardApi = {
  /**
   * Get dashboard statistics
   */
  getDashboardStats: async (): Promise<DashboardStats> => {
    try {
      return await apiClient.get('/config-center/dashboard/stats')
    } catch {
      // Return mock data when API is not available
      return getMockDashboardStats()
    }
  },

  /**
   * Get recent changes
   * @param limit Maximum number of records to return
   */
  getRecentChanges: async (limit = 10): Promise<RecentChange[]> => {
    try {
      return await apiClient.get('/config-center/dashboard/recent-changes', {
        params: { limit }
      })
    } catch {
      // Return mock data when API is not available
      return getMockRecentChanges(limit)
    }
  }
}

/**
 * Mock dashboard statistics
 */
function getMockDashboardStats(): DashboardStats {
  return {
    dictionaryCount: 12,
    guidelineCount: 25,
    chronicDiseaseCount: 8,
    pendingReviewCount: 3,
    dictionaryChange: 2,
    guidelineChange: 5,
    chronicDiseaseStatus: 'published',
    pendingDescription: '需要处理'
  }
}

/**
 * Mock recent changes
 */
function getMockRecentChanges(limit: number): RecentChange[] {
  const changes: RecentChange[] = [
    {
      id: '1',
      type: 'dictionary',
      typeLabel: '数据字典',
      name: 'ICD-10疾病字典',
      action: 'update',
      actionLabel: '更新至',
      version: 'v2026.1',
      timestamp: new Date(Date.now() - 10 * 60 * 1000).toISOString(),
      timeAgo: '10分钟前',
      user: '管理员'
    },
    {
      id: '2',
      type: 'chronic-disease',
      typeLabel: '专病配置',
      name: 'COPD配置',
      action: 'publish',
      actionLabel: '发布新版本',
      version: 'v1.2',
      timestamp: new Date(Date.now() - 60 * 60 * 1000).toISOString(),
      timeAgo: '1小时前',
      user: '张医生'
    },
    {
      id: '3',
      type: 'guideline',
      typeLabel: '指南文件',
      name: '高血压诊疗指南',
      action: 'draft',
      actionLabel: '新建草稿',
      timestamp: new Date(Date.now() - 2 * 60 * 60 * 1000).toISOString(),
      timeAgo: '2小时前',
      user: '李医生'
    },
    {
      id: '4',
      type: 'cdr-model',
      typeLabel: 'CDR模型',
      name: '住院病案模型',
      action: 'update',
      actionLabel: '修改字段映射',
      timestamp: new Date(Date.now() - 24 * 60 * 60 * 1000).toISOString(),
      timeAgo: '昨天',
      user: '技术员'
    },
    {
      id: '5',
      type: 'dictionary',
      typeLabel: '数据字典',
      name: '药品分类字典',
      action: 'create',
      actionLabel: '新建',
      timestamp: new Date(Date.now() - 2 * 24 * 60 * 60 * 1000).toISOString(),
      timeAgo: '2天前',
      user: '管理员'
    },
    {
      id: '6',
      type: 'ai-model',
      typeLabel: 'AI模型',
      name: '疾病预测模型',
      action: 'update',
      actionLabel: '更新参数',
      version: 'v2.0',
      timestamp: new Date(Date.now() - 3 * 24 * 60 * 60 * 1000).toISOString(),
      timeAgo: '3天前',
      user: 'AI团队'
    },
    {
      id: '7',
      type: 'guideline',
      typeLabel: '指南文件',
      name: '糖尿病管理指南',
      action: 'publish',
      actionLabel: '发布',
      version: 'v3.1',
      timestamp: new Date(Date.now() - 5 * 24 * 60 * 60 * 1000).toISOString(),
      timeAgo: '5天前',
      user: '王医生'
    },
    {
      id: '8',
      type: 'chronic-disease',
      typeLabel: '专病配置',
      name: '糖尿病配置',
      action: 'update',
      actionLabel: '更新评估规则',
      timestamp: new Date(Date.now() - 7 * 24 * 60 * 60 * 1000).toISOString(),
      timeAgo: '1周前',
      user: '张医生'
    }
  ]

  return changes.slice(0, limit)
}

export * from './types'
