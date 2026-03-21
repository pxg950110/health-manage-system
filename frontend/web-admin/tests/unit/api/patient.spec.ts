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

describe('Patient API - 完整测试', () => {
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

      expect(request.get).toHaveBeenCalledWith('/management/patients/search', {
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

      expect(request.get).toHaveBeenCalledWith('/management/patients/search', {
        params: { page: 1, size: 10, name: '张三' }
      })
      expect(result.data).toHaveLength(1)
    })

    it('应该处理空结果', async () => {
      const mockData = {
        data: [],
        total: 0,
        page: 1,
        size: 10,
        totalPages: 0
      }
      vi.mocked(request.get).mockResolvedValueOnce(mockData)

      const result = await patientApi.getList({ page: 1, size: 10 })

      expect(result.data).toHaveLength(0)
      expect(result.total).toBe(0)
    })

    it('应该支持多条件查询', async () => {
      const mockData = {
        data: [],
        total: 0,
        page: 1,
        size: 10,
        totalPages: 0
      }
      vi.mocked(request.get).mockResolvedValueOnce(mockData)

      await patientApi.getList({ 
        page: 1, 
        size: 10,
        name: '张三',
        phone: '13800138000',
        gender: '男',
        startDate: '2024-01-01',
        endDate: '2024-12-31'
      })

      expect(request.get).toHaveBeenCalledWith('/management/patients/search', {
        params: expect.objectContaining({
          name: '张三',
          phone: '13800138000',
          gender: '男'
        })
      })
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

      expect(request.get).toHaveBeenCalledWith('/management/patients/1')
      expect(result).toEqual(mockPatient)
    })

    it('应该处理不同的ID', async () => {
      const mockPatient = { id: '999', name: '测试' }
      vi.mocked(request.get).mockResolvedValueOnce(mockPatient)

      const result = await patientApi.getById('999')

      expect(request.get).toHaveBeenCalledWith('/management/patients/999')
      expect(result.id).toBe('999')
    })
  })

  describe('create', () => {
    it('应该调用正确的接口', async () => {
      const newPatient = {
        name: '李四',
        gender: '女',
        phone: '13900139000'
      }
      const mockResult = { id: '2', ...newPatient }
      vi.mocked(request.post).mockResolvedValueOnce(mockResult)

      const result = await patientApi.create(newPatient)

      expect(request.post).toHaveBeenCalledWith('/management/patients', newPatient)
      expect(result).toEqual(mockResult)
    })

    it('应该支持完整患者信息', async () => {
      const newPatient = {
        name: '王五',
        gender: '男',
        birthDate: '1990-01-01',
        phone: '13700137000',
        idCard: '110101199001011234',
        address: '北京市朝阳区',
        emergencyContact: '王母',
        emergencyPhone: '13800138000',
        medicalHistory: '高血压',
        allergies: ['青霉素']
      }
      const mockResult = { id: '3', ...newPatient }
      vi.mocked(request.post).mockResolvedValueOnce(mockResult)

      const result = await patientApi.create(newPatient)

      expect(request.post).toHaveBeenCalledWith('/management/patients', newPatient)
      expect(result.name).toBe('王五')
    })
  })

  describe('update', () => {
    it('应该调用正确的接口', async () => {
      const updateData = { name: '张三三' }
      const mockResult = {
        id: '1',
        name: '张三三',
        gender: '男',
        phone: '13800138000'
      }
      vi.mocked(request.put).mockResolvedValueOnce(mockResult)

      const result = await patientApi.update('1', updateData)

      expect(request.put).toHaveBeenCalledWith('/management/patients/1', updateData)
      expect(result).toEqual(mockResult)
    })

    it('应该支持部分更新', async () => {
      const updateData = { phone: '13900139000' }
      const mockResult = { id: '1', phone: '13900139000' }
      vi.mocked(request.put).mockResolvedValueOnce(mockResult)

      await patientApi.update('1', updateData)

      expect(request.put).toHaveBeenCalledWith('/management/patients/1', updateData)
    })
  })

  describe('delete', () => {
    it('应该调用正确的接口', async () => {
      vi.mocked(request.delete).mockResolvedValueOnce(undefined)

      await patientApi.delete('1')

      expect(request.delete).toHaveBeenCalledWith('/management/patients/1')
    })

    it('应该处理删除成功', async () => {
      vi.mocked(request.delete).mockResolvedValueOnce(undefined)

      const result = await patientApi.delete('999')

      expect(result).toBeUndefined()
    })
  })

  describe('batchDelete', () => {
    it('应该调用正确的接口', async () => {
      const ids = ['1', '2', '3']
      vi.mocked(request.post).mockResolvedValueOnce(undefined)

      await patientApi.batchDelete(ids)

      expect(request.post).toHaveBeenCalledWith('/management/patients/batch-delete', { ids })
    })

    it('应该支持单个ID', async () => {
      const ids = ['1']
      vi.mocked(request.post).mockResolvedValueOnce(undefined)

      await patientApi.batchDelete(ids)

      expect(request.post).toHaveBeenCalledWith('/management/patients/batch-delete', { ids: ['1'] })
    })
  })

  describe('export', () => {
    it('应该调用正确的接口', async () => {
      const mockBlob = new Blob(['data'], { type: 'text/csv' })
      vi.mocked(request.get).mockResolvedValueOnce(mockBlob)

      const result = await patientApi.export({ page: 1, size: 100 })

      expect(request.get).toHaveBeenCalledWith('/management/patients/export', {
        params: { page: 1, size: 100 },
        responseType: 'blob'
      })
      expect(result).toBeInstanceOf(Blob)
    })
  })

  describe('import', () => {
    it('应该调用正确的接口', async () => {
      const file = new File(['data'], 'patients.csv', { type: 'text/csv' })
      vi.mocked(request.post).mockResolvedValueOnce(undefined)

      await patientApi.import(file)

      expect(request.post).toHaveBeenCalledWith(
        '/management/patients/import',
        expect.any(FormData),
        { headers: { 'Content-Type': 'multipart/form-data' } }
      )
    })
  })
})
