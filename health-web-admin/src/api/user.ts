import apiClient from './client'

export interface UserProfile {
  id: number
  username: string
  email: string
  is_active: boolean
  preferences?: string
  avatar_url?: string
  created_at: string
  updated_at: string
}

export interface UpdateProfileRequest {
  email?: string
  preferences?: string
}

export interface UpdatePreferencesRequest {
  preferences: string
}

export interface UploadResponse {
  url: string
  filename: string
  relativePath: string
  originalName?: string
  size?: string
}

export const userApi = {
  // 获取当前用户资料
  getProfile: () => apiClient.get<UserProfile>('/user/profile'),

  // 获取指定用户资料
  getUserProfile: (userId: number) => apiClient.get<UserProfile>(`/user/profile/${userId}`),

  // 更新当前用户资料
  updateProfile: (data: UpdateProfileRequest) => apiClient.put<UserProfile>('/user/profile', data),

  // 更新用户偏好设置
  updatePreferences: (data: UpdatePreferencesRequest) => apiClient.put('/user/preferences', data),

  // 上传用户头像
  uploadAvatar: (file: File) => {
    const formData = new FormData()
    formData.append('file', file)
    return apiClient.post<UploadResponse>('/user/file/upload-avatar', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },

  // 通用文件上传
  uploadFile: (file: File) => {
    const formData = new FormData()
    formData.append('file', file)
    return apiClient.post<UploadResponse>('/user/file/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  }
}
