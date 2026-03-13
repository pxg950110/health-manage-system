import apiClient from './client'

export interface Department {
  id: number
  name: string
  code: string
  parentId: number | null
  type: string
  description: string
  sortOrder: number
  isEnabled: boolean
  isSystem: boolean
  createdAt: string
  updatedAt: string
  children?: Department[]
}

export interface DepartmentCreateRequest {
  name: string
  code: string
  parentId?: number | null
  type?: string
  description?: string
  sortOrder?: number
  isEnabled?: boolean
}

export interface DepartmentUpdateRequest {
  name?: string
  code?: string
  parentId?: number | null
  type?: string
  description?: string
  sortOrder?: number
  isEnabled?: boolean
}

export interface DepartmentListResponse {
  content: Department[]
  totalElements: number
  totalPages: number
  size: number
  number: number
}

export const departmentApi = {
  getAll: async (): Promise<Department[]> => {
    const response = await apiClient.get('/departments')
    return response.data
  },

  getById: async (id: number): Promise<Department> => {
    const response = await apiClient.get(`/departments/${id}`)
    return response.data
  },

  create: async (data: DepartmentCreateRequest): Promise<Department> => {
    const response = await apiClient.post('/departments', data)
    return response.data
  },

  update: async (id: number, data: DepartmentUpdateRequest): Promise<Department> => {
    const response = await apiClient.put(`/departments/${id}`, data)
    return response.data
  },

  delete: async (id: number): Promise<void> => {
    await apiClient.delete(`/departments/${id}`)
  },

  getRootDepartments: async (): Promise<Department[]> => {
    const response = await apiClient.get('/departments/root')
    return response.data
  },

  getChildren: async (parentId: number): Promise<Department[]> => {
    const response = await apiClient.get(`/departments/${parentId}/children`)
    return response.data
  },

  getByType: async (type: string): Promise<Department[]> => {
    const response = await apiClient.get('/departments/type', { params: { type } })
    return response.data
  },

  getTree: async (): Promise<Department[]> => {
    const response = await apiClient.get('/departments/tree')
    return response.data
  }
}
