/**
 * Global Error Handler for Health Management System
 * Provides structured error handling with user-friendly messages
 */

import { ElMessage } from 'element-plus'
import type { AxiosError } from 'axios'

/**
 * Application Error Types
 */
export enum ErrorType {
  NETWORK = 'NETWORK_ERROR',
  VALIDATION = 'VALIDATION_ERROR',
  AUTHENTICATION = 'AUTHENTICATION_ERROR',
  AUTHORIZATION = 'AUTHORIZATION_ERROR',
  NOT_FOUND = 'NOT_FOUND',
  CONFLICT = 'CONFLICT',
  SERVER = 'SERVER_ERROR',
  UNKNOWN = 'UNKNOWN_ERROR'
}

/**
 * Standard Error Codes
 */
export enum ErrorCode {
  // Network & API (1xxx)
  NETWORK_ERROR = 1000,
  TIMEOUT = 1001,
  REQUEST_CANCELLED = 1002,

  // Authentication (2xxx)
  UNAUTHORIZED = 2001,
  TOKEN_EXPIRED = 2002,
  INVALID_CREDENTIALS = 2003,

  // Authorization (3xxx)
  FORBIDDEN = 3001,
  INSUFFICIENT_PERMISSIONS = 3002,

  // Resources (4xxx)
  NOT_FOUND = 4001,
  RESOURCE_NOT_FOUND = 4002,
  TABLE_NOT_FOUND = 4010,
  FIELD_NOT_FOUND = 4011,

  // Validation (5xxx)
  VALIDATION_ERROR = 5001,
  INVALID_INPUT = 5002,
  DUPLICATE_ENTRY = 5003,
  CONSTRAINT_VIOLATION = 5004,

  // Business Logic (6xxx)
  INVALID_OPERATION = 6001,
  CONCURRENT_EDIT = 6002,
  VERSION_CONFLICT = 6003,

  // Server (7xxx)
  INTERNAL_SERVER = 7000,
  DATABASE_ERROR = 7001,
  SERVICE_UNAVAILABLE = 7003
}

/**
 * Application Error Class
 */
export class AppError extends Error {
  constructor(
    message: string,
    public type: ErrorType,
    public code: ErrorCode,
    public statusCode?: number,
    public context?: Record<string, any>
  ) {
    super(message)
    this.name = 'AppError'
    Error.captureStackTrace?.(this, AppError)
  }

  /**
   * Convert to plain object for logging
   */
  toJSON() {
    return {
      name: this.name,
      message: this.message,
      type: this.type,
      code: this.code,
      statusCode: this.statusCode,
      context: this.context,
      stack: this.stack
    }
  }
}

/**
 * API Error Class (extends AppError for API-specific errors)
 */
export class ApiError extends AppError {
  constructor(
    message: string,
    public type: ErrorType,
    public code: ErrorCode,
    public statusCode: number,
    public endpoint?: string,
    public requestId?: string,
    context?: Record<string, any>
  ) {
    super(message, type, code, statusCode, { ...context, endpoint, requestId })
    this.name = 'ApiError'
  }
}

/**
 * Error Message Mapping
 */
