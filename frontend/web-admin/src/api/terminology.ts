import apiClient from './client'

export interface TerminologyCategory {
  id: number
  name: string
  englishName?: string
  code?: string
  description?: string
  parentId?: number
  sortOrder: number
  isActive: boolean
  terminologyCount?: number
  children?: TerminologyCategory[]
}

export interface Terminology {
  id: number
  categoryId: number
  code: string
  name: string
  englishName?: string
  abbreviation?: string
  definition?: string
  description?: string
  icdCode?: string
  snomedCtId?: string
  loincCode?: string
  synonyms?: string
  relatedTerms?: string
  attributes?: string
  isActive: boolean
  isStandard: boolean
  createdBy?: number
  createdAt: string
  updatedAt: string
}

export interface TerminologySearchResult {
  content: Terminology[]
  totalElements: number
  totalPages: number
  size: number
  number: number
}

export const terminologyApi = {
  getCategoryTree: () =>
    apiClient.get<TerminologyCategory[]>('/management/terminology-categories/tree'),

  getAllCategories: () =>
    apiClient.get<TerminologyCategory[]>('/management/terminology-categories'),

  createCategory: (data: Partial<TerminologyCategory>) =>
    apiClient.post<TerminologyCategory>('/management/terminology-categories', data),

  updateCategory: (id: number, data: Partial<TerminologyCategory>) =>
    apiClient.put<TerminologyCategory>(`/management/terminology-categories/${id}`, data),

  deleteCategory: (id: number) =>
    apiClient.delete(`/management/terminology-categories/${id}`),

  searchTerminologies: (params: {
    categoryId?: number
    keyword?: string
    isActive?: boolean
    page?: number
    size?: number
  }) =>
    apiClient.get<TerminologySearchResult>('/management/terminologies/search', { params }),

  getTerminology: (id: number) =>
    apiClient.get<Terminology>(`/management/terminologies/${id}`),

  getTerminologiesByCategory: (categoryId: number) =>
    apiClient.get<Terminology[]>(`/management/terminologies/category/${categoryId}`),

  createTerminology: (data: Partial<Terminology>) =>
    apiClient.post<Terminology>('/management/terminologies', data),

  updateTerminology: (id: number, data: Partial<Terminology>) =>
    apiClient.put<Terminology>(`/management/terminologies/${id}`, data),

  deleteTerminology: (id: number) =>
    apiClient.delete(`/management/terminologies/${id}`),

  batchImportTerminologies: (terminologies: Partial<Terminology>[]) =>
    apiClient.post<{ successCount: number; failCount: number; errors: string[] }>('/management/terminologies/batch', terminologies)
}
