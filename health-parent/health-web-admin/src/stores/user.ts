import { defineStore } from 'pinia'
import { ref } from 'vue'

export interface UserInfo {
  id: string
  username: string
  realName: string
  avatar?: string
  email?: string
  phone?: string
  roles: string[]
  permissions: string[]
}

export const useUserStore = defineStore('user', () => {
  const token = ref<string>(localStorage.getItem(import.meta.env.VITE_APP_TOKEN_KEY) || '')
  const userInfo = ref<UserInfo | null>(null)

  function setToken(newToken: string) {
    token.value = newToken
    localStorage.setItem(import.meta.env.VITE_APP_TOKEN_KEY, newToken)
  }

  function removeToken() {
    token.value = ''
    localStorage.removeItem(import.meta.env.VITE_APP_TOKEN_KEY)
  }

  function setUserInfo(info: UserInfo) {
    userInfo.value = info
  }

  function logout() {
    removeToken()
    userInfo.value = null
  }

  return {
    token,
    userInfo,
    setToken,
    removeToken,
    setUserInfo,
    logout
  }
})