const errorMessages: Record<ErrorCode, { title: string; message: string; userMessage: string }> = {
  // Network
  [ErrorCode.NETWORK_ERROR]: {
    title: 'Network Error',
    message: 'Network connection failed',
    userMessage: '网络连接失败，请检查您的网络设置'
  },
  [ErrorCode.TIMEOUT]: {
    title: 'Request Timeout',
    message: 'Request timed out',
    userMessage: '请求超时，请稍后重试'
  },
  [ErrorCode.REQUEST_CANCELLED]: {
    title: 'Request Cancelled',
    message: 'Request was cancelled',
    userMessage: '请求已取消'
  },

  // Authentication
  [ErrorCode.UNAUTHORIZED]: {
    title: 'Unauthorized',
    message: 'Authentication required',
    userMessage: '请先登录'
  },
  [ErrorCode.TOKEN_EXPIRED]: {
    title: 'Token Expired',
    message: 'Authentication token has expired',
    userMessage: '登录已过期，请重新登录'
  },
  [ErrorCode.INVALID_CREDENTIALS]: {
    title: 'Invalid Credentials',
    message: 'Invalid username or password',
    userMessage: '用户名或密码错误'
  },

  // Authorization
  [ErrorCode.FORBIDDEN]: {
    title: 'Forbidden',
    message: 'Access denied',
    userMessage: '您没有权限执行此操作'
  },
  [ErrorCode.INSUFFICIENT_PERMISSIONS]: {
    title: 'Insufficient Permissions',
    message: 'User lacks required permissions',
    userMessage: '您的权限不足'
  },

  // Resources
  [ErrorCode.NOT_FOUND]: {
    title: 'Not Found',
    message: 'Resource not found',
    userMessage: '请求的资源不存在'
  },
  [ErrorCode.RESOURCE_NOT_FOUND]: {
    title: 'Resource Not Found',
    message: 'Requested resource does not exist',
    userMessage: '请求的资源不存在'
  },
  [ErrorCode.TABLE_NOT_FOUND]: {
    title: 'Table Not Found',
    message: 'Metadata table not found',
    userMessage: '元数据表不存在'
  },
  [ErrorCode.FIELD_NOT_FOUND]: {
    title: 'Field Not Found',
    message: 'Metadata field not found',
    userMessage: '元数据字段不存在'
  },

  // Validation
  [ErrorCode.VALIDATION_ERROR]: {
    title: 'Validation Error',
    message: 'Input validation failed',
    userMessage: '输入数据验证失败'
  },
  [ErrorCode.INVALID_INPUT]: {
    title: 'Invalid Input',
    message: 'Invalid input provided',
    userMessage: '输入数据格式不正确'
  },
  [ErrorCode.DUPLICATE_ENTRY]: {
    title: 'Duplicate Entry',
    message: 'Resource already exists',
    userMessage: '该数据已存在'
  },
  [ErrorCode.CONSTRAINT_VIOLATION]: {
    title: 'Constraint Violation',
    message: 'Database constraint violated',
    userMessage: '操作违反了数据约束'
  },

  // Business Logic
  [ErrorCode.INVALID_OPERATION]: {
    title: 'Invalid Operation',
    message: 'Operation not allowed',
    userMessage: '当前不允许执行此操作'
  },
  [ErrorCode.CONCURRENT_EDIT]: {
    title: 'Concurrent Edit',
    message: 'Resource was modified by another user',
    userMessage: '数据已被其他用户修改，请刷新后重试'
  },
  [ErrorCode.VERSION_CONFLICT]: {
    title: 'Version Conflict',
    message: 'Version conflict detected',
    userMessage: '数据版本冲突，请刷新后重试'
  },

  // Server
  [ErrorCode.INTERNAL_SERVER]: {
    title: 'Internal Server Error',
    message: 'An unexpected error occurred',
    userMessage: '服务器内部错误，请稍后重试'
  },
  [ErrorCode.DATABASE_ERROR]: {
    title: 'Database Error',
    message: 'Database operation failed',
    userMessage: '数据库操作失败'
  },
  [ErrorCode.SERVICE_UNAVAILABLE]: {
    title: 'Service Unavailable',
    message: 'Service is temporarily unavailable',
    userMessage: '服务暂时不可用，请稍后重试'
  }
}

/**
 * Get localized error message
 */
function getErrorMessage(error: AppError): string {
  const errorInfo = errorMessages[error.code]
  return errorInfo?.userMessage || error.message || '未知错误'
}

/**
 * Handle Axios Errors
 */
export function handleAxiosError(error: AxiosError): AppError {
  const endpoint = error.config?.url
  const statusCode = error.response?.status
  const responseData = error.response?.data as any

  // Network errors
  if (!error.response) {
    if (error.code === 'ECONNABORTED') {
      return new ApiError(
        'Request timeout',
        ErrorType.NETWORK,
        ErrorCode.TIMEOUT,
        0,
        endpoint
      )
    }
    return new ApiError(
      'Network error',
      ErrorType.NETWORK,
      ErrorCode.NETWORK_ERROR,
      0,
      endpoint
    )
  }

  // Handle specific HTTP status codes
  switch (statusCode) {
    case 401:
      return new ApiError(
        'Authentication required',
        ErrorType.AUTHENTICATION,
        ErrorCode.TOKEN_EXPIRED,
        401,
        endpoint,
        responseData?.requestId
      )

    case 403:
      return new ApiError(
        'Access denied',
        ErrorType.AUTHORIZATION,
        ErrorCode.FORBIDDEN,
        403,
        endpoint,
        responseData?.requestId
      )

    case 404:
      return new ApiError(
        'Resource not found',
        ErrorType.NOT_FOUND,
        ErrorCode.NOT_FOUND,
        404,
        endpoint,
        responseData?.requestId
      )

    case 409:
      return new ApiError(
        responseData?.message || 'Resource conflict',
        ErrorType.CONFLICT,
        ErrorCode.DUPLICATE_ENTRY,
        409,
        endpoint,
        responseData?.requestId,
        { field: responseData?.field }
      )

    case 422:
      return new ApiError(
        responseData?.message || 'Validation failed',
        ErrorType.VALIDATION,
        ErrorCode.VALIDATION_ERROR,
        422,
        endpoint,
        responseData?.requestId,
        { errors: responseData?.errors }
      )

    case 500:
    case 502:
    case 503:
    case 504:
      return new ApiError(
        'Service unavailable',
        ErrorType.SERVER,
        ErrorCode.SERVICE_UNAVAILABLE,
        statusCode!,
        endpoint,
        responseData?.requestId
      )

    default:
      return new ApiError(
        responseData?.message || 'API error',
        ErrorType.UNKNOWN,
        ErrorCode.INTERNAL_SERVER,
        statusCode!,
        endpoint,
        responseData?.requestId
      )
  }
}

