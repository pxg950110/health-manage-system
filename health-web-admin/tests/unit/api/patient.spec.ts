import { describe, it, expect, vi, beforeEach } from 'vitest'
import request from '@/utils/request'
import { patientApi } from '@/api/patient'

// Mock request
vi.mock('@/utils/request', () => ({
  default: {
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn()
  }
}))

describe('Patient API', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('getList', () => {
    it('应该调用正确的接口', async () => {
      const mockData = {
        data: [],
        total: 0,
        page: 1,
        size: 10,
        totalPages: 0
      }

      vi.mocked(request.get).mockResolvedValueOnce(mockData)

      const result = await patientApi.getList({ page: 1, size: 10 })

      expect(request.get).toHaveBeenCalledWith('/patients', {
        params: { page: 1, size: 10 }
      })
      expect(result).toEqual(mockData)
    })

    it('应该支持查询参数', async () => {
      const mockData = {
        data: [{ id: '1', name: '张三' }],
        total: 1,
        page: 1,
        size: 10,
        totalPages: 1
      }

      vi.mocked(request.get).mockResolvedValueOnce(mockData)

      const result = await patientApi.getList({ 
        page: 1, 
        size: 10, 
        name: '张三' 
      })

      expect(request.get).toHaveBeenCalledWith('/patients', {
        params: { page: 1, size: 10, name: '张三' }
      })
      expect(result.data).toHaveLength(1)
    })
  })

  describe('getById', () => {
    it('应该调用正确的接口', async () => {
      const mockPatient = {
        id: '1',
        name: '张三',
        gender: '男',
        phone: '13800138000'
      }

      vi.mocked(request.get).mockResolvedValueOnce(mockPatient)

      const result = await patientApi.getById('1')

      expect(request.get).toHaveBeenCalledWith('/patients/1')
      expect(result).toEqual(mockPatient)
    })
  })

  describe('create', () => {
    it('应该调用正确的接口', async () => {
      const newPatient = {
        name: '李四',
        gender: '女',
        phone: '13900139000'
      }

      const mockResult = {
        id: '2',
        ...newPatient
      }

      vi.mocked(request.post).mockResolvedValueOnce(mockResult)

      const result = await patientApi.create(newPatient)

      expect(request.post).toHaveBeenCalledWith('/patients', newPatient)
      expect(result).toEqual(mockResult)
    })
  })

  describe('update', () => {
    it('应该调用正确的接口', async () => {
      const updateData = {
        name: '张三三'
      }

      const mockResult = {
        id: '1',
        name: '张三三',
        gender: '男',
        phone: '13800138000'
      }

      vi.mocked(request.put).mockResolvedValueOnce(mockResult)

      const result = await patientApi.update('1', updateData)

      expect(request.put).toHaveBeenCalledWith('/patients/1', updateData)
      expect(result).toEqual(mockResult)
    })
  })

  describe('delete', () => {
    it('应该调用正确的接口', async () => {
      vi.mocked(request.delete).mockResolvedValueOnce(undefined)

      await patientApi.delete('1')

      expect(request.delete).toHaveBeenCalledWith('/patients/1')
    })
  })
})
