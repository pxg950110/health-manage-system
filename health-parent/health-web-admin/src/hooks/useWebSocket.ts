import { ref, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'

export interface WebSocketOptions {
  url: string
  heartbeatInterval?: number
  reconnectInterval?: number
  maxReconnectAttempts?: number
  onMessage?: (data: any) => void
  onOpen?: () => void
  onClose?: () => void
  onError?: (error: Event) => void
}

export function useWebSocket(options: WebSocketOptions) {
  const {
    url,
    heartbeatInterval = 30000,
    reconnectInterval = 5000,
    maxReconnectAttempts = 5,
    onMessage,
    onOpen,
    onClose,
    onError
  } = options

  const ws = ref<WebSocket | null>(null)
  const connected = ref(false)
  const reconnectAttempts = ref(0)
  const heartbeatTimer = ref<number>()
  const reconnectTimer = ref<number>()

  function connect() {
    if (ws.value?.readyState === WebSocket.OPEN) {
      return
    }

    try {
      ws.value = new WebSocket(url)

      ws.value.onopen = () => {
        connected.value = true
        reconnectAttempts.value = 0
        onOpen?.()
        startHeartbeat()
      }

      ws.value.onmessage = (event) => {
        try {
          const data = JSON.parse(event.data)
          onMessage?.(data)
        } catch (e) {
          onMessage?.(event.data)
        }
      }

      ws.value.onclose = () => {
        connected.value = false
        stopHeartbeat()
        onClose?.()
        attemptReconnect()
      }

      ws.value.onerror = (error) => {
        onError?.(error)
      }
    } catch (error) {
      ElMessage.error('WebSocket连接失败')
      attemptReconnect()
    }
  }

  function disconnect() {
    stopHeartbeat()
    clearTimeout(reconnectTimer.value)
    if (ws.value) {
      ws.value.close()
      ws.value = null
    }
    connected.value = false
  }

  function send(data: any) {
    if (ws.value?.readyState === WebSocket.OPEN) {
      ws.value.send(typeof data === 'string' ? data : JSON.stringify(data))
    } else {
      ElMessage.warning('WebSocket未连接')
    }
  }

  function startHeartbeat() {
    stopHeartbeat()
    heartbeatTimer.value = window.setInterval(() => {
      if (ws.value?.readyState === WebSocket.OPEN) {
        ws.value.send(JSON.stringify({ type: 'ping' }))
      }
    }, heartbeatInterval)
  }

  function stopHeartbeat() {
    if (heartbeatTimer.value) {
      clearInterval(heartbeatTimer.value)
    }
  }

  function attemptReconnect() {
    if (reconnectAttempts.value >= maxReconnectAttempts) {
      ElMessage.error('WebSocket重连失败，请刷新页面')
      return
    }

    reconnectTimer.value = window.setTimeout(() => {
      reconnectAttempts.value++
      connect()
    }, reconnectInterval)
  }

  onUnmounted(() => {
    disconnect()
  })

  return {
    connected,
    connect,
    disconnect,
    send
  }
}