/**
 * Handle Generic Errors
 */
export function handleGenericError(error: unknown): AppError {
  if (error instanceof AppError) {
    return error
  }

  if (error instanceof Error) {
    return new AppError(
      error.message,
      ErrorType.UNKNOWN,
      ErrorCode.INTERNAL_SERVER,
      undefined,
      { originalError: error.name }
    )
  }

  return new AppError(
    'An unexpected error occurred',
    ErrorType.UNKNOWN,
    ErrorCode.INTERNAL_SERVER,
    undefined,
    { error }
  )
}

/**
 * Main Error Handler Function
 */
export interface ErrorHandlerOptions {
  showNotification?: boolean
  logToConsole?: boolean
  context?: string
  onError?: (error: AppError) => void
}

export function handleError(
  error: unknown,
  options: ErrorHandlerOptions = {}
): AppError {
  const {
    showNotification = true,
    logToConsole = true,
    context = 'Application',
    onError
  } = options

  // Normalize error
  let appError: AppError

  if (typeof error === 'object' && error !== null && 'isAxiosError' in error) {
    appError = handleAxiosError(error as AxiosError)
  } else {
    appError = handleGenericError(error)
  }

  // Log to console
  if (logToConsole) {
    console.group(`🔴 [${context}] Error`)
    console.error('Type:', appError.type)
    console.error('Code:', appError.code)
    console.error('Message:', appError.message)
    if (appError.context) {
      console.error('Context:', appError.context)
    }
    if (appError.stack) {
      console.error('Stack:', appError.stack)
    }
    console.groupEnd()
  }

  // Show user notification
  if (showNotification) {
    const userMessage = getErrorMessage(appError)

    // Use different notification types based on error severity
    switch (appError.type) {
      case ErrorType.VALIDATION:
      case ErrorType.NETWORK:
        ElMessage.warning({
          message: userMessage,
          duration: 5000,
          showClose: true
        })
        break

      case ErrorType.AUTHENTICATION:
      case ErrorType.AUTHORIZATION:
        ElMessage.error({
          message: userMessage,
          duration: 5000,
          showClose: true
        })
        break

      case ErrorType.SERVER:
        ElMessage.error({
          message: userMessage,
          duration: 7000,
          showClose: true
        })
        break

      default:
        ElMessage.error({
          message: userMessage,
          duration: 5000,
          showClose: true
        })
    }
  }

  // Call custom error handler
  if (onError) {
    onError(appError)
  }

  return appError
}

/**
 * Create Async Error Wrapper
 * Wraps async functions with automatic error handling
 */
export function withErrorHandling<T extends (...args: any[]) => Promise<any>>(
  fn: T,
  options?: ErrorHandlerOptions
): T {
  return (async (...args: Parameters<T>) => {
    try {
      return await fn(...args)
    } catch (error) {
      handleError(error, options)
      throw error // Re-throw for caller to handle
    }
  }) as T
}

/**
 * Error Boundary Composable
 * Use in Vue components for error boundaries
 */
export function useErrorHandler(context: string = 'Component') {
  const error = ref<AppError | null>(null)

  const captureError = (err: unknown, showNotification = true) => {
    error.value = handleError(err, {
      showNotification,
      context,
      logToConsole: true
    })
  }

  const clearError = () => {
    error.value = null
  }

  return {
    error: readonly(error),
    captureError,
    clearError
  }
}

// Export types
export type { ErrorHandlerOptions }
