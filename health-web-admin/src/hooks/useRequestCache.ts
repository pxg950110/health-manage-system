import { ref, onUnmounted } from 'vue'

interface CacheEntry<T> {
  data: T
  timestamp: number
  expiresAt: number
}

const cache = new Map<string, CacheEntry<any>>()

/**
 * 清理过期缓存
 */
function cleanupExpiredCache() {
  const now = Date.now()
  for (const [key, entry] of cache.entries()) {
    if (now > entry.expiresAt) {
      cache.delete(key)
    }
  }
}

// 每分钟清理一次过期缓存
setInterval(cleanupExpiredCache, 60000)

/**
 * 请求缓存Hook
 * @param key 缓存键
 * @param fetcher 数据获取函数
 * @param ttl 缓存有效期（毫秒），默认5分钟
 */
export function useRequestCache<T>(
  key: string,
  fetcher: () => Promise<T>,
  ttl: number = 5 * 60 * 1000
) {
  const data = ref<T | null>(null)
  const loading = ref(false)
  const error = ref<Error | null>(null)

  const fetchData = async (forceRefresh: boolean = false): Promise<T> => {
    // 检查缓存
    if (!forceRefresh) {
      const cached = cache.get(key)
      if (cached && Date.now() < cached.expiresAt) {
        data.value = cached.data
        return cached.data
      }
    }

    loading.value = true
    error.value = null

    try {
      const result = await fetcher()
      data.value = result

      // 存入缓存
      cache.set(key, {
        data: result,
        timestamp: Date.now(),
        expiresAt: Date.now() + ttl
      })

      return result
    } catch (err) {
      error.value = err as Error
      throw err
    } finally {
      loading.value = false
    }
  }

  const clearCache = () => {
    cache.delete(key)
  }

  onUnmounted(() => {
    // 组件卸载时不清理缓存，允许共享
  })

  return {
    data,
    loading,
    error,
    fetchData,
    clearCache
  }
}

/**
 * 清除所有缓存
 */
export function clearAllCache() {
  cache.clear()
}

/**
 * 清除指定前缀的缓存
 */
export function clearCacheByPrefix(prefix: string) {
  for (const key of cache.keys()) {
    if (key.startsWith(prefix)) {
      cache.delete(key)
    }
  }
}
