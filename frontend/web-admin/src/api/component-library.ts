/**
 * 组件库管理 API
 */

import request from '@/utils/request'
import type {
  ComponentLibrary,
  CreateComponentRequest,
  UpdateComponentRequest,
  ComponentStats,
  ComponentType,
  ComponentStatus
} from '@/types/component-library'

const BASE_URL = '/chronic-disease-config/component-library'

/**
 * 获取所有已发布组件
 * 前端初始化时调用，获取所有可用的组件配置
 */
export function getPublishedComponents() {
  return request<ComponentLibrary[]>({
    url: `${BASE_URL}/published`,
    method: 'GET'
  })
}

/**
 * 根据疾病代码获取可用组件
 */
export function getComponentsByDisease(diseaseCode: string) {
  return request<ComponentLibrary[]>({
    url: `${BASE_URL}/disease/${diseaseCode}`,
    method: 'GET'
  })
}

/**
 * 根据类型获取组件
 */
export function getComponentsByType(type: ComponentType) {
  return request<ComponentLibrary[]>({
    url: `${BASE_URL}/type/${type}`,
    method: 'GET'
  })
}

/**
 * 分页查询组件
 */
export function searchComponents(params: {
  page?: number
  size?: number
  type?: ComponentType
  status?: ComponentStatus
}) {
  return request<{
    content: ComponentLibrary[]
    totalElements: number
    totalPages: number
    number: number
  }>({
    url: `${BASE_URL}/search`,
    method: 'GET',
    params
  })
}

/**
 * 获取组件详情
 */
export function getComponentById(id: number) {
  return request<ComponentLibrary>({
    url: `${BASE_URL}/${id}`,
    method: 'GET'
  })
}

/**
 * 根据代码获取组件
 */
export function getComponentByCode(code: string) {
  return request<ComponentLibrary>({
    url: `${BASE_URL}/code/${code}`,
    method: 'GET'
  })
}

/**
 * 创建组件
 */
export function createComponent(data: CreateComponentRequest) {
  return request<ComponentLibrary>({
    url: BASE_URL,
    method: 'POST',
    data
  })
}

/**
 * 更新组件
 */
export function updateComponent(id: number, data: UpdateComponentRequest) {
  return request<ComponentLibrary>({
    url: `${BASE_URL}/${id}`,
    method: 'PUT',
    data
  })
}

/**
 * 删除组件
 */
export function deleteComponent(id: number) {
  return request<void>({
    url: `${BASE_URL}/${id}`,
    method: 'DELETE'
  })
}

/**
 * 更新组件状态
 */
export function updateComponentStatus(id: number, status: ComponentStatus) {
  return request<ComponentLibrary>({
    url: `${BASE_URL}/${id}/status`,
    method: 'PATCH',
    params: { status }
  })
}

/**
 * 获取统计信息
 */
export function getComponentStats() {
  return request<ComponentStats>({
    url: `${BASE_URL}/statistics`,
    method: 'GET'
  })
}

export default {
  getPublishedComponents,
  getComponentsByDisease,
  getComponentsByType,
  searchComponents,
  getComponentById,
  getComponentByCode,
  createComponent,
  updateComponent,
  deleteComponent,
  updateComponentStatus,
  getComponentStats
}
