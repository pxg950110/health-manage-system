// API 统一导出
export { default as apiClient } from './client'
export * from './client'

// 患者 API
export * from './patient'

// 随访 API
export * from './followup'

// 问卷 API
export * from './questionnaire'

// 仪表盘 API
export * from './dashboard'

// 管理 API (兼容旧代码) - 显式重命名冲突的类型
export type {
  Tag as ManagementTag,
  Patient as ManagementPatient,
  FollowUpRecord as ManagementFollowUpRecord
} from './management'
