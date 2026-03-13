import axios, { AxiosInstance, AxiosRequestConfig, AxiosResponse, AxiosError, InternalAxiosRequestConfig } from 'axios'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import router from '@/router'
import { generateSnowflakeTraceId } from './snowflake'

// 正在刷新token的标志
let isRefreshing = false
// 等待队列
let requests: Array<(token: string) => void> = []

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

/**
 * 生成请求追踪ID（使用雪花算法）
 */
function generateTraceId(): string {
  return generateSnowflakeTraceId()
}

/**
 * 生成请求ID
 */
function generateRequestId(): string {
  return `${Date.now()}-${Math.random().toString(36).substr(2, 9)}`
}

/**
 * 获取客户端信息
 */
function getClientInfo() {
  return {
    userAgent: navigator.userAgent,
    language: navigator.language,
    platform: navigator.platform,
    timestamp: Date.now()
  }
}

// 请求拦截器
const requestInterceptor = (config: any) => {
  const authStore = useAuthStore()
  
  // 生成TraceId
  const traceId = generateTraceId()
  config.headers['X-Trace-Id'] = traceId
  
  // 添加Token
  if (authStore.token) {
    config.headers['Authorization'] = `Bearer ${authStore.token}`
  }
  
  // 添加请求ID
  config.headers['X-Request-Id'] = generateRequestId()
  
  // 添加客户端信息
  config.headers['X-Client-Info'] = btoa(JSON.stringify(getClientInfo()))
  
  // 记录请求开始时间
  config.metadata = { 
    startTime: Date.now(),
    traceId 
  }
  
  // 开发环境打印请求日志
  if (import.meta.env.DEV) {
    console.log(`[TRACE ${traceId}] Request: ${config.method?.toUpperCase()} ${config.url}`, {
      params: config.params,
      data: config.data
    })
  }
  
  return config
}

// 响应拦截器
const responseInterceptor = (response: AxiosResponse) => {
  const { data, config } = response
  const traceId = config.headers['X-Trace-Id']
  const duration = Date.now() - (config.metadata?.startTime || 0)

  // 如果是文件下载，直接返回
  if (response.config.responseType === 'blob') {
    return response
  }

  // 记录响应日志
  if (import.meta.env.DEV) {
    console.log(`[TRACE ${traceId}] Response: ${config.method?.toUpperCase()} ${config.url}`, {
      duration: `${duration}ms`,
      status: response.status,
      data
    })
  }

  // 记录慢请求（超过1秒）
  if (duration > 1000) {
    console.warn(`[TRACE ${traceId}] Slow request: ${duration}ms`, {
      url: config.url,
      method: config.method
    })
  }

  // 业务状态码判断
  if (data && (data.code === 200 || data.code === 0)) {
    // 返回实际的业务数据（data字段）
    const result = data.data !== undefined ? data.data : data
    console.log('[Response Interceptor] Success, returning:', result)
    return result
  }

  // 处理未包装在 Result 中的响应（如 PageResult 直接返回的情况）
  // 如果有 records 字段或特定的分页结构，视为成功响应
  if (response.config.responseType === 'blob') {
    return response
  }

  // 检查是否是直接返回的 PageResult (有 records 和 total 字段)
  if (data && (data.records !== undefined || data.total !== undefined)) {
    return data
  }

  // 检查是否是登录相关的响应（由调用方处理错误消息）
  const isLoginRequest = config.url?.includes('/auth/login')

  // 业务错误
  console.error('[Response Interceptor] Business error:', data)
  if (!isLoginRequest) {
    // 非登录请求才显示错误消息
    ElMessage.error(data?.message || '请求失败')
  }
  return Promise.reject(new Error(data?.message || '请求失败'))
}

