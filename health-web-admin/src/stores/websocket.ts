import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getWebSocketManager, type WebSocketClient } from '@/utils/websocket'

export const useWebSocketStore = defineStore('websocket', () => {
  const manager = getWebSocketManager()
  const connections = ref<Map<string, boolean>>(new Map())

  // 当前活跃的连接名称
  const activeConnections = computed(() => {
    return Array.from(connections.value.entries())
      .filter(([_, connected]) => connected)
      .map(([name, _]) => name)
  })

  const isAnyConnected = computed(() => activeConnections.value.length > 0)

  // 连接WebSocket
  function connect(
    name: string,
    options: {
      url: string
      token?: string
      heartbeatInterval?: number
      reconnectInterval?: number
    }
  ): WebSocketClient {
    const client = manager.createClient(name, options)

    // 监听状态变化
    client.onStatusChange((status) => {
      connections.value.set(name, status === 'connected')
    })

    return client
  }

  // 断开连接
  function disconnect(name: string) {
    manager.disconnectClient(name)
    connections.value.delete(name)
  }

  // 断开所有连接
  function disconnectAll() {
    manager.disconnectAll()
    connections.value.clear()
  }

  // 获取客户端
  function getClient(name: string): WebSocketClient | null {
    return manager.getClient(name)
  }

  // 获取所有统计信息
  function getAllStats() {
    return manager.getAllStats()
  }

  // 发送消息
  async function send(name: string, data: any) {
    const client = getClient(name)
    if (client && client.isConnected) {
      await client.send(data)
    } else {
      throw new Error(`WebSocket ${name} not connected`)
    }
  }

  // 发送批量消息
  async function sendBatch(name: string, messages: any[]) {
    const client = getClient(name)
    if (client && client.isConnected) {
      await client.sendBatch(messages)
    } else {
      throw new Error(`WebSocket ${name} not connected`)
    }
  }

  return {
    connections,
    activeConnections,
    isAnyConnected,

    connect,
    disconnect,
    disconnectAll,
    getClient,
    getAllStats,
    send,
    sendBatch
  }
})
