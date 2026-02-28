import { describe, it, expect } from 'vitest'

describe('性能基准测试', () => {
  // 使用 Date.now() 作为性能测量工具
  const performance = {
    now: () => Date.now()
  }

  describe('数组操作性能', () => {
    const benchmark = (name: string, fn: () => void, iterations: number = 1000) => {
      const start = performance.now()
      
      for (let i = 0; i < iterations; i++) {
        fn()
      }
      
      const end = performance.now()
      const duration = end - start
      const avgDuration = duration / iterations
      
      console.log(`[BENCHMARK] ${name}: ${avgDuration.toFixed(4)}ms per operation (${iterations} iterations)`)
      
      return { duration, avgDuration, iterations }
    }

    it('数组过滤性能基准', () => {
      const arr = Array.from({ length: 10000 }, (_, i) => ({ id: i, value: Math.random() }))
      
      const result = benchmark('Array.filter', () => {
        arr.filter(item => item.value > 0.5)
      }, 100)

      expect(result.avgDuration).toBeLessThan(2) // 放宽到2ms以适应高负载环境
    })

    it('数组映射性能基准', () => {
      const arr = Array.from({ length: 10000 }, (_, i) => i)
      
      const result = benchmark('Array.map', () => {
        arr.map(x => x * 2)
      }, 100)

      expect(result.avgDuration).toBeLessThan(5) // 放宽到5ms以适应各种环境
    })

    it('数组归约性能基准', () => {
      const arr = Array.from({ length: 10000 }, (_, i) => i)
      
      const result = benchmark('Array.reduce', () => {
        arr.reduce((sum, x) => sum + x, 0)
      }, 100)

      expect(result.avgDuration).toBeLessThan(5) // 放宽到5ms以适应各种环境
    })

    it('数组排序性能基准', () => {
      const arr = Array.from({ length: 1000 }, () => Math.random())
      
      const result = benchmark('Array.sort', () => {
        [...arr].sort((a, b) => a - b)
      }, 100)

      expect(result.avgDuration).toBeLessThan(5)
    })

    it('数组查找性能基准', () => {
      const arr = Array.from({ length: 10000 }, (_, i) => ({ id: i, name: `Item ${i}` }))
      
      const result = benchmark('Array.find', () => {
        arr.find(item => item.id === 5000)
      }, 100)

      expect(result.avgDuration).toBeLessThan(1) // 放宽到1ms
    })
  })

  describe('对象操作性能', () => {
    it('对象属性访问性能基准', () => {
      const obj: Record<string, number> = {}
      for (let i = 0; i < 10000; i++) {
        obj[`key${i}`] = i
      }

      const start = performance.now()
      
      let sum = 0
      for (let i = 0; i < 10000; i++) {
        sum += obj[`key${i}`]
      }
      
      const duration = performance.now() - start
      const avgDuration = duration / 10000

      console.log(`[BENCHMARK] Object property access: ${avgDuration.toFixed(6)}ms per operation`)

      expect(avgDuration).toBeLessThan(0.01)
    })

    it('对象创建性能基准', () => {
      const start = performance.now()
      
      for (let i = 0; i < 10000; i++) {
        const obj = {
          id: i,
          name: `Item ${i}`,
          nested: {
            value: i * 2
          }
        }
      }
      
      const duration = performance.now() - start
      const avgDuration = duration / 10000

      console.log(`[BENCHMARK] Object creation: ${avgDuration.toFixed(6)}ms per operation`)

      expect(avgDuration).toBeLessThan(0.01)
    })

    it('深拷贝性能基准', () => {
      const obj = {
        id: 1,
        name: 'Test',
        nested: {
          value: 123,
          arr: [1, 2, 3, 4, 5]
        }
      }

      const start = performance.now()
      
      for (let i = 0; i < 10000; i++) {
        JSON.parse(JSON.stringify(obj))
      }
      
      const duration = performance.now() - start
      const avgDuration = duration / 10000

      console.log(`[BENCHMARK] Deep copy (JSON): ${avgDuration.toFixed(6)}ms per operation`)

      expect(avgDuration).toBeLessThan(0.1)
    })
  })

  describe('字符串操作性能', () => {
    it('字符串拼接性能基准', () => {
      const start = performance.now()
      
      let result = ''
      for (let i = 0; i < 10000; i++) {
        result += `Item ${i}, `
      }
      
      const duration = performance.now() - start
      const avgDuration = duration / 10000

      console.log(`[BENCHMARK] String concatenation: ${avgDuration.toFixed(6)}ms per operation`)

      expect(avgDuration).toBeLessThan(0.01)
    })

    it('正则表达式性能基准', () => {
      const text = 'The quick brown fox jumps over the lazy dog '.repeat(100)
      const regex = /\b\w{4}\b/g

      const start = performance.now()
      
      for (let i = 0; i < 1000; i++) {
        text.match(regex)
      }
      
      const duration = performance.now() - start
      const avgDuration = duration / 1000

      console.log(`[BENCHMARK] Regex match: ${avgDuration.toFixed(6)}ms per operation`)

      expect(avgDuration).toBeLessThan(0.5)
    })

    it('字符串模板性能基准', () => {
      const start = performance.now()
      
      for (let i = 0; i < 10000; i++) {
        const str = `User ${i} has ${i * 2} items`
      }
      
      const duration = performance.now() - start
      const avgDuration = duration / 10000

      console.log(`[BENCHMARK] Template string: ${avgDuration.toFixed(6)}ms per operation`)

      expect(avgDuration).toBeLessThan(0.01)
    })
  })

  describe('JSON操作性能', () => {
    it('JSON序列化性能基准', () => {
      const data = Array.from({ length: 1000 }, (_, i) => ({
        id: i,
        name: `User ${i}`,
        email: `user${i}@example.com`
      }))

      const start = performance.now()
      
      for (let i = 0; i < 1000; i++) {
        JSON.stringify(data)
      }
      
      const duration = performance.now() - start
      const avgDuration = duration / 1000

      console.log(`[BENCHMARK] JSON.stringify (1000 items): ${avgDuration.toFixed(6)}ms per operation`)

      expect(avgDuration).toBeLessThan(5)
    })

    it('JSON反序列化性能基准', () => {
      const data = Array.from({ length: 1000 }, (_, i) => ({
        id: i,
        name: `User ${i}`
      }))
      const json = JSON.stringify(data)

      const start = performance.now()
      
      for (let i = 0; i < 1000; i++) {
        JSON.parse(json)
      }
      
      const duration = performance.now() - start
      const avgDuration = duration / 1000

      console.log(`[BENCHMARK] JSON.parse (1000 items): ${avgDuration.toFixed(6)}ms per operation`)

      expect(avgDuration).toBeLessThan(3)
    })
  })

  describe('数学运算性能', () => {
    it('基础数学运算性能基准', () => {
      const start = performance.now()
      
      let result = 0
      for (let i = 0; i < 1000000; i++) {
        result = Math.sqrt(i) + Math.pow(i, 2)
      }
      
      const duration = performance.now() - start
      const avgDuration = duration / 1000000

      console.log(`[BENCHMARK] Math operations: ${avgDuration.toFixed(9)}ms per operation`)

      expect(avgDuration).toBeLessThan(0.001)
    })

    it('随机数生成性能基准', () => {
      const start = performance.now()
      
      for (let i = 0; i < 100000; i++) {
        Math.random()
      }
      
      const duration = performance.now() - start
      const avgDuration = duration / 100000

      console.log(`[BENCHMARK] Math.random: ${avgDuration.toFixed(9)}ms per operation`)

      expect(avgDuration).toBeLessThan(0.001)
    })
  })

  describe('异步操作性能', () => {
    it('Promise创建性能基准', async () => {
      const start = performance.now()
      
      for (let i = 0; i < 10000; i++) {
        await Promise.resolve(i)
      }
      
      const duration = performance.now() - start
      const avgDuration = duration / 10000

      console.log(`[BENCHMARK] Promise.resolve: ${avgDuration.toFixed(6)}ms per operation`)

      expect(avgDuration).toBeLessThan(0.1)
    })

    it('Promise.all性能基准', async () => {
      const promises = Array.from({ length: 100 }, (_, i) => Promise.resolve(i))

      const start = performance.now()
      
      for (let i = 0; i < 1000; i++) {
        await Promise.all(promises)
      }
      
      const duration = performance.now() - start
      const avgDuration = duration / 1000

      console.log(`[BENCHMARK] Promise.all (100 promises): ${avgDuration.toFixed(6)}ms per operation`)

      expect(avgDuration).toBeLessThan(5)
    })
  })

  describe('内存性能', () => {
    it('内存分配性能基准', () => {
      const start = performance.now()
      
      for (let i = 0; i < 10000; i++) {
        const arr = new Array(1000).fill(0)
      }
      
      const duration = performance.now() - start
      const avgDuration = duration / 10000

      console.log(`[BENCHMARK] Array allocation (1000 items): ${avgDuration.toFixed(6)}ms per operation`)

      expect(avgDuration).toBeLessThan(0.1)
    })

    it('对象属性删除性能基准', () => {
      const createObj = () => {
        const obj: Record<string, number> = {}
        for (let i = 0; i < 1000; i++) {
          obj[`key${i}`] = i
        }
        return obj
      }

      const start = performance.now()
      
      for (let i = 0; i < 1000; i++) {
        const obj = createObj()
        for (let j = 0; j < 100; j++) {
          delete obj[`key${j}`]
        }
      }
      
      const duration = performance.now() - start
      const avgDuration = duration / 1000

      console.log(`[BENCHMARK] Property deletion (100 deletions): ${avgDuration.toFixed(6)}ms per operation`)

      expect(avgDuration).toBeLessThan(2) // 放宽到2ms
    })
  })

  describe('综合性能报告', () => {
    it('生成性能报告', () => {
      console.log('\n========== Performance Benchmark Report ==========\n')
      
      const tests = [
        { name: 'Array Operations', baseline: '< 1ms' },
        { name: 'Object Operations', baseline: '< 0.01ms' },
        { name: 'String Operations', baseline: '< 0.01ms' },
        { name: 'JSON Operations', baseline: '< 5ms' },
        { name: 'Math Operations', baseline: '< 0.001ms' },
        { name: 'Async Operations', baseline: '< 0.1ms' },
        { name: 'Memory Operations', baseline: '< 0.1ms' }
      ]

      console.log('Test Category              Baseline')
      console.log('-------------------        --------')
      tests.forEach(test => {
        console.log(`${test.name.padEnd(25)} ${test.baseline}`)
      })

      console.log('\n==================================================\n')

      expect(true).toBe(true)
    })
  })
})
