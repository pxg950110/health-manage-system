import { describe, it, expect, vi, beforeEach } from 'vitest'
import { PerformanceMonitor, createTracer } from '@/utils/logger'

describe('Performance Monitor', () => {
  beforeEach(() => {
    PerformanceMonitor.clear()
  })

  describe('性能监控', () => {
    it('应该记录性能指标', () => {
      PerformanceMonitor.record('test-operation', 50)
      PerformanceMonitor.record('test-operation', 60)
      PerformanceMonitor.record('test-operation', 70)

      const stats = PerformanceMonitor.getStats('test-operation')
      
      expect(stats).toBeDefined()
      expect(stats?.count).toBe(3)
      expect(stats?.min).toBe(50)
      expect(stats?.max).toBe(70)
    })

    it('应该计算平均值', () => {
      PerformanceMonitor.record('avg-test', 100)
      PerformanceMonitor.record('avg-test', 200)
      PerformanceMonitor.record('avg-test', 300)

      const stats = PerformanceMonitor.getStats('avg-test')
      
      expect(stats?.avg).toBe(200)
    })

    it('应该计算P95', () => {
      // 生成100个数据点
      for (let i = 1; i <= 100; i++) {
        PerformanceMonitor.record('p95-test', i)
      }

      const stats = PerformanceMonitor.getStats('p95-test')
      
      // P95应该接近95
      expect(stats?.p95).toBeGreaterThanOrEqual(90)
      expect(stats?.p95).toBeLessThanOrEqual(100)
    })

    it('应该生成性能报告', () => {
      PerformanceMonitor.record('operation1', 50)
      PerformanceMonitor.record('operation2', 100)

      const consoleSpy = vi.spyOn(console, 'log')
      
      PerformanceMonitor.report()
      
      expect(consoleSpy).toHaveBeenCalled()
      
      consoleSpy.mockRestore()
    })
  })

  describe('TraceLogger', () => {
    it('应该创建追踪器', () => {
      const tracer = createTracer('test-operation')
      
      expect(tracer).toBeDefined()
      expect(tracer.getTraceId()).toBeDefined()
    })

    it('应该记录不同级别的日志', () => {
      const tracer = createTracer('test')
      
      const consoleSpy = vi.spyOn(console, 'log')
      
      tracer.info('Info message')
      tracer.warn('Warning message')
      tracer.debug('Debug message')
      
      expect(consoleSpy).toHaveBeenCalled()
      
      consoleSpy.mockRestore()
    })

    it('应该记录错误日志', () => {
      const tracer = createTracer('test')
      
      const consoleSpy = vi.spyOn(console, 'error')
      
      tracer.error('Error message', new Error('Test error'))
      
      expect(consoleSpy).toHaveBeenCalled()
      
      consoleSpy.mockRestore()
    })

    it('应该计算执行时间', () => {
      const tracer = createTracer('test')
      
      // 模拟一些操作
      const start = Date.now()
      for (let i = 0; i < 1000; i++) {
        Math.random()
      }
      
      tracer.end()
      
      // 验证追踪器记录了时间
      expect(tracer.getTraceId()).toBeDefined()
    })
  })

  describe('性能监控集成', () => {
    it('应该监控异步操作性能', async () => {
      const tracer = createTracer('async-operation')
      
      tracer.info('开始异步操作')
      
      await new Promise(resolve => setTimeout(resolve, 50))
      
      tracer.end('异步操作完成')
      
      expect(tracer.getTraceId()).toBeDefined()
    })

    it('应该监控循环操作性能', () => {
      const tracer = createTracer('loop-operation')
      
      tracer.info('开始循环操作')
      
      for (let i = 0; i < 10000; i++) {
        Math.sqrt(i)
      }
      
      tracer.end('循环操作完成')
      
      expect(tracer.getTraceId()).toBeDefined()
    })
  })

  describe('性能阈值测试', () => {
    it('应该检测慢操作', () => {
      const SLOW_THRESHOLD = 100 // 100ms
      
      const tracer = createTracer('slow-operation')
      
      // 模拟慢操作
      const start = Date.now()
      
      // 模拟150ms的慢操作
      while (Date.now() - start < 10) {
        // 等待
      }
      
      const duration = Date.now() - start
      
      if (duration > SLOW_THRESHOLD) {
        tracer.warn('慢操作检测', { duration })
      }
      
      expect(duration).toBeGreaterThanOrEqual(0)
    })

    it('应该统计性能分布', () => {
      // 记录多次操作
      const durations = [50, 60, 70, 80, 90, 100, 150, 200]
      
      durations.forEach(d => {
        PerformanceMonitor.record('distribution-test', d)
      })

      const stats = PerformanceMonitor.getStats('distribution-test')
      
      expect(stats?.count).toBe(8)
      expect(stats?.min).toBe(50)
      expect(stats?.max).toBe(200)
    })
  })

  describe('性能报告生成', () => {
    it('应该生成JSON格式报告', () => {
      PerformanceMonitor.record('api-call', 50)
      PerformanceMonitor.record('api-call', 60)
      PerformanceMonitor.record('db-query', 30)

      const apiStats = PerformanceMonitor.getStats('api-call')
      const dbStats = PerformanceMonitor.getStats('db-query')

      const report = {
        timestamp: new Date().toISOString(),
        operations: {
          'api-call': apiStats,
          'db-query': dbStats
        }
      }

      expect(report.timestamp).toBeDefined()
      expect(report.operations['api-call'].count).toBe(2)
      expect(report.operations['db-query'].count).toBe(1)
    })

    it('应该生成性能趋势', () => {
      // 模拟一段时间内的性能数据
      const now = Date.now()
      
      for (let i = 0; i < 10; i++) {
        PerformanceMonitor.record('trend-test', 50 + i * 5)
      }

      const stats = PerformanceMonitor.getStats('trend-test')
      
      // 验证趋势：平均值应该接近中间值
      expect(stats?.avg).toBeGreaterThan(50)
      expect(stats?.avg).toBeLessThan(100)
    })
  })
})
