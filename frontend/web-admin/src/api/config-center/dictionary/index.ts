import apiClient from '../../client'
import type {
  Dictionary,
  DictionaryEntry,
  DictionaryVersion,
  DictionaryQueryRequest,
  EntryQueryRequest,
  BatchOperationRequest,
  DictionaryDTO,
  DictionaryEntryDTO,
  PageResult,
  ImportResult
} from './types'

/**
 * Dictionary API service
 */
export const dictionaryApi = {
  /**
   * Get paginated list of dictionaries
   * @param params Query parameters
   * @returns Paginated dictionary list
   */
  getList: async (params: DictionaryQueryRequest): Promise<PageResult<Dictionary>> => {
    return apiClient.get('/config-center/dictionaries', { params })
  },

  /**
   * Get dictionary by code
   * @param code Dictionary code
   * @returns Dictionary details
   */
  getByCode: async (code: string): Promise<Dictionary> => {
    return apiClient.get(`/config-center/dictionaries/${code}`)
  },

  /**
   * Create a new dictionary
   * @param data Dictionary creation data
   * @returns Created dictionary
   */
  create: async (data: DictionaryDTO): Promise<Dictionary> => {
    return apiClient.post('/config-center/dictionaries', data)
  },

  /**
   * Update an existing dictionary
   * @param code Dictionary code
   * @param data Dictionary update data
   * @returns Updated dictionary
   */
  update: async (code: string, data: Partial<DictionaryDTO>): Promise<Dictionary> => {
    return apiClient.put(`/config-center/dictionaries/${code}`, data)
  },

  /**
   * Delete a dictionary
   * @param code Dictionary code
   */
  delete: async (code: string): Promise<void> => {
    return apiClient.delete(`/config-center/dictionaries/${code}`)
  },

  /**
   * Publish a dictionary (creates a new version)
   * @param code Dictionary code
   * @param changeLog Optional change log description
   * @returns Updated dictionary with new version
   */
  publish: async (code: string, changeLog?: string): Promise<Dictionary> => {
    return apiClient.post(`/config-center/dictionaries/${code}/publish`, { changeLog })
  },

  /**
   * Duplicate a dictionary with a new code and name
   * @param code Source dictionary code
   * @param newCode New dictionary code
   * @param newName New dictionary name
   * @returns Created dictionary copy
   */
  duplicate: async (code: string, newCode: string, newName: string): Promise<Dictionary> => {
    return apiClient.post(`/config-center/dictionaries/${code}/duplicate`, { newCode, newName })
  },

  /**
   * Get version history for a dictionary
   * @param code Dictionary code
   * @param params Pagination parameters
   * @returns Paginated version list
   */
  getVersions: async (
    code: string,
    params?: { pageNum?: number; pageSize?: number }
  ): Promise<PageResult<DictionaryVersion>> => {
    return apiClient.get(`/config-center/dictionaries/${code}/versions`, { params })
  },

  /**
   * Import entries from a file
   * @param code Dictionary code
   * @param file File to import (Excel or JSON)
   * @returns Import result
   */
  importEntries: async (code: string, file: File): Promise<{ imported: number; errors?: string[] }> => {
    const formData = new FormData()
    formData.append('file', file)
    return apiClient.post(`/config-center/dictionaries/${code}/import`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },

  /**
   * Export entries to a file
   * @param code Dictionary code
   * @param format Export format ('json' or 'excel')
   * @returns Blob containing the exported file
   */
  exportEntries: async (code: string, format: 'json' | 'excel' = 'json'): Promise<Blob> => {
    return apiClient.get(`/config-center/dictionaries/${code}/export`, {
      params: { format },
      responseType: 'blob'
    })
  }
}

/**
 * Dictionary Entry API service
 */
export const entryApi = {
  /**
   * Get paginated list of entries
   * @param dictionaryCode Dictionary code
   * @param params Query parameters
   * @returns Paginated entry list
   */
  getList: async (
    dictionaryCode: string,
    params: EntryQueryRequest
  ): Promise<PageResult<DictionaryEntry>> => {
    return apiClient.get(`/config-center/dictionaries/${dictionaryCode}/entries`, { params })
  },

  /**
   * Get all entries (flat list)
   * @param dictionaryCode Dictionary code
   * @param version Optional version to fetch
   * @returns All entries as flat list
   */
  getAll: async (dictionaryCode: string, version?: string): Promise<DictionaryEntry[]> => {
    return apiClient.get(`/config-center/dictionaries/${dictionaryCode}/entries/all`, {
      params: { version }
    })
  },

  /**
   * Get entries as tree structure
   * @param dictionaryCode Dictionary code
   * @param version Optional version to fetch
   * @returns Entries in hierarchical tree structure
   */
  getTree: async (dictionaryCode: string, version?: string): Promise<DictionaryEntry[]> => {
    return apiClient.get(`/config-center/dictionaries/${dictionaryCode}/entries/tree`, {
      params: { version }
    })
  },

  /**
   * Get a single entry by code
   * @param dictionaryCode Dictionary code
   * @param entryCode Entry code
   * @returns Entry details
   */
  getByCode: async (dictionaryCode: string, entryCode: string): Promise<DictionaryEntry> => {
    return apiClient.get(`/config-center/dictionaries/${dictionaryCode}/entries/code/${entryCode}`)
  },

  /**
   * Create a new entry
   * @param dictionaryCode Dictionary code
   * @param data Entry creation data
   * @returns Created entry
   */
  create: async (dictionaryCode: string, data: DictionaryEntryDTO): Promise<DictionaryEntry> => {
    return apiClient.post(`/config-center/dictionaries/${dictionaryCode}/entries`, data)
  },

  /**
   * Update an existing entry
   * @param dictionaryCode Dictionary code
   * @param id Entry ID
   * @param data Entry update data
   * @returns Updated entry
   */
  update: async (
    dictionaryCode: string,
    id: number,
    data: Partial<DictionaryEntryDTO>
  ): Promise<DictionaryEntry> => {
    return apiClient.put(`/config-center/dictionaries/${dictionaryCode}/entries/${id}`, data)
  },

  /**
   * Delete an entry
   * @param dictionaryCode Dictionary code
   * @param id Entry ID
   */
  delete: async (dictionaryCode: string, id: number): Promise<void> => {
    return apiClient.delete(`/config-center/dictionaries/${dictionaryCode}/entries/${id}`)
  },

  /**
   * Perform batch operation on entries
   * @param dictionaryCode Dictionary code
   * @param data Batch operation request
   */
  batchOperation: async (dictionaryCode: string, data: BatchOperationRequest): Promise<void> => {
    return apiClient.post(`/config-center/dictionaries/${dictionaryCode}/entries/batch`, data)
  },

  /**
   * Batch create multiple entries
   * @param dictionaryCode Dictionary code
   * @param entries List of entries to create
   * @returns Created entries
   */
  batchCreate: async (
    dictionaryCode: string,
    entries: DictionaryEntryDTO[]
  ): Promise<DictionaryEntry[]> => {
    return apiClient.post(
      `/config-center/dictionaries/${dictionaryCode}/entries/batch/create`,
      entries
    )
  },

  /**
   * Get entry count for a dictionary
   * @param dictionaryCode Dictionary code
   * @returns Total entry count
   */
  count: async (dictionaryCode: string): Promise<number> => {
    return apiClient.get(`/config-center/dictionaries/${dictionaryCode}/entries/count`)
  }
}

// Re-export types
export * from './types'
