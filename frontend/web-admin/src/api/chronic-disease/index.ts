/**
 * 专病管理 API 模块导出
 */

// 修复 index.ts 的重复导出问题// API 模块导出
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
// NOTE: rheumatoid-arthritis 模块尚未实现
// export * from './rheumatoid-arthritis'
// NOTE: thyroid 模块尚未实现
// export * from './thyroid'
// NOTE: kidney 模块尚未实现
// export * from './kidney'
export * from './osteoporosis'
