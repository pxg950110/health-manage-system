/**
 * WebSocket 工具类（增强版）
 * 用于实时接收预警消息、支持多连接、消息队列等
 */

type WebSocketEventHandler = (data: any) => void
type WebSocketStatusHandler = (status: 'connecting' | 'connected' | 'disconnected' | 'error') => void

interface WebSocketMessage {
  type: string
  data?: any
  id?: string
  timestamp?: number
}

interface WebSocketOptions {
  url: string
  token?: string
  heartbeatInterval?: number
  reconnectInterval?: number
  maxReconnectAttempts?: number
  enableQueue?: boolean
  queueSize?: number
  name?: string
}

interface QueuedMessage {
  data: any
  resolve: (value: void) => void
  reject: (error: Error) => void
  timestamp: number
}

/**
 * WebSocket 客户端类
 */
class WebSocketClient {
  private ws: WebSocket | null = null
  private url: string
  private token: string | undefined
  private heartbeatTimer: number | null = null
  private reconnectTimer: number | null = null
  private reconnectAttempts = 0
  private heartbeatInterval: number
  private reconnectInterval: number
  private maxReconnectAttempts: number
  private isManualClose = false
  private name: string

  // 消息处理器
  private messageHandlers: Map<string, Set<WebSocketEventHandler>> = new Map()
  private statusHandlers: Set<WebSocketStatusHandler> = new Set()

  // 消息队列
  private messageQueue: QueuedMessage[] = []
  private enableQueue: boolean
  private queueSize: number
  private isProcessingQueue = false

  // 统计信息
  private stats = {
    messagesSent: 0,
    messagesReceived: 0,
    reconnectCount: 0,
    lastError: null as string | null
  }

  constructor(options: WebSocketOptions) {
    this.url = options.url
    this.token = options.token
    this.heartbeatInterval = options.heartbeatInterval || 30000
    this.reconnectInterval = options.reconnectInterval || 5000
    this.maxReconnectAttempts = options.maxReconnectAttempts || Infinity
    this.enableQueue = options.enableQueue ?? true
    this.queueSize = options.queueSize || 100
    this.name = options.name || 'default'
  }

  /**
   * 连接WebSocket
   */
  connect(): Promise<void> {
    return new Promise((resolve, reject) => {
      try {
        this.notifyStatus('connecting')

        // 构建WebSocket URL（支持token参数）
        const wsUrl = this.token
          ? `${this.url}?token=${this.token}`
          : this.url

        this.ws = new WebSocket(wsUrl)

        this.ws.onopen = () => {
          console.log(`[WebSocket:${this.name}] Connected`)
          this.reconnectAttempts = 0
          this.startHeartbeat()
          this.notifyStatus('connected')
          this.processMessageQueue()
          resolve()
        }

        this.ws.onmessage = (event) => {
          this.handleMessage(event)
        }

        this.ws.onclose = (event) => {
          console.log(`[WebSocket:${this.name}] Closed:`, event.code, event.reason)
          this.stopHeartbeat()
          this.notifyStatus('disconnected')

          // 非手动关闭则尝试重连
          if (!this.isManualClose) {
            this.scheduleReconnect()
          }
        }

        this.ws.onerror = (error) => {
          console.error(`[WebSocket:${this.name}] Error:`, error)
          this.stats.lastError = new Date().toISOString()
          this.notifyStatus('error')
          reject(error)
        }
      } catch (error) {
        this.notifyStatus('error')
        reject(error)
      }
    })
  }

  /**
   * 断开连接
   */
  disconnect(): void {
    this.isManualClose = true
    this.stopHeartbeat()
    this.stopReconnect()

    if (this.ws) {
      this.ws.close()
      this.ws = null
    }

    // 清空消息队列并拒绝所有等待的Promise
    this.messageQueue.forEach(msg => {
      msg.reject(new Error('WebSocket disconnected'))
    })
    this.messageQueue = []
  }

  /**
   * 发送消息（带队列支持）
   */
  send(data: any): Promise<void> {
    return new Promise((resolve, reject) => {
      const queuedMessage: QueuedMessage = {
        data,
        resolve,
        reject,
        timestamp: Date.now()
      }

      // 如果已连接，直接发送
      if (this.isConnected) {
        this.sendMessage(queuedMessage)
      } else if (this.enableQueue) {
        // 添加到队列
        if (this.messageQueue.length >= this.queueSize) {
          // 队列已满，移除最旧的消息
          const removed = this.messageQueue.shift()
          removed?.reject(new Error('Message queue full'))
        }
        this.messageQueue.push(queuedMessage)
      } else {
        reject(new Error('WebSocket not connected'))
      }
    })
  }

  /**
   * 批量发送消息
   */
  sendBatch(messages: any[]): Promise<void[]> {
    return Promise.all(messages.map(msg => this.send(msg)))
  }

