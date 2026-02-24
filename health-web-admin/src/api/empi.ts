import apiClient from './client'

export interface EmpiMaster {
  id: number
  empiId: string
  name: string
  gender: string
  birthDate: string
  phone?: string
  matchStatus?: string
  matchConfidence?: number
  mergeStatus?: string
  sourceCount?: number
  isActive?: boolean
  createdAt?: string
  updatedAt?: string
  sources?: EmpiSource[]
}

export interface EmpiSource {
  id: number
  sourceSystem: string
  sourceOrg?: string
  sourcePatientId: string
  sourcePatientNo?: string
  matchType?: string
  matchConfidence?: number
  matchTime?: string
}

export interface CreateEmpiRequest {
  name: string
  gender: string
  birthDate: string
  idCard?: string
  phone?: string
  sourceSystem?: string
  sourceOrg?: string
  sourcePatientId?: string
  sourcePatientNo?: string
  sourceData?: string
}

export interface MatchEmpiRequest {
  name: string
  gender: string
  birthDate: string
  idCard?: string
  phone?: string
  sourceSystem?: string
  sourcePatientId?: string
}

export interface MergeEmpiRequest {
  masterEmpiId: number
  mergedEmpiId: number
  mergeReason?: string
}

export const empiApi = {
  create: async (data: CreateEmpiRequest): Promise<EmpiMaster> => {
    const response = await apiClient.post('/empi', data)
    return response.data
  },

  getById: async (empiId: string): Promise<EmpiMaster> => {
    const response = await apiClient.get(`/empi/${empiId}`)
    return response.data
  },

  getByIdCard: async (idCard: string): Promise<EmpiMaster> => {
    const response = await apiClient.get('/empi/by-idcard', { params: { idCard } })
    return response.data
  },

  getByPhone: async (phone: string): Promise<EmpiMaster> => {
    const response = await apiClient.get('/empi/by-phone', { params: { phone } })
    return response.data
  },

  match: async (data: MatchEmpiRequest): Promise<EmpiMaster> => {
    const response = await apiClient.post('/empi/match', data)
    return response.data
  },

  findMatches: async (data: MatchEmpiRequest): Promise<EmpiMaster[]> => {
    const response = await apiClient.post('/empi/find-matches', data)
    return response.data
  },

  merge: async (data: MergeEmpiRequest): Promise<void> => {
    await apiClient.post('/empi/merge', data)
  },

  rollback: async (mergeLogId: number): Promise<void> => {
    await apiClient.post(`/empi/rollback/${mergeLogId}`)
  },

  search: async (keyword: string, page: number = 0, size: number = 20): Promise<EmpiMaster[]> => {
    const response = await apiClient.get('/empi/search', { params: { keyword, page, size } })
    return response.data
  },

  getDetail: async (empiId: number): Promise<EmpiMaster> => {
    const response = await apiClient.get(`/empi/detail/${empiId}`)
    return response.data
  }
}