// 错误拦截器
const errorInterceptor = (error: AxiosError<any>) => {
  const { response, config } = error
  const traceId = config?.headers?.['X-Trace-Id'] || 'NO_TRACE'
  const duration = Date.now() - ((config as any)?.metadata?.startTime || 0)

  // 记录错误日志
  console.error(`[TRACE ${traceId}] Error: ${config?.method?.toUpperCase()} ${config?.url}`, {
    duration: `${duration}ms`,
    error: error.message,
    response: response?.data
  })

  // 如果是 logout 请求的 401 错误，静默处理（因为已经在 logout 流程中）
  if (response?.status === 401 && config?.url?.includes('/logout')) {
    console.log('[Auth] Logout request returned 401, already in logout process')
    return Promise.reject(error)
  }

  if (response) {
    const { status, data } = response
    
    switch (status) {
      case 400:
        ElMessage.error(data.message || '请求参数错误')
        break
      case 401:
        // Token过期，尝试刷新
        const authStore = useAuthStore()
        if (!authStore.refreshToken) {
          // 没有refreshToken，直接退出登录
          authStore.logout()
          router.push('/login')
          break
        }

        // 如果正在刷新token，将请求加入队列
        if (isRefreshing) {
          return new Promise((resolve) => {
            requests.push((newToken: string) => {
              config.headers['Authorization'] = `Bearer ${newToken}`
              resolve(service(config))
            })
          })
        }

        // 开始刷新token
        isRefreshing = true
        return new Promise((resolve, reject) => {
          authStore.refreshAccessToken()
            .then((success) => {
              if (success) {
                // 刷新成功，处理队列中的请求
                requests.forEach(cb => cb(authStore.token))
                requests = []
                // 重试当前请求
                config.headers['Authorization'] = `Bearer ${authStore.token}`
                resolve(service(config))
              } else {
                // 刷新失败，退出登录
                authStore.logout()
                router.push('/login')
                reject(new Error('Token refresh failed'))
              }
            })
            .catch((error) => {
              // 刷新过程中出错
              authStore.logout()
              router.push('/login')
              reject(error)
            })
            .finally(() => {
              isRefreshing = false
            })
        })
      case 403:
        ElMessage.error('权限不足')
        break
      case 404:
        ElMessage.error('请求的资源不存在')
        break
      case 500:
        ElMessage.error(`服务器错误 (TraceId: ${traceId})`)
        break
      default:
        ElMessage.error(data.message || `请求失败 (${status})`)
    }
  } else if (error.code === 'ECONNABORTED') {
    ElMessage.error(`请求超时 (TraceId: ${traceId})`)
  } else {
    ElMessage.error(`网络错误 (TraceId: ${traceId})`)
  }
  
  return Promise.reject(error)
}

// 应用拦截器
service.interceptors.request.use(requestInterceptor, (error) => Promise.reject(error))
service.interceptors.response.use(responseInterceptor, errorInterceptor)

aiService.interceptors.request.use(requestInterceptor, (error) => Promise.reject(error))
aiService.interceptors.response.use(responseInterceptor, errorInterceptor)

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

/**
 * 日志工具类
 */
export const logger = {
  info(message: string, data?: any) {
    const traceId = generateTraceId()
    console.log(`[TRACE ${traceId}] ${message}`, data)
  },
  
  warn(message: string, data?: any) {
    const traceId = generateTraceId()
    console.warn(`[TRACE ${traceId}] ${message}`, data)
  },
  
  error(message: string, error?: any) {
    const traceId = generateTraceId()
    console.error(`[TRACE ${traceId}] ${message}`, error)
  },
  
  trace(operation: string, fn: () => Promise<any>) {
    const traceId = generateTraceId()
    const startTime = Date.now()
    
    console.log(`[TRACE ${traceId}] Start: ${operation}`)
    
    return fn()
      .then(result => {
        const duration = Date.now() - startTime
        console.log(`[TRACE ${traceId}] End: ${operation} (${duration}ms)`)
        return result
      })
      .catch(error => {
        const duration = Date.now() - startTime
        console.error(`[TRACE ${traceId}] Error: ${operation} (${duration}ms)`, error)
        throw error
      })
  }
}

export default service
