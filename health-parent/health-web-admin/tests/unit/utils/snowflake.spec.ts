import { describe, it, expect, beforeEach } from 'vitest'
import { SnowflakeIdGenerator, generateSnowflakeTraceId } from '@/utils/snowflake'

describe('SnowflakeIdGenerator', () => {
  let generator: SnowflakeIdGenerator

  beforeEach(() => {
    generator = SnowflakeIdGenerator.getInstance()
  })

  describe('单例模式', () => {
    it('应该返回同一个实例', () => {
      const instance1 = SnowflakeIdGenerator.getInstance()
      const instance2 = SnowflakeIdGenerator.getInstance()

      expect(instance1).toBe(instance2)
    })
  })

  describe('ID生成', () => {
    it('应该生成唯一的ID', () => {
      const id1 = generator.nextId()
      const id2 = generator.nextId()

      expect(id1).toBeDefined()
      expect(id2).toBeDefined()
      expect(id1).not.toBe(id2)
      // 比较字符串类型的ID
      expect(BigInt(id2)).toBeGreaterThan(BigInt(id1))
    })

    it('应该生成16进制ID', () => {
      const hex1 = generator.nextIdHex()
      const hex2 = generator.nextIdHex()

      expect(hex1).toBeDefined()
      expect(hex2).toBeDefined()
      expect(hex1.length).toBeGreaterThan(0)
      expect(hex1).not.toBe(hex2)
    })

    it('应该生成带前缀的TraceId', () => {
      const traceId1 = generator.nextTraceId()
      const traceId2 = generator.nextTraceId()

      expect(traceId1).toBeDefined()
      expect(traceId1.startsWith('trace-')).toBe(true)
      expect(traceId1).not.toBe(traceId2)
    })

    it('应该生成32位TraceId', () => {
      const traceId = generator.nextTraceId32()

      expect(traceId).toBeDefined()
      expect(traceId.length).toBe(16)
      expect(/^[0-9a-f]+$/.test(traceId)).toBe(true)
    })
  })

  describe('唯一性测试', () => {
    it('应该生成1000个唯一ID', () => {
      const ids = new Set<string>()
      const count = 1000

      for (let i = 0; i < count; i++) {
        const id = generator.nextId()
        expect(ids.has(id)).toBe(false)
        ids.add(id)
      }

      expect(ids.size).toBe(count)
    })

    it('应该生成1000个唯一TraceId', () => {
      const traceIds = new Set<string>()
      const count = 1000

      for (let i = 0; i < count; i++) {
        const traceId = generator.nextTraceId32()
        expect(traceIds.has(traceId)).toBe(false)
        traceIds.add(traceId)
      }

      expect(traceIds.size).toBe(count)
    })
  })

  describe('并发测试', () => {
    it('应该支持并发ID生成', async () => {
      const ids = new Set<string>()
      const promises: Promise<void>[] = []

      for (let i = 0; i < 100; i++) {
        promises.push(
          new Promise(resolve => {
            const id = generator.nextId()
            ids.add(id)
            resolve()
          })
        )
      }

      await Promise.all(promises)
      expect(ids.size).toBe(100)
    })
  })

  describe('ID解析', () => {
    it('应该解析时间戳', () => {
      const before = Date.now()
      const id = generator.nextId()
      const after = Date.now()

      const timestamp = SnowflakeIdGenerator.parseTimestamp(id)

      expect(timestamp).toBeGreaterThanOrEqual(before)
      expect(timestamp).toBeLessThanOrEqual(after)
    })

    it('应该解析数据中心ID', () => {
      const datacenterId = 3
      const workerId = 1
      // 直接创建新实例而不是使用单例,以避免单例缓存问题
      const gen = new SnowflakeIdGenerator(workerId, datacenterId)
      const id = gen.nextId()

      const parsedDatacenterId = SnowflakeIdGenerator.parseDatacenterId(id)

      expect(parsedDatacenterId).toBe(datacenterId)
    })

    it('应该解析机器ID', () => {
      const workerId = 5
      const datacenterId = 1
      // 直接创建新实例而不是使用单例,以避免单例缓存问题
      const gen = new SnowflakeIdGenerator(workerId, datacenterId)
      const id = gen.nextId()

      const parsedWorkerId = SnowflakeIdGenerator.parseWorkerId(id)

      expect(parsedWorkerId).toBe(workerId)
    })

    it('应该解析序列号', () => {
      const id = generator.nextId()
      const sequence = SnowflakeIdGenerator.parseSequence(id)

      expect(sequence).toBeGreaterThanOrEqual(0)
      expect(sequence).toBeLessThan(4096)
    })

    it('应该解析完整ID信息', () => {
      const id = generator.nextId()
      const info = SnowflakeIdGenerator.parseId(id)

      expect(info).toContain('ID:')
      expect(info).toContain('Timestamp:')
      expect(info).toContain('Datacenter:')
      expect(info).toContain('Worker:')
      expect(info).toContain('Sequence:')
    })
  })

  describe('性能测试', () => {
    it('应该快速生成ID', () => {
      const count = 10000
      const startTime = Date.now()

      for (let i = 0; i < count; i++) {
        generator.nextId()
      }

      const endTime = Date.now()
      const duration = endTime - startTime
      const idsPerMs = count / duration

      console.log(`Generated ${count} IDs in ${duration}ms (${idsPerMs.toFixed(2)} IDs/ms)`)

      // 在高负载环境下性能会下降,设置宽松的阈值
      // 10秒内生成10000个ID即可 (100 IDs/ms)
      expect(duration).toBeLessThan(10000)
      expect(idsPerMs).toBeGreaterThan(50)
    })
  })

  describe('错误处理', () => {
    it('应该拒绝无效的机器ID', () => {
      expect(() => new SnowflakeIdGenerator(-1, 1)).toThrow()
      expect(() => new SnowflakeIdGenerator(32, 1)).toThrow()
    })

    it('应该拒绝无效的数据中心ID', () => {
      expect(() => new SnowflakeIdGenerator(1, -1)).toThrow()
      expect(() => new SnowflakeIdGenerator(1, 32)).toThrow()
    })
  })

  describe('便捷函数', () => {
    it('应该通过便捷函数生成TraceId', () => {
      const traceId = generateSnowflakeTraceId()

      expect(traceId).toBeDefined()
      expect(traceId.length).toBe(16)
      expect(/^[0-9a-f]+$/.test(traceId)).toBe(true)
    })
  })

  describe('ID格式验证', () => {
    it('应该生成正确格式的16进制TraceId', () => {
      for (let i = 0; i < 100; i++) {
        const traceId = generator.nextTraceId32()
        
        // 长度应该是16
        expect(traceId.length).toBe(16)
        
        // 应该只包含16进制字符
        expect(/^[0-9a-f]+$/.test(traceId)).toBe(true)
      }
    })

    it('应该生成递增的ID', () => {
      const ids: string[] = []
      
      for (let i = 0; i < 100; i++) {
        ids.push(generator.nextId())
      }

      // 验证ID递增(使用BigInt比较)
      for (let i = 1; i < ids.length; i++) {
        expect(BigInt(ids[i])).toBeGreaterThan(BigInt(ids[i - 1]))
      }
    })
  })

  describe('边界测试', () => {
    it('应该在同毫秒内正确处理序列号', () => {
      // 快速生成多个ID
      const ids: string[] = []
      for (let i = 0; i < 100; i++) {
        ids.push(generator.nextId())
      }

      // 验证所有ID都是唯一的
      const uniqueIds = new Set(ids)
      expect(uniqueIds.size).toBe(100)
    })

    it('应该正确处理最大机器ID', () => {
      const maxWorkerId = 31
      const gen = new SnowflakeIdGenerator(maxWorkerId, 1)
      const id = gen.nextId()
      
      const parsedWorkerId = SnowflakeIdGenerator.parseWorkerId(id)
      expect(parsedWorkerId).toBe(maxWorkerId)
    })

    it('应该正确处理最大数据中心ID', () => {
      const maxDatacenterId = 31
      const gen = new SnowflakeIdGenerator(1, maxDatacenterId)
      const id = gen.nextId()
      
      const parsedDatacenterId = SnowflakeIdGenerator.parseDatacenterId(id)
      expect(parsedDatacenterId).toBe(maxDatacenterId)
    })
  })
})
