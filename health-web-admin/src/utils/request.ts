import axios, { AxiosInstance, AxiosRequestConfig, AxiosResponse, AxiosError } from 'axios'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import router from '@/router'

// 创建axios实例
const service: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// AI专用实例（更长超时）
export const aiService: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 60000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
const requestInterceptor = (config: any) => {
  const authStore = useAuthStore()
  
  // 添加Token
  if (authStore.token) {
    config.headers['Authorization'] = `Bearer ${authStore.token}`
  }
  
  // 添加请求ID
  config.headers['X-Request-Id'] = generateRequestId()
  
  return config
}

// 响应拦截器
const responseInterceptor = (response: AxiosResponse) => {
  const { data } = response
  
  // 如果是文件下载，直接返回
  if (response.config.responseType === 'blob') {
    return response
  }
  
  // 业务状态码判断
  if (data.code === 200 || data.code === 0) {
    return data
  }
  
  // 业务错误
  ElMessage.error(data.message || '请求失败')
  return Promise.reject(new Error(data.message || '请求失败'))
}

// 错误拦截器
const errorInterceptor = (error: AxiosError<any>) => {
  const { response } = error
  
  if (response) {
    const { status, data } = response
    
    switch (status) {
      case 400:
        ElMessage.error(data.message || '请求参数错误')
        break
      case 401:
        // Token过期或无效
        ElMessage.error('登录已过期，请重新登录')
        const authStore = useAuthStore()
        authStore.logout()
        router.push('/login')
        break
      case 403:
        ElMessage.error('权限不足')
        break
      case 404:
        ElMessage.error('请求的资源不存在')
        break
      case 500:
        ElMessage.error('服务器错误，请稍后重试')
        break
      default:
        ElMessage.error(data.message || `请求失败 (${status})`)
    }
  } else if (error.code === 'ECONNABORTED') {
    ElMessage.error('请求超时，请检查网络')
  } else {
    ElMessage.error('网络错误，请检查网络连接')
  }
  
  return Promise.reject(error)
}

// 应用拦截器
service.interceptors.request.use(requestInterceptor, (error) => Promise.reject(error))
service.interceptors.response.use(responseInterceptor, errorInterceptor)

aiService.interceptors.request.use(requestInterceptor, (error) => Promise.reject(error))
aiService.interceptors.response.use(responseInterceptor, errorInterceptor)

// 生成请求ID
function generateRequestId(): string {
  return `${Date.now()}-${Math.random().toString(36).substr(2, 9)}`
}

// 重试机制
export async function requestWithRetry<T>(
  config: AxiosRequestConfig,
  retries = 3,
  delay = 1000
): Promise<T> {
  try {
    const response = await service.request<any, T>(config)
    return response
  } catch (error) {
    if (retries <= 0) {
      throw error
    }
    
    await new Promise(resolve => setTimeout(resolve, delay))
    return requestWithRetry(config, retries - 1, delay * 2)
  }
}

export default service