  /**
   * 订阅消息类型
   */
  on(type: string, handler: WebSocketEventHandler): () => void {
    if (!this.messageHandlers.has(type)) {
      this.messageHandlers.set(type, new Set())
    }
    this.messageHandlers.get(type)!.add(handler)

    // 返回取消订阅函数
    return () => this.off(type, handler)
  }

  /**
   * 订阅多种消息类型
   */
  onMany(types: string[], handler: WebSocketEventHandler): () => void {
    const unsubscribers = types.map(type => this.on(type, handler))
    return () => unsubscribers.forEach(unsub => unsub())
  }

  /**
   * 取消订阅
   */
  off(type: string, handler?: WebSocketEventHandler): void {
    const handlers = this.messageHandlers.get(type)
    if (handlers) {
      if (handler) {
        handlers.delete(handler)
        if (handlers.size === 0) {
          this.messageHandlers.delete(type)
        }
      } else {
        this.messageHandlers.delete(type)
      }
    }
  }

  /**
   * 取消所有订阅
   */
  offAll(): void {
    this.messageHandlers.clear()
  }

  /**
   * 监听连接状态
   */
  onStatusChange(handler: WebSocketStatusHandler): () => void {
    this.statusHandlers.add(handler)
    return () => this.statusHandlers.delete(handler)
  }

  /**
   * 监听连接状态（一次性）
   */
  onceStatusChange(status: 'connecting' | 'connected' | 'disconnected' | 'error', handler: () => void): () => void {
    const wrappedHandler: WebSocketStatusHandler = (currentStatus) => {
      if (currentStatus === status) {
        handler()
        return true // 返回true表示移除处理器
      }
    }
    this.statusHandlers.add(wrappedHandler)
    return () => this.statusHandlers.delete(wrappedHandler)
  }

  /**
   * 获取连接状态
   */
  get readyState(): number {
    return this.ws?.readyState ?? WebSocket.CLOSED
  }

  /**
   * 是否已连接
   */
  get isConnected(): boolean {
    return this.ws?.readyState === WebSocket.OPEN
  }

  /**
   * 获取统计信息
   */
  getStats() {
    return {
      ...this.stats,
      queueSize: this.messageQueue.length,
      connected: this.isConnected
    }
  }

  /**
   * 重置统计信息
   */
  resetStats() {
    this.stats = {
      messagesSent: 0,
      messagesReceived: 0,
      reconnectCount: 0,
      lastError: null
    }
  }

  /**
   * 处理接收到的消息
   */
  private handleMessage(event: MessageEvent): void {
    try {
      const data: WebSocketMessage = JSON.parse(event.data)
      this.stats.messagesReceived++

      // 心跳响应
      if (data.type === 'pong') {
        return
      }

      // 触发对应类型的处理器
      const handlers = this.messageHandlers.get(data.type)
      if (handlers) {
        handlers.forEach(handler => {
          try {
            handler(data)
          } catch (error) {
            console.error(`[WebSocket:${this.name}] Handler error:`, error)
          }
        })
      }

      // 触发全局消息处理器
      const allHandlers = this.messageHandlers.get('*')
      if (allHandlers) {
        allHandlers.forEach(handler => {
          try {
            handler(data)
          } catch (error) {
            console.error(`[WebSocket:${this.name}] Global handler error:`, error)
          }
        })
      }
    } catch (error) {
      console.error(`[WebSocket:${this.name}] Failed to parse message:`, error)
    }
  }

  /**
   * 发送单个消息
   */
  private sendMessage(queuedMessage: QueuedMessage): void {
    if (!this.ws || this.ws.readyState !== WebSocket.OPEN) {
      queuedMessage.reject(new Error('WebSocket not connected'))
      return
    }

    try {
      const message = typeof queuedMessage.data === 'string'
        ? queuedMessage.data
        : JSON.stringify(queuedMessage.data)

      this.ws.send(message)
      this.stats.messagesSent++
      queuedMessage.resolve()
    } catch (error) {
      queuedMessage.reject(error as Error)
    }
  }

  /**
   * 处理消息队列
   */
  private processMessageQueue(): void {
    if (this.isProcessingQueue || this.messageQueue.length === 0) {
      return
    }

    this.isProcessingQueue = true

    while (this.messageQueue.length > 0 && this.isConnected) {
      const message = this.messageQueue.shift()!
      this.sendMessage(message)
    }

    this.isProcessingQueue = false
  }

  /**
   * 开始心跳
   */
  private startHeartbeat(): void {
    this.stopHeartbeat()

    this.heartbeatTimer = window.setInterval(() => {
      if (this.isConnected) {
        this.send({ type: 'ping', timestamp: Date.now() }).catch(() => {
          // 心跳发送失败
        })
      }
    }, this.heartbeatInterval)
  }

  /**
   * 停止心跳
   */
  private stopHeartbeat(): void {
    if (this.heartbeatTimer) {
      clearInterval(this.heartbeatTimer)
      this.heartbeatTimer = null
    }
  }

