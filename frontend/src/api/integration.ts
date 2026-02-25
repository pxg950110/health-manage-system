/**
 * 数据集成服务API
 */
import request from './client'

// 数据源管理
export interface DataSource {
  id: number
  name: string
  source_type: string
  config: Record<string, any>
  status: string
  last_sync_at?: string
  last_error?: string
  created_at: string
  updated_at: string
}

export interface IntegrationJob {
  id: number
  source_id: number
  source_name?: string
  job_type: string
  status: string
  started_at?: string
  completed_at?: string
  records_processed: number
  records_success: number
  records_failed: number
  error_message?: string
  triggered_by: string
  created_at: string
  duration?: number
}

export interface DataSourceRequest {
  name: string
  source_type: string
  config: Record<string, any>
}

export interface JobExecuteRequest {
  source_id: number
  job_type?: string
  parameters?: Record<string, any>
  async?: boolean
}

// 获取数据源列表
export function getDataSources() {
  return request.get<DataSource[]>('/integration/sources')
}

// 创建数据源
export function createDataSource(data: DataSourceRequest) {
  return request.post<DataSource>('/integration/sources', data)
}

// 更新数据源
export function updateDataSource(id: number, data: DataSourceRequest) {
  return request.put<DataSource>(`/integration/sources/${id}`, data)
}

// 删除数据源
export function deleteDataSource(id: number) {
  return request.delete(`/integration/sources/${id}`)
}

// 测试数据源连接
export function testConnection(id: number) {
  return request.post<boolean>(`/integration/sources/${id}/test`)
}

// 获取适配器类型
export function getAdapterTypes() {
  return request.get<Array<{ type: string; name: string }>>('/integration/adapter-types')
}

// 获取适配器配置模板
export function getConfigTemplate(type: string) {
  return request.get<Record<string, string>>(`/integration/adapter-config/${type}`)
}

// 执行集成任务
export function executeJob(data: JobExecuteRequest) {
  return request.post<IntegrationJob>('/integration/jobs/execute', data)
}

// 获取任务列表
export function getJobs(params?: { source_id?: number; status?: string }) {
  return request.get<IntegrationJob[]>('/integration/jobs', { params })
}

// 获取任务详情
export function getJob(id: number) {
  return request.get<IntegrationJob>(`/integration/jobs/${id}`)
}

// 文件上传导入
export function uploadFile(file: File, sourceId?: number, parameters?: Record<string, any>) {
  const formData = new FormData()
  formData.append('file', file)
  if (parameters) {
    formData.append('parameters', JSON.stringify(parameters))
  }

  return request.post<IntegrationJob>('/integration/jobs/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
    params: { source_id: sourceId }
  })
}

export default {
  getDataSources,
  createDataSource,
  updateDataSource,
  deleteDataSource,
  testConnection,
  getAdapterTypes,
  getConfigTemplate,
  executeJob,
  getJobs,
  getJob,
  uploadFile
}
