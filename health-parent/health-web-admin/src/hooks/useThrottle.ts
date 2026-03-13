import { ref, onUnmounted } from 'vue'

/**
 * 节流Hook - 限制函数执行频率，在指定时间内只执行一次
 * @param fn 要执行的函数
 * @param limit 限制时间（毫秒）
 * @returns 节流后的函数
 */
export function useThrottle<T extends (...args: any[]) => any>(
  fn: T,
  limit: number = 1000
): { throttledFn: T; cancel: () => void } {
  let inThrottle = false
  let lastResult: ReturnType<T>
  let lastArgs: Parameters<T>

  const throttledFn = ((...args: Parameters<T>) => {
    if (!inThrottle) {
      inThrottle = true
      lastResult = fn(...args)

      setTimeout(() => {
        inThrottle = false
        // 执行最后一次调用的参数
        if (lastArgs) {
          fn(...lastArgs)
          lastArgs = undefined as any
        }
      }, limit)
    } else {
      // 保存最后一次调用的参数
      lastArgs = args
    }

    return lastResult
  }) as T

  const cancel = () => {
    inThrottle = false
  }

  onUnmounted(() => {
    cancel()
  })

  return { throttledFn, cancel }
}

/**
 * 节流点击Hook - 防止按钮重复点击
 * @param fn 点击执行的函数
 * @param limit 限制时间（毫秒）
 * @returns 包含loading状态和节流函数的对象
 */
export function useThrottleClick<T extends (...args: any[]) => any>(
  fn: T,
  limit: number = 1000
) {
  const loading = ref(false)

  const { throttledFn } = useThrottle((async (...args: Parameters<T>) => {
    loading.value = true
    try {
      await fn(...args)
    } finally {
      setTimeout(() => {
        loading.value = false
      }, limit)
    }
  }) as any, limit)

  return { loading, throttledClick: throttledFn }
}
