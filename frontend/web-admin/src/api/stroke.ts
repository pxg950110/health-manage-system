/**
 * 脑梗死(Stroke) API 接口
 * 基于中国脑卒中诊治指南
 */

import apiClient from './client'

// ==================== 类型定义 ====================

/** NIHSS评分项 */
export interface NIHSSItem {
  code: string
  name: string
  score: number
  maxScore: number
}

/** 神经功能评估记录 */
export interface NeurologicalAssessmentRecord {
  id?: number
  patientId?: number
  recordId?: number
  assessmentDate: string
  assessorName?: string

  // NIHSS评分
  nihssItems?: NIHSSItem[]
  nihssScore: number

  // mRS评分 (改良Rankin量表)
  mrsScore: number // 0-6

  // Barthel指数
  biScore: number // 0-100
  // GCS评分 (格拉斯哥昏迷量表)
  gcsScore: number // 3-15
  gcsBreakdown?: {
    eye: number    // 睁眼反应 1-4
    verbal: number // 言语反应 1-5
    motor: number   // 运动反应 1-6
  }

  // MoCA评分 (蒙特利尔认知评估)
  mocaScore?: number // 0-30
  mocaItems?: {
    code: string
    name: string
    score: number
    maxScore: number
  }[]
  // 评估结论
  conclusion?: string

  createdAt?: string
  updatedAt?: string
}

/** 脑梗死患者综合数据 */
export interface StrokePatientData {
  patientId: number
  patientName: string
  age: number
  gender: string
  diagnosisDate: string
  strokeType: 'ISCHEMIC' | 'HEMORRHAGIC' | 'TIA' // 缺血性/出血性/短暂性脑缺血
  currentStatus: 'ACUTE' | 'RECOVERY' | 'STABLE' | 'REHABILITATION'

  // 神经功能评估
  neurologicalAssessments: NeurologicalAssessmentRecord[]
  // 危险因素
  riskFactors: string[]
  // 用药情况
  medications: {
    name: string
    dosage: string
    frequency: string
  }[]
}

// ==================== API 接口 ====================

export const strokeApi = {
  // ========== 神经功能评估 ==========

  /** 获取神经功能评估记录 */
  getNeurologicalAssessment: (recordId: number) =>
    apiClient.get(`/api/management/stroke/records/${recordId}/neurological-assessment`),

  /** 创建神经功能评估记录 */
  createNeurologicalAssessment: (recordId: number, data: Omit<NeurologicalAssessmentRecord, 'id' | 'patientId' | 'recordId'>) =>
    apiClient.post(`/api/management/stroke/records/${recordId}/neurological-assessment`, data),

  /** 更新神经功能评估记录 */
  updateNeurologicalAssessment: (recordId: number, assessmentId: number, data: Partial<NeurologicalAssessmentRecord>) =>
    apiClient.put(`/api/management/stroke/records/${recordId}/neurological-assessment/${assessmentId}`, data),

  /** 获取神经功能评估历史 */
  getNeurologicalAssessmentHistory: (recordId: number, params?: {
    startDate?: string
    endDate?: string
    page?: number
    size?: number
  }) => apiClient.get(`/api/management/stroke/records/${recordId}/neurological-assessment/history`, { params }),

  // ========== 综合数据 ==========

  /** 获取患者脑梗死综合数据 */
  getPatientStrokeData: (patientId: number) =>
    apiClient.get(`/api/management/stroke/${patientId}/overview`),

  /** 获取脑梗死风险评估 */
  getRiskAssessment: (patientId: number) =>
    apiClient.get(`/api/management/stroke/${patientId}/risk-assessment`),

  // ========== 辅助计算方法 ==========

  /** 计算NIHSS等级 */
  getNihssLevel: (score: number): { type: string; label: string } => {
    if (score <= 4) return { type: 'success', label: '轻度' }
    if (score <= 15) return { type: 'warning', label: '中度' }
    if (score <= 20) return { type: 'danger', label: '中重度' }
    return { type: 'danger', label: '重度' }
  },

  /** 计算mRS等级描述 */
  getMrsLevel: (score: number): { type: string; class: string; desc: string } => {
    if (score === 0) return { type: 'success', class: 'level-success', desc: '完全无症状' }
    if (score === 1) return { type: 'success', class: 'level-success', desc: '尽管有症状，但无明显功能障碍' }
    if (score === 2) return { type: 'warning', class: 'level-warning', desc: '轻度残疾，不需帮助可自理' }
    if (score === 3) return { type: 'warning', class: 'level-warning', desc: '中度残疾，需部分帮助' }
    if (score === 4) return { type: 'danger', class: 'level-danger', desc: '重度残疾，不能独立行走' }
    if (score === 5) return { type: 'danger', class: 'level-danger', desc: '严重残疾，卧床不起' }
    return { type: 'info', class: 'level-info', desc: '死亡' }
  },

  /** 计算Barthel指数等级 */
  getBiLevel: (score: number): { type: string; class: string; desc: string; color: string } => {
    if (score >= 95) return { type: 'success', class: 'level-success', desc: '独立', color: '#67c23a' }
    if (score >= 60) return { type: 'warning', class: 'level-warning', desc: '轻度依赖', color: '#e6a23c' }
    if (score >= 40) return { type: 'warning', class: 'level-warning', desc: '中度依赖', color: '#f56c6c' }
    return { type: 'danger', class: 'level-danger', desc: '重度依赖', color: '#f56c6c' }
  },

  /** 计算GCS等级 */
  getGcsLevel: (score: number): { type: string; class: string; desc: string } => {
    if (score >= 13) return { type: 'success', class: 'level-success', desc: '意识清楚' }
    if (score >= 9) return { type: 'warning', class: 'level-warning', desc: '中度意识障碍' }
    return { type: 'danger', class: 'level-danger', desc: '重度意识障碍' }
  },

  /** 计算MoCA等级 */
  getMocaLevel: (score: number): { type: string; label: string } => {
    if (score >= 26) return { type: 'success', label: '认知正常' }
    if (score >= 18) return { type: 'warning', label: '轻度认知障碍' }
    return { type: 'danger', label: '认知障碍' }
  }
}

export default strokeApi
