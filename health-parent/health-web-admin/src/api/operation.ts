import apiClient from './client'

export interface Operation {
  id: number
  opCode: string
  opName: string
  opNameEn?: string
  parentCode?: string
  chapter?: string
  section?: string
  isLeaf?: boolean
  opLevel?: string
  opType?: string
  anesthesiaType?: string
  incisionType?: string
  riskLevel?: string
  avgDuration?: number
  requiredStaff?: number
  requiredEquipment?: string
  indication?: string
  contraindication?: string
  preOpPreparation?: string
  postOpCare?: string
  description?: string
  synonyms?: string
  createdAt?: string
}

export const operationApi = {
  search: async (keyword: string): Promise<Operation[]> => {
    const response = await apiClient.get('/dict/operation/search', { params: { keyword } })
    return response.data
  },

  getByLevel: async (level: string): Promise<Operation[]> => {
    const response = await apiClient.get(`/dict/operation/level/${level}`)
    return response.data
  },

  getByCode: async (opCode: string): Promise<Operation> => {
    const response = await apiClient.get(`/dict/operation/${opCode}`)
    return response.data
  }
}
