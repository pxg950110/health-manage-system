/**
 * 冠心病(CHD) API 接口
 *
 * 提供冠心病相关数据的API调用功能
 */

import axios from 'axios'

const BASE_URL = '/api/management/chd'

// 创建axios实例
const request = axios.create({
  baseURL: BASE_URL,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
request.interceptors.request.use(
  (config) => {
    // 可以在这里添加token等认证信息
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  (response) => {
    return response.data
  },
  (error) => {
    console.error('[CHD API Error]', error)
    return Promise.reject(error)
  }
)

// ==================== 心电图相关接口 ====================

/**
 * 心电图记录接口
 */
export interface ECGRecord {
  id: string
  patientId: string
  date: string
  type: '静息心电图' | '动态心电图' | '运动心电图'
  heartRate: number
  rhythm: string
  abnormalities: string[]
  stSegment: string
  notes?: string
  doctor?: string
  hospital?: string
}

/**
 * 获取患者心电图记录列表
 */
export function getECGRecords(params?: {
  patientId?: string
  startDate?: string
  endDate?: string
  type?: string
}) {
  return request.get<ECGRecord[]>('/ecg/records', { params })
}

/**
 * 获取心电图详情
 */
export function getECGDetail(id: string) {
  return request.get<ECGRecord>(`/ecg/detail/${id}`)
}

/**
 * 添加心电图记录
 */
export function addECGRecord(data: Omit<ECGRecord, 'id'>) {
  return request.post<ECGRecord>('/ecg/record', data)
}

/**
 * 更新心电图记录
 */
export function updateECGRecord(id: string, data: Partial<ECGRecord>) {
  return request.put<ECGRecord>(`/ecg/record/${id}`, data)
}

/**
 * 删除心电图记录
 */
export function deleteECGRecord(id: string) {
  return request.delete(`/ecg/record/${id}`)
}

/**
 * 动态心电图报告接口
 */
export interface HolterReport {
  id: string
  patientId: string
  date: string
  duration: string
  minHeartRate: number
  maxHeartRate: number
  avgHeartRate: number
  veCount: number
  aeCount: number
  stChanges: number
  conclusion: string
  isNormal: boolean
}

/**
 * 获取动态心电图报告列表
 */
export function getHolterReports(params?: { patientId?: string }) {
  return request.get<HolterReport[]>('/ecg/holter', { params })
}

/**
 * 获取动态心电图报告详情
 */
export function getHolterDetail(id: string) {
  return request.get<HolterReport>(`/ecg/holter/${id}`)
}

/**
 * 添加动态心电图报告
 */
export function addHolterReport(data: Omit<HolterReport, 'id'>) {
  return request.post<HolterReport>('/ecg/holter', data)
}

// ==================== 心绞痛评估相关接口 ====================

/**
 * 心绞痛发作记录接口
 */
export interface AnginaAttack {
  id: string
  patientId: string
  date: string
  time: string
  trigger: string
  severity: number
  duration: string
  nitroglycerinUsed: boolean
  relief: string
  notes?: string
}

/**
 * 获取心绞痛发作记录列表
 */
export function getAnginaAttacks(params?: {
  patientId?: string
  startDate?: string
  endDate?: string
}) {
  return request.get<AnginaAttack[]>('/angina/attacks', { params })
}

/**
 * 添加心绞痛发作记录
 */
export function addAnginaAttack(data: Omit<AnginaAttack, 'id'>) {
  return request.post<AnginaAttack>('/angina/attack', data)
}

/**
 * 更新心绞痛发作记录
 */
export function updateAnginaAttack(id: string, data: Partial<AnginaAttack>) {
  return request.put<AnginaAttack>(`/angina/attack/${id}`, data)
}

/**
 * 删除心绞痛发作记录
 */
export function deleteAnginaAttack(id: string) {
  return request.delete(`/angina/attack/${id}`)
}

/**
 * CCSS分级评估结果
 */
export interface CCSSAssessment {
  patientId: string
  grade: number
  gradeName: string
  description: string
  assessmentDate: string
  totalAttacks: number
  avgSeverity: number
  riskLevel: 'low' | 'medium' | 'high'
  recommendations: string[]
}

/**
 * 获取CCSS分级评估
 */
export function getCCSSAssessment(patientId: string) {
  return request.get<CCSSAssessment>(`/angina/ccss/${patientId}`)
}

/**
 * 生活质量评估接口
 */
export interface QualityOfLife {
  id: string
  patientId: string
  assessmentDate: string
  physicalActivity: number
  emotionalStatus: number
  sleepQuality: number
  socialAbility: number
  workEfficiency: number
  lifeSatisfaction: number
  totalScore: number
}

/**
 * 获取生活质量评估列表
 */
export function getQualityOfLife(patientId: string) {
  return request.get<QualityOfLife[]>(`/angina/qol/${patientId}`)
}

/**
 * 添加生活质量评估
 */
export function addQualityOfLife(data: Omit<QualityOfLife, 'id'>) {
  return request.post<QualityOfLife>('/angina/qol', data)
}

/**
 * 硝酸甘油使用统计
 */
export interface NitroglycerinStats {
  patientId: string
  period: string
  usageCount: number
  avgPerDay: number
  overuseRisk: boolean
  trend: 'increasing' | 'stable' | 'decreasing'
}

/**
 * 获取硝酸甘油使用统计
 */
export function getNitroglycerinStats(params: {
  patientId: string
  period?: '7d' | '30d' | '90d'
}) {
  return request.get<NitroglycerinStats>('/angina/nitroglycerin/stats', { params })
}

// ==================== PCI手术相关接口 ====================

/**
 * 支架信息接口
 */
export interface Stent {
  id: string
  vessel: string
  segment: string
  diameter: string
  length: string
  type: string
  serialNumber: string
  brand?: string
}

/**
 * DAPT治疗信息接口
 */
export interface DAPT {
  id: string
  aspirin: string
  p2y12Inhibitor: string
  plannedDuration: number
  startDate: string
  endDate: string
  compliance: 'regular' | 'occasional' | 'stopped'
  isRecommended: boolean
  stopReason?: string
}

/**
 * PCI手术记录接口
 */
export interface PCIRecord {
  id: string
  patientId: string
  procedureDate: string
  hospital: string
  procedureType: string
  doctor: string
  anesthesia: string
  duration: string
  punctureSite: string
  stents: Stent[]
  dapt: DAPT
  complications: string[]
  status: string
  notes?: string
}

/**
 * 获取PCI手术记录列表
 */
export function getPCIRecords(params?: { patientId?: string }) {
  return request.get<PCIRecord[]>('/pci/records', { params })
}

/**
 * 获取PCI手术详情
 */
export function getPCIDetail(id: string) {
  return request.get<PCIRecord>(`/pci/record/${id}`)
}

/**
 * 添加PCI手术记录
 */
export function addPCIRecord(data: Omit<PCIRecord, 'id'>) {
  return request.post<PCIRecord>('/pci/record', data)
}

/**
 * 更新PCI手术记录
 */
export function updatePCIRecord(id: string, data: Partial<PCIRecord>) {
  return request.put<PCIRecord>(`/pci/record/${id}`, data)
}

/**
 * 删除PCI手术记录
 */
export function deletePCIRecord(id: string) {
  return request.delete(`/pci/record/${id}`)
}

/**
 * 随访计划接口
 */
export interface FollowUp {
  id: string
  patientId: string
  pciId: string
  type: string
  scheduledDate: string
  items: string[]
  status: 'pending' | 'completed' | 'overdue'
  notes?: string
}

/**
 * 获取随访计划列表
 */
export function getFollowUpList(params?: { patientId?: string }) {
  return request.get<FollowUp[]>('/pci/follow-up', { params })
}

/**
 * 添加随访计划
 */
export function addFollowUp(data: Omit<FollowUp, 'id'>) {
  return request.post<FollowUp>('/pci/follow-up', data)
}

/**
 * 更新随访计划
 */
export function updateFollowUp(id: string, data: Partial<FollowUp>) {
  return request.put<FollowUp>(`/pci/follow-up/${id}`, data)
}

/**
 * 完成随访
 */
export function completeFollowUp(id: string) {
  return request.post(`/pci/follow-up/${id}/complete`)
}

// ==================== 统计和分析接口 ====================

/**
 * 冠心病综合统计
 */
export interface CHDStatistics {
  patientId: string
  ecgCount: number
  anginaAttackCount: number
  pciCount: number
  currentCCSS: number
  daptStatus: 'active' | 'completed' | 'stopped'
  riskLevel: 'low' | 'medium' | 'high'
}

/**
 * 获取冠心病综合统计
 */
export function getCHDStatistics(patientId: string) {
  return request.get<CHDStatistics>(`/statistics/${patientId}`)
}

/**
 * 趋势分析数据
 */
export interface TrendData {
  dates: string[]
  values: number[]
  trend: 'up' | 'down' | 'stable'
}

/**
 * 获取心绞痛发作趋势
 */
export function getAnginaTrend(params: {
  patientId: string
  period?: '7d' | '30d' | '90d'
}) {
  return request.get<TrendData>('/analytics/angina-trend', { params })
}

/**
 * 获取心电图趋势
 */
export function getECGTrend(params: {
  patientId: string
  period?: '7d' | '30d' | '90d'
}) {
  return request.get<TrendData>('/analytics/ecg-trend', { params })
}

// ==================== 导出 ====================

export default {
  // 心电图
  getECGRecords,
  getECGDetail,
  addECGRecord,
  updateECGRecord,
  deleteECGRecord,
  getHolterReports,
  getHolterDetail,
  addHolterReport,

  // 心绞痛
  getAnginaAttacks,
  addAnginaAttack,
  updateAnginaAttack,
  deleteAnginaAttack,
  getCCSSAssessment,
  getQualityOfLife,
  addQualityOfLife,
  getNitroglycerinStats,

  // PCI
  getPCIRecords,
  getPCIDetail,
  addPCIRecord,
  updatePCIRecord,
  deletePCIRecord,
  getFollowUpList,
  addFollowUp,
  updateFollowUp,
  completeFollowUp,

  // 统计
  getCHDStatistics,
  getAnginaTrend,
  getECGTrend
}
