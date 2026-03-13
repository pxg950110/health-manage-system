// API 统一导出
export { default as apiClient } from './client'
export * from './client'

// 患者 API
export * from './patient'
export { default as patientApi } from './patient'

// 慢病 API
export * from './chronic'
export { default as chronicApi } from './chronic'

// 随访 API
export * from './followup'
export { default as followUpApi } from './followup'

// 问卷 API
export * from './questionnaire'
export { default as questionnaireApi } from './questionnaire'

// 仪表盘 API
export * from './dashboard'
export { default as dashboardApi } from './dashboard'

// 管理 API (兼容旧代码)
export * from './management'
export { default as managementApi } from './management'
