import apiClient from './client'

export interface Staff {
  id: number
  employeeNo: string
  name: string
  departmentId: number
  departmentName?: string
  position: string
  title: string
  phone: string
  email: string
  gender: string
  isActive: boolean
  createdAt: string
  updatedAt: string
}

export interface StaffCreateRequest {
  employeeNo: string
  name: string
  departmentId: number
  position?: string
  title?: string
  phone?: string
  email?: string
  gender?: string
  isActive?: boolean
}

export interface StaffUpdateRequest {
  employeeNo?: string
  name?: string
  departmentId?: number
  position?: string
  title?: string
  phone?: string
  email?: string
  gender?: string
  isActive?: boolean
}

export interface StaffListResponse {
  content: Staff[]
  totalElements: number
  totalPages: number
  size: number
  number: number
}

export const staffApi = {
  getAll: async (): Promise<Staff[]> => {
    const response = await apiClient.get('/staff')
    return response.data
  },

  getById: async (id: number): Promise<Staff> => {
    const response = await apiClient.get(`/staff/${id}`)
    return response.data
  },

  create: async (data: StaffCreateRequest): Promise<Staff> => {
    const response = await apiClient.post('/staff', data)
    return response.data
  },

  update: async (id: number, data: StaffUpdateRequest): Promise<Staff> => {
    const response = await apiClient.put(`/staff/${id}`, data)
    return response.data
  },

  delete: async (id: number): Promise<void> => {
    await apiClient.delete(`/staff/${id}`)
  },

  getByDepartment: async (departmentId: number): Promise<Staff[]> => {
    const response = await apiClient.get(`/staff/department/${departmentId}`)
    return response.data
  },

  search: async (keyword: string): Promise<Staff[]> => {
    const response = await apiClient.get('/staff/search', { params: { keyword } })
    return response.data
  }
}
