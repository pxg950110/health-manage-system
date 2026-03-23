import request from '@/utils/request'

// 合并相关类型定义
export interface DuplicateCheckRequest {
  patientIds?: number[]
  threshold?: number
  matchFields?: string[]
  mode?: 'auto' | 'manual'
}

export interface PatientMatchDTO {
  id: number
  patientNo: string
  name: string
  gender: string
  birthDate?: string
  phone?: string
  idCard?: string
  status?: string
  riskLevel?: string
  recordCount?: number
  createdAt?: string
}

export interface DuplicateGroupDTO {
  groupId: string
  matchScore: number
  matchReason: string
  matchedFields?: string[]
  patients: PatientMatchDTO[]
}

export interface MergeRequest {
  masterPatientId: number
  mergedPatientIds: number[]
  mergeReason?: string
  strategy?: 'MASTER_WINS' | 'NEWEST_WINS' | 'MOST_COMPLETE'
}

export interface MergeConflict {
  field: string
  fieldLabel?: string
  masterValue: any
  mergedValue: any
  resolution?: string
}

export interface AffectedRecord {
  recordType: string
  recordTypeName?: string
  recordId: number
  recordSummary?: string
  recordDate?: string
}

export interface MergePreviewDTO {
  mergedPatient: any
  conflicts: MergeConflict[]
  affectedRecords: AffectedRecord[]
  totalAffectedCount: number
}

export interface MergeHistoryDTO {
  id: number
  masterPatientId: number
  masterPatientName?: string
  mergedPatientIds: number[]
  mergedPatientNames?: string[]
  mergeReason?: string
  strategy?: string
  mergedBy?: string
  mergedAt?: string
  canRollback?: boolean
  rollbackDeadline?: string
}

export interface MergeRollbackRequest {
  logId: number
  rollbackReason?: string
}

/**
 * 患者合并 API
 */
export const patientMergeApi = {
  /**
   * 检测重复患者
   */
  detectDuplicates: async (params: DuplicateCheckRequest): Promise<{ data: DuplicateGroupDTO[] }> => {
    return request.post('/management/patients/duplicates', params)
  },

  /**
   * 获取指定患者的重复候选
   */
  getDuplicatesForPatient: async (patientId: number): Promise<{ data: DuplicateGroupDTO }> => {
    return request.get(`/management/patients/${patientId}/duplicates`)
  },

  /**
   * 预览合并结果
   */
  previewMerge: async (params: MergeRequest): Promise<{ data: MergePreviewDTO }> => {
    return request.post('/management/patients/merge/preview', params)
  },

  /**
   * 执行合并
   */
  executeMerge: async (params: MergeRequest): Promise<{ data: number }> => {
    return request.post('/management/patients/merge', params)
  },

  /**
   * 回滚合并
   */
  rollbackMerge: async (params: MergeRollbackRequest): Promise<{ data: void }> => {
    return request.post('/management/patients/merge/rollback', params)
  },

  /**
   * 获取合并历史
   */
  getMergeHistory: async (page = 0, size = 10): Promise<{ data: MergeHistoryDTO[] }> => {
    return request.get('/management/patients/merge/history', { params: { page, size } })
  },

  /**
   * 获取患者的合并历史
   */
  getMergeHistoryForPatient: async (patientId: number): Promise<{ data: MergeHistoryDTO[] }> => {
    return request.get(`/management/patients/${patientId}/merge/history`)
  }
}

export default patientMergeApi
