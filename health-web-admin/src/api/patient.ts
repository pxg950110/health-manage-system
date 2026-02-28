import request from '@/utils/request'

// 患者类型定义
export interface Patient {
  id: number
  patientNo: string
  name: string
  gender: string
  birthDate?: string
  age?: number
  phone?: string
  idCard?: string
  address?: string
  bloodType?: string
  riskLevel?: string
  status?: string
  emergencyContact?: string
  emergencyPhone?: string
  allergies?: string[]
  departmentId?: number
  departmentName?: string
  doctorId?: number
  nurseId?: number
  tags?: Tag[]
  createdAt?: string
  updatedAt?: string
}

export interface Tag {
  id: number
  name: string
  color: string
  category?: string
}

export interface PatientQuery {
  name?: string
  patientNo?: string
  phone?: string
  status?: string
  riskLevel?: string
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
  total: number
  active: number
  hospitalized: number
  discharged: number
  highRisk: number
  criticalRisk: number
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

/**
 * 患者管理 API
 */
export const patientApi = {
  /**
   * 获取患者列表
   */
  getPatients: async (params: PatientQuery): Promise<PageResult<Patient>> => {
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
  getById: async (id: number): Promise<{ data: Patient }> => {
    return request.get(`/management/patients/${id}`)
  },

  /**
   * 创建患者
   */
  createPatient: async (data: PatientFormData): Promise<{ data: Patient }> => {
    return request.post('/management/patients', data)
  },

  /**
   * 更新患者
   */
  updatePatient: async (id: number, data: PatientFormData): Promise<{ data: Patient }> => {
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
  delete: async (id: number): Promise<{ data: void }> => {
    return request.delete(`/management/patients/${id}`)
  },

  /**
   * 批量删除患者
   */
  batchDelete: async (ids: number[]): Promise<{ data: void }> => {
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
  import: async (file: File): Promise<{ data: void }> => {
    const formData = new FormData()
    formData.append('file', file)
    return request.post('/management/patients/import', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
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
  }
}
