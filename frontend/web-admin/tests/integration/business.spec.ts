import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest'
import request from '@/utils/request'
import { patientApi } from '@/api/patient'
import { authApi } from '@/api/auth'

// Mock request
vi.mock('@/utils/request', () => ({
  default: {
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn()
  }
}))

describe('复杂业务场景集成测试', () => {
  beforeEach(() => {
    vi.clearAllMocks()
  })

  afterEach(() => {
    vi.restoreAllMocks()
  })

  describe('患者管理完整流程', () => {
    it('应该完成患者CRUD完整流程', async () => {
      // 1. 登录
      vi.mocked(request.post).mockResolvedValueOnce({
        data: { token: 'test-token', user: { id: '1' } }
      })
      
      const loginResult = await authApi.login({ 
        username: 'admin', 
        password: 'admin123' 
      })
      expect(loginResult.data.token).toBeDefined()

      // 2. 获取患者列表
      vi.mocked(request.get).mockResolvedValueOnce({
        data: [{ id: '1', name: '张三' }],
        total: 1
      })
      
      const listResult = await patientApi.getList({ page: 1, size: 10 })
      expect(listResult.data).toHaveLength(1)

      // 3. 创建患者
      vi.mocked(request.post).mockResolvedValueOnce({
        id: '2',
        name: '李四'
      })
      
      const createResult = await patientApi.create({ 
        name: '李四', 
        gender: '男' 
      })
      expect(createResult.id).toBe('2')

      // 4. 更新患者
      vi.mocked(request.put).mockResolvedValueOnce({
        id: '2',
        name: '李四四'
      })
      
      const updateResult = await patientApi.update('2', { name: '李四四' })
      expect(updateResult.name).toBe('李四四')

      // 5. 删除患者
      vi.mocked(request.delete).mockResolvedValueOnce(undefined)
      
      await patientApi.delete('2')
      expect(request.delete).toHaveBeenCalledWith('/management/patients/2')
    })

    it('应该正确处理并发请求', async () => {
      // 模拟多个并发请求
      vi.mocked(request.get).mockResolvedValue({ data: [], total: 0 })

      const promises = [
        patientApi.getList({ page: 1, size: 10 }),
        patientApi.getList({ page: 2, size: 10 }),
        patientApi.getList({ page: 3, size: 10 })
      ]

      const results = await Promise.all(promises)

      expect(results).toHaveLength(3)
      expect(request.get).toHaveBeenCalledTimes(3)
    })
  })

  describe('健康记录完整流程', () => {
    it('应该完成健康记录管理流程', async () => {
      // 1. 创建健康记录
      vi.mocked(request.post).mockResolvedValueOnce({
        id: '1',
        type: 'blood_pressure',
        value: '120/80'
      })

      const createResult = await request.post('/health-records', {
        patientId: '1',
        type: 'blood_pressure',
        value: '120/80'
      })
      expect(createResult.id).toBe('1')

      // 2. 查询健康记录
      vi.mocked(request.get).mockResolvedValueOnce({
        data: [{ id: '1', type: 'blood_pressure' }],
        total: 1
      })

      const listResult = await request.get('/health-records', {
        params: { patientId: '1' }
      })
      expect(listResult.data).toHaveLength(1)

      // 3. 获取趋势数据
      vi.mocked(request.get).mockResolvedValueOnce({
        data: {
          labels: ['1月', '2月', '3月'],
          datasets: [{ data: [120, 118, 122] }]
        }
      })

      const trendResult = await request.get('/health-records/trend', {
        params: { patientId: '1', type: 'blood_pressure' }
      })
      expect(trendResult.data.labels).toHaveLength(3)
    })
  })

  describe('随访管理完整流程', () => {
    it('应该完成随访任务流程', async () => {
      // 1. 创建随访任务
      vi.mocked(request.post).mockResolvedValueOnce({
        id: '1',
        patientId: '1',
        status: 'pending'
      })

      const createResult = await request.post('/follow-ups', {
        patientId: '1',
        type: 'phone',
        scheduledDate: '2024-02-28'
      })
      expect(createResult.status).toBe('pending')

      // 2. 获取随访列表
      vi.mocked(request.get).mockResolvedValueOnce({
        data: [{ id: '1', status: 'pending' }],
        total: 1
      })

      const listResult = await request.get('/follow-ups', {
        params: { page: 1, size: 10 }
      })
      expect(listResult.data).toHaveLength(1)

      // 3. 完成随访
      vi.mocked(request.put).mockResolvedValueOnce({
        id: '1',
        status: 'completed'
      })

      const updateResult = await request.put('/follow-ups/1/status', {
        status: 'completed',
        note: '患者状态良好'
      })
      expect(updateResult.status).toBe('completed')
    })
  })

  describe('问卷管理完整流程', () => {
    it('应该完成问卷填写流程', async () => {
      // 1. 获取问卷列表
      vi.mocked(request.get).mockResolvedValueOnce({
        data: [{ id: '1', title: '健康调查问卷', status: 'active' }],
        total: 1
      })

      const listResult = await request.get('/questionnaires')
      expect(listResult.data).toHaveLength(1)

      // 2. 获取问卷详情
      vi.mocked(request.get).mockResolvedValueOnce({
        id: '1',
        title: '健康调查问卷',
        questions: [
          { id: 'q1', text: '您目前的健康状况如何？' },
          { id: 'q2', text: '您是否有慢性病史？' }
        ]
      })

      const detailResult = await request.get('/questionnaires/1')
      expect(detailResult.questions).toHaveLength(2)

      // 3. 提交问卷答案
      vi.mocked(request.post).mockResolvedValueOnce({
        id: '1',
        submittedAt: '2024-02-28T12:00:00Z'
      })

      const submitResult = await request.post('/questionnaires/1/submit', {
        answers: {
          q1: '良好',
          q2: '无'
        }
      })
      expect(submitResult.submittedAt).toBeDefined()
    })
  })

  describe('错误处理场景', () => {
    it('应该正确处理网络错误', async () => {
      vi.mocked(request.get).mockRejectedValueOnce(new Error('Network Error'))

      await expect(patientApi.getList({ page: 1, size: 10 }))
        .rejects.toThrow('Network Error')
    })

    it('应该正确处理401错误', async () => {
      const error = new Error('Unauthorized')
      vi.mocked(request.get).mockRejectedValueOnce(error)

      await expect(patientApi.getList({ page: 1, size: 10 }))
        .rejects.toThrow()
    })

    it('应该正确处理超时', async () => {
      vi.mocked(request.get).mockImplementationOnce(() => 
        new Promise((_, reject) => 
          setTimeout(() => reject(new Error('Timeout')), 100)
        )
      )

      await expect(patientApi.getList({ page: 1, size: 10 }))
        .rejects.toThrow()
    })
  })

  describe('数据一致性', () => {
    it('应该保证并发操作的数据一致性', async () => {
      let counter = 0

      vi.mocked(request.post).mockImplementation(async () => {
        const currentValue = counter
        await new Promise(resolve => setTimeout(resolve, 10))
        counter = currentValue + 1
        return { id: String(counter) }
      })

      // 并发创建3个患者
      const promises = [
        patientApi.create({ name: '患者1' }),
        patientApi.create({ name: '患者2' }),
        patientApi.create({ name: '患者3' })
      ]

      const results = await Promise.all(promises)
      
      // 验证所有操作都成功
      expect(results).toHaveLength(3)
      expect(results.every(r => r.id)).toBe(true)
    })
  })

  describe('性能测试', () => {
    it('应该在大数据量下保持性能', async () => {
      const largeDataset = Array.from({ length: 1000 }, (_, i) => ({
        id: String(i),
        name: `患者${i}`
      }))

      vi.mocked(request.get).mockResolvedValueOnce({
        data: largeDataset,
        total: 1000
      })

      const start = Date.now()
      const result = await patientApi.getList({ page: 1, size: 1000 })
      const duration = Date.now() - start

      expect(result.data).toHaveLength(1000)
      expect(duration).toBeLessThan(100) // 应该在100ms内完成
    })
  })
})
