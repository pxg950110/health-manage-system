import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi, type User, type LoginRequest, type RegisterRequest } from '@/api/auth'

export const useAuthStore = defineStore('auth', () => {
  // State
  const accessToken = ref<string | null>(localStorage.getItem('access_token'))
  const refreshToken = ref<string | null>(localStorage.getItem('refresh_token'))
  const user = ref<User | null>(null)

  // Getters
  const isAuthenticated = computed(() => !!accessToken.value)

  // Actions
  async function login(credentials: LoginRequest) {
    const response = await authApi.login(credentials)
    accessToken.value = response.data.access_token
    refreshToken.value = response.data.refresh_token
    user.value = response.data.user

    localStorage.setItem('access_token', response.data.access_token)
    localStorage.setItem('refresh_token', response.data.refresh_token)
    localStorage.setItem('user', JSON.stringify(response.data.user))
  }

  async function register(data: RegisterRequest) {
    await authApi.register(data)
  }

  async function refreshTokens() {
    if (!refreshToken.value) {
      throw new Error('No refresh token available')
    }

    const response = await authApi.refresh(refreshToken.value)
    accessToken.value = response.data.access_token
    refreshToken.value = response.data.refresh_token
    user.value = response.data.user

    localStorage.setItem('access_token', response.data.access_token)
    localStorage.setItem('refresh_token', response.data.refresh_token)
    localStorage.setItem('user', JSON.stringify(response.data.user))
  }

  async function fetchUser() {
    const response = await authApi.getMe()
    user.value = response.data
    localStorage.setItem('user', JSON.stringify(response.data))
  }

  async function logout() {
    try {
      if (refreshToken.value) {
        await authApi.logout(refreshToken.value)
      }
    } catch (error) {
      console.error('Logout error:', error)
    } finally {
      accessToken.value = null
      refreshToken.value = null
      user.value = null

      localStorage.removeItem('access_token')
      localStorage.removeItem('refresh_token')
      localStorage.removeItem('user')
    }
  }

  // Initialize user from localStorage
  function initialize() {
    const storedUser = localStorage.getItem('user')
    if (storedUser) {
      try {
        user.value = JSON.parse(storedUser)
      } catch (error) {
        console.error('Error parsing stored user:', error)
      }
    }
  }

  initialize()

  return {
    accessToken,
    refreshToken,
    user,
    isAuthenticated,
    login,
    register,
    refreshTokens,
    fetchUser,
    logout
  }
})
