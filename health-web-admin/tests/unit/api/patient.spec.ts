import { describe, it, expect, vi, beforeEach } from 'vitest'
import request from '@/utils/request'
import { patientApi } from '@/api/patient'

// Mock request
vi.mock('@/utils/request', () => ({
  default: vi.fn()
}))

describe('Patient API', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('getList', () => {
    it('应该调用正确的接口', async () => {
      const mockData = {
        records: [
          { id: '1', name: '张三' },
          { id: '2', name: '李四' }
        ],
        total: 2
      }

      vi.mocked(request).mockResolvedValueOnce({
        data: mockData
      })

      const result = await patientApi.getList({ page: 1, size: 10 })

      expect(request).toHaveBeenCalledWith({
        url: '/api/patients',
        method: 'get',
        params: { page: 1, size: 10 }
      })
      expect(result.data).toEqual(mockData)
    })
  })

  describe('getDetail', () => {
    it('应该获取患者详情', async () => {
      const mockPatient = {
        id: '1',
        name: '张三',
        gender: '男',
        age: 65
      }

      vi.mocked(request).mockResolvedValueOnce({
        data: mockPatient
      })

      const result = await patientApi.getDetail('1')

      expect(request).toHaveBeenCalledWith({
        url: '/api/patients/1',
        method: 'get'
      })
      expect(result.data).toEqual(mockPatient)
    })
  })

  describe('create', () => {
    it('应该创建新患者', async () => {
      const newPatient = {
        name: '王五',
        gender: '男',
        phone: '13800138000'
      }

      const createdPatient = {
        id: '3',
        ...newPatient
      }

      vi.mocked(request).mockResolvedValueOnce({
        data: createdPatient
      })

      const result = await patientApi.create(newPatient)

      expect(request).toHaveBeenCalledWith({
        url: '/api/patients',
        method: 'post',
        data: newPatient
      })
      expect(result.data).toEqual(createdPatient)
    })
  })

  describe('update', () => {
    it('应该更新患者信息', async () => {
      const updateData = {
        name: '张三（已更新）'
      }

      const updatedPatient = {
        id: '1',
        name: '张三（已更新）'
      }

      vi.mocked(request).mockResolvedValueOnce({
        data: updatedPatient
      })

      const result = await patientApi.update('1', updateData)

      expect(request).toHaveBeenCalledWith({
        url: '/api/patients/1',
        method: 'put',
        data: updateData
      })
      expect(result.data).toEqual(updatedPatient)
    })
  })

  describe('delete', () => {
    it('应该删除患者', async () => {
      vi.mocked(request).mockResolvedValueOnce({
        data: null
      })

      await patientApi.delete('1')

      expect(request).toHaveBeenCalledWith({
        url: '/api/patients/1',
        method: 'delete'
      })
    })
  })

  describe('search', () => {
    it('应该搜索患者', async () => {
      const mockResults = [
        { id: '1', name: '张三' }
      ]

      vi.mocked(request).mockResolvedValueOnce({
        data: mockResults
      })

      const result = await patientApi.search('张三')

      expect(request).toHaveBeenCalledWith({
        url: '/api/patients/search',
        method: 'get',
        params: { keyword: '张三' }
      })
      expect(result.data).toEqual(mockResults)
    })
  })
})
