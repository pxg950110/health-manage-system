import apiClient from '../../client'
import type {
  GuidelineDocument,
  GuidelineVersion,
  GuidelineQueryRequest,
  GuidelineDTO,
  PageResult,
  CategoryInfo,
  GuidelineType,
  GuidelineStatus
} from './types'

/**
 * Guideline API service
 */
export const guidelineApi = {
  /**
   * Get paginated list of guidelines
   * @param params Query parameters
   * @returns Paginated guideline list
   */
  getList: async (params: GuidelineQueryRequest): Promise<PageResult<GuidelineDocument>> => {
    return apiClient.get('/config-center/guidelines', { params })
  },

  /**
   * Get guidelines by type
   * @param type Guideline type
   * @param params Query parameters
   * @returns Paginated guideline list
   */
  getByType: async (
    type: GuidelineType,
    params?: Omit<GuidelineQueryRequest, 'type'>
  ): Promise<PageResult<GuidelineDocument>> => {
    return apiClient.get(`/config-center/guidelines/type/${type}`, { params })
  },

  /**
   * Get guidelines by category
   * @param category Category code
   * @param params Query parameters
   * @returns Paginated guideline list
   */
  getByCategory: async (
    category: string,
    params?: Omit<GuidelineQueryRequest, 'category'>
  ): Promise<PageResult<GuidelineDocument>> => {
    return apiClient.get(`/config-center/guidelines/category/${category}`, { params })
  },

  /**
   * Get a single guideline by ID
   * @param id Guideline ID
   * @returns Guideline document
   */
  getById: async (id: number): Promise<GuidelineDocument> => {
    return apiClient.get(`/config-center/guidelines/${id}`)
  },

  /**
   * Create a new guideline
   * @param data Guideline creation data
   * @returns Created guideline
   */
  create: async (data: GuidelineDTO): Promise<GuidelineDocument> => {
    return apiClient.post('/config-center/guidelines', data)
  },

  /**
   * Update an existing guideline
   * @param id Guideline ID
   * @param data Guideline update data
   * @returns Updated guideline
   */
  update: async (id: number, data: Partial<GuidelineDTO>): Promise<GuidelineDocument> => {
    return apiClient.put(`/config-center/guidelines/${id}`, data)
  },

  /**
   * Delete a guideline
   * @param id Guideline ID
   */
  delete: async (id: number): Promise<void> => {
    return apiClient.delete(`/config-center/guidelines/${id}`)
  },

  /**
   * Submit a guideline for review
   * @param id Guideline ID
   * @returns Updated guideline
   */
  submitReview: async (id: number): Promise<GuidelineDocument> => {
    return apiClient.post(`/config-center/guidelines/${id}/submit-review`)
  },

  /**
   * Publish a guideline
   * @param id Guideline ID
   * @param changeLog Optional change log description
   * @returns Updated guideline
   */
  publish: async (id: number, changeLog?: string): Promise<GuidelineDocument> => {
    return apiClient.post(`/config-center/guidelines/${id}/publish`, { changeLog })
  },

  /**
   * Archive a guideline
   * @param id Guideline ID
   * @returns Updated guideline
   */
  archive: async (id: number): Promise<GuidelineDocument> => {
    return apiClient.post(`/config-center/guidelines/${id}/archive`)
  },

  /**
   * Get version history for a guideline
   * @param id Guideline ID
   * @param params Pagination parameters
   * @returns Paginated version list
   */
  getVersions: async (
    id: number,
    params?: { pageNum?: number; pageSize?: number }
  ): Promise<PageResult<GuidelineVersion>> => {
    return apiClient.get(`/config-center/guidelines/${id}/versions`, { params })
  },

  /**
   * Get a specific version of a guideline
   * @param id Guideline ID
   * @param version Version string
   * @returns Guideline version details
   */
  getVersion: async (id: number, version: string): Promise<GuidelineVersion> => {
    return apiClient.get(`/config-center/guidelines/${id}/versions/${version}`)
  },

  /**
   * Get all categories for a guideline type
   * @param type Guideline type
   * @returns List of categories with sub-categories
   */
  getCategories: async (type: GuidelineType): Promise<CategoryInfo[]> => {
    return apiClient.get(`/config-center/guidelines/categories/${type}`)
  },

  /**
   * Get sub-categories for a category
   * @param type Guideline type
   * @param category Category code
   * @returns List of sub-categories
   */
  getSubCategories: async (type: GuidelineType, category: string): Promise<CategoryInfo[]> => {
    return apiClient.get(`/config-center/guidelines/categories/${type}/${category}/sub-categories`)
  }
}

// Re-export types
export * from './types'
