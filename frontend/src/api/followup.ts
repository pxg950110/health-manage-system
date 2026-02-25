/**
 * 随访服务API
 */
import request from './client'

export interface FollowupPlanTemplate {
  id: number
  name: string
  description?: string
  disease_type_id?: number
  followup_config: Record<string, any>
  frequency_type: string
  interval_days?: number
  duration_days?: number
  is_active: boolean
  sort_order: number
}

export interface UserFollowupPlan {
  id: number
  user_id: number
  template_id: number
  plan_name: string
  description?: string
  start_date: string
  end_date?: string
  status: 'active' | 'paused' | 'completed' | 'cancelled'
  assigned_staff_id?: number
  assigned_staff_name?: string
  total_tasks: number
  completed_tasks: number
  completion_rate: number
  next_execution_date?: string
  notes?: string
}

export interface FollowupTask {
  id: number
  plan_id: number
  user_id: number
  task_type: string
  title: string
  description?: string
  scheduled_date: string
  scheduled_time?: string
  status: 'pending' | 'sent' | 'completed' | 'skipped' | 'failed'
  channel: string
  content: Record<string, any>
  priority: 'high' | 'medium' | 'low'
  sent_at?: string
  completed_at?: string
}

export interface FollowupRecord {
  id: number
  task_id: number
  user_id: number
  plan_id: number
  responses?: Record<string, any>
  notes?: string
  outcome: string
  followup_method: string
  patient_status: string
  created_by_name?: string
  created_at: string
}

export interface FollowupPlanRequest {
  template_id?: number
  plan_name: string
  description?: string
  disease_type_id?: number
  start_date: string
  end_date?: string
  assigned_staff_id?: number
  frequency_type?: string
  interval_days?: number
  duration_days?: number
  followup_config?: Record<string, any>
}

// 获取随访模板列表
export function getTemplates(diseaseTypeId?: number) {
  return request.get<FollowupPlanTemplate[]>('/followup/templates', {
    params: { diseaseTypeId }
  })
}

// 创建随访模板
export function createTemplate(data: FollowupPlanRequest) {
  return request.post<FollowupPlanTemplate>('/followup/templates', data)
}

// 获取随访计划列表
export function getPlans(params?: { userId?: number; status?: string }) {
  return request.get<UserFollowupPlan[]>('/followup/plans', { params })
}

// 创建随访计划
export function createPlan(userId: number, data: FollowupPlanRequest) {
  return request.post<UserFollowupPlan>(`/followup/plans?userId=${userId}`, data)
}

// 暂停随访计划
export function pausePlan(planId: number) {
  return request.post(`/followup/plans/${planId}/pause`)
}

// 恢复随访计划
export function resumePlan(planId: number) {
  return request.post(`/followup/plans/${planId}/resume`)
}

// 完成随访计划
export function completePlan(planId: number) {
  return request.post(`/followup/plans/${planId}/complete`)
}

// 删除随访计划
export function deletePlan(planId: number) {
  return request.delete(`/followup/plans/${planId}`)
}

// 获取随访任务列表
export function getTasks(params?: {
  userId?: number
  planId?: number
  status?: string
  dateFrom?: string
  dateTo?: string
}) {
  return request.get<FollowupTask[]>('/followup/tasks', { params })
}

// 获取待处理任务
export function getPendingTasks() {
  return request.get<FollowupTask[]>('/followup/tasks/pending')
}

// 完成随访任务
export function completeTask(taskId: number, data?: Record<string, any>) {
  return request.post<FollowupRecord>(`/followup/tasks/${taskId}/complete`, data)
}

// 重新发送任务通知
export function resendTask(taskId: number) {
  return request.post<boolean>(`/followup/tasks/${taskId}/resend`)
}

// 获取随访记录
export function getRecords(params?: { userId?: number; planId?: number }) {
  return request.get<FollowupRecord[]>('/followup/records', { params })
}

// 获取随访统计
export function getStatistics(params?: { userId?: number; planId?: number }) {
  return request.get('/followup/statistics', { params })
}

// 获取仪表板数据
export function getDashboard() {
  return request.get('/followup/statistics/dashboard')
}

// 获取通知渠道
export function getNotificationChannels() {
  return request.get<Array<{ type: string; name: string }>>('/followup/notification/channels')
}

export default {
  getTemplates,
  createTemplate,
  getPlans,
  createPlan,
  pausePlan,
  resumePlan,
  completePlan,
  deletePlan,
  getTasks,
  getPendingTasks,
  completeTask,
  resendTask,
  getRecords,
  getStatistics,
  getDashboard,
  getNotificationChannels
}
