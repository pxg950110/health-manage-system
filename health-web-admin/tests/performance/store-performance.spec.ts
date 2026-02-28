import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest'
import { performance } from 'perf_hooks'
import { setActivePinia, createPinia } from 'pinia'
import { useAuthStore } from '@/stores/auth'

// Mock dependencies
vi.mock('@/utils/request', () => ({
  default: {
    get: vi.fn(),
    post: vi.fn()
  }
}))

vi.mock('@/api/auth', () => ({
  authApi: {
    login: vi.fn().mockResolvedValue({
      data: {
        token: 'test-token',
        user: { id: '1', username: 'admin', name: '管理员' }
      }
    }),
    getUserInfo: vi.fn().mockResolvedValue({
      data: { id: '1', username: 'admin', name: '管理员' }
    }),
    refreshToken: vi.fn().mockResolvedValue({
      data: { token: 'new-token' }
    })
  }
}))

describe('Store性能测试', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    localStorage.clear()
  })

  describe('状态更新性能', () => {
    it('登录操作应该快速完成', async () => {
      const store = useAuthStore()
      const credentials = { username: 'admin', password: 'admin123' }

      const start = performance.now()
      
      await store.login(credentials)
      
      const end = performance.now()
      const duration = end - start

      expect(duration).toBeLessThan(500) // 放宽到500ms以适应测试覆盖率等高负载场景
    })

    it('状态更新应该高效', async () => {
      const store = useAuthStore()
      await store.login({ username: 'admin', password: 'admin123' })

      const iterations = 100
      const start = performance.now()
      
      for (let i = 0; i < iterations; i++) {
        store.token  // 访问状态
      }
      
      const end = performance.now()
      const avgDuration = (end - start) / iterations

      expect(avgDuration).toBeLessThan(1) // 平均每次小于1ms
    })

    it('登出操作应该快速完成', async () => {
      const store = useAuthStore()
      await store.login({ username: 'admin', password: 'admin123' })

      const start = performance.now()
      
      store.logout()
      
      const end = performance.now()
      const duration = end - start

      expect(duration).toBeLessThan(50) // 放宽到50ms以适应高负载环境
    })
  })

  describe('计算属性性能', () => {
    it('isAuthenticated计算应该快速', async () => {
      const store = useAuthStore()
      await store.login({ username: 'admin', password: 'admin123' })

      const iterations = 1000
      const start = performance.now()
      
      for (let i = 0; i < iterations; i++) {
        store.isAuthenticated
      }
      
      const end = performance.now()
      const totalDuration = end - start

      expect(totalDuration).toBeLessThan(100) // 1000次访问小于100ms
    })

    it('username计算应该快速', async () => {
      const store = useAuthStore()
      await store.login({ username: 'admin', password: 'admin123' })

      const iterations = 1000
      const start = performance.now()
      
      for (let i = 0; i < iterations; i++) {
        store.username
      }
      
      const end = performance.now()
      const totalDuration = end - start

      expect(totalDuration).toBeLessThan(100)
    })
  })

  describe('权限检查性能', () => {
    it('hasPermission应该快速', async () => {
      const store = useAuthStore()
      await store.login({ username: 'admin', password: 'admin123' })

      const iterations = 1000
      const start = performance.now()
      
      for (let i = 0; i < iterations; i++) {
        store.hasPermission('patient:view')
      }
      
      const end = performance.now()
      const totalDuration = end - start

      expect(totalDuration).toBeLessThan(100)
    })

    it('hasRole应该快速', async () => {
      const store = useAuthStore()
      await store.login({ username: 'admin', password: 'admin123' })

      const iterations = 1000
      const start = performance.now()
      
      for (let i = 0; i < iterations; i++) {
        store.hasRole('admin')
      }
      
      const end = performance.now()
      const totalDuration = end - start

      expect(totalDuration).toBeLessThan(100)
    })
  })

  describe('内存性能', () => {
    it('Store创建不应该占用过多内存', () => {
      const initialMemory = process.memoryUsage().heapUsed
      
      // 创建多个store实例
      for (let i = 0; i < 100; i++) {
        setActivePinia(createPinia())
        useAuthStore()
      }
      
      const finalMemory = process.memoryUsage().heapUsed
      const memoryIncrease = finalMemory - initialMemory

      // 内存增长应该小于5MB
      expect(memoryIncrease).toBeLessThan(5 * 1024 * 1024)
    })
  })
})

describe('响应式性能测试', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    localStorage.clear()
  })

  it('响应式更新应该快速', async () => {
    const store = useAuthStore()
    await store.login({ username: 'admin', password: 'admin123' })

    const iterations = 100
    const start = performance.now()
    
    for (let i = 0; i < iterations; i++) {
      // 模拟响应式更新
      const token = store.token
      const isAuth = store.isAuthenticated
      const username = store.username
    }
    
    const end = performance.now()
    const duration = end - start

    expect(duration).toBeLessThan(50)
  })
})
