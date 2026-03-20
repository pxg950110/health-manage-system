/**
 * 专病管理 API 模块导出
 */

// 类型导出
export * from './types'

// API 模块导出
export { default as chronicDiseaseConfigApi } from './config'
export { default as chronicDiseasePatientApi } from './patient'
export { default as chronicDiseaseResearchApi } from './research'

// 保留现有专病API
export * from './copd'
export * from './stroke'
export * from './asthma'
export * from './gout'
export * from './hyperlipidemia'
export * from './chronic-bronchitis'
export * from './cor-pulmonale'
export * from './pulmonary-embolism'
export * from './hepatitis-b'
export * from './rheumatoid-arthritis'
export * from './thyroid'
export * from './kidney'
export * from './osteoporosis'
