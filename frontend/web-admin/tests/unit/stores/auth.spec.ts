import { describe, it, expect, vi, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useAuthStore } from '@/stores/auth'

// Mock router（logout 调用 router.push）
vi.mock('@/router', () => ({
  default: { push: vi.fn() }
}))

// Mock element-plus
vi.mock('element-plus', () => ({
  ElMessage: { error: vi.fn(), success: vi.fn() }
}))

// Mock dependencies
vi.mock('@/utils/request', () => ({
  default: {
    get: vi.fn(),
    post: vi.fn()
  }
}))

// Mock authApi - 返回值与 store 的响应拦截器解包后的结构一致（无 data 包装）
vi.mock('@/api/auth', () => ({
  authApi: {
    login: vi.fn().mockResolvedValue({
      accessToken: 'test-token',
      refreshToken: 'test-refresh-token',
      userId: '1',
      username: 'admin',
      email: 'admin@example.com',
      roles: ['admin'],
      permissions: ['*']
    }),
    logout: vi.fn().mockResolvedValue(undefined),
    getUserInfo: vi.fn().mockResolvedValue({
      id: '1',
      username: 'admin',
      name: '管理员',
      roles: ['admin'],
      permissions: ['*']
    }),
    refreshToken: vi.fn().mockResolvedValue({
      accessToken: 'new-token',
      refreshToken: 'new-refresh-token'
    })
  }
}))

describe('Auth Store - 完整测试', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    localStorage.clear()
  })

  describe('基础功能', () => {
    it('store应该存在', () => {
      const store = useAuthStore()
      expect(store).toBeDefined()
    })

    it('token getter应该正常工作', () => {
      const store = useAuthStore()
      expect(store.token).toBeDefined()
    })

    it('isAuthenticated应该正确反映登录状态', () => {
      const store = useAuthStore()
      expect(store.isAuthenticated).toBe(false)
    })
  })

  describe('登录功能', () => {
    it('登录应该成功', async () => {
      const store = useAuthStore()
      const credentials = { username: 'admin', password: 'admin123' }
      
      const result = await store.login(credentials)
      
      expect(result).toBe(true)
    })

    it('登录后token应该更新', async () => {
      const store = useAuthStore()
      await store.login({ username: 'admin', password: 'admin123' })
      
      expect(store.token).toBe('test-token')
    })

    it('登录后用户信息应该更新', async () => {
      const store = useAuthStore()
      await store.login({ username: 'admin', password: 'admin123' })
      
      expect(store.user).toBeDefined()
      expect(store.user?.username).toBe('admin')
    })

    it('登录后isAuthenticated应该为true', async () => {
      const store = useAuthStore()
      await store.login({ username: 'admin', password: 'admin123' })
      
      expect(store.isAuthenticated).toBe(true)
    })
  })

  describe('登出功能', () => {
    it('登出应该清空状态', async () => {
      const store = useAuthStore()
      
      // 先登录
      await store.login({ username: 'admin', password: 'admin123' })
      expect(store.isAuthenticated).toBe(true)
      
      // 登出
      await store.logout()
      
      expect(store.token).toBe('')
      expect(store.user).toBeNull()
      expect(store.isAuthenticated).toBe(false)
    })
  })

  describe('Token刷新', () => {
    it('刷新Token应该成功', async () => {
      const store = useAuthStore()
      await store.login({ username: 'admin', password: 'admin123' })
      
      const result = await store.refreshAccessToken()
      
      expect(result).toBe(true)
      expect(store.token).toBe('new-token')
    })
  })

  describe('权限检查', () => {
    it('hasPermission应该正确工作', async () => {
      const store = useAuthStore()
      
      // 未登录时
      expect(store.hasPermission('patient:view')).toBe(false)
    })

    it('hasRole应该正确工作', async () => {
      const store = useAuthStore()
      
      // 未登录时
      expect(store.hasRole('admin')).toBe(false)
    })
  })

  describe('用户信息获取', () => {
    it('getUserInfo应该成功', async () => {
      const store = useAuthStore()
      await store.login({ username: 'admin', password: 'admin123' })
      
      const result = await store.getUserInfo()
      
      expect(result).toBe(true)
    })
  })
})