  /**
   * 安排重连
   */
  private scheduleReconnect(): void {
    if (this.reconnectAttempts >= this.maxReconnectAttempts) {
      console.error(`[WebSocket:${this.name}] Max reconnect attempts reached`)
      return
    }

    this.stopReconnect()

    this.reconnectTimer = window.setTimeout(() => {
      this.reconnectAttempts++
      this.stats.reconnectCount++
      console.log(`[WebSocket:${this.name}] Reconnecting... (attempt ${this.reconnectAttempts})`)
      this.connect().catch(() => {
        // 连接失败会触发 onclose 再次尝试
      })
    }, this.reconnectInterval)
  }

  /**
   * 停止重连
   */
  private stopReconnect(): void {
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer)
      this.reconnectTimer = null
    }
  }

  /**
   * 通知状态变化
   */
  private notifyStatus(status: 'connecting' | 'connected' | 'disconnected' | 'error'): void {
    // 使用Set的迭代器，支持移除标记的处理器
    const toRemove: Set<WebSocketStatusHandler> = new Set()
    this.statusHandlers.forEach(handler => {
      try {
        const shouldRemove = handler(status)
        if (shouldRemove) {
          toRemove.add(handler)
        }
      } catch (error) {
        console.error(`[WebSocket:${this.name}] Status handler error:`, error)
      }
    })
    toRemove.forEach(handler => this.statusHandlers.delete(handler))
  }
}

/**
 * WebSocket 连接管理器
 * 支持管理多个WebSocket连接
 */
class WebSocketManager {
  private clients: Map<string, WebSocketClient> = new Map()

  /**
   * 创建或获取WebSocket客户端
   */
  getClient(name: string): WebSocketClient | null {
    return this.clients.get(name) || null
  }

  /**
   * 创建新的WebSocket客户端
   */
  createClient(name: string, options: Omit<WebSocketOptions, 'name'>): WebSocketClient {
    // 如果已存在同名客户端，先断开
    const existing = this.clients.get(name)
    if (existing) {
      existing.disconnect()
    }

    const client = new WebSocketClient({ ...options, name })
    this.clients.set(name, client)
    return client
  }

  /**
   * 断开指定客户端
   */
  disconnectClient(name: string): void {
    const client = this.clients.get(name)
    if (client) {
      client.disconnect()
      this.clients.delete(name)
    }
  }

  /**
   * 断开所有客户端
   */
  disconnectAll(): void {
    this.clients.forEach(client => client.disconnect())
    this.clients.clear()
  }

  /**
   * 获取所有客户端统计信息
   */
  getAllStats(): Record<string, ReturnType<WebSocketClient['getStats']>> {
    const stats: Record<string, ReturnType<WebSocketClient['getStats']>> = {}
    this.clients.forEach((client, name) => {
      stats[name] = client.getStats()
    })
    return stats
  }
}

// 创建全局WebSocket管理器实例
const wsManager = new WebSocketManager()

// 兼容旧版API
let wsClient: WebSocketClient | null = null

export function createWebSocketClient(options: WebSocketOptions): WebSocketClient {
  // 兼容旧版：如果没有指定name，使用'default'
  const name = options.name || 'default'
  const client = wsManager.createClient(name, options)

  // 保持旧版全局变量兼容
  if (name === 'default') {
    wsClient = client
  }

  return client
}

export function getWebSocketClient(name?: string): WebSocketClient | null {
  if (name) {
    return wsManager.getClient(name)
  }
  return wsClient
}

export function getWebSocketManager(): WebSocketManager {
  return wsManager
}

export { WebSocketClient, WebSocketManager }

// 预定义的WebSocket连接类型
export const WebSocketChannels = {
  ALERT: '/ws/alerts',
  NOTIFICATION: '/ws/notifications',
  CHAT: '/ws/chat',
  HEALTH_DATA: '/ws/health-data'
} as const

// 便捷函数：创建预警WebSocket连接
export function createAlertWebSocket(token?: string): WebSocketClient {
  const baseURL = import.meta.env.VITE_WS_BASE_URL ||
                 (import.meta.env.VITE_API_BASE_URL || '/api').replace('http', 'ws')

  return createWebSocketClient({
    url: `${baseURL}${WebSocketChannels.ALERT}`,
    token,
    name: 'alerts',
    heartbeatInterval: 30000,
    reconnectInterval: 5000
  })
}

// 便捷函数：创建通知WebSocket连接
export function createNotificationWebSocket(token?: string): WebSocketClient {
  const baseURL = import.meta.env.VITE_WS_BASE_URL ||
                 (import.meta.env.VITE_API_BASE_URL || '/api').replace('http', 'ws')

  return createWebSocketClient({
    url: `${baseURL}${WebSocketChannels.NOTIFICATION}`,
    token,
    name: 'notifications',
    heartbeatInterval: 60000,
    reconnectInterval: 10000
  })
}
