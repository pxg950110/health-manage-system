/**
 * 日志追踪工具类
 */
export class TraceLogger {
  private traceId: string
  private startTime: number
  private operation: string

  constructor(operation: string) {
    this.traceId = this.generateTraceId()
    this.startTime = Date.now()
    this.operation = operation
  }

  /**
   * 生成追踪ID
   */
  private generateTraceId(): string {
    const timestamp = Date.now().toString(36)
    const random = Math.random().toString(36).substring(2, 15)
    return `${timestamp}-${random}`
  }

  /**
   * 获取TraceId
   */
  getTraceId(): string {
    return this.traceId
  }

  /**
   * 记录信息日志
   */
  info(message: string, data?: any): void {
    this.log('INFO', message, data)
  }

  /**
   * 记录警告日志
   */
  warn(message: string, data?: any): void {
    this.log('WARN', message, data)
  }

  /**
   * 记录错误日志
   */
  error(message: string, error?: any): void {
    this.log('ERROR', message, { error: error?.message || error })
  }

  /**
   * 记录调试日志
   */
  debug(message: string, data?: any): void {
    if (import.meta.env.DEV) {
      this.log('DEBUG', message, data)
    }
  }

  /**
   * 通用日志方法
   */
  private log(level: string, message: string, data?: any): void {
    const elapsed = Date.now() - this.startTime
    const logData = {
      traceId: this.traceId,
      operation: this.operation,
      elapsed: `${elapsed}ms`,
      level,
      message,
      data,
      timestamp: new Date().toISOString()
    }

    switch (level) {
      case 'ERROR':
        console.error(`[TRACE ${this.traceId}] [${level}] ${message}`, data)
        break
      case 'WARN':
        console.warn(`[TRACE ${this.traceId}] [${level}] ${message}`, data)
        break
      default:
        console.log(`[TRACE ${this.traceId}] [${level}] ${message}`, data)
    }
  }

  /**
   * 结束追踪并记录总耗时
   */
  end(message?: string): void {
    const duration = Date.now() - this.startTime
    this.info(message || `Operation completed`, { duration: `${duration}ms` })
  }
}

/**
 * 性能监控工具
 */
export class PerformanceMonitor {
  private static metrics: Map<string, number[]> = new Map()

  /**
   * 记录性能指标
   */
  static record(name: string, duration: number): void {
    if (!this.metrics.has(name)) {
      this.metrics.set(name, [])
    }
    this.metrics.get(name)!.push(duration)
  }

  /**
   * 获取性能统计
   */
  static getStats(name: string): {
    count: number
    avg: number
    min: number
    max: number
    p95: number
  } | null {
    const values = this.metrics.get(name)
    if (!values || values.length === 0) {
      return null
    }

    const sorted = [...values].sort((a, b) => a - b)
    const count = sorted.length
    const sum = sorted.reduce((a, b) => a + b, 0)
    const avg = sum / count
    const min = sorted[0]
    const max = sorted[count - 1]
    const p95Index = Math.floor(count * 0.95)
    const p95 = sorted[p95Index]

    return { count, avg, min, max, p95 }
  }

  /**
   * 打印性能报告
   */
  static report(): void {
    console.group('Performance Report')
    
    this.metrics.forEach((_, name) => {
      const stats = this.getStats(name)
      if (stats) {
        console.log(`${name}:`, {
          count: stats.count,
          avg: `${stats.avg.toFixed(2)}ms`,
          min: `${stats.min}ms`,
          max: `${stats.max}ms`,
          p95: `${stats.p95}ms`
        })
      }
    })
    
    console.groupEnd()
  }

  /**
   * 清理性能数据
   */
  static clear(): void {
    this.metrics.clear()
  }
}

/**
 * 装饰器：自动追踪方法执行
 */
export function trace(operation?: string) {
  return function (
    target: any,
    propertyKey: string,
    descriptor: PropertyDescriptor
  ) {
    const originalMethod = descriptor.value
    const opName = operation || `${target.constructor.name}.${propertyKey}`

    descriptor.value = async function (...args: any[]) {
      const tracer = new TraceLogger(opName)
      
      try {
        tracer.debug('Started', { args })
        const result = await originalMethod.apply(this, args)
        tracer.end('Completed successfully')
        
        // 记录性能
        const duration = Date.now() - tracer['startTime']
        PerformanceMonitor.record(opName, duration)
        
        return result
      } catch (error) {
        tracer.error('Failed', error)
        throw error
      }
    }

    return descriptor
  }
}

/**
 * 创建追踪器实例
 */
export function createTracer(operation: string): TraceLogger {
  return new TraceLogger(operation)
}
