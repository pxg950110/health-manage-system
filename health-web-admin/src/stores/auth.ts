import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api/auth'
import router from '@/router'
import { ElMessage } from 'element-plus'

export const useAuthStore = defineStore('auth', () => {
  // 状态
  const token = ref<string>(localStorage.getItem('token') || '')
  const user = ref<any>(null)
  const roles = ref<string[]>([])
  const permissions = ref<string[]>([])

  // 计算属性
  const isAuthenticated = computed(() => !!token.value)
  const username = computed(() => user.value?.name || user.value?.username || '')

  // 登录
  async function login(credentials: { username: string; password: string }) {
    try {
      const response = await authApi.login(credentials)
      
      token.value = response.data.token
      user.value = response.data.user
      roles.value = response.data.roles || []
      permissions.value = response.data.permissions || []
      
      // 持久化
      localStorage.setItem('token', token.value)
      localStorage.setItem('user', JSON.stringify(user.value))
      
      ElMessage.success('登录成功')
      return true
    } catch (error: any) {
      ElMessage.error(error.response?.data?.message || '登录失败')
      return false
    }
  }

  // 登出
  function logout() {
    token.value = ''
    user.value = null
    roles.value = []
    permissions.value = []
    
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    
    router.push('/login')
  }

  // 获取用户信息
  async function getUserInfo() {
    try {
      const response = await authApi.getUserInfo()
      user.value = response.data
      roles.value = response.data.roles || []
      permissions.value = response.data.permissions || []
      return true
    } catch (error) {
      logout()
      return false
    }
  }

  // 刷新Token
  async function refreshToken() {
    try {
      const response = await authApi.refreshToken()
      token.value = response.data.token
      localStorage.setItem('token', token.value)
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
    refreshToken,
    hasPermission,
    hasRole
  }
}, {
  // 持久化配置
  persist: {
    key: 'health-auth',
    storage: localStorage,
    paths: ['token', 'user']
  }
})
