import apiClient from './client'

export interface Diagnosis {
  id: number
  icdCode: string
  icdName: string
  icdNameEn?: string
  parentCode?: string
  chapter?: string
  block?: string
  category?: string
  isLeaf?: boolean
  isMain?: boolean
  isChronic?: boolean
  isInfectious?: boolean
  genderSpecific?: string
  ageRange?: string
  description?: string
  synonyms?: string
  createdAt?: string
}

export const diagnosisApi = {
  search: async (keyword: string): Promise<Diagnosis[]> => {
    const response = await apiClient.get('/dict/diagnosis/search', { params: { keyword } })
    return response.data
  },

  getByChapter: async (chapter: string): Promise<Diagnosis[]> => {
    const response = await apiClient.get(`/dict/diagnosis/chapter/${chapter}`)
    return response.data
  },

  getChronic: async (): Promise<Diagnosis[]> => {
    const response = await apiClient.get('/dict/diagnosis/chronic')
    return response.data
  },

  getByCode: async (icdCode: string): Promise<Diagnosis> => {
    const response = await apiClient.get(`/dict/diagnosis/${icdCode}`)
    return response.data
  }
}
