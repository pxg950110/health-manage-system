import apiClient from './client'

export interface User {
  id: number
  username: string
  email: string
  is_active: boolean
  avatar_url?: string
  created_at: string
}

export interface LoginRequest {
  username: string
  password: string
}

export interface RegisterRequest {
  username: string
  email: string
  password: string
}

export interface AuthResponse {
  access_token: string
  refresh_token: string
  token_type: string
  user: User
}

export const authApi = {
  login: (data: LoginRequest) => apiClient.post<AuthResponse>('/auth/login', data),
  register: (data: RegisterRequest) => apiClient.post<User>('/auth/register', data),
  refresh: (refreshToken: string) => apiClient.post<AuthResponse>('/auth/refresh', null, {
    params: { refresh_token: refreshToken }
  }),
  logout: (refreshToken: string) => apiClient.post('/auth/logout', null, {
    params: { refresh_token: refreshToken }
  }),
  getMe: () => apiClient.get<User>('/auth/me'),
  changePassword: (data: ChangePasswordRequest) => apiClient.post('/auth/change-password', data)
}

export interface ChangePasswordRequest {
  oldPassword: string
  newPassword: string
  confirmPassword: string
}
