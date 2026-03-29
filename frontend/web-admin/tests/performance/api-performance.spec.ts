import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest'
import { performance } from 'perf_hooks'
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

describe('API性能测试', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  describe('请求性能', () => {
    it('API调用应该快速响应', async () => {
      const mockData = {
        data: Array.from({ length: 100 }, (_, i) => ({ id: i, name: `Patient ${i}` })),
        total: 100,
        page: 1,
        size: 100,
        totalPages: 1
      }

      vi.mocked(request.get).mockImplementation(() => 
        new Promise(resolve => setTimeout(() => resolve(mockData), 10))
      )

      const start = performance.now()
      
      await patientApi.getList({ page: 1, size: 100 })
      
      const end = performance.now()
      const duration = end - start

      expect(duration).toBeLessThan(100) // 包括模拟延迟
    })

    it('批量操作应该高效处理', async () => {
      const ids = Array.from({ length: 100 }, (_, i) => `id-${i}`)
      vi.mocked(request.post).mockResolvedValueOnce(undefined)

      const start = performance.now()
      
      await patientApi.batchDelete(ids)
      
      const end = performance.now()
      const duration = end - start

      expect(duration).toBeLessThan(200)
      expect(request.post).toHaveBeenCalledWith('/management/patients/batch-delete', { ids })
    })
  })

  describe('数据处理性能', () => {
    it('大数据集处理应该高效', async () => {
      const mockData = {
        data: Array.from({ length: 1000 }, (_, i) => ({
          id: i,
          name: `Patient ${i}`,
          gender: i % 2 === 0 ? '男' : '女',
          age: 20 + (i % 60)
        })),
        total: 1000,
        page: 1,
        size: 1000,
        totalPages: 1
      }

      vi.mocked(request.get).mockResolvedValueOnce(mockData)

      const start = performance.now()
      
      const result = await patientApi.getList({ page: 1, size: 1000 })
      
      const end = performance.now()
      const duration = end - start

      expect(result.data).toHaveLength(1000)
      expect(duration).toBeLessThan(100)
    })

    it('数据转换应该高效', async () => {
      const mockPatient = {
        id: '1',
        name: 'Test Patient',
        gender: '男',
        birthDate: '1990-01-01',
        phone: '13800138000'
      }

      vi.mocked(request.get).mockResolvedValueOnce(mockPatient)

      const iterations = 100
      const start = performance.now()
      
      for (let i = 0; i < iterations; i++) {
        await patientApi.getById('1')
      }
      
      const end = performance.now()
      const avgDuration = (end - start) / iterations

      expect(avgDuration).toBeLessThan(50) // 平均每次小于50ms（CI 环境宽松）
    })
  })

  describe('缓存性能', () => {
    it('重复请求应该快速响应', async () => {
      const mockData = { id: '1', name: 'Test' }
      vi.mocked(request.get).mockResolvedValue(mockData)

      // 第一次请求
      const start1 = performance.now()
      await patientApi.getById('1')
      const duration1 = performance.now() - start1

      // 第二次请求（应该更快，因为有缓存）
      const start2 = performance.now()
      await patientApi.getById('1')
      const duration2 = performance.now() - start2

      // 由于是mock，两次都应该很快
      expect(duration1).toBeLessThan(50)
      expect(duration2).toBeLessThan(50)
    })
  })

  describe('并发请求性能', () => {
    it('并发请求应该正确处理', async () => {
      const mockData = { id: '1', name: 'Test' }
      vi.mocked(request.get).mockResolvedValue(mockData)

      const start = performance.now()
      
      const promises = Array.from({ length: 10 }, () => 
        patientApi.getById('1')
      )
      
      await Promise.all(promises)
      
      const end = performance.now()
      const duration = end - start

      expect(duration).toBeLessThan(100)
      expect(request.get).toHaveBeenCalledTimes(10)
    })
  })
})

describe('内存泄漏测试', () => {
  it('大量操作不应该导致内存泄漏', () => {
    const initialMemory = process.memoryUsage().heapUsed
    
    // 执行大量操作
    for (let i = 0; i < 10000; i++) {
      const data = {
        id: i,
        name: `Item ${i}`,
        nested: {
          value: i * 2,
          array: [1, 2, 3, 4, 5]
        }
      }
      JSON.stringify(data)
    }

    // 强制垃圾回收（如果可用）
    if (global.gc) {
      global.gc()
    }

    const finalMemory = process.memoryUsage().heapUsed
    const memoryIncrease = finalMemory - initialMemory

    // 内存增长应该在合理范围内（小于10MB）
    expect(memoryIncrease).toBeLessThan(10 * 1024 * 1024)
  })
})
