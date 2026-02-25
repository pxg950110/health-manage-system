/**
 * 知识图谱服务API
 */
import request from './client'

export interface DiseaseNode {
  id: number
  code: string
  name: string
  category: string
  description?: string
  severity?: string
  is_chronic?: boolean
  is_infectious?: boolean
  curable?: boolean
}

export interface SymptomNode {
  id: number
  code: string
  name: string
  category: string
  severity: string
  description?: string
}

export interface TestNode {
  id: number
  code: string
  name: string
  category: string
  type: string
  description?: string
  normal_range?: string
  unit?: string
}

export interface TreatmentNode {
  id: number
  code: string
  name: string
  type: string
  category?: string
  description?: string
  dosage?: string
  frequency?: string
  side_effects?: string[]
}

export interface DiseaseDetail {
  disease: DiseaseNode
  symptoms?: SymptomNode[]
  required_tests?: TestNode[]
  treatments?: TreatmentNode[]
  complications?: DiseaseNode[]
}

export interface DiagnoseResult {
  code: string
  name: string
  category: string
  severity: string
  match_score: number
}

export interface GraphStatistics {
  diseaseCount: number
  symptomCount: number
  testCount: number
  treatmentCount: number
  relationships: Record<string, number>
}

// 获取所有疾病
export function getDiseases(category?: string) {
  return request.get<DiseaseNode[]>('/graph/diseases', {
    params: { category }
  })
}

// 搜索疾病
export function searchDiseases(keyword: string) {
  return request.get<DiseaseNode[]>('/graph/diseases/search', {
    params: { keyword }
  })
}

// 获取疾病详情
export function getDiseaseDetail(code: string) {
  return request.get<DiseaseDetail>(`/graph/diseases/${code}`)
}

// 获取疾病推荐检查
export function getRecommendedTests(diseaseCode: string) {
  return request.get<TestNode[]>(`/graph/diseases/${diseaseCode}/tests`)
}

// 获取疾病治疗方案
export function getTreatments(diseaseCode: string) {
  return request.get<TreatmentNode[]>(`/graph/diseases/${diseaseCode}/treatments`)
}

// 获取疾病并发症
export function getComplications(diseaseCode: string) {
  return request.get<DiseaseNode[]>(`/graph/diseases/${diseaseCode}/complications`)
}

// 获取所有症状
export function getSymptoms(category?: string) {
  return request.get<SymptomNode[]>('/graph/symptoms', {
    params: { category }
  })
}

// 获取所有检查项目
export function getTests() {
  return request.get<TestNode[]>('/graph/tests')
}

// 获取所有治疗方案
export function getTreatments() {
  return request.get<TreatmentNode[]>('/graph/treatments')
}

// 根据症状诊断疾病
export function diagnoseBySymptoms(symptoms: string[]) {
  return request.post<DiagnoseResult[]>('/graph/diagnose', { symptoms })
}

// 获取图谱统计
export function getGraphStatistics() {
  return request.get<GraphStatistics>('/graph/statistics')
}

export default {
  getDiseases,
  searchDiseases,
  getDiseaseDetail,
  getRecommendedTests,
  getTreatments,
  getComplications,
  getSymptoms,
  getTests,
  getTreatmentsList: getTreatments,
  diagnoseBySymptoms,
  getGraphStatistics
}
