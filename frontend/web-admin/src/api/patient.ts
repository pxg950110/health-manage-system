import request from '@/utils/request'

// UPDATE: Patient interface
export interface Patient {
  id: number
  patientNo: string
  name: string
  gender: 'male' | 'female'
  age: number
  phone?: string
  managementStatus: 'pending_follow_up' | 'in_management' | 'not_managed'
  chronicDiseases?: ChronicDiseaseTag[]
  // Additional form fields
  birthDate?: string
  idCard?: string
  bloodType?: string
  emergencyContact?: string
  emergencyPhone?: string
  address?: string
  allergies?: string[]
  departmentName?: string
  // Note: status, riskLevel, tags fields are removed
}

export interface Tag {
  id: number
  name: string
  color: string
  category?: string
}

// NEW: ChronicDiseaseTag interface
export interface ChronicDiseaseTag {
  id: number
  name: string        // 疾病名称，如"高血压"
  stage?: string      // 分期，如"II期"
  color?: string      // 标签颜色
}

export interface PatientQuery {
  name?: string
  patientNo?: string
  phone?: string
  managementStatus?: 'pending_follow_up' | 'in_management' | 'not_managed'
  page?: number
  size?: number
}

export interface PatientFormData {
  name: string
  patientNo?: string
  gender: string
  birthDate?: string
  phone?: string
  idCard?: string
  bloodType?: string
  riskLevel?: string
  emergencyContact?: string
  emergencyPhone?: string
  address?: string
  allergies?: string[]
}

export interface PatientStatistics {
  total: number           // 总患者数
  pendingFollowUp: number // 待随访
  inManagement: number    // 已纳入管理
  notManaged: number      // 未纳入管理
}

export interface PageResult<T> {
  records: T[]
  total: number
  page: number
  size: number
  totalPages?: number
}

export interface ChatMessage {
  role: 'user' | 'assistant'
  content: string
  timestamp?: number
  conditions?: {
    descriptions?: string[]
    [key: string]: any
  }
}

export interface ChatSession {
  sessionId: string
  status: string
  messages?: ChatMessage[]
  searchResults?: {
    patients?: Patient[]
    total?: number
  }
  createdAt?: number
  updatedAt?: number
}

// 导入相关类型定义
export interface ImportOptions {
  fileType?: 'excel' | 'csv'
  skipErrors?: boolean
  updateExisting?: boolean
  dryRun?: boolean
  matchField?: 'idCard' | 'phone' | 'patientNo'
  sheetIndices?: number[]
}

export interface ImportError {
  rowNum: number
  fieldName?: string
  errorMessage: string
  patientData?: Record<string, any>
}

export interface ImportProgress {
  taskId: string
  status: 'pending' | 'processing' | 'completed' | 'failed' | 'validating'
  total: number
  processed: number
  success: number
  failed: number
  percentage: number
  errors?: ImportError[]
  startTime?: string
  endTime?: string
}

/**
 * 患者管理 API
 */
