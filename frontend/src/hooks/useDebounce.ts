import { ref, watch, onUnmounted } from 'vue'

/**
 * 防抖Hook - 延迟执行函数，在延迟时间内多次调用只执行最后一次
 * @param fn 要执行的函数
 * @param delay 延迟时间（毫秒）
 * @returns 防抖后的函数
 */
export function useDebounce<T extends (...args: any[]) => any>(
  fn: T,
  delay: number = 300
): { debouncedFn: T; cancel: () => void } {
  let timeoutId: ReturnType<typeof setTimeout> | null = null

  const debouncedFn = ((...args: Parameters<T>) => {
    if (timeoutId) {
      clearTimeout(timeoutId)
    }

    timeoutId = setTimeout(() => {
      fn(...args)
    }, delay)
  }) as T

  const cancel = () => {
    if (timeoutId) {
      clearTimeout(timeoutId)
      timeoutId = null
    }
  }

  onUnmounted(() => {
    cancel()
  })

  return { debouncedFn, cancel }
}

/**
 * 防抖值Hook - 监听值变化并防抖
 * @param value 要监听的值
 * @param delay 延迟时间（毫秒）
 * @returns 防抖后的值
 */
export function useDebouncedValue<T>(value: T, delay: number = 300) {
  const debouncedValue = ref(value)

  const { debouncedFn } = useDebounce((newValue: T) => {
    debouncedValue.value = newValue
  }, delay)

  watch(value, debouncedFn)

  return debouncedValue
}
