import { describe, it, expect, vi, beforeEach } from 'vitest'
import { useAuthStore } from '@/stores/auth'
import { createPinia, setActivePinia } from 'pinia'

// Mock API
vi.mock('@/api/auth', () => ({
  authApi: {
    login: vi.fn(),
    logout: vi.fn(),
    getUserInfo: vi.fn()
  }
}))

describe('Auth Store', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
  })

  it('初始状态应该是未登录', () => {
    const store = useAuthStore()
    
    expect(store.isAuthenticated).toBe(false)
    expect(store.user).toBeNull()
    expect(store.token).toBe('')
  })

  it('登录成功后应该更新状态', async () => {
    const store = useAuthStore()
    const mockUser = {
      id: '1',
      username: 'testuser',
      name: '测试用户',
      roles: ['admin']
    }
    const mockToken = 'mock-token-123'

    // Mock登录API返回
    const { authApi } = await import('@/api/auth')
    vi.mocked(authApi.login).mockResolvedValueOnce({
      data: {
        user: mockUser,
        token: mockToken
      }
    })

    await store.login({
      username: 'testuser',
      password: 'password123'
    })

    expect(store.isAuthenticated).toBe(true)
    expect(store.user).toEqual(mockUser)
    expect(store.token).toBe(mockToken)
  })

  it('登出后应该清空状态', async () => {
    const store = useAuthStore()
    
    // 先设置登录状态
    store.setToken('mock-token')
    store.setUser({
      id: '1',
      username: 'testuser',
      name: '测试用户',
      roles: ['admin']
    })

    // 执行登出
    await store.logout()

    expect(store.isAuthenticated).toBe(false)
    expect(store.user).toBeNull()
    expect(store.token).toBe('')
  })

  it('设置Token应该正常工作', () => {
    const store = useAuthStore()
    const token = 'new-token-456'

    store.setToken(token)

    expect(store.token).toBe(token)
  })

  it('设置用户信息应该正常工作', () => {
    const store = useAuthStore()
    const user = {
      id: '2',
      username: 'newuser',
      name: '新用户',
      roles: ['user']
    }

    store.setUser(user)

    expect(store.user).toEqual(user)
  })
})
