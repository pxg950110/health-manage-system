import request from '@/utils/request'
import type { Patient, PatientQuery, PageResult } from '@/types/patient'

/**
 * 患者管理 API
 */
export const patientApi = {
  /**
   * 获取患者列表
   */
  getList: async (params: PatientQuery): Promise<PageResult<Patient>> => {
    return request.get('/patients', { params })
  },

  /**
   * 获取患者详情
   */
  getById: async (id: string): Promise<Patient> => {
    return request.get(`/patients/${id}`)
  },

  /**
   * 创建患者
   */
  create: async (data: Partial<Patient>): Promise<Patient> => {
    return request.post('/patients', data)
  },

  /**
   * 更新患者
   */
  update: async (id: string, data: Partial<Patient>): Promise<Patient> => {
    return request.put(`/patients/${id}`, data)
  },

  /**
   * 删除患者
   */
  delete: async (id: string): Promise<void> => {
    return request.delete(`/patients/${id}`)
  },

  /**
   * 批量删除患者
   */
  batchDelete: async (ids: string[]): Promise<void> => {
    return request.post('/patients/batch-delete', { ids })
  },

  /**
   * 导出患者数据
   */
  export: async (params: PatientQuery): Promise<Blob> => {
    return request.get('/patients/export', { 
      params, 
      responseType: 'blob' 
    })
  },

  /**
   * 导入患者数据
   */
  import: async (file: File): Promise<void> => {
    const formData = new FormData()
    formData.append('file', file)
    return request.post('/patients/import', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  }
}
