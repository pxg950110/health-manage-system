/**
 * 雪花算法ID生成器 (TypeScript实现)
 * 生成64位唯一ID,结构如下:
 * 0 - 41位时间戳 - 10位机器ID - 12位序列号
 */

// 起始时间戳 (2024-01-01 00:00:00)
const START_TIMESTAMP = 1704038400000

// 每部分的位数
const SEQUENCE_BITS = 12
const WORKER_ID_BITS = 5
const DATACENTER_ID_BITS = 5

// 每部分的最大值
const MAX_SEQUENCE = Math.pow(2, SEQUENCE_BITS) - 1
const MAX_WORKER_ID = Math.pow(2, WORKER_ID_BITS) - 1
const MAX_DATACENTER_ID = Math.pow(2, DATACENTER_ID_BITS) - 1

// 每部分向左的位移
const WORKER_ID_SHIFT = SEQUENCE_BITS
const DATACENTER_ID_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS
const TIMESTAMP_SHIFT = SEQUENCE_BITS + WORKER_ID_BITS + DATACENTER_ID_BITS

/**
 * 雪花算法ID生成器类
 */
export class SnowflakeIdGenerator {
  private workerId: number
  private datacenterId: number
  private sequence: number = 0
  private lastTimestamp: number = -1
  private static instance: SnowflakeIdGenerator | null = null

  constructor(workerId: number = 1, datacenterId: number = 1) {
    if (workerId > MAX_WORKER_ID || workerId < 0) {
      throw new Error(`Worker ID must be between 0 and ${MAX_WORKER_ID}`)
    }
    if (datacenterId > MAX_DATACENTER_ID || datacenterId < 0) {
      throw new Error(`Datacenter ID must be between 0 and ${MAX_DATACENTER_ID}`)
    }

    this.workerId = workerId
    this.datacenterId = datacenterId
  }

  /**
   * 获取单例实例
   */
  static getInstance(workerId: number = 1, datacenterId: number = 1): SnowflakeIdGenerator {
    if (!SnowflakeIdGenerator.instance) {
      SnowflakeIdGenerator.instance = new SnowflakeIdGenerator(workerId, datacenterId)
    }
    return SnowflakeIdGenerator.instance
  }

  /**
   * 生成下一个ID (返回字符串以避免Number精度丢失)
   */
  nextId(): string {
    let timestamp = Date.now()

    // 时钟回拨检测
    if (timestamp < this.lastTimestamp) {
      throw new Error(
        `Clock moved backwards. Refusing to generate id for ${this.lastTimestamp - timestamp} milliseconds`
      )
    }

    // 同一毫秒内
    if (this.lastTimestamp === timestamp) {
      this.sequence = (this.sequence + 1) & MAX_SEQUENCE
      // 序列号溢出
      if (this.sequence === 0) {
        // 阻塞到下一毫秒
        timestamp = this.tilNextMillis(this.lastTimestamp)
      }
    } else {
      // 不同毫秒,序列号重置为0
      this.sequence = 0
    }

    this.lastTimestamp = timestamp

    // 组装ID(使用BigInt处理大数)
    const id = 
      (BigInt(timestamp - START_TIMESTAMP) << BigInt(TIMESTAMP_SHIFT)) |
      (BigInt(this.datacenterId) << BigInt(DATACENTER_ID_SHIFT)) |
      (BigInt(this.workerId) << BigInt(WORKER_ID_SHIFT)) |
      BigInt(this.sequence)

    return id.toString()
  }

  /**
   * 生成16进制字符串格式的ID
   */
  nextIdHex(): string {
    return this.nextId()
  }

  /**
   * 生成带前缀的TraceId
   */
  nextTraceId(): string {
    return 'trace-' + this.nextIdHex()
  }

  /**
   * 生成标准格式TraceId(32位)
   */
  nextTraceId32(): string {
    const id = BigInt(this.nextId())
    return id.toString(16).padStart(16, '0')
  }

  /**
   * 阻塞到下一毫秒
   */
  private tilNextMillis(lastTimestamp: number): number {
    let timestamp = Date.now()
    while (timestamp <= lastTimestamp) {
      timestamp = Date.now()
    }
    return timestamp
  }

  /**
   * 从ID中解析时间戳
   */
  static parseTimestamp(id: string | number): number {
    const bigId = typeof id === 'string' ? BigInt(id) : BigInt(id)
    const timestamp = Number((bigId >> BigInt(TIMESTAMP_SHIFT)) + BigInt(START_TIMESTAMP))
    return timestamp
  }

  /**
   * 从ID中解析数据中心ID
   */
  static parseDatacenterId(id: string | number): number {
    const bigId = typeof id === 'string' ? BigInt(id) : BigInt(id)
    return Number((bigId >> BigInt(DATACENTER_ID_SHIFT)) & BigInt(MAX_DATACENTER_ID))
  }

  /**
   * 从ID中解析机器ID
   */
  static parseWorkerId(id: string | number): number {
    const bigId = typeof id === 'string' ? BigInt(id) : BigInt(id)
    return Number((bigId >> BigInt(WORKER_ID_SHIFT)) & BigInt(MAX_WORKER_ID))
  }

  /**
   * 从ID中解析序列号
   */
  static parseSequence(id: string | number): number {
    const bigId = typeof id === 'string' ? BigInt(id) : BigInt(id)
    return Number(bigId & BigInt(MAX_SEQUENCE))
  }

  /**
   * 解析ID信息
   */
  static parseId(id: string | number): string {
    const timestamp = this.parseTimestamp(id)
    const datacenterId = this.parseDatacenterId(id)
    const workerId = this.parseWorkerId(id)
    const sequence = this.parseSequence(id)

    return `ID: ${id}
  Timestamp: ${timestamp} (${new Date(timestamp).toISOString()})
  Datacenter: ${datacenterId}
  Worker: ${workerId}
  Sequence: ${sequence}`
  }
}

/**
 * 生成唯一的TraceId(使用雪花算法)
 */
export function generateSnowflakeTraceId(): string {
  return SnowflakeIdGenerator.getInstance().nextTraceId32()
}

/**
 * 生成带前缀的TraceId
 */
export function generatePrefixedTraceId(): string {
  return SnowflakeIdGenerator.getInstance().nextTraceId()
}

// 导出单例
export const snowflakeGenerator = SnowflakeIdGenerator.getInstance()
