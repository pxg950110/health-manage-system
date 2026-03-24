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
  refreshToken: async (refreshToken: string): Promise<{ data: { accessToken: string; refreshToken: string; tokenType: string; expiresIn: number } }> => {
    return request.post('/auth/refresh', { refreshToken })
  },

  /**
   * 更新密码
   */
  updatePassword: async (data: {
    oldPassword: string
    newPassword: string
    confirmPassword: string
  }): Promise<{ data: { success: boolean } }> => {
    return request.put('/auth/change-password', data)
  },

  /**
   * 注册
   */
  register: async (data: {
    username: string
    email: string
    password: string
    confirmPassword: string
  }): Promise<{ data: User }> => {
    return request.post('/auth/register', data)
  },

  /**
   * 检查用户名是否存在
   */
  checkUsername: async (username: string): Promise<void> => {
    return request.get('/auth/check-username', { params: { username } })
  },

  /**
   * 忘记密码 - 发送重置邮件
   */
  forgotPassword: async (email: string): Promise<void> => {
    return request.post('/auth/forgot-password', { email })
  },

  /**
   * 重置密码
   */
  resetPassword: async (data: {
    token: string
    newPassword: string
    confirmPassword: string
  }): Promise<void> => {
    return request.post('/auth/reset-password', data)
  }
}
