/**
 * WebSocket 工具类
 * 用于实时接收预警消息
 */

type WebSocketEventHandler = (data: any) => void
type WebSocketStatusHandler = (status: 'connecting' | 'connected' | 'disconnected' | 'error') => void

interface WebSocketOptions {
  url: string
  token?: string
  heartbeatInterval?: number
  reconnectInterval?: number
  maxReconnectAttempts?: number
}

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

  private messageHandlers: Map<string, Set<WebSocketEventHandler>> = new Map()
  private statusHandlers: Set<WebSocketStatusHandler> = new Set()

  constructor(options: WebSocketOptions) {
    this.url = options.url
    this.token = options.token
    this.heartbeatInterval = options.heartbeatInterval || 30000
    this.reconnectInterval = options.reconnectInterval || 5000
    this.maxReconnectAttempts = options.maxReconnectAttempts || Infinity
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
          console.log('[WebSocket] Connected')
          this.reconnectAttempts = 0
          this.startHeartbeat()
          this.notifyStatus('connected')
          resolve()
        }

        this.ws.onmessage = (event) => {
          this.handleMessage(event)
        }

        this.ws.onclose = (event) => {
          console.log('[WebSocket] Closed:', event.code, event.reason)
          this.stopHeartbeat()
          this.notifyStatus('disconnected')

          // 非手动关闭则尝试重连
          if (!this.isManualClose) {
            this.scheduleReconnect()
          }
        }

        this.ws.onerror = (error) => {
          console.error('[WebSocket] Error:', error)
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
  }

  /**
   * 发送消息
   */
  send(data: any): void {
    if (this.ws && this.ws.readyState === WebSocket.OPEN) {
      this.ws.send(JSON.stringify(data))
    } else {
      console.warn('[WebSocket] Cannot send message, connection not open')
    }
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
   * 取消订阅
   */
  off(type: string, handler: WebSocketEventHandler): void {
    const handlers = this.messageHandlers.get(type)
    if (handlers) {
      handlers.delete(handler)
      if (handlers.size === 0) {
        this.messageHandlers.delete(type)
      }
    }
  }

  /**
   * 监听连接状态
   */
  onStatusChange(handler: WebSocketStatusHandler): () => void {
    this.statusHandlers.add(handler)
    return () => this.statusHandlers.delete(handler)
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
   * 处理接收到的消息
   */
  private handleMessage(event: MessageEvent): void {
    try {
      const data = JSON.parse(event.data)

      // 心跳响应
      if (data.type === 'pong') {
        return
      }

      // 触发对应类型的处理器
      const handlers = this.messageHandlers.get(data.type)
      if (handlers) {
        handlers.forEach(handler => handler(data))
      }

      // 触发全局消息处理器
      const allHandlers = this.messageHandlers.get('*')
      if (allHandlers) {
        allHandlers.forEach(handler => handler(data))
      }
    } catch (error) {
      console.error('[WebSocket] Failed to parse message:', error)
    }
  }

  /**
   * 开始心跳
   */
  private startHeartbeat(): void {
    this.stopHeartbeat()

    this.heartbeatTimer = window.setInterval(() => {
      if (this.isConnected) {
        this.send({ type: 'ping' })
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
      console.error('[WebSocket] Max reconnect attempts reached')
      return
    }

    this.stopReconnect()

    this.reconnectTimer = window.setTimeout(() => {
      this.reconnectAttempts++
      console.log(`[WebSocket] Reconnecting... (attempt ${this.reconnectAttempts})`)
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
    this.statusHandlers.forEach(handler => handler(status))
  }
}

// 创建全局WebSocket客户端实例
let wsClient: WebSocketClient | null = null

export function createWebSocketClient(options: WebSocketOptions): WebSocketClient {
  if (wsClient) {
    wsClient.disconnect()
  }
  wsClient = new WebSocketClient(options)
  return wsClient
}

export function getWebSocketClient(): WebSocketClient | null {
  return wsClient
}

export { WebSocketClient }
