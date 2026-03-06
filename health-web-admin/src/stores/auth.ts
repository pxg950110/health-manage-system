import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api/auth'
import router from '@/router'
import { ElMessage } from 'element-plus'

export const useAuthStore = defineStore('auth', () => {
  // 状态
  const token = ref<string>(localStorage.getItem('token') || '')
  const refreshToken = ref<string>(localStorage.getItem('refreshToken') || '')
  const user = ref<any>(null)
  const roles = ref<string[]>([])
  const permissions = ref<string[]>([])

  // 计算属性
  const isAuthenticated = computed(() => !!token.value)
  const username = computed(() => user.value?.name || user.value?.username || '')

  // 登录
  async function login(credentials: { username: string; password: string }) {
    try {
      console.log('[Auth Store] Starting login with:', credentials.username)
      const response = await authApi.login(credentials) as any
      console.log('[Auth Store] Login response:', response)

      // request.ts 响应拦截器已返回 data.data，即实际的业务数据
      // response 直接就是 { accessToken, refreshToken, userId, username, email }
      if (!response || !response.accessToken) {
        console.error('[Auth Store] Invalid response - missing accessToken:', response)
        ElMessage.error('登录响应格式错误')
        return false
      }

      token.value = response.accessToken
      refreshToken.value = response.refreshToken
      user.value = {
        id: response.userId,
        username: response.username,
        email: response.email
      }
      console.log('[Auth Store] Login successful, token set:', token.value ? 'YES' : 'NO')

      // 持久化
      localStorage.setItem('token', token.value)
      localStorage.setItem('refreshToken', refreshToken.value)
      localStorage.setItem('user', JSON.stringify(user.value))

      // 设置默认角色
      roles.value = ['user']

      console.log('[Auth Store] Login completed successfully')
      return true
    } catch (error: any) {
      console.error('[Auth Store] Login error:', error)
      // 只在控制台记录错误，不显示错误消息（因为响应拦截器已经显示了）
      return false
    }
  }

  // 登出
  async function logout() {
    // 立即清除 token，防止后续请求触发 401 循环
    const oldToken = token.value
    token.value = ''

    try {
      // 调用后端登出接口
      await authApi.logout()
    } catch (error) {
      // 后端接口失败也继续清除本地状态
      console.error('Logout API error:', error)
    } finally {
      // 无论后端调用是否成功，都清除本地状态
      refreshToken.value = ''
      user.value = null
      roles.value = []
      permissions.value = []

      // 清除 localStorage
      localStorage.removeItem('token')
      localStorage.removeItem('refreshToken')
      localStorage.removeItem('user')
      localStorage.removeItem('health-auth')

      // 清除所有 Pinia 持久化数据
      localStorage.clear()

      router.push('/login')
    }
  }

  // 获取用户信息
  async function getUserInfo() {
    try {
      const response = await authApi.getUserInfo() as any
      user.value = response
      roles.value = response.roles || []
      permissions.value = response.permissions || []
      return true
    } catch (error) {
      console.log('[Auth Store] getUserInfo API not available, using login data')
      // 如果接口不存在，使用登录时返回的信息
      if (user.value) {
        roles.value = ['user']
        return true
      }
      return false
    }
  }

  // 刷新Token
  async function refreshAccessToken() {
    try {
      const response = await authApi.refreshToken(refreshToken.value) as any
      token.value = response.accessToken
      refreshToken.value = response.refreshToken
      localStorage.setItem('token', token.value)
      localStorage.setItem('refreshToken', refreshToken.value)
      return true
    } catch (error) {
      logout()
      return false
    }
  }

  // 检查权限
  function hasPermission(permission: string): boolean {
    return permissions.value.includes(permission) || roles.value.includes('admin')
  }

  // 检查角色
  function hasRole(role: string): boolean {
    return roles.value.includes(role)
  }

  // 初始化
  function init() {
    const savedUser = localStorage.getItem('user')
    if (savedUser) {
      try {
        user.value = JSON.parse(savedUser)
      } catch (e) {
        console.error('解析用户信息失败', e)
      }
    }
  }

  // 自动初始化
  init()

  return {
    // 状态
    token,
    refreshToken,
    user,
    roles,
    permissions,

    // 计算属性
    isAuthenticated,
    username,

    // 方法
    login,
    logout,
    getUserInfo,
    refreshAccessToken,
    hasPermission,
    hasRole
  }
}, {
  // 持久化配置
  persist: {
    key: 'health-auth',
    storage: localStorage,
    paths: ['token', 'refreshToken', 'user']
  }
})