export const patientApi = {
  /**
   * 获取患者列表 (别名: getList)
   */
  getPatients: async (params: PatientQuery): Promise<PageResult<Patient>> => {
    return request.get('/management/patients/search', { params })
  },

  /**
   * 获取患者列表 - 别名方法
   */
  getList: async (params: PatientQuery): Promise<PageResult<Patient>> => {
    return request.get('/management/patients/search', { params })
  },

  /**
   * 获取患者统计
   */
  getStatistics: async (): Promise<{ data: PatientStatistics }> => {
    return request.get('/management/patients/statistics')
  },

  /**
   * 获取患者详情
   */
  getById: async (id: number | string): Promise<{ data: Patient }> => {
    return request.get(`/management/patients/${id}`)
  },

  /**
   * 创建患者 (别名: create)
   */
  createPatient: async (data: PatientFormData): Promise<{ data: Patient }> => {
    return request.post('/management/patients', data)
  },

  /**
   * 创建患者 - 别名方法
   */
  create: async (data: PatientFormData | any): Promise<any> => {
    return request.post('/management/patients', data)
  },

  /**
   * 更新患者 (别名: update)
   */
  updatePatient: async (id: number, data: PatientFormData): Promise<{ data: Patient }> => {
    return request.put(`/management/patients/${id}`, data)
  },

  /**
   * 更新患者 - 别名方法
   */
  update: async (id: string | number, data: any): Promise<any> => {
    return request.put(`/management/patients/${id}`, data)
  },

  /**
   * 更新患者状态
   */
  updateStatus: async (id: number, status: string): Promise<{ data: void }> => {
    return request.patch(`/management/patients/${id}/status`, null, {
      params: { status }
    })
  },

  /**
   * 删除患者
   */
  delete: async (id: number | string): Promise<{ data: void } | undefined> => {
    return request.delete(`/management/patients/${id}`)
  },

  /**
   * 批量删除患者
   */
  batchDelete: async (ids: number[] | string[]): Promise<{ data: void }> => {
    return request.post('/management/patients/batch-delete', { ids })
  },

  /**
   * 导出患者数据
   */
  exportPatient: async (id: number): Promise<{ data: Blob }> => {
    return request.get(`/management/patients/${id}/export`, {
      responseType: 'blob'
    })
  },

  /**
   * 导出患者列表
   */
  export: async (params: PatientQuery): Promise<Blob> => {
    return request.get('/management/patients/export', {
      params,
      responseType: 'blob'
    })
  },

  /**
   * 导入患者数据
   */
  import: async (file: File, options?: ImportOptions): Promise<{ data: { taskId: string } }> => {
    const formData = new FormData()
    formData.append('file', file)
    if (options) {
      formData.append('fileType', options.fileType || 'excel')
      formData.append('skipErrors', String(options.skipErrors ?? true))
      formData.append('updateExisting', String(options.updateExisting ?? false))
      formData.append('matchField', options.matchField || 'idCard')
    }
    return request.post('/management/patients/import', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },

  /**
   * 获取导入进度
   */
  getImportProgress: async (taskId: string): Promise<{ data: ImportProgress }> => {
    return request.get(`/management/patients/import/progress/${taskId}`)
  },

  /**
   * 下载导入模板
   */
  getImportTemplate: async (): Promise<{ data: { templateUrl: string } }> => {
    return request.get('/management/patients/import/template')
    return Promise.resolve({ data: { templateUrl: '/templates/patient_import_template.xlsx' } })
  },

  /**
   * 仅验证不上传
   */
  validateOnly: async (file: File, options?: ImportOptions): Promise<{ data: ImportProgress }> => {
    const formData = new FormData()
    formData.append('file', file)
    if (options) {
      formData.append('fileType', options.fileType || 'excel')
      formData.append('skipErrors', String(options.skipErrors ?? true))
      formData.append('updateExisting', String(options.updateExisting ?? false))
      formData.append('matchField', options.matchField || 'idCard')
    }
    return request.post('/management/patients/import/validate', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },

  
  /**
   * 获取导入历史
   */
  getImportHistory: async (page = 1, size = 10): Promise<{ data: ImportProgress[] }> => {
    return request.get('/management/patients/import/history', { params: { page, size } })
  },

  /**
   * AI语义搜索
   */
  aiSearch: async (query: string): Promise<{ data: { patients: Patient[]; total: number } }> => {
    return request.post('/management/patients/ai-search', { query })
  },

  /**
   * 创建对话会话
   */
  createChatSession: async (): Promise<{ data: ChatSession }> => {
    return request.post('/management/patients/chat/create')
  },

  /**
   * 发送对话消息
   */
  sendChatMessage: async (sessionId: string, message: string): Promise<{ data: ChatSession }> => {
    return request.post(`/management/patients/chat/${sessionId}/message`, null, {
      params: { message }
    })
  },

  /**
   * 确认并执行搜索
   */
  confirmAndSearch: async (sessionId: string): Promise<{ data: ChatSession }> => {
    return request.post(`/management/patients/chat/${sessionId}/confirm`)
  },

  /**
   * 重置对话会话
   */
  resetChatSession: async (sessionId: string): Promise<{ data: ChatSession }> => {
    return request.post(`/management/patients/chat/${sessionId}/reset`)
  },

  /**
   * 生成测试数据（仅开发环境）
   */
  generateTestData: async (count: number, options?: {
    riskDistribution?: 'normal' | 'high' | 'low'
    withAllergies?: boolean
    randomManagementStatus?: boolean
  }): Promise<{ data: { created: number } }> => {
    return request.post('/management/patients/test-data/generate', null, {
      params: { count, ...options }
    })
  },

  /**
   * 获取患者慢病记录
   */
  getChronicDiseases: async (_patientId: number | string): Promise<{ data: any[] }> => {
    // TODO: 后端接口待实现，暂时返回空数组
    return Promise.resolve({ data: [] })
    // return request.get(`/management/patients/${_patientId}/chronic-diseases`)
  },

  /**
   * 获取患者随访记录
   */
  getFollowUps: async (_patientId: number | string): Promise<{ data: any[] }> => {
    // TODO: 后端接口待实现，暂时返回空数组
    return Promise.resolve({ data: [] })
    // return request.get(`/management/patients/${_patientId}/follow-ups`)
  },

  /**
   * 获取患者健康档案
   */
  getHealthRecords: async (_patientId: number | string): Promise<{ data: any[] }> => {
    // TODO: 后端接口待实现，暂时返回空数组
    return Promise.resolve({ data: [] })
    // return request.get(`/management/patients/${_patientId}/health-records`)
  }
}
