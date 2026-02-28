import { describe, it, expect } from 'vitest'
import { performance } from 'perf_hooks'

describe('性能测试', () => {
  describe('数组操作性能', () => {
    it('数组过滤应该在合理时间内完成', () => {
      const largeArray = Array.from({ length: 10000 }, (_, i) => ({
        id: i,
        name: `Item ${i}`,
        value: Math.random()
      }))

      const start = performance.now()
      
      const filtered = largeArray.filter(item => item.value > 0.5)
      
      const end = performance.now()
      const duration = end - start

      expect(filtered.length).toBeGreaterThan(0)
      expect(duration).toBeLessThan(100) // 应该在100ms内完成
    })

    it('数组映射应该在合理时间内完成', () => {
      const largeArray = Array.from({ length: 10000 }, (_, i) => i)

      const start = performance.now()
      
      const mapped = largeArray.map(x => x * 2)
      
      const end = performance.now()
      const duration = end - start

      expect(mapped).toHaveLength(10000)
      expect(duration).toBeLessThan(50)
    })

    it('数组排序应该在合理时间内完成', () => {
      const largeArray = Array.from({ length: 10000 }, () => Math.random())

      const start = performance.now()
      
      largeArray.sort((a, b) => a - b)
      
      const end = performance.now()
      const duration = end - start

      expect(duration).toBeLessThan(200) // 排序可能稍慢
    })
  })

  describe('对象操作性能', () => {
    it('对象创建应该在合理时间内完成', () => {
      const start = performance.now()
      
      const objects = Array.from({ length: 1000 }, (_, i) => ({
        id: i,
        name: `Object ${i}`,
        data: { value: i * 2 }
      }))
      
      const end = performance.now()
      const duration = end - start

      expect(objects).toHaveLength(1000)
      expect(duration).toBeLessThan(50)
    })

    it('对象属性访问应该在合理时间内完成', () => {
      const obj: Record<string, number> = {}
      for (let i = 0; i < 10000; i++) {
        obj[`key${i}`] = i
      }

      const start = performance.now()
      
      let sum = 0
      for (let i = 0; i < 10000; i++) {
        sum += obj[`key${i}`]
      }
      
      const end = performance.now()
      const duration = end - start

      expect(sum).toBeGreaterThan(0)
      expect(duration).toBeLessThan(100)
    })
  })

  describe('字符串操作性能', () => {
    it('字符串拼接应该在合理时间内完成', () => {
      const start = performance.now()
      
      let result = ''
      for (let i = 0; i < 1000; i++) {
        result += `Item ${i}, `
      }
      
      const end = performance.now()
      const duration = end - start

      expect(result.length).toBeGreaterThan(0)
      expect(duration).toBeLessThan(100)
    })

    it('正则表达式应该在合理时间内完成', () => {
      const text = 'The quick brown fox jumps over the lazy dog '.repeat(100)

      const start = performance.now()
      
      const matches = text.match(/\b\w{4}\b/g)
      
      const end = performance.now()
      const duration = end - start

      expect(matches).not.toBeNull()
      expect(duration).toBeLessThan(50)
    })
  })

  describe('JSON操作性能', () => {
    it('JSON序列化应该在合理时间内完成', () => {
      const data = Array.from({ length: 1000 }, (_, i) => ({
        id: i,
        name: `User ${i}`,
        email: `user${i}@example.com`,
        tags: ['tag1', 'tag2', 'tag3']
      }))

      const start = performance.now()
      
      const json = JSON.stringify(data)
      
      const end = performance.now()
      const duration = end - start

      expect(json.length).toBeGreaterThan(0)
      expect(duration).toBeLessThan(100)
    })

    it('JSON反序列化应该在合理时间内完成', () => {
      const data = Array.from({ length: 1000 }, (_, i) => ({
        id: i,
        name: `User ${i}`
      }))
      const json = JSON.stringify(data)

      const start = performance.now()
      
      const parsed = JSON.parse(json)
      
      const end = performance.now()
      const duration = end - start

      expect(parsed).toHaveLength(1000)
      expect(duration).toBeLessThan(50)
    })
  })

  describe('内存性能', () => {
    it('大数组创建不应该导致内存溢出', () => {
      const start = performance.now()
      
      const largeArray = new Array(100000).fill(0)
      
      const end = performance.now()
      const duration = end - start

      expect(largeArray).toHaveLength(100000)
      expect(duration).toBeLessThan(100)
    })

    it('对象属性删除应该在合理时间内完成', () => {
      const obj: Record<string, number> = {}
      for (let i = 0; i < 10000; i++) {
        obj[`key${i}`] = i
      }

      const start = performance.now()
      
      for (let i = 0; i < 1000; i++) {
        delete obj[`key${i}`]
      }
      
      const end = performance.now()
      const duration = end - start

      expect(Object.keys(obj).length).toBe(9000)
      expect(duration).toBeLessThan(50)
    })
  })
})

describe('并发性能测试', () => {
  it('Promise.all应该在合理时间内完成', async () => {
    const promises = Array.from({ length: 100 }, (_, i) => 
      Promise.resolve(i * 2)
    )

    const start = performance.now()
    
    const results = await Promise.all(promises)
    
    const end = performance.now()
    const duration = end - start

    expect(results).toHaveLength(100)
    expect(duration).toBeLessThan(50)
  })

  it('异步操作应该在合理时间内完成', async () => {
    const asyncOperation = (ms: number) => 
      new Promise(resolve => setTimeout(resolve, ms))

    const start = performance.now()
    
    await asyncOperation(10)
    
    const end = performance.now()
    const duration = end - start

    expect(duration).toBeGreaterThanOrEqual(10)
    expect(duration).toBeLessThan(50)
  })
})
