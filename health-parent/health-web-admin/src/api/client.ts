import axios, { AxiosError } from 'axios'
import { useAuthStore } from '@/stores/auth'
import { handleError, ErrorCode, ErrorType } from '@/utils/errorHandler'

// 创建AbortController用于组件卸载时取消请求
export const createAbortController = () => new AbortController()

const apiClient = axios.create({
  baseURL: '/api',
  timeout: 60000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 存储正在进行的请求
const pendingRequests = new Map<string, AbortController>()

// 生成请求key
const generateRequestKey = (config: any): string => {
  const { method, url, params, data } = config
  return [method, url, JSON.stringify(params), JSON.stringify(data)].join('&')
}

// Request interceptor to add auth token
apiClient.interceptors.request.use(
  (config) => {
    const authStore = useAuthStore()
    if (authStore.token) {
      config.headers.Authorization = `Bearer ${authStore.token}`
    }

    // 检查是否有重复的请求，如果有则取消之前的请求
    const requestKey = generateRequestKey(config)
    if (pendingRequests.has(requestKey)) {
      const controller = pendingRequests.get(requestKey)
      controller?.abort()
    }

    // 创建新的AbortController并存储
    const controller = new AbortController()
    config.signal = controller.signal
    pendingRequests.set(requestKey, controller)

    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// Response interceptor to handle token refresh
apiClient.interceptors.response.use(
  (response) => {
    // 请求完成后移除pending request
    const requestKey = generateRequestKey(response.config)
    pendingRequests.delete(requestKey)

    // 后端返回 Result<T> 结构，自动提取 data 字段
    if (response.data && typeof response.data === 'object' && 'code' in response.data) {
      const result = response.data as { code: number; message: string; data: any; timestamp: number }
      if (result.code === 200) {
        // 直接返回 data，使 API 调用更简洁
        return result.data
      }
    }

    // 对于没有 code 字段的响应（如 blob），直接返回 data
    return response.data
  },
  async (error) => {
    // 如果是取消请求，直接返回
    if (axios.isCancel(error)) {
      return Promise.reject({ canceled: true, message: 'Request canceled' })
    }

    // 如果是 dashboard API 的 404 错误，静默处理（使用模拟数据）
    if (error.config?.url?.includes('/dashboard') && error.response?.status === 404) {
      return Promise.reject({ silent: true })
    }

    const originalRequest = error.config

    // 请求失败也要移除pending request
    if (originalRequest) {
      const requestKey = generateRequestKey(originalRequest)
      pendingRequests.delete(requestKey)
    }

    // If error is 401 and we haven't tried refreshing yet
    if (error.response?.status === 401 && !originalRequest._retry) {
      originalRequest._retry = true

      const authStore = useAuthStore()
      try {
        await authStore.refreshAccessToken()
        // Retry original request with new token
        originalRequest.headers.Authorization = `Bearer ${authStore.token}`
        return apiClient(originalRequest)
      } catch (refreshError) {
        // Refresh failed, logout user
        authStore.logout()
        window.location.href = '/login'
        return Promise.reject(refreshError)
      }
    }

    // Handle other errors using global error handler
    const appError = handleError(error, {
      showNotification: true,
      logToConsole: true,
      context: 'API'
    })

    return Promise.reject(appError)
  }
)

/**
 * 取消所有正在进行的请求
 */
export function cancelAllRequests() {
  for (const [key, controller] of pendingRequests.entries()) {
    controller.abort()
  }
  pendingRequests.clear()
}

/**
 * 取消指定URL的请求
 */
export function cancelRequest(url: string) {
  for (const [key, controller] of pendingRequests.entries()) {
    if (key.includes(url)) {
      controller.abort()
      pendingRequests.delete(key)
    }
  }
}

export default apiClient
