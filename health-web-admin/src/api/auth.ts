import request from '@/utils/request'
import type { LoginCredentials, LoginResponse, User } from '@/types/auth'

/**
 * 认证相关 API
 */
export const authApi = {
  /**
   * 登录
   */
  login: async (credentials: LoginCredentials): Promise<LoginResponse> => {
    return request.post('/auth/login', credentials)
  },

  /**
   * 登出
   */
  logout: async (): Promise<void> => {
    return request.post('/auth/logout')
  },

  /**
   * 获取用户信息
   */
  getUserInfo: async (): Promise<{ data: User }> => {
    return request.get('/auth/user-info')
  },

  /**
   * 刷新Token
   */
  refreshToken: async (): Promise<{ data: { token: string; expiresIn: number } }> => {
    return request.post('/auth/refresh-token')
  },

  /**
   * 更新密码
   */
  updatePassword: async (data: {
    oldPassword: string
    newPassword: string
    confirmPassword: string
  }): Promise<{ data: { success: boolean } }> => {
    return request.put('/auth/password', data)
  },

  /**
   * 注册
   */
  register: async (data: {
    username: string
    password: string
    confirmPassword: string
  }): Promise<{ data: User }> => {
    return request.post('/auth/register', data)
  },

  /**
   * 重置密码
   */
  resetPassword: async (email: string): Promise<{ data: { success: boolean } }> => {
    return request.post('/auth/reset-password', { email })
  }
}
