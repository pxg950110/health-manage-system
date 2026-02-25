/**
 * 标签引擎服务API
 */
import request from './client'

export interface TagDefinition {
  id: number
  code: string
  name: string
  category: string
  description?: string
  tag_type: string
  is_active: boolean
  validity_days?: number
  created_at: string
}

export interface UserTag {
  id: number
  tag_id: number
  tag_code: string
  tag_name: string
  category: string
  value: string
  confidence: number
  source: string
  generated_at: string
  expires_at?: string
}

export interface TagCategory {
  value: string
  label: string
}

// 获取标签定义列表
export function getTagDefinitions(params?: { category?: string; activeOnly?: boolean }) {
  return request.get<TagDefinition[]>('/tags/definitions', { params })
}

// 获取标签分类
export function getTagCategories() {
  return request.get<TagCategory[]>('/tags/categories')
}

// 获取用户标签
export function getUserTags(userId: number, category?: string) {
  return request.get<UserTag[]>(`/tags/user/${userId}`, { params: { category } })
}

// 重新计算用户标签
export function recalculateUserTags(userId: number, healthData?: Record<string, any>) {
  return request.post<UserTag[]>(`/tags/user/${userId}/recalculate`, { healthData })
}

// 批量重新计算标签
export function batchRecalculateTags(userIds: number[]) {
  return request.post('/tags/user/batch-recalculate', { userIds })
}

// 手动添加用户标签
export function addUserTag(userId: number, tagId: number, data?: Record<string, any>) {
  return request.post(`/tags/user/${userId}/${tagId}`, data)
}

// 删除用户标签
export function deleteUserTag(userId: number, tagId: number) {
  return request.delete(`/tags/user/${userId}/${tagId}`)
}

// 获取标签统计
export function getTagStatistics() {
  return request.get('/tags/statistics')
}

// 获取用户标签统计
export function getUserTagStatistics(userId: number) {
  return request.get(`/tags/statistics/user/${userId}`)
}

export default {
  getTagDefinitions,
  getTagCategories,
  getUserTags,
  recalculateUserTags,
  batchRecalculateTags,
  addUserTag,
  deleteUserTag,
  getTagStatistics,
  getUserTagStatistics
}
