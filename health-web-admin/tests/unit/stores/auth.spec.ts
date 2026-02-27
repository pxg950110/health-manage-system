import { describe, it, expect, vi, beforeEach } from 'vitest'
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
    })
  }
}))

describe('Auth Store', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    localStorage.clear()
  })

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
    // 因为localStorage已清空，所以应该是false
    expect(store.isAuthenticated).toBe(false)
  })
})
