/**
 * Error Handler Composable
 * Vue 3 composable for error handling in components
 */

import { ref, readonly, type Ref } from 'vue'
import { handleError, useErrorHandler as useGlobalErrorHandler, type AppError } from '@/utils/errorHandler'

/**
 * Error Handler Composable
 * Provides error handling utilities for Vue components
 */
export function useErrorHandler(context: string = 'Component') {
  const error: Ref<AppError | null> = ref(null)
  const isLoading = ref(false)
  const isRetrying = ref(false)

  /**
   * Capture and handle an error
   */
  const captureError = (err: unknown, showNotification = true) => {
    error.value = handleError(err, {
      showNotification,
      context,
      logToConsole: true
    })
    isLoading.value = false
    isRetrying.value = false
    return error.value
  }

  /**
   * Clear the current error
   */
  const clearError = () => {
    error.value = null
  }

  /**
   * Wrap an async function with error handling
   */
  const withErrorHandling = async <T>(
    fn: () => Promise<T>,
    options?: { showNotification?: boolean; retry?: number }
  ): Promise<T | null> => {
    isLoading.value = true
    clearError()

    const maxRetries = options?.retry ?? 0
    let lastError: unknown

    for (let attempt = 0; attempt <= maxRetries; attempt++) {
      try {
        const result = await fn()
        isLoading.value = false
        return result
      } catch (err) {
        lastError = err
        if (attempt < maxRetries) {
          isRetrying.value = true
          // Exponential backoff: 1s, 2s, 4s...
          await new Promise(resolve => setTimeout(resolve, Math.pow(2, attempt) * 1000))
        }
      }
    }

    captureError(lastError, options?.showNotification ?? true)
    return null
  }

  /**
   * Safe async wrapper - always returns, never throws
   */
  const safeAsync = async <T>(
    fn: () => Promise<T>,
    defaultValue: T
  ): Promise<T> => {
    const result = await withErrorHandling(fn, { showNotification: false })
    return result ?? defaultValue
  }

  return {
    // State
    error: readonly(error),
    isLoading: readonly(isLoading),
    isRetrying: readonly(isRetrying),
    hasError: readonly(ref(() => error.value !== null)),

    // Methods
    captureError,
    clearError,
    withErrorHandling,
    safeAsync
  }
}

/**
 * Async Operation Composable
 * Track loading and error state for async operations
 */
export function useAsyncOperation<T = any>(context: string = 'AsyncOperation') {
  const data = ref<T | null>(null)
  const { error, isLoading, captureError, clearError, withErrorHandling } = useErrorHandler(context)

  /**
   * Execute an async operation
   */
  const execute = async (
    fn: () => Promise<T>,
    options?: { showNotification?: boolean }
  ): Promise<T | null> => {
    clearError()
    const result = await withErrorHandling(fn, options)
    if (result !== null) {
      data.value = result
    }
    return result
  }

  /**
   * Reset state
   */
  const reset = () => {
    data.value = null
    clearError()
  }

  return {
    // State
    data: readonly(data),
    error,
    isLoading,
    hasData: readonly(ref(() => data.value !== null)),

    // Methods
    execute,
    reset
  }
}

export default useErrorHandler
